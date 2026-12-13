package slimeknights.mantle.data.loadable;

import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntries;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import slimeknights.mantle.client.model.util.ModelHelper;
import slimeknights.mantle.data.loadable.common.GsonLoadable;
import slimeknights.mantle.data.loadable.common.IngredientLoadable;
import slimeknights.mantle.data.loadable.common.CodecLoadable;
import slimeknights.mantle.data.loadable.common.LazyRegistryLoadable;
import slimeknights.mantle.data.loadable.common.RegistryLoadable;
import slimeknights.mantle.data.loadable.common.RegistryLoadableSyncNames;
import slimeknights.mantle.data.loadable.primitive.EnumLoadable;
import slimeknights.mantle.data.loadable.primitive.IntLoadable;
import slimeknights.mantle.data.loadable.primitive.IntLoadable.IntNetwork;
import slimeknights.mantle.data.loadable.primitive.IdentifierLoadable;
import slimeknights.mantle.data.loadable.primitive.StringLoadable;
import slimeknights.mantle.util.RegistryHelper;

import java.util.function.BiFunction;

/** Various loadable instances provided by this mod */
@SuppressWarnings({"deprecation", "unused"})
public class Loadables {
  private Loadables() {}

  /** Alias for the resource location loadable as it's a common need */
  public static final StringLoadable<Identifier> RESOURCE_LOCATION = IdentifierLoadable.DEFAULT;
  public static final StringLoadable<ItemAbility> TOOL_ACTION = StringLoadable.NON_EMPTY.map(ItemAbility::get, ItemAbility::name);

  /* Registries */
  public static final IdentifierLoadable<SoundEvent> SOUND_EVENT = new RegistryLoadable<>(BuiltInRegistries.SOUND_EVENT);
  public static final IdentifierLoadable<Fluid> FLUID = new RegistryLoadable<>(BuiltInRegistries.FLUID);
  public static final IdentifierLoadable<FluidType> FLUID_TYPE = new LazyRegistryLoadable<>(NeoForgeRegistries.Keys.FLUID_TYPES);
  public static final IdentifierLoadable<MobEffect> MOB_EFFECT_VALUE = new RegistryLoadable<>(BuiltInRegistries.MOB_EFFECT);
  public static final IdentifierLoadable<Block> BLOCK = new RegistryLoadable<>(BuiltInRegistries.BLOCK);
  public static final IdentifierLoadable<Enchantment> ENCHANTMENT_VALUE = new LazyRegistryLoadable<>(Registries.ENCHANTMENT);
  public static final IdentifierLoadable<EntityType<?>> ENTITY_TYPE = new RegistryLoadable<>(BuiltInRegistries.ENTITY_TYPE);
  public static final IdentifierLoadable<Item> ITEM = new RegistryLoadable<>(BuiltInRegistries.ITEM);
  public static final IdentifierLoadable<net.minecraft.core.component.DataComponentType<?>> DATA_COMPONENT_TYPE = new RegistryLoadable<>(BuiltInRegistries.DATA_COMPONENT_TYPE);
  public static final IdentifierLoadable<Potion> POTION = new RegistryLoadable<>(BuiltInRegistries.POTION);
  public static final IdentifierLoadable<ParticleType<?>> PARTICLE_TYPE = new RegistryLoadable<>(BuiltInRegistries.PARTICLE_TYPE);
  public static final IdentifierLoadable<BlockEntityType<?>> BLOCK_ENTITY_TYPE = new RegistryLoadable<>(BuiltInRegistries.BLOCK_ENTITY_TYPE);
  public static final IdentifierLoadable<Attribute> ATTRIBUTE_VALUE = new RegistryLoadable<>(BuiltInRegistries.ATTRIBUTE);
  public static final IdentifierLoadable<RecipeType<?>> RECIPE_TYPE = new RegistryLoadableSyncNames<>(BuiltInRegistries.RECIPE_TYPE);

  /* Non-default registries */
  public static final StringLoadable<Fluid> NON_EMPTY_FLUID = notValue(FLUID, Fluids.EMPTY, "Fluid cannot be empty");
  public static final StringLoadable<Block> NON_EMPTY_BLOCK = notValue(BLOCK, Blocks.AIR, "Block cannot be air");
  public static final StringLoadable<Item> NON_EMPTY_ITEM = notValue(ITEM, Items.AIR, "Item cannot be empty");

