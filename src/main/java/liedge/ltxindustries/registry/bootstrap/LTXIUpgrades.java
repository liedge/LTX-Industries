package liedge.ltxindustries.registry.bootstrap;

import liedge.limacore.lib.MinMaxRange;
import liedge.limacore.lib.MobHostility;
import liedge.limacore.lib.math.CompareOperation;
import liedge.limacore.lib.math.MathOperation;
import liedge.limacore.registry.game.LimaCoreAttributes;
import liedge.limacore.world.loot.condition.CompareValuesCondition;
import liedge.limacore.world.loot.condition.EntityHostilityCondition;
import liedge.limacore.world.loot.number.ContextMathValue;
import liedge.limacore.world.loot.number.EntityAttributeValue;
import liedge.ltxindustries.LTXIConstants;
import liedge.ltxindustries.LTXITags;
import liedge.ltxindustries.LTXIndustries;
import liedge.ltxindustries.client.LTXILangKeys;
import liedge.ltxindustries.lib.icon.ItemIcon;
import liedge.ltxindustries.lib.icon.ItemLikeIcon;
import liedge.ltxindustries.lib.icon.SpriteIcon;
import liedge.ltxindustries.lib.upgrades.Upgrade;
import liedge.ltxindustries.lib.upgrades.effect.*;
import liedge.ltxindustries.lib.upgrades.effect.entity.ApplyMobEffect;
import liedge.ltxindustries.lib.upgrades.tooltip.*;
import liedge.ltxindustries.lib.upgrades.value.*;
import liedge.ltxindustries.lib.weapons.GrenadeType;
import liedge.ltxindustries.lib.weapons.WeaponReloadSource;
import liedge.ltxindustries.recipe.RecipeMode;
import liedge.ltxindustries.registry.LTXIRegistries;
import liedge.ltxindustries.registry.game.*;
import liedge.ltxindustries.util.LTXIChatStyles;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.criterion.*;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.GameEventTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.AllOfCondition;
import net.minecraft.world.level.storage.loot.predicates.DamageSourceCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.holdersets.AnyHolderSet;

import java.util.List;

import static liedge.ltxindustries.LTXIConstants.*;
import static liedge.ltxindustries.LTXIIdentifiers.*;
import static liedge.ltxindustries.LTXITags.Upgrades.*;
import static liedge.ltxindustries.data.generation.LTXIBootstrapUtil.*;
import static liedge.ltxindustries.registry.bootstrap.LTXIEnchantments.RAZOR;
import static liedge.ltxindustries.registry.game.LTXIUpgradeEffectComponents.*;

public final class LTXIUpgrades
{
    private LTXIUpgrades() {}

    private static ResourceKey<Upgrade> key(String name)
    {
        return LTXIndustries.RESOURCES.resourceKey(LTXIRegistries.Keys.UPGRADES, name);
    }

    private static ResourceKey<Upgrade> defaultKey(String name)
    {
        return key("default/" + name);
    }

    //#region Universal upgrades

    // Targeting
    public static final ResourceKey<Upgrade> ALL_ENTITIES_TARGETING = key("targeting/all");
    public static final ResourceKey<Upgrade> NEUTRAL_ENEMY_TARGETING = key("targeting/neutral_enemy");
    public static final ResourceKey<Upgrade> HOSTILE_TARGETING = key("targeting/hostile_only");

    // Misc
    public static final ResourceKey<Upgrade> NO_ANGER_ATTACKS = key("no_anger_attacks");
    public static final ResourceKey<Upgrade> MOB_DROPS_CAPTURE = key("mob_drops_capture");

    //#endregion

    //#region Equipment exclusive upgrades

    // Default equipment upgrades
    public static final ResourceKey<Upgrade> EPSILON_SHOVEL_DEFAULT = defaultKey(ID_EPSILON_SHOVEL);
    public static final ResourceKey<Upgrade> EPSILON_WRENCH_DEFAULT = defaultKey(ID_EPSILON_WRENCH);
    public static final ResourceKey<Upgrade> EPSILON_SHEARS_DEFAULT = defaultKey(ID_EPSILON_SHEARS);
    public static final ResourceKey<Upgrade> EPSILON_MELEE_DEFAULT = defaultKey("epsilon_melee");
    public static final ResourceKey<Upgrade> SERENITY_DEFAULT = defaultKey(ID_SERENITY);
    public static final ResourceKey<Upgrade> MIRAGE_DEFAULT = defaultKey(ID_MIRAGE);
    public static final ResourceKey<Upgrade> AURORA_DEFAULT = defaultKey(ID_AURORA);
    public static final ResourceKey<Upgrade> STARGAZER_DEFAULT = defaultKey(ID_STARGAZER);
    public static final ResourceKey<Upgrade> NOVA_DEFAULT = defaultKey(ID_NOVA);
    public static final ResourceKey<Upgrade> HEAD_DEFAULT = defaultKey(ID_WONDERLAND_HEAD);
    public static final ResourceKey<Upgrade> BODY_DEFAULT = defaultKey(ID_WONDERLAND_BODY);
    public static final ResourceKey<Upgrade> LEGS_DEFAULT = defaultKey(ID_WONDERLAND_LEGS);
    public static final ResourceKey<Upgrade> FEET_DEFAULT = defaultKey(ID_WONDERLAND_FEET);

    // General equipment upgrades
    public static final ResourceKey<Upgrade> EQUIPMENT_ENERGY_UPGRADE = key("equipment_energy_upgrade");
    public static final ResourceKey<Upgrade> EQUIPMENT_BLOCK_DROPS_CAPTURE = key("equipment_block_drops_capture");
    public static final ResourceKey<Upgrade> EQUIPMENT_ANTI_VIBRATION = key("equipment_anti_vibration");

    // Tool upgrades
    public static final ResourceKey<Upgrade> EPSILON_FISHING_LURE = key("epsilon_fishing_lure");
    public static final ResourceKey<Upgrade> EPSILON_OMNI_DRILL = key("epsilon_omni_drill");
    public static final ResourceKey<Upgrade> TREE_VEIN_MINE = key("tree_vein_mine");
    public static final ResourceKey<Upgrade> ORE_VEIN_MINE = key("ore_vein_mine");

    // Weapon upgrades
    public static final ResourceKey<Upgrade> INFINITE_AMMO = key("infinite_ammo");
    public static final ResourceKey<Upgrade> HANABI_SPEED_BOOST = key("hanabi_speed_boost");

    // Armor upgrades
    public static final ResourceKey<Upgrade> PASSIVE_NIGHT_VISION = key("night_vision");
    public static final ResourceKey<Upgrade> ARMOR_PASSIVE_SHIELD = key("armor_passive_shield");
    public static final ResourceKey<Upgrade> ARMOR_DEFENSE = key("armor_defense");
    public static final ResourceKey<Upgrade> HEAD_EXPERIENCE_CAPTURE = key("head_experience_capture");
    public static final ResourceKey<Upgrade> BREATHING_UNIT = key("breathing_unit");
    public static final ResourceKey<Upgrade> PHANTOM_BLOCKER = key("phantom_blocker");
    public static final ResourceKey<Upgrade> ARMOR_ANTI_VIBRATION = key("armor_anti_vibration");
    public static final ResourceKey<Upgrade> PASSIVE_SATURATION = key("saturation");
    public static final ResourceKey<Upgrade> CREATIVE_FLIGHT = key("creative_flight");

