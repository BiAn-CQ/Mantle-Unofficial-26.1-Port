package slimeknights.mantle.registration;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.Fluid;
import slimeknights.mantle.fluid.FluidType;

import javax.annotation.Nullable;
import java.util.function.Supplier;

/**
 * Configures a fluid and its deferred block registration.
 */
@Getter
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class FluidBuilder<T extends FluidBuilder<T>> {
  protected Supplier<? extends FluidType> type;
  @Nullable
  protected ResourceKey<Item> bucket;
  @Nullable
  protected Supplier<? extends LiquidBlock> block;
  private int slopeFindDistance = 4;
  private int levelDecreasePerBlock = 1;
  private float explosionResistance = 1;
  private int tickRate = 5;

  /** Creates a new builder instance */
  public static FluidBuilder<?> create(Supplier<? extends FluidType> type) {
    FluidBuilder<?> builder = new FluidBuilder<>();
    builder.type = type;
    return builder;
  }

  /** Returns self casted to the given type */
  @SuppressWarnings("unchecked")
  private T self() {
    return (T) this;
  }

  /** Sets the item key for the bucket. The item itself can be registered after the fluid. */
  public T bucket(ResourceKey<Item> value) {
    this.bucket = value;
    return self();
  }

  /** Sets the supplier for the bucket */
  public T block(Supplier<? extends LiquidBlock> value) {
    this.block = value;
    return self();
  }


  /* Basic properties */

  /** Sets the slope find distance, only used in flowing fluids */
  public T slopeFindDistance(int value) {
    this.slopeFindDistance = value;
    return self();
  }

  /** Sets how far the fluid can flow, only used in flowing fluids */
  public T levelDecreasePerBlock(int value) {
    this.levelDecreasePerBlock = value;
    return self();
  }

  /** Sets the explosion resistance */
  public T explosionResistance(int value) {
    this.explosionResistance = value;
    return self();
  }

  /** Sets the fluid tick rate */
  public T tickRate(int value) {
    this.tickRate = value;
    return self();
  }

  /** Builds the properties passed to the registered fluid. */
  public Fluid.Properties build() {
    Fluid.Properties properties = type.get().createFluidProperties().explosionResistance(explosionResistance);
    if (bucket != null) {
      properties.bucketItem(bucket);
    }
    return properties;
  }
}