  public static final StringLoadable<ItemAbility> ITEM_ABILITY = TOOL_ACTION;
  public static final Loadable<net.minecraft.core.HolderSet<Item>> ITEM_SET = new slimeknights.mantle.data.loadable.common.RegistryCodecLoadable<>(
    slimeknights.mantle.data.codec.MantleCodecs.ITEM_SET, slimeknights.mantle.network.codec.MantleStreamCodecs.ITEM_SET);
  public static final Loadable<net.minecraft.core.HolderSet<Fluid>> FLUID_SET = new slimeknights.mantle.data.loadable.common.RegistryCodecLoadable<>(
    slimeknights.mantle.data.codec.MantleCodecs.FLUID_SET, slimeknights.mantle.network.codec.MantleStreamCodecs.FLUID_SET);
  public static final slimeknights.mantle.data.loadable.registry.HolderLoadable<Attribute> ATTRIBUTE = new slimeknights.mantle.data.loadable.registry.RegistryHolderLoadable<>(BuiltInRegistries.ATTRIBUTE);
  public static final slimeknights.mantle.data.loadable.registry.HolderLoadable<MobEffect> MOB_EFFECT = new slimeknights.mantle.data.loadable.registry.RegistryHolderLoadable<>(BuiltInRegistries.MOB_EFFECT);
  public static final slimeknights.mantle.data.loadable.registry.HolderLoadable<Enchantment> ENCHANTMENT = new slimeknights.mantle.data.loadable.registry.DatapackRegistryLoadable<>(Registries.ENCHANTMENT);
  public static final slimeknights.mantle.data.loadable.registry.HolderLoadable<net.minecraft.world.damagesource.DamageType> DAMAGE_TYPE = new slimeknights.mantle.data.loadable.registry.DatapackRegistryLoadable<>(Registries.DAMAGE_TYPE);
  public static final Loadable<net.minecraft.core.component.DataComponentPatch> DATA_COMPONENTS = new CodecLoadable.Registry<>(net.minecraft.core.component.DataComponentPatch.CODEC, net.minecraft.core.component.DataComponentPatch.STREAM_CODEC);
  public static final Loadable<net.minecraft.world.item.crafting.Ingredient> ITEM_INGREDIENT = IngredientLoadable.ALLOW_EMPTY;
  public static final Loadable<net.minecraft.world.item.crafting.Ingredient> ITEM_INGREDIENT_NONEMPTY = IngredientLoadable.DISALLOW_EMPTY;
  public static final Loadable<net.neoforged.neoforge.common.crafting.SizedIngredient> SIZED_ITEM_INGREDIENT = new CodecLoadable.Registry<>(net.neoforged.neoforge.common.crafting.SizedIngredient.NESTED_CODEC, net.neoforged.neoforge.common.crafting.SizedIngredient.STREAM_CODEC);
  public static final Loadable<net.neoforged.neoforge.fluids.crafting.FluidIngredient> FLUID_INGREDIENT = new CodecLoadable.Registry<>(net.neoforged.neoforge.fluids.crafting.FluidIngredient.CODEC, net.neoforged.neoforge.fluids.crafting.FluidIngredient.STREAM_CODEC);
  public static final Loadable<net.neoforged.neoforge.fluids.crafting.FluidIngredient> FLUID_INGREDIENT_NONEMPTY = FLUID_INGREDIENT;
  public static final Loadable<net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient> SIZED_FLUID_INGREDIENT = new CodecLoadable.Registry<>(net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient.CODEC, net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient.STREAM_CODEC);
  public static final EnumLoadable<net.minecraft.world.item.ItemDisplayContext> ITEM_DISPLAY_CONTEXT = new EnumLoadable<>(net.minecraft.world.item.ItemDisplayContext.class);

  /* Tag keys */
  public static final StringLoadable<TagKey<Fluid>> FLUID_TAG = tagKey(Registries.FLUID);
  public static final StringLoadable<TagKey<MobEffect>> MOB_EFFECT_TAG = tagKey(Registries.MOB_EFFECT);
  public static final StringLoadable<TagKey<Block>> BLOCK_TAG = tagKey(Registries.BLOCK);
  public static final StringLoadable<TagKey<Enchantment>> ENCHANTMENT_TAG = tagKey(Registries.ENCHANTMENT);
  public static final StringLoadable<TagKey<EntityType<?>>> ENTITY_TYPE_TAG = tagKey(Registries.ENTITY_TYPE);
  public static final StringLoadable<TagKey<Item>> ITEM_TAG = tagKey(Registries.ITEM);
  public static final StringLoadable<TagKey<Potion>> POTION_TAG = tagKey(Registries.POTION);
  public static final StringLoadable<TagKey<BlockEntityType<?>>> BLOCK_ENTITY_TYPE_TAG = tagKey(Registries.BLOCK_ENTITY_TYPE);
  public static final StringLoadable<TagKey<DamageType>> DAMAGE_TYPE_TAG = tagKey(Registries.DAMAGE_TYPE);

  /* Resource keys */
  public static final StringLoadable<ResourceKey<DamageType>> DAMAGE_TYPE_KEY = resourceKey(Registries.DAMAGE_TYPE);
  public static final StringLoadable<ResourceKey<Enchantment>> ENCHANTMENT_KEY = resourceKey(Registries.ENCHANTMENT);

  /* Loot tables */
  /** Loadable for a loot entry instance */
  public static final Loadable<LootPoolEntryContainer> LOOT_ENTRY = new CodecLoadable<>(LootPoolEntries.CODEC);

  /** Loadable for a rotation value, from 0 to 270 */
  public static final Loadable<Integer> ROTATION = new IntLoadable(0, 270, IntNetwork.SHORT).validate((value, error) -> {
    if (!ModelHelper.checkRotation(value)) {
      throw error.create("Rotation must be 0/90/180/270");
    }
    return value;
  });

  /** Loadable for vanilla direction values */
  public static final EnumLoadable<Direction> DIRECTION = new EnumLoadable<>(Direction.class);


  /* Helpers */

  /** Creates a tag key loadable */
  public static <T> StringLoadable<TagKey<T>> tagKey(ResourceKey<? extends Registry<T>> registry) {
    return RESOURCE_LOCATION.map(key -> TagKey.create(registry, key), TagKey::location);
  }

  /** Creates a resource key loadable */
  public static <T> StringLoadable<ResourceKey<T>> resourceKey(ResourceKey<? extends Registry<T>> registry) {
    return RESOURCE_LOCATION.map(key -> ResourceKey.create(registry, key), ResourceKey::identifier);
  }

  /** Maps a loadable to a variant that disallows a particular value */
  public static <T> StringLoadable<T> notValue(StringLoadable<T> loadable, T notValue, String errorMsg) {
    BiFunction<T,ErrorFactory,T> mapper = (value, error) -> {
      if (value == notValue) {
        throw error.create(errorMsg);
      }
      return value;
    };
    return loadable.mapChecked(mapper, mapper);
  }
}
