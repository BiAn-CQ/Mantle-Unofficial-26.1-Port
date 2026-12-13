package slimeknights.mantle.registration.adapter;

import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.minecraft.core.Registry;
import slimeknights.mantle.fluid.MantleFlowingFluid;
import slimeknights.mantle.registration.FluidBuilder;

import java.util.function.Function;

/**
 * Registry adapter for registering fluids
 */
@SuppressWarnings("unused")
public class FluidRegistryAdapter extends RegistryAdapter<Fluid> {
  /** @inheritDoc */
  public FluidRegistryAdapter(Registry<Fluid> registry) {
    super(registry);
  }

  /** @inheritDoc */
  public FluidRegistryAdapter(Registry<Fluid> registry, String modId) {
    super(registry, modId);
  }

  /** Registers a fluid with both source and flowing states. */
  public <F extends BaseFlowingFluid> F register(FluidBuilder<?> builder, Function<FluidBuilder<?>, F> constructor, String name) {
    return register(constructor.apply(builder), name);
  }

  /**
   * Registers a fluid using default constructors
   * @param builder  Fluid builder
   * @param name     Fluid name
   * @return  Still fluid
   */
  public BaseFlowingFluid register(FluidBuilder<?> builder, String name) {
    return register(builder, MantleFlowingFluid::new, name);
  }
}
