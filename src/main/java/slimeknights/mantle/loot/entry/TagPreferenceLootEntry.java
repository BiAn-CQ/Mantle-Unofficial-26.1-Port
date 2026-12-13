package slimeknights.mantle.loot.entry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.SingleEntryContainerBase;
import net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder;
import slimeknights.mantle.recipe.helper.TagPreference;

import java.util.List;
import java.util.Arrays;
import java.util.Optional;
import java.util.function.Consumer;

/** Loot entry that returns the preferred item from a tag. See {@link TagPreference} */
public class TagPreferenceLootEntry extends SingleEntryContainerBase {
  public static final MapCodec<TagPreferenceLootEntry> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
    TagKey.codec(Registries.ITEM).fieldOf("tag").forGetter(entry -> entry.tag)
  ).and(uniformFields(instance)).apply(instance, TagPreferenceLootEntry::new));

  private final TagKey<Item> tag;

  protected TagPreferenceLootEntry(TagKey<Item> tag, int weight, int quality,
                                   Optional<Holder<LootItemCondition>> condition, Optional<Holder<LootItemFunction>> modifier) {
    super(weight, quality, condition, modifier);
    this.tag = tag;
  }

  protected TagPreferenceLootEntry(TagKey<Item> tag, int weight, int quality,
                                   LootItemCondition[] conditions, LootItemFunction[] functions) {
    this(tag, weight, quality,
      ConditionUserBuilder.buildCondition(Arrays.stream(conditions).map(Holder::direct).toList()),
      FunctionUserBuilder.buildFunction(Arrays.stream(functions).map(Holder::direct).toList()));
  }

  @Override
  public MapCodec<TagPreferenceLootEntry> codec() {
    return CODEC;
  }

  @Override
  protected void createItemStack(Consumer<ItemStack> consumer, LootContext context) {
    TagPreference.getPreference(tag).ifPresent(item -> consumer.accept(new ItemStack(item)));
  }

  /** Creates a new builder */
  @SuppressWarnings("unused")
  public static Builder<?> tagPreference(TagKey<Item> tag) {
    return simpleBuilder((weight, quality, conditions, functions) ->
      new TagPreferenceLootEntry(tag, weight, quality, conditions, functions));
  }
}
