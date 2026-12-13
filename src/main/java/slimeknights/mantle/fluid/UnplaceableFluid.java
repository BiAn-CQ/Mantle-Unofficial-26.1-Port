package slimeknights.mantle.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidStack;
import slimeknights.mantle.registration.FluidBuilder;

/** Fluid with a bucket form, but no block form (hence no flowing) */
public class UnplaceableFluid extends Fluid implements FluidType.Provider {
  private final FluidType type;
  private final int tickRate;

  public UnplaceableFluid(FluidBuilder<?> builder) {
    super(builder.build());
    type = builder.getType().get();
    tickRate = builder.getTickRate();
  }

  @Override
  public FluidType getMantleFluidType() {
    return type;
  }

  @Override
  public ItemStack getBucket(FluidStack stack) {
    return type instanceof PotionFluidType potion ? potion.getBucket(stack) : super.getBucket(stack);
  }

  @Override
  public String getDescriptionId(FluidStack stack) {
    return type instanceof PotionFluidType potion ? potion.getDescriptionId(stack) : super.getDescriptionId(stack);
  }

  @Override
  protected boolean canBeReplacedWith(FluidState state, BlockGetter world, BlockPos pos, FluidState fluid, Direction side) {
    return false;
  }

  @Override
  public int getTickDelay(LevelReader world) {
    return tickRate;
  }

  @Override
  protected BlockState createLegacyBlock(FluidState state) {
    return Blocks.AIR.defaultBlockState();
  }


  /* Required methods */

  @Override
  protected Vec3 getFlow(BlockGetter world, BlockPos pos, FluidState state) {
    return Vec3.ZERO;
  }

  @Override
  public boolean isSource(FluidState state) {
    return true;
  }

  @Override
  public boolean isFalling(FluidState state) {
    return false;
  }

  @Override
  public float getOwnHeight(FluidState state) {
    return 1;
  }

  @Override
  public float getHeight(FluidState state, BlockGetter world, BlockPos pos) {
    return 1;
  }

  @Override
  public int getAmount(FluidState state) {
    return 0;
  }

  @Override
  public VoxelShape getShape(FluidState state, BlockGetter world, BlockPos pos) {
    return Shapes.block();
  }
}
