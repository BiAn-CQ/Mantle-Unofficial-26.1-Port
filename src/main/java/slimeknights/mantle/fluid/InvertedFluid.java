package slimeknights.mantle.fluid;

import com.google.common.collect.Maps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.event.EventHooks;
import slimeknights.mantle.registration.FluidBuilder;

import java.util.Map;
import java.util.Map.Entry;

/** Fluid where up is down and down is up */
public class InvertedFluid extends MantleFlowingFluid {
  public InvertedFluid(FluidBuilder<?> properties) {
    super(properties);
  }

  @Override
  public Vec3 getFlow(BlockGetter level, BlockPos pos, FluidState fluid) {
    double xHeight = 0.0D;
    double zHeight = 0.0D;
    BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();

    for (Direction direction : Direction.Plane.HORIZONTAL) {
      mutable.setWithOffset(pos, direction);
      FluidState sideFluid = level.getFluidState(mutable);
      if (sideFluid.isEmpty() || sideFluid.is(this)) {
        float sideHeight = sideFluid.getOwnHeight();
        float deltaHeight = 0.0F;
        if (sideHeight == 0.0F) {
          if (!level.getBlockState(mutable).is(BlockTags.BLOCKS_FLUID_FLOW)) {
            BlockPos above = mutable.above();
            FluidState aboveFluid = level.getFluidState(above);
            if (aboveFluid.isEmpty() || aboveFluid.is(this)) {
              sideHeight = aboveFluid.getOwnHeight();
              if (sideHeight > 0.0F) {
                deltaHeight = fluid.getOwnHeight() - sideHeight + 0.8888889F;
              }
            }
          }
        } else if (sideHeight > 0.0F) {
          deltaHeight = fluid.getOwnHeight() - sideHeight;
        }

        if (deltaHeight != 0.0F) {
          xHeight += direction.getStepX() * deltaHeight;
          zHeight += direction.getStepZ() * deltaHeight;
        }
      }
    }

    Vec3 vector = new Vec3(xHeight, 0.0D, zHeight);
    if (fluid.isFalling()) {
      for (Direction direction : Direction.Plane.HORIZONTAL) {
        mutable.setWithOffset(pos, direction);
        if (this.isSolidFace(level, mutable, direction) || this.isSolidFace(level, mutable.below(), direction)) {
          vector = vector.normalize().add(0.0D, 6.0D, 0.0D);
          break;
        }
      }
    }

    return vector.normalize();
  }

  @Override
  protected boolean isSolidFace(BlockGetter level, BlockPos neighbor, Direction side) {
    BlockState block = level.getBlockState(neighbor);
    FluidState fluid = level.getFluidState(neighbor);
    return !fluid.is(this) && (side == Direction.DOWN || !(block.getBlock() instanceof IceBlock) && block.isFaceSturdy(level, neighbor, side));
  }

  @Override
  protected void spread(ServerLevel level, BlockPos pos, BlockState state, FluidState fluidState) {
    // recreation that swaps downs for ups
    if (fluidState.isEmpty()) {
      return;
    }

    BlockPos abovePos = pos.above();
    BlockState aboveState = level.getBlockState(abovePos);
    FluidState aboveFluid = aboveState.getFluidState();
    if (canPassThroughWall(Direction.UP, level, pos, state, abovePos, aboveState)) {
      FluidState newAbove = this.getNewLiquid(level, abovePos, aboveState);
      if (newAbove.is(this) && aboveFluid.canBeReplacedWith(level, abovePos, newAbove, Direction.UP)
          && canHoldFluid(level, abovePos, aboveState, newAbove)) {
        this.spreadTo(level, abovePos, aboveState, Direction.UP, newAbove);
        if (this.sourceNeighborCount(level, pos) >= 3) {
          this.spreadToSides(level, pos, fluidState, state);
        }
        return;
      }
    }

    if (fluidState.isSource() || !this.isWaterHole(level, pos, state, abovePos, aboveState)) {
      this.spreadToSides(level, pos, fluidState, state);
    }
  }

  private void spreadToSides(ServerLevel level, BlockPos pos, FluidState fluidState, BlockState state) {
    int neighbor = fluidState.getAmount() - this.getDropOff(level);
    if (fluidState.isFalling()) {
      neighbor = 7;
    }

    if (neighbor > 0) {
      for (Entry<Direction, FluidState> entry : this.getSpread(level, pos, state).entrySet()) {
        Direction spread = entry.getKey();
        BlockPos neighborPos = pos.relative(spread);
        this.spreadTo(level, neighborPos, level.getBlockState(neighborPos), spread, entry.getValue());
      }
    }
  }

