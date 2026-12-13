package slimeknights.mantle.command;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.MinecraftServer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import org.jetbrains.annotations.ApiStatus.Internal;

import static net.minecraft.commands.suggestions.SuggestionProviders.serverOnly;

/**
 * Argument type that supports any vanilla registry. Due to the lack of context, not a true argument type but rather helpers.
 * TODO 1.21: move to {@link slimeknights.mantle.command.argument}.
 * @see slimeknights.mantle.command.argument.TagSourceArgument
 */
public class RegistryArgument {
  /* Name is invalid */
  private static final DynamicCommandExceptionType NOT_FOUND = new DynamicCommandExceptionType(name -> Component.translatable("command.mantle.registry.not_found", String.valueOf(name)));

  // suggestion providers
  /** Suggestion provider for a registry */
  public static SuggestionProvider<CommandSourceStack> REGISTRY;
  /** Suggestion provider for all valid tags in a registry */
  public static SuggestionProvider<CommandSourceStack> TAG;
  /** Suggestion provider for all values in a registry */
  public static SuggestionProvider<CommandSourceStack> VALUE;

  /** Creates and registers all suggestion providers */
  @Internal
  public static void registerSuggestions() {
    REGISTRY = serverOnly((server, context, builder) ->
      SuggestionContext.suggestResource(registryAccess(context).registries().map(entry -> entry.key().identifier()), builder));
    // TODO 1.21: rename to "registry_tags"
    TAG = serverOnly((server, context, builder) -> {
      Registry<?> result = get(context);
      return SuggestionContext.suggestResource(result.getTags().map(net.minecraft.core.HolderSet.Named::key).map(TagKey::location), builder);
    });
    VALUE = serverOnly((server, context, builder) -> {
      Registry<?> result = get(context);
      return SuggestionContext.suggestResource(result.keySet(), builder);
    });
  }

  /** Creates an argument instance */
  public static ArgumentType<Identifier> registry() {
    return IdentifierArgument.id();
  }

  /** Creates an argument builder with the given name */
  public static RequiredArgumentBuilder<CommandSourceStack,Identifier> argument() {
    return Commands.argument("type", registry()).suggests(REGISTRY);
  }

  /**
   * Gets the result of this argument.
   * TODO 1.21: rename to {@code get}
   */
  public static Registry<?> getResult(CommandContext<?> context, String name) throws CommandSyntaxException {
    Identifier id = context.getArgument(name, Identifier.class);
    return registryAccess(context)
                   .lookup(ResourceKey.createRegistryKey(id))
                   .orElseThrow(() -> NOT_FOUND.create(id));
  }

  /** Resolves the server registries for both command execution and server-side completions. */
  public static RegistryAccess registryAccess(CommandContext<?> context) {
    MinecraftServer server = context.getSource() instanceof CommandSourceStack source
      ? source.getServer() : ((SuggestionContext) context.getSource()).server();
    return java.util.Objects.requireNonNull(server).registryAccess();
  }

  /** Gets the result of this argument */
  public static Registry<?> get(CommandContext<?> context) throws CommandSyntaxException {
    return getResult(context, "type");
  }
}
