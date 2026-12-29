package liedge.ltxindustries.client;

import liedge.limacore.lib.Translatable;

import static liedge.ltxindustries.LTXIndustries.RESOURCES;

public final class LTXILangKeys
{
    private LTXILangKeys() {}

    public static final String UPGRADE_EFFECT_PREFIX = "upgrade_effect";
    public static final String ITEM_LORE_PREFIX = "item_lore";

    // Key mappings
    public static final String KEYMAP_RELOAD = keyMapping("reload_weapon");
    public static final String KEYMAP_MODE_FORWARD = keyMapping("mode_forward");
    public static final String KEYMAP_MODE_REVERSE = keyMapping("mode_reverse");

    // GUI keys
    public static final Translatable GUI_APPLY = gui("apply");
    public static final Translatable GUI_RESET = gui("reset");
    public static final Translatable GUI_ENABLED = gui("enabled");
    public static final Translatable GUI_DISABLED = gui("disabled");
    public static final Translatable GUI_UPGRADES = gui("upgrades");
    public static final Translatable GUI_COMPATIBLE = gui("compatible");
    public static final Translatable GUI_LIGHT_COLORS = gui("light_colors");
    public static final Translatable MANAGE_UPGRADES = gui("manage_upgrades");
    public static final Translatable MANAGE_LIGHT_COLORS = gui("manage_light_colors");

    // Tooltips
    public static final Translatable NONE_UNIVERSAL_TOOLTIP = tooltip("none");
    public static final Translatable BACK_BUTTON_LABEL = tooltip("back_button");
    public static final Translatable AUTO_OUTPUT_OFF_TOOLTIP = tooltip("auto_output_off");
    public static final Translatable AUTO_OUTPUT_ON_TOOLTIP = tooltip("auto_output_on");
    public static final Translatable AUTO_INPUT_OFF_TOOLTIP = tooltip("auto_input_off");
    public static final Translatable AUTO_INPUT_ON_TOOLTIP = tooltip("auto_input_on");
    public static final Translatable RECIPE_MODES_TITLE_OR_TOOLTIP = tooltip("recipe_mode");
    public static final Translatable RECIPE_MODE_CURRENT_MODE = tooltip("recipe_mode.current");
    public static final Translatable JEI_RECIPE_MODE_NEEDED = tooltip("jei.mode.needed");
    public static final Translatable JEI_NO_RECIPE_MODE_NEEDED = tooltip("jei.mode.not_needed");
    public static final Translatable INPUT_FILTER_LOCK = tooltip("input_filter_lock");

    public static final Translatable INLINE_ENERGY = tooltip("energy");
    public static final Translatable INLINE_ENERGY_TRANSFER_RATE = tooltip("energy_transfer_rate");
    public static final Translatable INLINE_ENERGY_USAGE = tooltip("energy_usage");
    public static final Translatable INLINE_ENERGY_REQUIRED_TOOLTIP = tooltip("energy_required");
    public static final Translatable INLINE_ENERGY_GENERATION = tooltip("energy_generation");

    public static final Translatable NO_FLUID_STORED = tooltip("no_fluid");
    public static final Translatable INLINE_FLUID_TRANSFER_RATE = tooltip("fluid_transfer_rate");
    public static final Translatable DUMP_FLUIDS = tooltip("dump_fluids");

    public static final Translatable INLINE_NO_OWNER_TOOLTIP = tooltip("no_owner");
    public static final Translatable INLINE_OWNER_TOOLTIP = tooltip("owner");
    public static final Translatable ENERGY_OVERCHARGE_TOOLTIP = tooltip("energy_overcharge");
    public static final Translatable ENERGY_ACTIONS_TOOLTIP = tooltip("energy_actions");

    public static final Translatable MACHINE_TICKS_PER_OP_TOOLTIP = tooltip("ticks_per_op");
    public static final Translatable FABRICATOR_SELECTED_RECIPE_TOOLTIP = tooltip("fabricator_selected");
    public static final Translatable WORKING_PROGRESS_TOOLTIP = tooltip("work_progress");
    public static final Translatable CRAFTING_PROGRESS_TOOLTIP = tooltip("craft_progress");
    public static final Translatable FUEL_UNITS_STORED = tooltip("fuel_units");
    public static final Translatable ENERGY_PER_FUEL_UNIT = tooltip("energy_per_fuel");

    public static final Translatable INPUT_NOT_CONSUMED_TOOLTIP = tooltip("input.no_consume");
    public static final Translatable INPUT_CONSUME_CHANCE_TOOLTIP = tooltip("input.use_chance");
    public static final Translatable OUTPUT_CHANCE_TOOLTIP = tooltip("output.chance");
    public static final Translatable OUTPUT_VARIABLE_COUNT_TOOLTIP = tooltip("output.variable");
    public static final Translatable OUTPUT_REQUIRED_TOOLTIP = tooltip("output.required");
    public static final Translatable OUTPUT_OPTIONAL_TOOLTIP = tooltip("output.not_required");

    // JEI stuff
    public static final Translatable JEI_TURBINE_FUELS_TITLE = jeiTooltip("turbine_fuels");
    public static final Translatable JEI_CRAFTING_TIME_TOOLTIP = jeiTooltip("crafting_time");
    public static final Translatable JEI_LOCATION_DIMENSION_TOOLTIP = jeiTooltip("ml.dimension");
    public static final Translatable JEI_LOCATION_BIOMES_TOOLTIP = jeiTooltip("ml.biome");
    public static final Translatable JEI_LOCATION_WATERLOG_TOOLTIP =  jeiTooltip("ml.waterlog");