  @Override
  protected FluidState getNewLiquid(ServerLevel level, BlockPos pos, BlockState state) {
    int highestNeighbor = 0;
    int neighborSources = 0;

    for (Direction direction : Direction.Plane.HORIZONTAL) {
      BlockPos side = pos.relative(direction);
      BlockState sideBlock = level.getBlockState(side);
      FluidState sideFluid = sideBlock.getFluidState();
      if (sideFluid.is(this) && this.canPassThroughWall(direction, level, pos, state, side, sideBlock)) {
        if (sideFluid.isSource() && EventHooks.canCreateFluidSource(this, level, side, sideBlock)) {
          neighborSources++;
        }
        highestNeighbor = Math.max(highestNeighbor, sideFluid.getAmount());
      }
    }

    if (neighborSources >= 2) {
      BlockState support = level.getBlockState(pos.above());
      if (support.isSolid() || this.isSourceBlockOfThisType(support.getFluidState())) {
        return this.getSource();
      }
    }

    BlockPos belowPos = pos.below();
    BlockState belowState = level.getBlockState(belowPos);
    if (belowState.getFluidState().is(this)
        && this.canPassThroughWall(Direction.DOWN, level, pos, state, belowPos, belowState)) {
      return this.getFlowing(8);
    }

    int newHeight = highestNeighbor - this.getDropOff(level);
    return newHeight <= 0 ? Fluids.EMPTY.defaultFluidState() : this.getFlowing(newHeight);
  }


  @Override
  protected Map<Direction, FluidState> getSpread(ServerLevel level, BlockPos pos, BlockState state) {
    Map<Direction, FluidState> spread = Maps.newEnumMap(Direction.class);
    for (Direction direction : Direction.Plane.HORIZONTAL) {
      BlockPos side = pos.relative(direction);
      BlockState sideBlock = level.getBlockState(side);
      FluidState sideFluid = sideBlock.getFluidState();
      if (this.canPassThrough(level, this.getFlowing(8), pos, state, direction, side, sideBlock, sideFluid)) {
        FluidState newFluid = this.getNewLiquid(level, side, sideBlock);
        if (sideFluid.canBeReplacedWith(level, side, newFluid, direction)) {
          spread.put(direction, newFluid);
        }
      }
    }
    return spread;
  }

  private boolean isWaterHole(BlockGetter level, BlockPos pos, BlockState block, BlockPos spreadPos, BlockState spreadBlock) {
    // recreation swapping downs for ups
    return this.canPassThroughWall(Direction.UP, level, pos, block, spreadPos, spreadBlock)
      && (spreadBlock.getFluidState().is(this) || this.canHoldFluid(level, spreadPos, spreadBlock, this.getFlowing(8)));
  }

  private int sourceNeighborCount(BlockGetter level, BlockPos pos) {
    int count = 0;
    for (Direction direction : Direction.Plane.HORIZONTAL) {
      if (this.isSourceBlockOfThisType(level.getFluidState(pos.relative(direction)))) {
        count++;
      }
    }
    return count;
  }

  private boolean isSourceBlockOfThisType(FluidState state) {
    return state.is(this) && state.isSource();
  }

  private boolean canPassThrough(BlockGetter level, FluidState fluid, BlockPos sourcePos, BlockState sourceState,
                                 Direction direction, BlockPos targetPos, BlockState targetState, FluidState targetFluidState) {
    return !this.isSourceBlockOfThisType(targetFluidState)
      && canHoldAnyFluid(targetState)
      && this.canPassThroughWall(direction, level, sourcePos, sourceState, targetPos, targetState)
      && canHoldSpecificFluid(level, targetPos, targetState, fluid);
  }

  private boolean canPassThroughWall(Direction direction, BlockGetter level, BlockPos sourcePos, BlockState sourceState,
                                     BlockPos targetPos, BlockState targetState) {
    VoxelShape targetShape = targetState.getCollisionShape(level, targetPos);
    if (targetShape == Shapes.block()) {
      return false;
    }
    VoxelShape sourceShape = sourceState.getCollisionShape(level, sourcePos);
    if (sourceShape == Shapes.block()) {
      return false;
    }
    if (sourceShape == Shapes.empty() && targetShape == Shapes.empty()) {
      return true;
    }
    return !Shapes.mergedFaceOccludes(sourceShape, targetShape, direction);
  }

  private boolean canHoldFluid(BlockGetter level, BlockPos pos, BlockState state, FluidState fluid) {
    return canHoldAnyFluid(state) && canHoldSpecificFluid(level, pos, state, fluid);
  }

  private static boolean canHoldAnyFluid(BlockState state) {
    if (state.getBlock() instanceof LiquidBlockContainer) {
      return true;
    }
    return state.is(BlockTags.WASHED_AWAY_BY_FLUIDS);
  }

  private static boolean canHoldSpecificFluid(BlockGetter level, BlockPos pos, BlockState state, FluidState newFluid) {
    return state.getBlock() instanceof LiquidBlockContainer container
      ? container.canPlaceLiquid(null, level, pos, state, newFluid)
      : true;
  }

}