    // Enchantments
    public static final ResourceKey<Upgrade> SILK_TOUCH_ENCHANTMENT = key("enchantment/silk_touch");
    public static final ResourceKey<Upgrade> FORTUNE_ENCHANTMENT = key("enchantment/fortune");
    public static final ResourceKey<Upgrade> LOOTING_ENCHANTMENT = key("enchantment/looting");
    public static final ResourceKey<Upgrade> RAZOR_ENCHANTMENT = key("enchantment/razor");

    // Hanabi grenade cores
    public static final ResourceKey<Upgrade> FLAME_GRENADE_CORE = key("flame_grenade_core");
    public static final ResourceKey<Upgrade> CRYO_GRENADE_CORE = key("cryo_grenade_core");
    public static final ResourceKey<Upgrade> ELECTRIC_GRENADE_CORE = key("electric_grenade_core");
    public static final ResourceKey<Upgrade> ACID_GRENADE_CORE = key("acid_grenade_core");
    public static final ResourceKey<Upgrade> GLOOM_GAS_GRENADE_CORE = key("gloom_gas_grenade_core");
    public static final ResourceKey<Upgrade> OMNI_GRENADE_CORE = key("omni_grenade_core");

    //#endregion

    //#region Machine exclusive upgrades

    public static final ResourceKey<Upgrade> ECA_CAPACITY_UPGRADE = key("eca_capacity");
    public static final ResourceKey<Upgrade> PORTABLE_TANK_UPGRADE = key("portable_tank_upgrade");

    public static final ResourceKey<Upgrade> POWER_TIERS = key("power_tiers");
    public static final ResourceKey<Upgrade> PARALLEL_TIERS = key("parallel_tiers");
    public static final ResourceKey<Upgrade> FABRICATOR_UPGRADE = key("fabricator_upgrade");
    public static final ResourceKey<Upgrade> TURBINE_TIERS = key("turbine_tiers");

    // Recipe mode unlocks
    public static final ResourceKey<Upgrade> ENHANCED_INERT_GAS_FILTER = key("recipe_mode/enhanced_inert_gas_filter");

    // Machine specials
    public static final ResourceKey<Upgrade> DIGITAL_SMOKER_PASSIVE = key("digital_smoker_passive");
    public static final ResourceKey<Upgrade> GEO_SYNTHESIZER_PARALLEL = key("geo_synthesizer_parallel");

    // Mining focus groups
    public static final ResourceKey<Upgrade> COMMON_MINERALS_MINING_FOCUS = key("mining_focus/common_minerals");
    public static final ResourceKey<Upgrade> COMMON_METALS_MINING_FOCUS = key("mining_focus/common_metals");
    public static final ResourceKey<Upgrade> PRECIOUS_METALS_MINING_FOCUS = key("mining_focus/precious_metals");
    public static final ResourceKey<Upgrade> GEMS_MINING_FOCUS = key("mining_focus/gems");
    public static final ResourceKey<Upgrade> RARE_METALS_MINING_FOCUS = key("mining_focus/rare_metals");

    //#endregion

    public static void bootstrap(BootstrapContext<Upgrade> context)
    {
        HolderGetter<Upgrade> holders = context.lookup(LTXIRegistries.Keys.UPGRADES);
        universalUpgrades(context, holders);
        equipmentUpgrades(context, holders);
        machineUpgrades(context, holders);
    }

    private static void universalUpgrades(BootstrapContext<Upgrade> context, HolderGetter<Upgrade> holders)
    {
        //  Holder getters
        HolderGetter<Item> items = context.lookup(Registries.ITEM);
        HolderGetter<BlockEntityType<?>> blockEntities = context.lookup(Registries.BLOCK_ENTITY_TYPE);

        // Common holder sets
        HolderSet<Item> allWeapons = items.getOrThrow(LTXITags.Items.WEAPON_EQUIPMENT);
        HolderSet<BlockEntityType<?>> turrets = blockEntities.getOrThrow(LTXITags.BlockEntities.TURRETS);

        Upgrade.builder(ALL_ENTITIES_TARGETING)
                .createDefaultTitle(LTXIConstants.HOSTILE_ORANGE)
                .forEquipment(allWeapons)
                .forMachines(turrets)
                .exclusiveWith(holders, TARGET_PREDICATES)
                .targetRestriction(AllOfCondition.allOf())
                .effectIcon(SpriteIcon.create("all_targets"))
                .category("target_predicates")
                .register(context);
        Upgrade.builder(NEUTRAL_ENEMY_TARGETING)
                .createDefaultTitle(LTXIConstants.HOSTILE_ORANGE)
                .forEquipment(allWeapons)
                .forMachines(turrets)
                .exclusiveWith(holders, TARGET_PREDICATES)
                .targetRestriction(EntityHostilityCondition.attackerIs(MinMaxRange.atLeast(MobHostility.NEUTRAL_ENEMY)))
                .effectIcon(SpriteIcon.create("neutral_enemy_targets"))
                .category("target_predicates")
                .register(context);
        Upgrade.builder(HOSTILE_TARGETING)
                .createDefaultTitle(LTXIConstants.HOSTILE_ORANGE)
                .forEquipment(allWeapons)
                .forMachines(turrets)
                .exclusiveWith(holders, TARGET_PREDICATES)
                .targetRestriction(EntityHostilityCondition.attackerIs(MinMaxRange.atLeast(MobHostility.HOSTILE)))
                .effectIcon(SpriteIcon.create("hostile_targets"))
                .category("target_predicates")
                .register(context);

        Upgrade.builder(NO_ANGER_ATTACKS)
                .forEquipment(allWeapons)
                .forMachines(turrets)
                .withEffect(EXTRA_DAMAGE_TAGS, DamageTypeTags.NO_ANGER)
                .simpleTooltip()
                .effectIcon(SpriteIcon.create("stealth_damage"))
                .register(context);
        Upgrade.builder(MOB_DROPS_CAPTURE)
                .forEquipment(allWeapons)
                .forMachines(turrets)
                .withSpecialEffect(CAPTURE_MOB_DROPS, CaptureLoot.mobDrops())
                .effectIcon(SpriteIcon.create("magnet"))
                .register(context);
    }

