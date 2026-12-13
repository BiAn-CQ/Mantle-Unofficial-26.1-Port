package slimeknights.mantle.loot;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder;
import java.util.Optional;
import java.util.stream.Stream;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import slimeknights.mantle.data.MantleCodecs;
import slimeknights.mantle.recipe.helper.ItemOutput;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

/** Loot modifier to replace an item with another */
public class ReplaceItemLootModifier extends LootModifier {
  public static final MapCodec<ReplaceItemLootModifier> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
    MantleCodecs.LOOT_CONDITION.forGetter(m -> m.condition),
    Codec.INT.optionalFieldOf("priority", IGlobalLootModifier.DEFAULT_PRIORITY).forGetter(LootModifier::priority),
      MantleCodecs.INGREDIENT.fieldOf("original").forGetter(m -> m.original),
      ItemOutput.REQUIRED_STACK_CODEC.fieldOf("replacement").forGetter(m -> m.replacement),
      MantleCodecs.LOOT_FUNCTIONS.optionalFieldOf("functions", new LootItemFunction[0]).forGetter(m -> m.functions)
    ).apply(inst, ReplaceItemLootModifier::new));

  /** Ingredient to test for the original item */
  private final Ingredient original;
  /** Item for the replacement */
  private final ItemOutput replacement;
  /** Functions to apply to the replacement */
  private final LootItemFunction[] functions;
  /** Functions merged into a single function for ease of use */
  private final Optional<Holder<LootItemFunction>> combinedFunctions;

  protected ReplaceItemLootModifier(Optional<Holder<LootItemCondition>> condition, int priority, Ingredient original, ItemOutput replacement, LootItemFunction[] functions) {
    super(condition, priority);
    this.original = original;
    this.replacement = replacement;
    this.functions = functions;
    this.combinedFunctions = FunctionUserBuilder.buildFunction(Stream.of(functions).map(Holder::direct).toList());
  }

  protected ReplaceItemLootModifier(LootItemCondition[] conditions, int priority, Ingredient original, ItemOutput replacement, LootItemFunction[] functions) {
    this(MantleCodecs.lootCondition(List.of(conditions)), priority, original, replacement, functions);
  }

  /** Creates a builder to create a loot modifier */
  public static Builder builder(Ingredient original, ItemOutput replacement) {
    return new Builder(original, replacement);
  }

  @Nonnull
  @Override
  protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
    ListIterator<ItemStack> iterator = generatedLoot.listIterator();
    while (iterator.hasNext()) {
      ItemStack stack = iterator.next();
      if (original.test(stack)) {
        ItemStack replacement = this.replacement.get();
        ItemStack result = replacement.copyWithCount(replacement.getCount() * stack.getCount());
        iterator.set(combinedFunctions.isPresent() ? combinedFunctions.get().value().apply(result, context) : result);
      }
    }
    return generatedLoot;
  }

  @Override
  public MapCodec<? extends IGlobalLootModifier> codec() {
    return CODEC;
  }

  /** Logic to build this modifier for datagen */
  public static class Builder extends AbstractLootModifierBuilder<Builder> {
    private final Ingredient input;
    private final ItemOutput replacement;
    private final List<LootItemFunction> functions = new ArrayList<>();

    private Builder(Ingredient input, ItemOutput replacement) {
      this.input = input;
      this.replacement = replacement;
    }

    /**
     * Adds a loot function to the builder
     */
    public Builder addFunction(LootItemFunction function) {
      functions.add(function);
      return this;
    }

    /** Builds the final modifier */
    public ReplaceItemLootModifier build() {
      return new ReplaceItemLootModifier(MantleCodecs.lootCondition(List.of(getConditions())), IGlobalLootModifier.DEFAULT_PRIORITY, input, replacement, functions.toArray(new LootItemFunction[0]));
    }
  }
}
