package slimeknights.mantle.command.client;

import java.util.function.Function;
import java.util.concurrent.CompletableFuture;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.commands.suggestions.SerializableCustomSuggestion;
import com.mojang.serialization.MapCodec;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.client.book.BookLoader;

import java.util.function.Consumer;

/**
 * Root command for all commands in mantle
 */
public class MantleClientCommand {
  /** Suggestion provider that lists registered book ids */
  public static SuggestionProvider<CommandSourceStack> REGISTERED_BOOKS;
  /** Suggestion provider that lists registered book domains */
  public static SuggestionProvider<CommandSourceStack> REGISTERED_BOOK_DOMAINS;


  /** Registers all Mantle client command related content */
  @SuppressWarnings("deprecation")
  public static void init() {
    // register arguments
    REGISTERED_BOOKS = localSuggestions(builder ->
      SuggestionContext.suggestResource(BookLoader.getAllBooks(), builder));
    REGISTERED_BOOK_DOMAINS = localSuggestions(builder ->
      SuggestionContext.suggest(BookLoader.getAllBooks().stream().map(Identifier::getNamespace).distinct(), builder));

    // source command suggestions
    ClientSourcesCommand.registerMinecraft("blockstates", localSuggestions(builder
      -> SuggestionContext.suggestResource(BuiltInRegistries.BLOCK.keySet(), builder)));
    ClientSourcesCommand.register("item_models", "models/item", ".json", localSuggestions(builder
      -> SuggestionContext.suggestResource(BuiltInRegistries.ITEM.keySet(), builder)));

    // add command listener
    NeoForge.EVENT_BUS.addListener(MantleClientCommand::registerCommand);
  }

  /** Suggestions for client-only commands, evaluated against the client's data. */
  private static SuggestionProvider<CommandSourceStack> localSuggestions(Function<SuggestionsBuilder,CompletableFuture<Suggestions>> provider) {
    return new SerializableCustomSuggestion() {
      private final Type<SerializableCustomSuggestion> type = new Type<>(MapCodec.unit(this), StreamCodec.unit(this));

      @Override
      public Type<SerializableCustomSuggestion> type() {
        return type;
      }

      @Override
      public CompletableFuture<Suggestions> generate(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        return provider.apply(builder);
      }
    }.toBrigadier();
  }

  /** Registers a sub command for the root Mantle client command */
  private static void register(LiteralArgumentBuilder<CommandSourceStack> root, String name, Consumer<LiteralArgumentBuilder<CommandSourceStack>> consumer) {
    LiteralArgumentBuilder<CommandSourceStack> subCommand = Commands.literal(name);
    consumer.accept(subCommand);
    root.then(subCommand);
  }

  /** Event listener to register the Mantle client command */
  private static void registerCommand(RegisterClientCommandsEvent event) {
    LiteralArgumentBuilder<CommandSourceStack> builder = Commands.literal("mantle");

    // sub commands
    register(builder, "book", BookCommand::register);
    register(builder, "clear_book_cache", ClearBookCacheCommand::register);
    // sources assets is registered as a client command
    register(builder, "sources", b -> {
      register(b, "assets", ClientSourcesCommand::register);
    });

    // register final command
    event.getDispatcher().register(builder);
  }
}