    private static void equipmentUpgrades(BootstrapContext<Upgrade> context, HolderGetter<Upgrade> holders)
    {
        // Holder getters
        HolderGetter<Item> items = context.lookup(Registries.ITEM);
        HolderGetter<Block> blocks = context.lookup(Registries.BLOCK);
        HolderGetter<BlockEntityType<?>> blockEntities = context.lookup(Registries.BLOCK_ENTITY_TYPE);
        HolderGetter<Enchantment> enchantments = context.lookup(Registries.ENCHANTMENT);
        HolderGetter<GameEvent> gameEvents = context.lookup(Registries.GAME_EVENT);
        HolderGetter<MobEffect> mobEffects = context.lookup(Registries.MOB_EFFECT);

        // AnyHolderSets
        HolderSet<Block> anyBlockHolderSet = new AnyHolderSet<>(BuiltInRegistries.BLOCK);
        HolderSet<Item> anyItemHolderSet = new AnyHolderSet<>(BuiltInRegistries.ITEM);

        // Common holder sets
        HolderSet<Item> miningTools = items.getOrThrow(LTXITags.Items.MINING_TOOLS);
        HolderSet<Item> modularMiningTools = items.getOrThrow(LTXITags.Items.MODULAR_MINING_TOOLS);
        HolderSet<Item> meleeWeapons = items.getOrThrow(LTXITags.Items.MELEE_WEAPONS);
        HolderSet<Item> projectileWeapons = items.getOrThrow(LTXITags.Items.ENERGY_PROJECTILE_WEAPONS);
        HolderSet<Item> allWeapons = items.getOrThrow(LTXITags.Items.WEAPON_EQUIPMENT);
        HolderSet<Item> wonderlandArmor = items.getOrThrow(LTXITags.Items.WONDERLAND_ARMOR);

        // Built in upgrades
        final Component defaultToolTitle = LTXILangKeys.TOOL_DEFAULT_UPGRADE_TITLE.translate().withStyle(LTXIChatStyles.LIME_GREEN);
        Upgrade.builder(EPSILON_SHOVEL_DEFAULT)
                .setTitle(defaultToolTitle)
                .forEquipment(LTXIItems.EPSILON_SHOVEL)
                .withEffect(ENCHANTMENT_LEVELS, AddEnchantmentLevels.fixed(enchantments.getOrThrow(Enchantments.SILK_TOUCH), 1))
                .effectIcon(defaultModuleIcon(LTXIItems.EPSILON_SHOVEL))
                .category("default/tool")
                .register(context);
        Upgrade.builder(EPSILON_WRENCH_DEFAULT)
                .setTitle(defaultToolTitle)
                .forEquipment(LTXIItems.EPSILON_WRENCH)
                .withEffect(CAPTURE_BLOCK_DROPS, CaptureLoot.blockDrops(items.getOrThrow(LTXITags.Items.WRENCH_BREAKABLE)))
                .effectIcon(defaultModuleIcon(LTXIItems.EPSILON_WRENCH))
                .category("default/tool")
                .register(context);
        Upgrade.builder(EPSILON_SHEARS_DEFAULT)
                .setTitle(defaultToolTitle)
                .forEquipment(LTXIItems.EPSILON_SHEARS)
                .withEffect(ENCHANTMENT_LEVELS, AddEnchantmentLevels.fixed(enchantments.getOrThrow(Enchantments.FORTUNE), 3))
                .effectIcon(defaultModuleIcon(LTXIItems.EPSILON_SHEARS))
                .category("default/tool")
                .register(context);
        Upgrade.builder(EPSILON_MELEE_DEFAULT)
                .setTitle(defaultToolTitle)
                .forEquipment(meleeWeapons)
                .withEffect(ENCHANTMENT_LEVELS, AddEnchantmentLevels.fixed(enchantments.getOrThrow(RAZOR), 1, 5))
                .withEffect(ENCHANTMENT_LEVELS, AddEnchantmentLevels.fixed(enchantments.getOrThrow(Enchantments.LOOTING), 1, 5))
                .withConditionalEffect(EQUIPMENT_DAMAGE, ValueOperation.of(ConstantDouble.of(0.2d), MathOperation.ADD_PERCENT_OF_TOTAL), CompareValuesCondition.comparingValues(
                        EntityAttributeValue.totalValue(LootContext.EntityTarget.THIS, Attributes.ARMOR),
                        EntityAttributeValue.baseValue(LootContext.EntityTarget.THIS, Attributes.ARMOR),
                        CompareOperation.LESS_THAN_OR_EQUALS))
                .tooltip(key -> TranslatableTooltip.create(key, ValueComponent.of(ConstantDouble.of(0.2d), ValueFormat.SIGNED_PERCENTAGE, ValueSentiment.POSITIVE)))
                .effectIcon(SpriteIcon.create("razor").add(defaultRing()))
                .category("default/tool")
                .register(context);

        Upgrade.builder(SERENITY_DEFAULT)
                .forEquipment(LTXIItems.SERENITY)
                .withEffect(SUPPRESS_VIBRATIONS, SuppressVibrations.create(EquipmentSlotGroup.MAINHAND, gameEvents.getOrThrow(LTXITags.GameEvents.WEAPON_VIBRATIONS)))
                .withEffect(EXTRA_DAMAGE_TAGS, DamageTypeTags.NO_ANGER)
                .withEffect(EXTRA_DAMAGE_TAGS, DamageTypeTags.NO_KNOCKBACK)
                .simpleTooltip()
                .simpleTooltip(SCULK_CYAN)
                .effectIcon(defaultModuleIcon(LTXIItems.SERENITY))
                .category("default/weapon")
                .register(context);
        Upgrade.builder(MIRAGE_DEFAULT)
                .forEquipment(LTXIItems.MIRAGE)
                .withEffect(EXTRA_DAMAGE_TAGS, DamageTypeTags.NO_KNOCKBACK)
                .simpleTooltip()
                .effectIcon(defaultModuleIcon(LTXIItems.MIRAGE))
                .category("default/weapon")
                .register(context);
        Upgrade.builder(AURORA_DEFAULT)
                .forEquipment(LTXIItems.AURORA)
                .itemAttributes(Attributes.MOVEMENT_SPEED, "speed", LevelBasedValue.constant(0.25f), AttributeModifier.Operation.ADD_MULTIPLIED_BASE, EquipmentSlotGroup.MAINHAND)
                .itemAttributes(Attributes.STEP_HEIGHT, "step_height", LevelBasedValue.constant(1), AttributeModifier.Operation.ADD_VALUE, EquipmentSlotGroup.MAINHAND)
                .itemAttributes(Attributes.SAFE_FALL_DISTANCE, "safe_fall_dist", LevelBasedValue.constant(3), AttributeModifier.Operation.ADD_VALUE, EquipmentSlotGroup.MAINHAND)
                .damageAttributes(Attributes.KNOCKBACK_RESISTANCE, "knockback_resist", LevelBasedValue.constant(-0.5f), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                .damageAttributes(LimaCoreAttributes.KNOCKBACK_MULTIPLIER, "knockback", LevelBasedValue.constant(0.5f), AttributeModifier.Operation.ADD_VALUE)
                .effectIcon(defaultModuleIcon(LTXIItems.AURORA))
                .category("default/weapon")
                .register(context);
        Upgrade.builder(STARGAZER_DEFAULT)
                .forEquipment(LTXIItems.STARGAZER)
                .withConditionalEffect(EQUIPMENT_DAMAGE, ValueOperation.of(TargetDistanceCurve.of(ConstantDouble.of(30), ConstantDouble.of(50), ConstantDouble.of(75)), MathOperation.ADD))
                .withConditionalEffect(EQUIPMENT_DAMAGE, ValueOperation.of(ConstantDouble.of(0.15d), MathOperation.ADD_PERCENT_OF_TOTAL),
                        LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.ATTACKER, EntityPredicate.Builder.entity()
                                .moving(MovementPredicate.speed(MinMaxBounds.Doubles.atMost(1e-3d)))
                                .flags(EntityFlagsPredicate.Builder.flags().setCrouching(true))))
                .tooltip(key -> TranslatableTooltip.create(key,
                        ValueComponent.of(ConstantDouble.of(1.5d), ValueFormat.SIGNED_FLAT_NUMBER, ValueSentiment.POSITIVE),
                        ValueComponent.of(ConstantDouble.of(30), ValueFormat.FLAT_NUMBER, ValueSentiment.NEUTRAL),
                        ValueComponent.of(ConstantDouble.of(75), ValueFormat.FLAT_NUMBER, ValueSentiment.POSITIVE)))
                .tooltip(key -> TranslatableTooltip.create(key, ValueComponent.of(ConstantDouble.of(0.15d), ValueFormat.SIGNED_PERCENTAGE, ValueSentiment.POSITIVE)))
                .effectIcon(defaultModuleIcon(LTXIItems.STARGAZER))
                .category("default/weapon")
                .register(context);
        Upgrade.builder(NOVA_DEFAULT)
                .forEquipment(LTXIItems.NOVA)
                .damageAttributes(Attributes.KNOCKBACK_RESISTANCE, "knockback_resist", LevelBasedValue.constant(-1), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                .damageAttributes(LimaCoreAttributes.KNOCKBACK_MULTIPLIER, "knockback", LevelBasedValue.constant(2f), AttributeModifier.Operation.ADD_VALUE)
                .withEffect(EXTRA_DAMAGE_TAGS, LTXITags.DamageTypes.BYPASS_SURVIVAL_DEFENSES)
                .withConditionalEffect(EQUIPMENT_DAMAGE, ValueOperation.of(ContextMathValue.of(EntityAttributeValue.totalValue(LootContext.EntityTarget.THIS, Attributes.MAX_HEALTH), ConstantValue.exactly(0.25f), MathOperation.MULTIPLY), MathOperation.ADD))
                .tooltip(TranslatableTooltip.create(LTXILangKeys.ATTRIBUTE_SCALED_DAMAGE_UPGRADE,
                        ValueComponent.of(ConstantDouble.of(0.25d), ValueFormat.SIGNED_PERCENTAGE, ValueSentiment.POSITIVE),
                        StaticTooltip.of(Component.translatable(Attributes.MAX_HEALTH.value().getDescriptionId()).withStyle(ChatFormatting.DARK_RED))))
                .effectIcon(defaultModuleIcon(LTXIItems.NOVA))
                .category("default/weapon")
                .register(context);

        ContextlessValue headMECost = ConstantDouble.of(1);
        Upgrade.builder(HEAD_DEFAULT)
                .forEquipment(LTXIItems.WONDERLAND_HEAD)
                .withEffect(MOB_EFFECT_IMMUNITY, MobEffectImmunity.immuneTo(mobEffects, LTXITags.MobEffects.VISION_DEBUFF, headMECost))
                .tooltip(key -> TranslatableTooltip.create(key, energyActionsTooltip(headMECost)))
                .effectIcon(defaultModuleIcon(LTXIItems.WONDERLAND_HEAD))
                .category("default/armor/1")
                .register(context);
        Upgrade.builder(BODY_DEFAULT)
                .forEquipment(LTXIItems.WONDERLAND_BODY)
                .itemAttributes(Attributes.BLOCK_INTERACTION_RANGE, "block_reach", LevelBasedValue.constant(1), AttributeModifier.Operation.ADD_VALUE, EquipmentSlotGroup.CHEST)
                .itemAttributes(Attributes.ENTITY_INTERACTION_RANGE, "entity_reach", LevelBasedValue.constant(1), AttributeModifier.Operation.ADD_VALUE, EquipmentSlotGroup.CHEST)
                .withConditionUnit(DAMAGE_IMMUNITY, DamageSourceCondition.hasDamageSource(DamageSourcePredicate.Builder.damageType().tag(TagPredicate.is(DamageTypeTags.IS_FIRE))))
                .simpleTooltip()
                .effectIcon(defaultModuleIcon(LTXIItems.WONDERLAND_BODY))
                .category("default/armor/2")
                .register(context);
        ContextlessValue legsMECost = ConstantDouble.of(1);
        Upgrade.builder(LEGS_DEFAULT)
                .forEquipment(LTXIItems.WONDERLAND_LEGS)
                .itemAttributes(Attributes.MOVEMENT_SPEED, "speed_boost", LevelBasedValue.constant(0.1f), AttributeModifier.Operation.ADD_MULTIPLIED_BASE, EquipmentSlotGroup.LEGS)
                .itemAttributes(Attributes.WATER_MOVEMENT_EFFICIENCY, "water_move", LevelBasedValue.constant(1), AttributeModifier.Operation.ADD_VALUE, EquipmentSlotGroup.LEGS)
                .withEffect(MOB_EFFECT_IMMUNITY, MobEffectImmunity.immuneTo(mobEffects, LTXITags.MobEffects.MOVEMENT_DEBUFF, legsMECost))
                .tooltip(key -> TranslatableTooltip.create(key, energyActionsTooltip(legsMECost)))
                .effectIcon(defaultModuleIcon(LTXIItems.WONDERLAND_LEGS))
                .category("default/armor/3")
                .register(context);
        Upgrade.builder(FEET_DEFAULT)
                .forEquipment(LTXIItems.WONDERLAND_FEET)
                .withSpecialEffect(CANCEL_FALLS, CancelFall.cancelFalls(ConstantDouble.of(1)))
                .itemAttributes(Attributes.STEP_HEIGHT, "step_boost", LevelBasedValue.constant(1), AttributeModifier.Operation.ADD_VALUE, EquipmentSlotGroup.FEET)
                .itemAttributes(Attributes.SAFE_FALL_DISTANCE, "safe_fall", LevelBasedValue.constant(5), AttributeModifier.Operation.ADD_VALUE, EquipmentSlotGroup.FEET)
                .withConditionUnit(DAMAGE_IMMUNITY, DamageSourceCondition.hasDamageSource(DamageSourcePredicate.Builder.damageType().tag(TagPredicate.is(DamageTypeTags.BURN_FROM_STEPPING))))
                .simpleTooltip()
                .effectIcon(defaultModuleIcon(LTXIItems.WONDERLAND_FEET))
                .category("default/armor/4")
                .register(context);

        // General equipment upgrades
        ContextlessValue equipmentEnergyAmt = ExponentialDouble.of(2, LinearDouble.oneIncrement(2));
        Upgrade.builder(EQUIPMENT_ENERGY_UPGRADE)
                .createDefaultTitle(REM_BLUE)
                .forEquipment(items, LTXITags.Items.ENERGY_UPGRADABLE_EQUIPMENT)
                .setMaxRank(4)
                .withEffect(ENERGY_CAPACITY, ValueOperation.of(equipmentEnergyAmt, MathOperation.MULTIPLY))
                .tooltip(energyCapacityTooltip(equipmentEnergyAmt, ValueFormat.MULTIPLICATIVE, ValueSentiment.POSITIVE))
                .effectIcon(ItemIcon.of(LTXIItems.MEDIUM_VOLTAIC_CELL).add(plusOverlay(REM_BLUE)))
                .category("equipment")
                .register(context);
        Upgrade.builder(EQUIPMENT_ANTI_VIBRATION)
                .createDefaultTitle(SCULK_CYAN)
                .forEquipment(items.getOrThrow(LTXITags.Items.HANDHELD_EQUIPMENT))
                .withEffect(SUPPRESS_VIBRATIONS, SuppressVibrations.create(EquipmentSlotGroup.MAINHAND, gameEvents.getOrThrow(LTXITags.GameEvents.WEAPON_VIBRATIONS)))
                .withEffect(SUPPRESS_VIBRATIONS, SuppressVibrations.create(EquipmentSlotGroup.HAND, gameEvents.getOrThrow(LTXITags.GameEvents.TOOL_VIBRATIONS)))
                .effectIcon(SpriteIcon.create("silicone_lining").add(ring(SCULK_CYAN)))
                .simpleTooltip(SCULK_CYAN)
                .simpleTooltip(SCULK_CYAN)
                .category("equipment")
                .register(context);

        // Tool upgrades
        Upgrade.builder(EPSILON_FISHING_LURE)
                .createDefaultTitle(LIME_GREEN)
                .forEquipment(LTXIItems.EPSILON_FISHING_ROD)
                .setMaxRank(5)
                .withEffect(ENCHANTMENT_LEVELS, AddEnchantmentLevels.rankLinear(enchantments.getOrThrow(Enchantments.LURE)))
                .withEffect(ENCHANTMENT_LEVELS, AddEnchantmentLevels.rankLinear(enchantments.getOrThrow(Enchantments.LUCK_OF_THE_SEA)))
                .effectIcon(ItemIcon.of(LTXIItems.EPSILON_FISHING_ROD).add(plusOverlay(LIME_GREEN)))
                .category("tools")
                .register(context);
        Upgrade.builder(EPSILON_OMNI_DRILL)
                .createDefaultTitle(LIME_GREEN)
                .forEquipment(modularMiningTools)
                .withEffect(MODULAR_TOOL, ModularTool.effectiveOn(anyBlockHolderSet))
                .effectIcon(SpriteIcon.create("purple_drill_head"))
                .category("tools/drill")
                .register(context);
        Upgrade.builder(TREE_VEIN_MINE)
                .forEquipment(LTXIItems.EPSILON_AXE)
                .withEffect(VEIN_MINE, VeinMine.create(BlockPredicate.Builder.block().of(blocks, BlockTags.LOGS), BlockPredicate.Builder.block().of(blocks, BlockTags.LEAVES), VeinMine.MAX_BLOCK_LIMIT, 0f))
                .simpleTooltip()
                .effectIcon(ItemIcon.of(Items.OAK_LOG).add(zigzagRightArrow(0xdeff70)))
                .category("tools")
                .register(context);
        Upgrade.builder(ORE_VEIN_MINE)
                .createDefaultTitle(ChatFormatting.YELLOW)
                .forEquipment(LTXIItems.EPSILON_DRILL)
                .withEffect(VEIN_MINE, VeinMine.create(BlockPredicate.Builder.block().of(blocks, Tags.Blocks.ORES), 64, 0.25f))
                .tooltip(key -> TranslatableTooltip.create(key, energyActionsTooltip(ConstantDouble.of(0.25d))))
                .effectIcon(ItemIcon.of(Items.GOLD_ORE).add(zigzagRightArrow(0xdeff70)))
                .category("tools")
                .register(context);
        Upgrade.builder(EQUIPMENT_BLOCK_DROPS_CAPTURE)
                .forEquipment(miningTools)
                .withEffect(CAPTURE_BLOCK_DROPS, CaptureLoot.blockDrops(anyItemHolderSet))
                .effectIcon(SpriteIcon.create("magnet"))
                .category("tools")
                .register(context);

        // Weapon-specific upgrades
        Upgrade.builder(HANABI_SPEED_BOOST)
                .forEquipment(LTXIItems.HANABI)
                .setMaxRank(2)
                .withEffect(WEAPON_RANGE, ValueOperation.of(LinearDouble.linearIncrement(0.5d), MathOperation.ADD))
                .tooltip(TranslatableTooltip.create(LTXILangKeys.PROJECTILE_SPEED_UPGRADE, ValueComponent.of(LinearDouble.linearIncrement(0.5d), ValueFormat.SIGNED_FLAT_NUMBER, ValueSentiment.POSITIVE)))
                .effectIcon(SpriteIcon.create("neutral_grenade_core").add(rightArrow(0xff9021)))
                .register(context);

        Upgrade.builder(INFINITE_AMMO)
                .createDefaultTitle(CREATIVE_PINK)
                .forEquipment(projectileWeapons)
                .exclusiveWith(holders, RELOAD_SOURCE_MODIFIERS)
                .withSpecialEffect(RELOAD_SOURCE, WeaponReloadSource.infiniteAmmo())
                .effectIcon(SpriteIcon.create("infinite_ammo"))
                .category("weapon/ammo")
                .register(context);

        // Armor upgrades
        Upgrade.builder(PASSIVE_NIGHT_VISION)
                .forEquipment(LTXIItems.WONDERLAND_HEAD)
                .withConditionalEffect(EQUIPMENT_TICK, ApplyMobEffect.applyPassiveEffect(MobEffects.NIGHT_VISION, ConstantDouble.of(400), ConstantDouble.of(0)),
                        LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS, EntityPredicate.Builder.entity().periodicTick(60)))
                .effectIcon(SpriteIcon.create("blue_visor"))
                .category("armor")
                .register(context);
        Upgrade.builder(ARMOR_PASSIVE_SHIELD)
                .createDefaultTitle(BUBBLE_SHIELD_BLUE)
                .forEquipment(wonderlandArmor)
                .setMaxRank(4)
                .itemAttributes(LTXIAttributes.SHIELD_CAPACITY, "shield", LevelBasedValue.perLevel(5), AttributeModifier.Operation.ADD_VALUE, EquipmentSlotGroup.ARMOR)
                .effectIcon(SpriteIcon.create("bubble_shield"))
                .category("armor")
                .register(context);
        ContextlessValue defenseAmt = LinearDouble.linearIncrement(0.0625d);
        ContextlessValue defenseEnergy = LinearDouble.oneIncrement(1);
        Upgrade.builder(ARMOR_DEFENSE)
                .forEquipment(wonderlandArmor)
                .setMaxRank(4)
                .itemAttributes(Attributes.KNOCKBACK_RESISTANCE, "steady", LevelBasedValue.perLevel(0.0625f), AttributeModifier.Operation.ADD_VALUE, EquipmentSlotGroup.ARMOR)
                .withConditionalEffect(DAMAGE_REDUCTION, DamageReduction.blockDamage(defenseAmt, defenseEnergy), DamageSourceCondition.hasDamageSource(DamageSourcePredicate.Builder.damageType()
                        .tag(TagPredicate.isNot(DamageTypeTags.BYPASSES_INVULNERABILITY))))
                .tooltip(key -> TranslatableTooltip.create(key, ValueComponent.of(defenseAmt, ValueFormat.PERCENTAGE, ValueSentiment.POSITIVE), energyActionsTooltip(defenseEnergy)))
                .effectIcon(SpriteIcon.create("defense"))
                .category("armor")
                .register(context);
        Upgrade.builder(HEAD_EXPERIENCE_CAPTURE)
                .createDefaultTitle(ChatFormatting.AQUA)
                .forEquipment(LTXIItems.WONDERLAND_HEAD)
                .withSpecialEffect(CAPTURE_MOB_EXPERIENCE, CaptureLoot.mobExperience())
                .effectIcon(SpriteIcon.create("xp_orb").add(zigzagRightArrow(0xff00ff)))
                .category("armor")
                .register(context);
        Upgrade.builder(PHANTOM_BLOCKER)
                .forEquipment(LTXIItems.WONDERLAND_HEAD)
                .withConditionUnit(BLOCK_PHANTOM_SPAWNS, null)
                .effectIcon(ItemIcon.of(Items.PHANTOM_SPAWN_EGG).add(signalOverlay(HOSTILE_ORANGE)))
                .category("armor")
                .register(context);
        Upgrade.builder(ARMOR_ANTI_VIBRATION)
                .createDefaultTitle(SCULK_CYAN)
                .forEquipment(LTXIItems.WONDERLAND_FEET)
                .withEffect(SUPPRESS_VIBRATIONS, new SuppressVibrations(EquipmentSlotGroup.ARMOR, gameEvents.getOrThrow(GameEventTags.VIBRATIONS)))
                .simpleTooltip(SCULK_CYAN)
                .effectIcon(SpriteIcon.create("silicone_lining").add(signalOverlay(SCULK_CYAN)))
                .category("armor")
                .register(context);
        Upgrade.builder(BREATHING_UNIT)
                .forEquipment(LTXIItems.WONDERLAND_HEAD)
                .withConditionalEffect(EQUIPMENT_TICK, ApplyMobEffect.applyPassiveEffect(MobEffects.WATER_BREATHING, ConstantDouble.of(400), ConstantDouble.of(0)),
                        LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS, EntityPredicate.Builder.entity().periodicTick(60)))
                .effectIcon(SpriteIcon.create("respirator"))
                .category("armor")
                .register(context);
        Upgrade.builder(PASSIVE_SATURATION)
                .forEquipment(LTXIItems.WONDERLAND_BODY)
                .withConditionalEffect(EQUIPMENT_TICK, ApplyMobEffect.applyPassiveEffect(MobEffects.SATURATION, ConstantDouble.of(200), ConstantDouble.of(0)),
                        LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS, EntityPredicate.Builder.entity().periodicTick(60)))
                .withEffect(MOB_EFFECT_IMMUNITY, MobEffectImmunity.immuneTo(MobEffects.HUNGER, ConstantDouble.of(0)))
                .effectIcon(ItemIcon.of(Items.PUMPKIN_PIE).add(upArrow(LIME_GREEN)))
                .category("armor")
                .register(context);
        Upgrade.builder(CREATIVE_FLIGHT)
                .createDefaultTitle(CREATIVE_PINK)
                .forEquipment(LTXIItems.WONDERLAND_BODY)
                .itemAttributes(NeoForgeMod.CREATIVE_FLIGHT, "fly", LevelBasedValue.constant(1), AttributeModifier.Operation.ADD_VALUE, EquipmentSlotGroup.CHEST)
                .effectIcon(SpriteIcon.create("flight"))
                .category("armor")
                .register(context);

        // Enchantments
        Upgrade.builder(SILK_TOUCH_ENCHANTMENT)
                .forEquipment(miningTools)
                .exclusiveWith(holders, MINING_DROPS_MODIFIERS)
                .withEffect(ENCHANTMENT_LEVELS, AddEnchantmentLevels.fixed(enchantments.getOrThrow(Enchantments.SILK_TOUCH), 1))
                .effectIcon(ItemIcon.of(LTXIItems.EPSILON_DRILL).add(squareBracketFrame(0xc761fa)))
                .category("enchants")
                .register(context);
        LevelBasedValue luckLevels = LevelBasedValue.lookup(List.of(1f, 2f, 3f, 5f, 7f), LevelBasedValue.constant(0f));
        Upgrade.builder(FORTUNE_ENCHANTMENT)
                .forEquipment(miningTools)
                .forMachines(LTXIBlockEntities.ELECTROKINETIC_MINER)
                .exclusiveWith(holders, MINING_DROPS_MODIFIERS)
                .setMaxRank(5)
                .withEffect(ENCHANTMENT_LEVELS, AddEnchantmentLevels.add(enchantments.getOrThrow(Enchantments.FORTUNE), luckLevels))
                .effectIcon(luckOverlay(LTXIItems.EPSILON_DRILL))
                .category("enchants")
                .register(context);
        Upgrade.builder(LOOTING_ENCHANTMENT)
                .forEquipment(allWeapons)
                .forMachines(blockEntities, LTXITags.BlockEntities.TURRETS)
                .setMaxRank(5)
                .withEffect(ENCHANTMENT_LEVELS, AddEnchantmentLevels.add(enchantments.getOrThrow(Enchantments.LOOTING), luckLevels))
                .effectIcon(luckOverlay(LTXIItems.EPSILON_SWORD))
                .category("enchants")
                .register(context);
        Upgrade.builder(RAZOR_ENCHANTMENT)
                .forEquipment(allWeapons)
                .forMachines(blockEntities, LTXITags.BlockEntities.TURRETS)
                .setMaxRank(5)
                .withEffect(ENCHANTMENT_LEVELS, AddEnchantmentLevels.rankLinear(enchantments.getOrThrow(RAZOR)))
                .effectIcon(SpriteIcon.create("razor"))
                .category("enchants")
                .register(context);

        // Hanabi grenade cores
        Upgrade.builder(FLAME_GRENADE_CORE)
                .forEquipment(LTXIItems.HANABI)
                .withEffect(GRENADE_UNLOCK, GrenadeType.FLAME)
                .effectIcon(SpriteIcon.create("flame_grenade_core"))
                .category("shells/1")
                .register(context);
        Upgrade.builder(CRYO_GRENADE_CORE)
                .forEquipment(LTXIItems.HANABI)
                .withEffect(GRENADE_UNLOCK, GrenadeType.CRYO)
                .effectIcon(SpriteIcon.create("cryo_grenade_core"))
                .category("shells/2")
                .register(context);
        Upgrade.builder(ELECTRIC_GRENADE_CORE)
                .forEquipment(LTXIItems.HANABI)
                .withEffect(GRENADE_UNLOCK, GrenadeType.ELECTRIC)
                .effectIcon(SpriteIcon.create("electric_grenade_core"))
                .category("shells/3")
                .register(context);
        Upgrade.builder(ACID_GRENADE_CORE)
                .forEquipment(LTXIItems.HANABI)
                .withEffect(GRENADE_UNLOCK, GrenadeType.ACID)
                .effectIcon(SpriteIcon.create("acid_grenade_core"))
                .category("shells/4")
                .register(context);
        Upgrade.builder(GLOOM_GAS_GRENADE_CORE)
                .forEquipment(LTXIItems.HANABI)
                .withEffect(GRENADE_UNLOCK, GrenadeType.GLOOM_GAS)
                .effectIcon(SpriteIcon.create("gloom_grenade_core"))
                .category("shells/5")
                .register(context);
        Upgrade.builder(OMNI_GRENADE_CORE)
                .forEquipment(LTXIItems.HANABI)
                .withEffect(GRENADE_UNLOCK, GrenadeType.FLAME)
                .withEffect(GRENADE_UNLOCK, GrenadeType.CRYO)
                .withEffect(GRENADE_UNLOCK, GrenadeType.ELECTRIC)
                .withEffect(GRENADE_UNLOCK, GrenadeType.ACID)
                .withEffect(GRENADE_UNLOCK, GrenadeType.GLOOM_GAS)
                .effectIcon(SpriteIcon.create("omni_grenade_core"))
                .effectIcon(SpriteIcon.create("neutral_grenade_core").add(ring(0xff00ff)))
                .category("shells/0")
                .register(context);
    }

    private static void machineUpgrades(BootstrapContext<Upgrade> context, HolderGetter<Upgrade> holders)
    {
        HolderGetter<BlockEntityType<?>> blockEntities = context.lookup(Registries.BLOCK_ENTITY_TYPE);
        HolderGetter<RecipeMode> recipeModes = context.lookup(LTXIRegistries.Keys.RECIPE_MODES);

        ContextlessValue ecaScaling = ExponentialDouble.of(2, LinearDouble.oneIncrement(3));
        Upgrade.builder(ECA_CAPACITY_UPGRADE)
                .createDefaultTitle(REM_BLUE)
                .forMachines(LTXIBlockEntities.ENERGY_CELL_ARRAY)
                .withEffect(LTXIUpgradeEffectComponents.ENERGY_CAPACITY, ValueOperation.of(ecaScaling, MathOperation.MULTIPLY))
                .withEffect(LTXIUpgradeEffectComponents.ENERGY_TRANSFER_RATE, ValueOperation.of(ecaScaling, MathOperation.MULTIPLY))
                .tooltip(energyCapacityTooltip(ecaScaling, ValueFormat.MULTIPLICATIVE, ValueSentiment.POSITIVE))
                .tooltip(energyTransferTooltip(ecaScaling, ValueFormat.MULTIPLICATIVE, ValueSentiment.POSITIVE))
                .setMaxRank(5)
                .effectIcon(ItemIcon.of(LTXIItems.ENERGY_CELL_ARRAY).add(plusOverlay(REM_BLUE)))
                .register(context);

        ContextlessValue tankScaling = ExponentialDouble.of(2, LinearDouble.oneIncrement(2));
        Upgrade.builder(PORTABLE_TANK_UPGRADE)
                .forMachines(LTXIBlockEntities.PORTABLE_TANK)
                .withEffect(FLUID_CAPACITY, ValueOperation.of(tankScaling, MathOperation.MULTIPLY))
                .tooltip(fluidCapacityTooltip(tankScaling, ValueFormat.MULTIPLICATIVE, ValueSentiment.POSITIVE))
                .setMaxRank(5)
                .effectIcon(ItemIcon.of(LTXIItems.PORTABLE_TANK).add(plusOverlay(LIME_GREEN)))
                .register(context);

        ContextlessValue sptEnergyStorage = LinearDouble.oneIncrement(1);
        ContextlessValue sptEnergyUsage = ExponentialDouble.linearExponent(2d);
        Upgrade.builder(POWER_TIERS)
                .createDefaultTitle(LIME_GREEN)
                .forMachines(blockEntities, LTXITags.BlockEntities.STANDARD_UPGRADABLE_MACHINES)
                .exclusiveWith(holders, MACHINE_TIER)
                .withEffect(ENERGY_CAPACITY, ValueOperation.of(sptEnergyStorage, MathOperation.ADD_PERCENT_OF_BASE))
                .withEffect(TICKS_PER_OPERATION, ValueOperation.of(ExponentialDouble.linearExponent(0.5d), MathOperation.MULTIPLY))
                .withEffect(ENERGY_USAGE, ValueOperation.of(sptEnergyUsage, MathOperation.MULTIPLY))
                .tooltip(energyCapacityTooltip(sptEnergyStorage, ValueFormat.SIGNED_PERCENTAGE, ValueSentiment.POSITIVE))
                .tooltip(energyUsageTooltip(sptEnergyUsage, ValueFormat.MULTIPLICATIVE, ValueSentiment.NEGATIVE))
                .tooltip(machineSpeedTooltip(ExponentialDouble.negativeLinearExponent(0.5d), ValueFormat.MULTIPLICATIVE, ValueSentiment.POSITIVE))
                .setMaxRank(5)
                .effectIcon(SpriteIcon.create("power_tiers"))
                .category("machine")
                .register(context);

        ContextlessValue spOperations = LinearDouble.linearIncrement(4);
        Upgrade.builder(PARALLEL_TIERS)
                .createDefaultTitle(ChatFormatting.LIGHT_PURPLE)
                .forMachines(blockEntities, LTXITags.BlockEntities.STANDARD_PARALLEL_UPGRADABLE)
                .exclusiveWith(holders, PARALLEL_OPS_UPGRADES)
                .withEffect(PARALLEL_OPERATIONS, ValueOperation.of(spOperations, MathOperation.ADD))
                .tooltip(parallelOpsTooltip(spOperations, ValueFormat.FLAT_NUMBER, ValueSentiment.POSITIVE))
                .setMaxRank(3)
                .effectIcon(SpriteIcon.create("parallel_tiers"))
                .category("machine")
                .register(context);

        ContextlessValue fabCapacity = LinearDouble.linearIncrement(2);
        ContextlessValue fabUsage = ExponentialDouble.of(2, LinearDouble.oneIncrement(2));
        Upgrade.builder(FABRICATOR_UPGRADE)
                .forMachines(LTXIBlockEntities.FABRICATOR, LTXIBlockEntities.AUTO_FABRICATOR)
                .withEffect(ENERGY_CAPACITY, ValueOperation.of(fabCapacity, MathOperation.ADD_PERCENT_OF_BASE))
                .withEffect(ENERGY_USAGE, ValueOperation.of(fabUsage, MathOperation.MULTIPLY))
                .tooltip(energyCapacityTooltip(fabCapacity, ValueFormat.SIGNED_PERCENTAGE, ValueSentiment.POSITIVE))
                .tooltip(energyUsageTooltip(fabUsage, ValueFormat.MULTIPLICATIVE, ValueSentiment.POSITIVE))
                .setMaxRank(4)
                .effectIcon(SpriteIcon.create("fabricator_upgrade"))
                .register(context);

        ContextlessValue turbineGen = LinearDouble.linearIncrement(2);
        ContextlessValue turbineCap = LinearDouble.oneIncrement(1);
        Upgrade.builder(TURBINE_TIERS)
                .createDefaultTitle(REM_BLUE)
                .forMachines(LTXIBlockEntities.GAS_TURBINE)
                .withEffect(ENERGY_GENERATION, ValueOperation.of(turbineGen, MathOperation.MULTIPLY))
                .withEffect(ENERGY_CAPACITY, ValueOperation.of(turbineCap, MathOperation.ADD_PERCENT_OF_BASE))
                .tooltip(energyGenerationTooltip(turbineGen, ValueFormat.MULTIPLICATIVE, ValueSentiment.POSITIVE))
                .tooltip(energyCapacityTooltip(turbineCap, ValueFormat.SIGNED_PERCENTAGE, ValueSentiment.POSITIVE))
                .setMaxRank(4)
                .effectIcon(defaultModuleIcon(LTXIBlocks.GAS_TURBINE))
                .register(context);

        Upgrade.builder(ENHANCED_INERT_GAS_FILTER)
                .forMachines(LTXIBlockEntities.ATMOSPHERIC_SCRUBBER)
                .withSpecialEffect(UNLOCK_RECIPE_MODE, new UnlockRecipeMode(recipeModes.getOrThrow(LTXIRecipeModes.ENHANCED_INERT_GAS_FILTER)))
                .effectIcon(SpriteIcon.create("inert_gas_filter").add(plusOverlay(ARGON_PURPLE)))
                .category("recipe_modes")
                .register(context);

        Upgrade.builder(DIGITAL_SMOKER_PASSIVE)
                .createDefaultTitle(ChatFormatting.YELLOW)
                .forMachines(LTXIBlockEntities.DIGITAL_SMOKER)
                .withEffect(ENERGY_CAPACITY, ValueOperation.of(ConstantDouble.of(0), MathOperation.REPLACE))
                .withEffect(ENERGY_USAGE, ValueOperation.of(ConstantDouble.of(0), MathOperation.REPLACE))
                .withEffect(TICKS_PER_OPERATION, ValueOperation.of(ConstantDouble.of(4), MathOperation.MULTIPLY))
                .tooltip(energyUsageTooltip(ConstantDouble.of(-1), ValueFormat.SIGNED_PERCENTAGE, ValueSentiment.NEGATIVE))
                .simpleTooltip(REM_BLUE)
                .tooltip(machineSpeedTooltip(ConstantDouble.of(-4), ValueFormat.MULTIPLICATIVE, ValueSentiment.POSITIVE))
                .effectIcon(ItemIcon.of(Items.CAMPFIRE).add(ring(0xff7700)))
                .category("machine_special")
                .register(context);

        ContextlessValue geoSynthParallel = ExponentialDouble.of(2, LinearDouble.oneIncrement(4));
        Upgrade.builder(GEO_SYNTHESIZER_PARALLEL)
                .createDefaultTitle(ChatFormatting.AQUA)
                .forMachines(LTXIBlockEntities.GEO_SYNTHESIZER)
                .exclusiveWith(holders, PARALLEL_OPS_UPGRADES)
                .withEffect(PARALLEL_OPERATIONS, ValueOperation.of(geoSynthParallel, MathOperation.REPLACE))
                .tooltip(parallelOpsTooltip(geoSynthParallel, ValueFormat.FLAT_NUMBER, ValueSentiment.POSITIVE))
                .setMaxRank(3)
                .effectIcon(ItemIcon.of(LTXIBlocks.GEO_SYNTHESIZER).add(plusOverlay(0x708ce1)))
                .category("machine_unique")
                .register(context);

        Upgrade.builder(COMMON_MINERALS_MINING_FOCUS)
                .forMachines(LTXIBlockEntities.ELECTROKINETIC_MINER)
                .exclusiveWith(holders, MINING_FOCUS_GROUPS)
                .withEffect(MINING_WEIGHTS, new MiningWeight(MiningWeight.COMMON_MINERAL_GROUP, ConstantDouble.of(2)))
                .effectIcon(miningFocusIcon(0x825c30))
                .category("mining_focus")
                .register(context);
        Upgrade.builder(COMMON_METALS_MINING_FOCUS)
                .forMachines(LTXIBlockEntities.ELECTROKINETIC_MINER)
                .exclusiveWith(holders, MINING_FOCUS_GROUPS)
                .withEffect(MINING_WEIGHTS, new MiningWeight(MiningWeight.COMMON_METAL_GROUP, ConstantDouble.of(2)))
                .effectIcon(miningFocusIcon(0x1eff00))
                .category("mining_focus")
                .register(context);
        Upgrade.builder(PRECIOUS_METALS_MINING_FOCUS)
                .forMachines(LTXIBlockEntities.ELECTROKINETIC_MINER)
                .exclusiveWith(holders, MINING_FOCUS_GROUPS)
                .withEffect(MINING_WEIGHTS, new MiningWeight(MiningWeight.PRECIOUS_METAL_GROUP, ConstantDouble.of(1)))
                .effectIcon(miningFocusIcon(0x3da6fc))
                .category("mining_focus")
                .register(context);
        Upgrade.builder(GEMS_MINING_FOCUS)
                .forMachines(LTXIBlockEntities.ELECTROKINETIC_MINER)
                .exclusiveWith(holders, MINING_FOCUS_GROUPS)
                .withEffect(MINING_WEIGHTS, new MiningWeight(MiningWeight.GEM_GROUP, ConstantDouble.of(1)))
                .effectIcon(miningFocusIcon(0xda9eff))
                .category("mining_focus")
                .register(context);
        Upgrade.builder(RARE_METALS_MINING_FOCUS)
                .forMachines(LTXIBlockEntities.ELECTROKINETIC_MINER)
                .exclusiveWith(holders, MINING_FOCUS_GROUPS)
                .withEffect(MINING_WEIGHTS, new MiningWeight(MiningWeight.RARE_METAL_GROUP, ConstantDouble.of(1)))
                .effectIcon(miningFocusIcon(0xffc61c))
                .category("mining_focus")
                .register(context);
    }

    private static ItemLikeIcon miningFocusIcon(int tint)
    {
        return SpriteIcon.create("mining_focus_0").add(SpriteIcon.create("mining_focus_1", 16, 16, 0, 0, tint));
    }
}