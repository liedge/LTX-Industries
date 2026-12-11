package liedge.ltxindustries.registry.game;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.Pair;
import liedge.limacore.util.LimaLootUtil;
import liedge.ltxindustries.LTXIndustries;
import liedge.ltxindustries.lib.upgrades.UpgradeContexts;
import liedge.ltxindustries.lib.upgrades.effect.*;
import liedge.ltxindustries.lib.upgrades.effect.entity.EntityUpgradeEffect;
import liedge.ltxindustries.lib.upgrades.value.ContextlessValue;
import liedge.ltxindustries.lib.weapons.GrenadeType;
import liedge.ltxindustries.lib.weapons.WeaponReloadSource;
import liedge.ltxindustries.registry.LTXIRegistries;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Unit;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

public final class LTXIUpgradeEffectComponents
{
    private static final Register COMPONENTS = new Register();

    private LTXIUpgradeEffectComponents() {}

    public static void register(IEventBus bus)
    {
        COMPONENTS.register(bus);
    }

    //#region Common effects
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ValueOperation>>> ENERGY_CAPACITY = COMPONENTS.registerValue("energy_capacity");
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ValueOperation>>> ENERGY_TRANSFER_RATE = COMPONENTS.registerValue("energy_transfer_rate");
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ValueOperation>>> ENERGY_USAGE = COMPONENTS.registerValue("energy_usage");

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ValueOperation>>> FLUID_CAPACITY = COMPONENTS.registerValue("fluid_capacity");

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<TargetableEffect<EntityUpgradeEffect>>>> PRE_ATTACK = COMPONENTS.registerTargetableEntity("pre_attack", UpgradeContexts.UPGRADED_DAMAGE);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<TargetableEffect<EntityUpgradeEffect>>>> ENTITY_KILLED = COMPONENTS.registerTargetableEntity("entity_killed", LootContextParamSets.ENTITY);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CaptureLoot.MobDrops>> CAPTURE_MOB_DROPS = COMPONENTS.register("capture_mob_drops", () -> UpgradeDataComponentType.create(CaptureLoot.MobDrops.CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CaptureLoot.MobExperience>> CAPTURE_MOB_EXPERIENCE = COMPONENTS.register("capture_mob_experience", () -> UpgradeDataComponentType.create(CaptureLoot.MobExperience.CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<TagKey<DamageType>>>> EXTRA_DAMAGE_TAGS = COMPONENTS.register("extra_damage_tags", () -> UpgradeDataComponentType.customList(TagKey.codec(Registries.DAMAGE_TYPE)));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<AddDamageAttributes>>> ADD_DAMAGE_ATTRIBUTES = COMPONENTS.register("add_damage_attributes", () -> UpgradeDataComponentType.createList(AddDamageAttributes.CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ConditionEffect<BreachDamageReduction>>>> REDUCTION_BREACH = COMPONENTS.register("reduction_breach", () -> UpgradeDataComponentType.createConditional(BreachDamageReduction.CODEC, UpgradeContexts.UPGRADED_DAMAGE));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<LootItemCondition>>> TARGET_CONDITIONS = COMPONENTS.register("target_conditions", () -> UpgradeDataComponentType.custom(LimaLootUtil.conditionsCodec(LootContextParamSets.CHEST)));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<AddEnchantmentLevels>>> ENCHANTMENT_LEVELS = COMPONENTS.register("enchantment_levels", () -> UpgradeDataComponentType.createList(AddEnchantmentLevels.CODEC));
    //#endregion

    //#region Equipment effects
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ConditionEffect<EntityUpgradeEffect>>>> EQUIPMENT_TICK = COMPONENTS.registerConditionEntity("tick", UpgradeContexts.UPGRADED_ENTITY);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ConditionEffect<Unit>>>> DAMAGE_IMMUNITY = COMPONENTS.register("damage_immunity", () -> UpgradeDataComponentType.customConditional(Unit.CODEC, LootContextParamSets.ENTITY));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<MobEffectImmunity>>> MOB_EFFECT_IMMUNITY = COMPONENTS.register("mob_effect_immunity", () -> UpgradeDataComponentType.customList(MobEffectImmunity.CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CancelFall>> CANCEL_FALLS = COMPONENTS.register("cancel_falls", () -> UpgradeDataComponentType.create(CancelFall.CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<AddItemAttributes>>> ADD_ITEM_ATTRIBUTES = COMPONENTS.register("add_item_attributes", () -> UpgradeDataComponentType.createList(AddItemAttributes.CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ModularTool>>> MODULAR_TOOL = COMPONENTS.register("modular_tool", () -> UpgradeDataComponentType.customList(ModularTool.CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<VeinMine>>> VEIN_MINE = COMPONENTS.register("vein_mine", () -> UpgradeDataComponentType.customList(VeinMine.CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<CaptureLoot.BlockDrops>>> CAPTURE_BLOCK_DROPS = COMPONENTS.register("capture_block_drops", () -> UpgradeDataComponentType.createList(CaptureLoot.BlockDrops.CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<SuppressVibrations>>> SUPPRESS_VIBRATIONS = COMPONENTS.register("suppress_vibrations", () -> UpgradeDataComponentType.createList(SuppressVibrations.CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ConditionEffect<ValueOperation>>>> EQUIPMENT_DAMAGE = COMPONENTS.registerConditionalValue("equipment_damage", LootContextParamSets.ENTITY);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ConditionEffect<DamageReduction>>>> DAMAGE_REDUCTION = COMPONENTS.register("damage_reduction", () -> UpgradeDataComponentType.customConditional(DamageReduction.CODEC, UpgradeContexts.UPGRADED_DAMAGE));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ValueOperation>>> MAGAZINE_CAPACITY = COMPONENTS.registerValue("magazine_capacity");
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ValueOperation>>> WEAPON_RANGE = COMPONENTS.registerValue("weapon_range");
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ValueOperation>>> RELOAD_SPEED = COMPONENTS.registerValue("reload_speed");
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<WeaponReloadSource>> RELOAD_SOURCE = COMPONENTS.register("reload_source", () -> UpgradeDataComponentType.create(WeaponReloadSource.CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ValueOperation>>> MAX_HITS = COMPONENTS.registerValue("max_hits");
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ValueOperation>>> BLOCK_PIERCE = COMPONENTS.registerValue("block_pierce");
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<GrenadeType>>> GRENADE_UNLOCK = COMPONENTS.register("grenade_unlock", () -> UpgradeDataComponentType.createList(GrenadeType.CODEC));
    //#endregion

    //#region Machine effects
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ValueOperation>>> ENERGY_GENERATION = COMPONENTS.registerValue("energy_generation");
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<MinimumMachineSpeed>> MINIMUM_MACHINE_SPEED = COMPONENTS.register("minimum_speed", () -> UpgradeDataComponentType.create(MinimumMachineSpeed.CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ValueOperation>>> TICKS_PER_OPERATION = COMPONENTS.registerValue("ticks_per_operation");
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ValueOperation>>> PARALLEL_OPERATIONS = COMPONENTS.registerValue("parallel_operations");
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UnlockRecipeMode>> UNLOCK_RECIPE_MODE = COMPONENTS.register("unlock_recipe_mode", () -> UpgradeDataComponentType.create(UnlockRecipeMode.CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<Pair<String, ContextlessValue>>>> MINING_WEIGHTS = COMPONENTS.registerMiningWeights();
    //#endregion

    private static class Register extends DeferredRegister<DataComponentType<?>>
    {
        private Register()
        {
            super(LTXIRegistries.Keys.UPGRADE_COMPONENT_TYPES, LTXIndustries.MODID);
        }

        public DeferredHolder<DataComponentType<?>, DataComponentType<List<ValueOperation>>> registerValue(String name)
        {
            return register(name, () -> UpgradeDataComponentType.customList(ValueOperation.CONTEXTLESS_CODEC));
        }

        public DeferredHolder<DataComponentType<?>, DataComponentType<List<ConditionEffect<ValueOperation>>>> registerConditionalValue(String name, ContextKeySet params)
        {
            return register(name, () -> UpgradeDataComponentType.customConditional(ValueOperation.DIRECT_CODEC, params));
        }

        public DeferredHolder<DataComponentType<?>, DataComponentType<List<ConditionEffect<EntityUpgradeEffect>>>> registerConditionEntity(String name, ContextKeySet params)
        {
            return register(name, () -> UpgradeDataComponentType.customConditional(EntityUpgradeEffect.DIRECT_CODEC, params));
        }

        public DeferredHolder<DataComponentType<?>, DataComponentType<List<TargetableEffect<EntityUpgradeEffect>>>> registerTargetableEntity(String name, ContextKeySet params)
        {
            return register(name, () -> UpgradeDataComponentType.customTargetable(EntityUpgradeEffect.DIRECT_CODEC, params));
        }

        public DeferredHolder<DataComponentType<?>, DataComponentType<List<Pair<String, ContextlessValue>>>> registerMiningWeights()
        {
            Codec<Pair<String, ContextlessValue>> codec = RecordCodecBuilder.create(i -> i.group(
                    ExtraCodecs.NON_EMPTY_STRING.fieldOf("group").forGetter(Pair::left),
                    ContextlessValue.CODEC.fieldOf("weight").forGetter(Pair::second))
                    .apply(i, Pair::of));

            return register("mining_weights", () -> UpgradeDataComponentType.customList(codec));
        }
    }
}