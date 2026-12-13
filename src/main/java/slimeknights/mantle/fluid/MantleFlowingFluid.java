package slimeknights.mantle.fluid;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import slimeknights.mantle.registration.FluidBuilder;

/** A fluid whose source and flowing levels share one registry entry. */
public class MantleFlowingFluid extends BaseFlowingFluid implements FluidType.Provider {
  private final FluidType type;
  private final int slopeFindDistance;
  private final int dropOff;
  private final int tickRate;

  public MantleFlowingFluid(FluidBuilder<?> builder) {
    super(builder.build(), builder.getBlock());
    type = builder.getType().get();
    slopeFindDistance = builder.getSlopeFindDistance();
    dropOff = builder.getLevelDecreasePerBlock();
    tickRate = builder.getTickRate();
  }

  @Override
  public FluidType getMantleFluidType() {
    return type;
  }

  @Override
  public double getFlowScale(Level level) {
    return type.getFlowScale();
  }

  @Override
  public boolean canDrownIn(LivingEntity entity) {
    return type.canDrownIn(entity);
  }

  @Override
  public boolean move(LivingEntity entity, Vec3 input, double gravity) {
    return type.move(entity, input, gravity);
  }

  @Override
  protected int getSlopeFindDistance(LevelReader level) {
    return slopeFindDistance;
  }

  @Override
  protected int getDropOff(LevelReader level) {
    return dropOff;
  }

  @Override
  public int getTickDelay(LevelReader level) {
    return tickRate;
  }
}
