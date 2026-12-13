package slimeknights.mantle.data;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.Registry;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceKey;
import java.util.concurrent.CompletableFuture;

/** Tag provider for any registry from {@link net.minecraft.core.registries.BuiltInRegistries} that lacks a standard tag provider. */
public abstract class BuiltinRegistryTagProvider<T> extends TagsProvider<T> {
  private final Registry<T> registry;

  public BuiltinRegistryTagProvider(PackOutput packOutput, Registry<T> registry, CompletableFuture<Provider> lookupProvider, String modId) {
    super(packOutput, registry.key(), lookupProvider, modId);
    this.registry = registry;
  }

  protected ResourceKey<T> key(T value) {
    return registry.getResourceKey(value).orElseThrow();
  }
}
