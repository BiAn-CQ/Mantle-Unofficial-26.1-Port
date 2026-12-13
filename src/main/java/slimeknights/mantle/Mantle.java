package slimeknights.mantle;

import net.minecraft.util.Util;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import slimeknights.mantle.block.entity.MantleHangingSignBlockEntity;
import slimeknights.mantle.block.entity.MantleSignBlockEntity;
import slimeknights.mantle.block.entity.InventoryBlockEntity;
import slimeknights.mantle.client.ClientEvents;
import slimeknights.mantle.command.MantleCommand;
import slimeknights.mantle.command.argument.ResourceOrTagKeyArgument;
import slimeknights.mantle.config.Config;
import slimeknights.mantle.data.predicate.block.BlockPredicate;
import slimeknights.mantle.data.predicate.block.BlockPropertiesPredicate;
import slimeknights.mantle.data.predicate.damage.DamageSourcePredicate;
import slimeknights.mantle.data.predicate.damage.DamageTypePredicate;
import slimeknights.mantle.data.predicate.damage.SourceAttackerPredicate;
import slimeknights.mantle.data.predicate.damage.SourceMessagePredicate;
import slimeknights.mantle.data.predicate.entity.BlockAtEntityPredicate;
import slimeknights.mantle.data.predicate.entity.HasEnchantmentEntityPredicate;
import slimeknights.mantle.data.predicate.entity.HasMobEffectPredicate;
import slimeknights.mantle.data.predicate.entity.LivingEntityPredicate;
import slimeknights.mantle.data.predicate.entity.MobTypePredicate;
import slimeknights.mantle.data.predicate.fluid.FluidPredicate;
import slimeknights.mantle.data.predicate.fluid.FluidTypePredicate;
import slimeknights.mantle.data.predicate.item.ItemPredicate;
import slimeknights.mantle.datagen.tag.MantleBlockTagProvider;
import slimeknights.mantle.datagen.tag.MantleFluidTagProvider;
import slimeknights.mantle.datagen.client.MantleFluidTooltipProvider;
import slimeknights.mantle.datagen.MantleFluidTransferProvider;
import slimeknights.mantle.datagen.tag.MantleMenuTagProvider;
import slimeknights.mantle.datagen.MantleTags;
import slimeknights.mantle.fluid.transfer.EmptyFluidContainerTransfer;
import slimeknights.mantle.fluid.transfer.EmptyFluidWithNBTTransfer;
import slimeknights.mantle.fluid.transfer.EmptyPotionTransfer;
import slimeknights.mantle.fluid.transfer.FillFluidContainerTransfer;
import slimeknights.mantle.fluid.transfer.FillFluidWithNBTTransfer;
import slimeknights.mantle.fluid.transfer.FillFluidCopyDataTransfer;
import slimeknights.mantle.fluid.transfer.EmptyFluidCopyDataTransfer;
import slimeknights.mantle.fluid.transfer.FluidContainerTransferManager;
import slimeknights.mantle.item.LecternBookItem;
import slimeknights.mantle.item.ContainerFoodItem.FluidContainerFoodItem;
import slimeknights.mantle.loot.LootTableInjector;
import slimeknights.mantle.loot.MantleLoot;
import slimeknights.mantle.network.MantleNetwork;
import slimeknights.mantle.network.NetworkWrapper;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import slimeknights.mantle.recipe.MantleRecipes;
import slimeknights.mantle.recipe.MantleRecipeSerializers;
import slimeknights.mantle.recipe.condition.TagCombinationCondition;
import slimeknights.mantle.recipe.condition.TagEmptyCondition;
import slimeknights.mantle.recipe.condition.TagFilledCondition;
import slimeknights.mantle.recipe.helper.TagPreference;
import slimeknights.mantle.recipe.ingredient.MantleIngredientTypes;
import slimeknights.mantle.registration.RegistrationHelper;
import slimeknights.mantle.registration.MantleRegistrations;
import slimeknights.mantle.registration.adapter.BlockEntityTypeRegistryAdapter;
import slimeknights.mantle.util.OffhandCooldownTracker;

import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * Mantle
 *
 * Central mod object for Mantle
 *
 * @author Sunstrike <sun@sunstrike.io>
 */
@Mod(Mantle.modId)
public class Mantle {
  public static final String modId = "mantle";
  public static final Logger logger = LogManager.getLogger("Mantle");
  /** Namespace for common tags, used for easier migration to the future "c" standard */
  public static final String COMMON = "c";

  /* Instance of this mod, used for grabbing prototype fields */
  public static Mantle instance;

