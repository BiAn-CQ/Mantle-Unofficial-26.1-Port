package slimeknights.mantle.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;

final class BurnableItemProperties {
  private BurnableItemProperties() {}

  static Item.Properties withBurnTime(Item.Properties properties, int ticks) {
    return properties.component(DataComponents.COOKING_FUEL,
      new CookingFuel(new ResolvableInt.Constant(ticks), new ResolvableFloat.Constant(1.0f)));
  }
}
