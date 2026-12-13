package slimeknights.mantle.fluid;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.SoundAction;

import java.util.function.Consumer;

/** Properties shared by Mantle's fluid builders, including the temperature used in melting recipes. */
public class FluidType {
  private final Consumer<Fluid.Properties> configure;
  private final int temperature;
  private final int density;
  private final int viscosity;
  private final double flowScale;
  private final boolean canDrown;
  private final boolean canSwim;

  public FluidType(Properties properties) {
    configure = properties.configure;
    temperature = properties.temperature;
    density = properties.density;
    viscosity = properties.viscosity;
    flowScale = properties.flowScale;
    canDrown = properties.canDrown;
    canSwim = properties.canSwim;
  }

  public Fluid.Properties createFluidProperties() {
    Fluid.Properties properties = Fluid.Properties.of().drag(0.8f).fallDistanceMultiplier(0.5f).canDrown(canDrown);
    configure.accept(properties);
    return properties;
  }

  public double getFlowScale() {
    return flowScale;
  }

  public boolean canDrownIn(LivingEntity entity) {
    return canDrown;
  }

  public boolean canSwim() {
    return canSwim;
  }

  public boolean move(LivingEntity entity, Vec3 input, double gravity) {
    return false;
  }

  public int getTemperature() {
    return temperature;
  }

  public int getViscosity() {
    return viscosity;
  }

  public boolean isLighterThanAir() {
    return density < 0;
  }

  public static boolean isLighterThanAir(Fluid fluid) {
    return fluid instanceof Provider provider && provider.getMantleFluidType().isLighterThanAir();
  }

  public static int getTemperature(Fluid fluid) {
    if (fluid instanceof Provider provider) {
      return provider.getMantleFluidType().getTemperature();
    }
    if (fluid == Fluids.LAVA) {
      return 1300;
    }
    return fluid == Fluids.EMPTY ? 0 : 300;
  }

  public interface Provider {
    FluidType getMantleFluidType();
  }

  public static final class Properties {
    private Consumer<Fluid.Properties> configure = properties -> {};
    private int temperature = 300;
    private int density = 1000;
    private int viscosity = 1000;
    private double flowScale = 0.014;
    private boolean canDrown = true;
    private boolean canSwim = true;

    private Properties() {
    }

    public static Properties create() {
      return new Properties();
    }

    private Properties configure(Consumer<Fluid.Properties> action) {
      configure = configure.andThen(action);
      return this;
    }

    public Properties descriptionId(String id) {
      return configure(properties -> properties.descriptionId(id));
    }

    public Properties canDrown(boolean value) {
      canDrown = value;
      return this;
    }

    public Properties canSwim(boolean value) {
      canSwim = value;
      return this;
    }

    public Properties canExtinguish(boolean value) {
      return configure(properties -> properties.canExtinguish(value));
    }

    public Properties pathType(PathType type) {
      return configure(properties -> properties.pathType(type));
    }

    public Properties adjacentPathType(PathType type) {
      return configure(properties -> properties.adjacentPathType(type));
    }

    public Properties lightLevel(int value) {
      return configure(properties -> properties.lightEmission(value));
    }

    public Properties pickupSound(Holder<SoundEvent> sound) {
      return pickupSound(sound.value());
    }

    public Properties sound(SoundAction action, Holder<SoundEvent> sound) {
      return sound(action, sound.value());
    }

    public Properties pickupSound(SoundEvent sound) {
      return configure(properties -> properties.soundEvent(sound));
    }

    public Properties sound(SoundAction action, SoundEvent sound) {
      return configure(properties -> properties.sound(action, sound));
    }

    public Properties temperature(int value) {
      temperature = value;
      return this;
    }

    public Properties viscosity(int value) {
      viscosity = value;
      return this;
    }

    public Properties density(int value) {
      density = value;
      return this;
    }

    public Properties motionScale(double value) {
      flowScale = value;
      return this;
    }
  }
}