  /* Proxies for sides, used for graphics processing */
  public Mantle(IEventBus bus, ModContainer modContainer) {
    modContainer.registerConfig(Type.LOCAL, Config.COMMON_SPEC, "mantle-common.toml");
    modContainer.registerConfig(Type.CLIENT, Config.CLIENT_SPEC);
    modContainer.registerConfig(Type.SYNCED, Config.SERVER_SPEC, "mantle-server.toml");

    FluidContainerTransferManager.INSTANCE.init();
    MantleTags.init();
    bus.addListener(net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent.class, event -> {
      event.modify(net.minecraft.world.level.block.entity.BlockEntityTypes.SIGN, RegistrationHelper.buildSignBlocks());
      event.modify(net.minecraft.world.level.block.entity.BlockEntityTypes.HANGING_SIGN, RegistrationHelper.buildHangingSignBlocks());
    });
    MantleNetwork.registerPackets();

    instance = this;
    bus.addListener(EventPriority.NORMAL, false, FMLCommonSetupEvent.class, this::commonSetup);
    bus.addListener(EventPriority.NORMAL, false, RegisterCapabilitiesEvent.class, this::registerCapabilities);
    bus.addListener(EventPriority.NORMAL, false, GatherDataEvent.Server.class, this::gatherServerData);
    bus.addListener(EventPriority.NORMAL, false, GatherDataEvent.Client.class, this::gatherClientData);
    bus.addListener(EventPriority.NORMAL, false, RegisterEvent.class, this::register);
    bus.addListener(EventPriority.NORMAL, false, RegisterPayloadHandlersEvent.class, NetworkWrapper::registerPayloads);
    MantleRecipes.init(bus);
    slimeknights.mantle.registration.MantleData.init(bus);
    slimeknights.mantle.registration.MantleAttributes.init(bus);
    MantleIngredientTypes.init(bus);
    LootTableInjector.init(bus);
    // Vanilla only synchronizes recipe displays; multi-recipes need their recipe instances too.
    NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, OnDatapackSyncEvent.class, event ->
      event.sendRecipes(RecipeType.CRAFTING, RecipeType.SMELTING, RecipeType.SMOKING, RecipeType.BLASTING,
        RecipeType.CAMPFIRE_COOKING, RecipeType.STONECUTTING, RecipeType.SMITHING));
    NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, PlayerInteractEvent.RightClickBlock.class, LecternBookItem::interactWithBlock);

  }

  private void registerCapabilities(RegisterCapabilitiesEvent event) {
    OffhandCooldownTracker.register(event);
    BuiltInRegistries.ITEM.stream()
      .filter(FluidContainerFoodItem.class::isInstance)
      .map(FluidContainerFoodItem.class::cast)
      .forEach(item -> event.registerItem(Capabilities.Fluid.ITEM, (stack, access) -> item.createFluidHandler(access), item));
    Block[] blockEntityBlocks = BuiltInRegistries.BLOCK_ENTITY_TYPE.stream()
      .flatMap(type -> type.getValidBlocks().stream())
      .distinct()
      .toArray(Block[]::new);
    if (blockEntityBlocks.length > 0) {
      event.registerBlock(Capabilities.Item.BLOCK,
        (level, pos, state, blockEntity, side) -> blockEntity instanceof InventoryBlockEntity inventory ? inventory.getItemHandler() : null,
        blockEntityBlocks);
    }
  }

  @SuppressWarnings("removal") // Initializes public compatibility aliases retained for dependent 26.1 mods.
  private void commonSetup(final FMLCommonSetupEvent event) {
    MantleRecipeSerializers.bootstrap();
    MantleCommand.init();
    OffhandCooldownTracker.init();
    TagPreference.init();
  }

  private void register(RegisterEvent event) {
    ResourceKey<?> key = event.getRegistryKey();
    if (key == NeoForgeRegistries.Keys.CONDITION_CODECS) {
      event.register(NeoForgeRegistries.Keys.CONDITION_CODECS, getResource("tag_empty"), () -> TagEmptyCondition.CODEC);
      event.register(NeoForgeRegistries.Keys.CONDITION_CODECS, getResource("tag_filled"), () -> TagFilledCondition.CODEC);
      event.register(NeoForgeRegistries.Keys.CONDITION_CODECS, TagCombinationCondition.ID, () -> TagCombinationCondition.CODEC);
    }
    else if (key == Registries.RECIPE_SERIALIZER) {
      // fluid container transfer
      FluidContainerTransferManager.TRANSFER_LOADERS.registerDeserializer(EmptyFluidContainerTransfer.ID, EmptyFluidContainerTransfer.DESERIALIZER);
      FluidContainerTransferManager.TRANSFER_LOADERS.registerDeserializer(FillFluidContainerTransfer.ID, FillFluidContainerTransfer.DESERIALIZER);
      FluidContainerTransferManager.TRANSFER_LOADERS.registerDeserializer(EmptyFluidWithNBTTransfer.ID, EmptyFluidWithNBTTransfer.DESERIALIZER);
      FluidContainerTransferManager.TRANSFER_LOADERS.registerDeserializer(FillFluidWithNBTTransfer.ID, FillFluidWithNBTTransfer.DESERIALIZER);
      FluidContainerTransferManager.TRANSFER_LOADERS.registerDeserializer(FillFluidCopyDataTransfer.ID, FillFluidCopyDataTransfer.LOADER);
      FluidContainerTransferManager.TRANSFER_LOADERS.registerDeserializer(EmptyFluidCopyDataTransfer.ID, EmptyFluidCopyDataTransfer.LOADER);
      FluidContainerTransferManager.TRANSFER_LOADERS.registerDeserializer(EmptyPotionTransfer.ID, EmptyPotionTransfer.DESERIALIZER);

      // predicates
      {
        // block predicates
        BlockPredicate.LOADER.register(getResource("requires_tool"), BlockPredicate.REQUIRES_TOOL.getLoader());
        BlockPredicate.LOADER.register(getResource("blocks_motion"), BlockPredicate.BLOCKS_MOTION.getLoader());
        BlockPredicate.LOADER.register(getResource("can_be_replaced"), BlockPredicate.CAN_BE_REPLACED.getLoader());
        BlockPredicate.LOADER.register(getResource("block_properties"), BlockPropertiesPredicate.LOADER);

        // item predicates
        ItemPredicate.LOADER.register(getResource("has_container"), ItemPredicate.HAS_CONTAINER.getLoader());
        ItemPredicate.LOADER.register(getResource("may_have_transfer"), ItemPredicate.MAY_HAVE_TRANSFER.getLoader());

        // fluid predicates
        FluidPredicate.LOADER.register(getResource("fluid_type"), FluidTypePredicate.LOADER);
        FluidPredicate.LOADER.register(getResource("is_source"), FluidPredicate.SOURCE.getLoader());
        FluidPredicate.LOADER.register(getResource("has_bucket"), FluidPredicate.HAS_BUCKET.getLoader());
        FluidPredicate.LOADER.register(getResource("lighter_than_air"), FluidPredicate.LIGHTER_THAN_AIR.getLoader());

        // General entity predicates also support entities which are not living.
        var entityLoader = slimeknights.mantle.data.predicate.entity.EntityPredicate.LOADER;
        entityLoader.register(getResource("living"), slimeknights.mantle.data.predicate.entity.LivingEntityEntityPredicate.LOADER);
        entityLoader.register(getResource("block_at_entity"), slimeknights.mantle.data.predicate.entity.EntityPredicate.BLOCK_AT_ENTITY);
        entityLoader.register(getResource("fire_immune"), slimeknights.mantle.data.predicate.entity.EntityPredicate.FIRE_IMMUNE.getLoader());
        entityLoader.register(getResource("can_freeze"), slimeknights.mantle.data.predicate.entity.EntityPredicate.CAN_FREEZE.getLoader());
        entityLoader.register(getResource("on_fire"), slimeknights.mantle.data.predicate.entity.EntityPredicate.ON_FIRE.getLoader());
        entityLoader.register(getResource("is_freezing"), slimeknights.mantle.data.predicate.entity.EntityPredicate.IS_FREEZING.getLoader());
        entityLoader.register(getResource("is_in_powdered_snow"), slimeknights.mantle.data.predicate.entity.EntityPredicate.IS_IN_POWDERED_SNOW.getLoader());
        entityLoader.register(getResource("on_ground"), slimeknights.mantle.data.predicate.entity.EntityPredicate.ON_GROUND.getLoader());
        entityLoader.register(getResource("crouching"), slimeknights.mantle.data.predicate.entity.EntityPredicate.CROUCHING.getLoader());
        entityLoader.register(getResource("sprinting"), slimeknights.mantle.data.predicate.entity.EntityPredicate.SPRINTING.getLoader());
        entityLoader.register(getResource("eyes_in_water"), slimeknights.mantle.data.predicate.entity.EntityPredicate.EYES_IN_WATER.getLoader());
        entityLoader.register(getResource("feet_in_water"), slimeknights.mantle.data.predicate.entity.EntityPredicate.FEET_IN_WATER.getLoader());
        entityLoader.register(getResource("underwater"), slimeknights.mantle.data.predicate.entity.EntityPredicate.UNDERWATER.getLoader());
        entityLoader.register(getResource("raining_at"), slimeknights.mantle.data.predicate.entity.EntityPredicate.RAINING.getLoader());
        // entity predicates
        // simple
        LivingEntityPredicate.LOADER.register(getResource("fire_immune"), LivingEntityPredicate.FIRE_IMMUNE.getLoader());
        LivingEntityPredicate.LOADER.register(getResource("can_freeze"), LivingEntityPredicate.CAN_FREEZE.getLoader());
        LivingEntityPredicate.LOADER.register(getResource("water_sensitive"), LivingEntityPredicate.WATER_SENSITIVE.getLoader());
        LivingEntityPredicate.LOADER.register(getResource("on_fire"), LivingEntityPredicate.ON_FIRE.getLoader());
        LivingEntityPredicate.LOADER.register(getResource("is_freezing"), LivingEntityPredicate.IS_FREEZING.getLoader());
        LivingEntityPredicate.LOADER.register(getResource("is_in_powdered_snow"), LivingEntityPredicate.IS_IN_POWDERED_SNOW.getLoader());
        LivingEntityPredicate.LOADER.register(getResource("on_ground"), LivingEntityPredicate.ON_GROUND.getLoader());
        LivingEntityPredicate.LOADER.register(getResource("crouching"), LivingEntityPredicate.CROUCHING.getLoader());
        LivingEntityPredicate.LOADER.register(getResource("sprinting"), LivingEntityPredicate.SPRINTING.getLoader());
        LivingEntityPredicate.LOADER.register(getResource("blocking"), LivingEntityPredicate.BLOCKING.getLoader());
        LivingEntityPredicate.LOADER.register(getResource("elytra_flying"), LivingEntityPredicate.ELYTRA_FLYING.getLoader());
        LivingEntityPredicate.LOADER.register(getResource("eyes_in_water"), LivingEntityPredicate.EYES_IN_WATER.getLoader());
        LivingEntityPredicate.LOADER.register(getResource("feet_in_water"), LivingEntityPredicate.FEET_IN_WATER.getLoader());
        LivingEntityPredicate.LOADER.register(getResource("underwater"), LivingEntityPredicate.UNDERWATER.getLoader());
        LivingEntityPredicate.LOADER.register(getResource("raining_at"), LivingEntityPredicate.RAINING.getLoader());
        // property
        LivingEntityPredicate.LOADER.register(getResource("mob_type"), MobTypePredicate.LOADER);
        LivingEntityPredicate.LOADER.register(getResource("has_enchantment"), HasEnchantmentEntityPredicate.LOADER);
        LivingEntityPredicate.LOADER.register(getResource("has_effect"), HasMobEffectPredicate.LOADER);
        LivingEntityPredicate.LOADER.register(getResource("block_at_entity"), BlockAtEntityPredicate.LOADER);
        // register mob types
        TagKey<EntityType<?>> undefined = TagKey.create(Registries.ENTITY_TYPE, getResource("undefined_mob_type"));
        MobTypePredicate.MOB_TYPES.register(Identifier.parse("undefined"), undefined);
        MobTypePredicate.MOB_TYPES.register(Identifier.parse("undead"), EntityTypeTags.UNDEAD);
        MobTypePredicate.MOB_TYPES.register(Identifier.parse("arthropod"), EntityTypeTags.ARTHROPOD);
        MobTypePredicate.MOB_TYPES.register(Identifier.parse("illager"), EntityTypeTags.ILLAGER);
        MobTypePredicate.MOB_TYPES.register(Identifier.parse("water"), EntityTypeTags.AQUATIC);

        // damage predicates
        // simple
        DamageSourcePredicate.LOADER.register(getResource("has_entity"), DamageSourcePredicate.HAS_ENTITY.getLoader());
        DamageSourcePredicate.LOADER.register(getResource("is_indirect"), DamageSourcePredicate.IS_INDIRECT.getLoader());
        DamageSourcePredicate.LOADER.register(getResource("can_protect"), DamageSourcePredicate.CAN_PROTECT.getLoader());
        // fields
        DamageSourcePredicate.LOADER.register(getResource("damage_type"), DamageTypePredicate.LOADER);
        DamageSourcePredicate.LOADER.register(getResource("message"), SourceMessagePredicate.LOADER);
        DamageSourcePredicate.LOADER.register(getResource("attacker"), SourceAttackerPredicate.LOADER);
      }
    }
    else if (key == Registries.BLOCK_ENTITY_TYPE) {
      BlockEntityTypeRegistryAdapter adapter = new BlockEntityTypeRegistryAdapter(
        Objects.requireNonNull(event.getRegistry(Registries.BLOCK_ENTITY_TYPE)));
      Set<Block> signs = MantleSignBlockEntity.buildSignBlocks();
      if (!signs.isEmpty()) {
        MantleRegistrations.SIGN = adapter.register(MantleSignBlockEntity::new, signs, "sign");
      }
      signs = MantleHangingSignBlockEntity.buildSignBlocks();
      if (!signs.isEmpty()) {
        MantleRegistrations.HANGING_SIGN = adapter.register(MantleHangingSignBlockEntity::new, signs, "hanging_sign");
      }
    }
    else if (key == Registries.COMMAND_ARGUMENT_TYPE) {
      event.register(Registries.COMMAND_ARGUMENT_TYPE, getResource("resource_or_tag_key"), () -> {
        ResourceOrTagKeyArgument.Info<?> info = new ResourceOrTagKeyArgument.Info<>();
        return ArgumentTypeInfos.registerByClass(RegistrationHelper.genericArgumentType(ResourceOrTagKeyArgument.class), info);
      });
    }
    else {
      MantleLoot.registerGlobalLootModifiers(event);
    }
  }

  private void gatherServerData(final GatherDataEvent.Server event) {
    DataGenerator generator = event.getGenerator();
    PackOutput packOutput = generator.getPackOutput();
    CompletableFuture<HolderLookup.Provider> lookupProvider = event.getWorldLookupProvider();
    event.addProvider(new MantleBlockTagProvider(packOutput, lookupProvider));
    event.addProvider(new MantleFluidTagProvider(packOutput, lookupProvider));
    event.addProvider(new slimeknights.mantle.datagen.tag.MantleItemTagProvider(packOutput, lookupProvider));
    event.addProvider(new MantleMenuTagProvider(packOutput, lookupProvider));
    event.addProvider(new MantleFluidTransferProvider(packOutput, lookupProvider));
  }

  private void gatherClientData(final GatherDataEvent.Client event) {
    var output = event.getGenerator().getPackOutput();
    event.addProvider(new MantleFluidTooltipProvider(output));
    event.addProvider(new slimeknights.mantle.datagen.client.MantleSpriteSourceProvider(output));
    var textures = new slimeknights.mantle.datagen.client.MantleFluidTextureProvider(output);
    event.addProvider(textures);
    event.addProvider(new slimeknights.mantle.fluid.texture.FluidTextureCameraProvider(output, event.getResourceManager(net.minecraft.server.packs.PackType.CLIENT_RESOURCES), textures));
    event.addProvider(new slimeknights.mantle.datagen.client.MantleFluidBlockstateModelProvider(output));
    event.addProvider(new slimeknights.mantle.datagen.client.MantleFluidBucketModelProvider(output));
  }

  /**
   * Gets a resource location for Mantle
   * @param name  Name
   * @return  Resource location instance
   */
  public static Identifier getResource(String name) {
    return Identifier.fromNamespaceAndPath(modId, name);
  }

  /**
   * Gets a resource location for the common {@code c} namespace.
   * @param name  Name
   * @return  Resource location instance
   */
  public static Identifier commonResource(String name) {
    return Identifier.fromNamespaceAndPath(COMMON, name);
  }

  /**
   * Makes a translation key for the given name
   * @param base  Base name, such as "block" or "gui"
   * @param name  Object name
   * @return  Translation key
   */
  public static String makeDescriptionId(String base, String name) {
    return Util.makeDescriptionId(base, getResource(name));
  }

  /**
   * Makes a translation text component for the given name
   * @param base  Base name, such as "block" or "gui"
   * @param name  Object name
   * @return  Translation key
   */
  public static MutableComponent makeComponent(String base, String name) {
    return Component.translatable(makeDescriptionId(base, name));
  }

  /**
   * Makes a translation text component for the given name
   * @param base  Base name, such as "block" or "gui"
   * @param name  Object name
   * @param args  Additional arguments to format strings
   * @return  Translation key
   */
  public static MutableComponent makeComponent(String base, String name, Object... args) {
    Object[] safeArgs = new Object[args.length];
    for (int i = 0; i < args.length; i++) {
      Object arg = args[i];
      if (arg instanceof Component || arg instanceof Number || arg instanceof Boolean || arg instanceof String) {
        safeArgs[i] = arg;
      } else {
        safeArgs[i] = String.valueOf(arg);
      }
    }
    return Component.translatable(makeDescriptionId(base, name), safeArgs);
  }
}
