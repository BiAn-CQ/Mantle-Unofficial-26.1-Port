package slimeknights.mantle.data.loadable.common;

import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import slimeknights.mantle.util.typed.TypedMap;

/** Registry values whose numeric IDs are local to each endpoint. */
public record RegistryLoadableSyncNames<T>(Registry<T> registry, Identifier registryId) implements BaseRegistryLoadable<T> {
  public RegistryLoadableSyncNames(Registry<T> registry) {
    this(registry, registry.key().identifier());
  }

  @Override
  public T decode(FriendlyByteBuf buffer, TypedMap context) {
    Identifier name = buffer.readIdentifier();
    return registry(context).getOptional(name)
      .orElseThrow(() -> new DecoderException("Unknown " + registryId + " entry " + name));
  }

  @Override
  public void encode(FriendlyByteBuf buffer, T value) {
    Identifier name = registry.getKey(value);
    if (name == null) {
      throw new EncoderException("Unregistered " + registryId + " entry " + value);
    }
    buffer.writeIdentifier(name);
  }
}
