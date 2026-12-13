package slimeknights.mantle.registration.deferred;

import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.function.Supplier;

/** Registers argument codecs sent with the command tree. */
public class ArgumentTypeDeferredRegister extends DeferredRegisterWrapper<SerializableArgument.Type<?>> {
  public ArgumentTypeDeferredRegister(String modID) {
    super(Registries.COMMAND_ARGUMENT_TYPE, modID);
  }

  public <A extends SerializableArgument<?>> DeferredHolder<SerializableArgument.Type<?>,SerializableArgument.Type<A>> register(
      String name, Supplier<SerializableArgument.Type<A>> type) {
    return register.register(name, type);
  }
}
