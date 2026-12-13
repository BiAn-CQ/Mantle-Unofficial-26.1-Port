package slimeknights.mantle.datagen.tag;

import slimeknights.mantle.datagen.MantleTags;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.inventory.MenuType;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.data.BuiltinRegistryTagProvider;

import java.util.concurrent.CompletableFuture;

/** Tag provider for Mantle menu tags */
public class MantleMenuTagProvider extends BuiltinRegistryTagProvider<MenuType<?>> {
  @SuppressWarnings("deprecation")
  public MantleMenuTagProvider(PackOutput packOutput, CompletableFuture<Provider> lookupProvider) {
    super(packOutput, BuiltInRegistries.MENU, lookupProvider, Mantle.modId);
  }

  @Override
  protected void addTags(Provider provider) {
    tag(MantleTags.MenuTypes.REPLACEABLE).add(
      // generic inventories are safe
      // anything with a notable UI component where you might lose progress (e.g. crafting table) is left out
      key(MenuType.GENERIC_9x1), key(MenuType.GENERIC_9x2), key(MenuType.GENERIC_9x3),
      key(MenuType.GENERIC_9x4), key(MenuType.GENERIC_9x5), key(MenuType.GENERIC_9x6),
      key(MenuType.SHULKER_BOX),
      key(MenuType.GENERIC_3x3), key(MenuType.HOPPER),
      key(MenuType.FURNACE), key(MenuType.BLAST_FURNACE), key(MenuType.SMOKER),
      key(MenuType.BREWING_STAND)
    );
  }
}
