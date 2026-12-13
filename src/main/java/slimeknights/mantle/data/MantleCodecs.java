package slimeknights.mantle.data;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.Optional;
import java.util.function.Function;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntries;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;

import java.util.List;

/** This class contains codecs for various vanilla things that we need to use in codecs. Typically the reason is forge pre-emptively moved a thing to codecs before vanilla did. */
public final class MantleCodecs {
  private MantleCodecs() {}

  public static final Codec<LootPoolEntryContainer> LOOT_ENTRY = LootPoolEntries.CODEC;
  public static final Codec<LootItemFunction[]> LOOT_FUNCTIONS = LootItemFunctions.TYPED_CODEC.listOf()
    .xmap(list -> list.toArray(LootItemFunction[]::new), List::of);
  /** Decodes the current condition and the conditions array emitted by earlier releases. */
  public static final MapCodec<Optional<Holder<LootItemCondition>>> LOOT_CONDITION = RecordCodecBuilder.mapCodec(instance -> instance.group(
    LootItemCondition.CODEC.optionalFieldOf("condition").forGetter(Function.identity()),
    LootItemCondition.CODEC.listOf().optionalFieldOf("conditions").forGetter(condition -> Optional.empty())
  ).apply(instance, (condition, legacy) -> condition.or(() -> legacy.flatMap(ConditionUserBuilder::buildCondition))));

  /** Wraps directly supplied datagen conditions for the holder-based loot API. */
  public static Optional<Holder<LootItemCondition>> lootCondition(List<LootItemCondition> conditions) {
    return ConditionUserBuilder.buildCondition(conditions.stream().map(Holder::direct).toList());
  }

  /** Codec for ingredients, handling forge ingredient types */
  public static final Codec<Ingredient> INGREDIENT = Ingredient.CODEC;
}