    // System Messages
    public static final Translatable UPGRADE_INSTALL_SUCCESS = sysMsg("upgrade_success");
    public static final Translatable UPGRADE_INSTALL_FAIL = sysMsg("upgrade_fail");
    public static final Translatable IO_CARD_CLEARED = sysMsg("io_card.cleared");
    public static final Translatable IO_CARD_COPIED = sysMsg("io_card.copied");
    public static final Translatable IO_CARD_PASTED = sysMsg("io_card.pasted");
    public static final Translatable IO_CARD_SAME_CONFIG = sysMsg("io_card.same_config");
    public static final Translatable IO_CARD_INVALID_SETUP = sysMsg("io_card.invalid_setup");
    public static final Translatable IO_CARD_INVALID_TYPE = sysMsg("io_card.invalid_type");
    public static final Translatable SHIELD_COMMAND_MSG = sysMsg("shield_command");
    public static final Translatable GUIDEME_NOT_INSTALLED = sysMsg("no_guideme");

    // Item hints
    public static final Translatable SHIFT_HOVER_HINT = itemHint("shift_hover");
    public static final Translatable INVALID_UPGRADE_HINT = itemHint("invalid_upgrade");
    public static final Translatable INVALID_BLUEPRINT_HINT = itemHint("invalid_blueprint");
    public static final Translatable EMPTY_IO_CARD_HINT = itemHint("io_card.empty");
    public static final Translatable ENCODED_IO_CARD_HINT = itemHint("io_card.encoded");

    // Static upgrade titles
    public static final Translatable TOOL_DEFAULT_UPGRADE_TITLE = prefixKey("equipment_upgrade", "tool_default");

    // Upgrades tooltips
    public static final Translatable UPGRADE_REMOVE_HINT = tooltip("upgrade_remove_hint");
    public static final Translatable UPGRADE_RANK_TOOLTIP = suffixOnlyKey("upgrade_rank");
    public static final Translatable EQUIPMENT_COMPATIBILITY_TOOLTIP = tooltip("equipment_compatibility");
    public static final Translatable MACHINE_COMPATIBILITY_TOOLTIP = tooltip("machine_compatibility");
    public static final Translatable DAMAGE_ATTRIBUTES_EFFECT_PREFIX = tooltip("damage_attributes_prefix");

    // Upgrade effects
    public static final Translatable ENERGY_CAPACITY_UPGRADE = upgradeEffect("energy_capacity");
    public static final Translatable ENERGY_TRANSFER_UPGRADE = upgradeEffect("energy_transfer");
    public static final Translatable ENERGY_USAGE_UPGRADE = upgradeEffect("energy_usage");
    public static final Translatable ENERGY_GENERATION_UPGRADE = upgradeEffect("energy_gen");
    public static final Translatable FLUID_CAPACITY_UPGRADE = upgradeEffect("fluid_capacity");
    public static final Translatable PARALLEL_OPERATIONS_UPGRADE = upgradeEffect("parallel");
    public static final Translatable MACHINE_SPEED_UPGRADE = upgradeEffect("machine_speed");
    public static final Translatable PROJECTILE_SPEED_UPGRADE = upgradeEffect("projectile_speed");
    public static final Translatable ATTRIBUTE_SCALED_DAMAGE_UPGRADE = upgradeEffect("attribute_scaled_damage");

    // Auto-generated upgrade effects
    public static final Translatable MINIMUM_MACHINE_SPEED_EFFECT = upgradeEffect("min_machine_speed");
    public static final Translatable REDUCTION_MODIFIER_EFFECT = upgradeEffect("reduction_mod");
    public static final Translatable CAPTURE_BLOCK_DROPS_EFFECT = upgradeEffect("capture_block_drops");
    public static final Translatable CAPTURE_MOB_DROPS_EFFECT = upgradeEffect("capture_mob_drops");
    public static final Translatable CAPTURE_MOB_EXPERIENCE_EFFECT = upgradeEffect("capture_mob_experience");
    public static final Translatable ENCHANTMENT_UPGRADE_EFFECT = upgradeEffect("enchantment");
    public static final Translatable CAPPED_ENCHANTMENT_UPGRADE_EFFECT = upgradeEffect("enchantment.capped");
    public static final Translatable GRENADE_UNLOCK_EFFECT = upgradeEffect("grenade_unlock");
    public static final Translatable CANCEL_FALLS_EFFECT = upgradeEffect("cancel_fall");
    public static final Translatable UNLOCK_RECIPE_MODE_EFFECT = upgradeEffect("unlock_recipe_mode");
    public static final Translatable MINING_WEIGHT_EFFECT = upgradeEffect("mining_weight");

    private static Translatable prefixKey(String prefix, String key)
    {
        return RESOURCES.translationHolder(prefix, "{}", key);
    }

    private static Translatable suffixOnlyKey(String suffix)
    {
        return RESOURCES.translationHolder("{}", suffix);
    }

    private static Translatable gui(String key)
    {
        return prefixKey("gui", key);
    }

    private static Translatable sysMsg(String key)
    {
        return prefixKey("msg", key);
    }

    private static Translatable itemHint(String key)
    {
        return prefixKey("hint", key);
    }

    private static Translatable jeiTooltip(String key)
    {
        return prefixKey("jei", key);
    }

    public static Translatable tooltip(String key)
    {
        return prefixKey("tooltip", key);
    }

    public static Translatable upgradeEffect(String key)
    {
        return prefixKey(UPGRADE_EFFECT_PREFIX, key);
    }

    private static String keyMapping(String name)
    {
        return RESOURCES.translationKey("key.{}", name);
    }
}