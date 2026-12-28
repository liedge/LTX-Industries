package liedge.ltxindustries;

import liedge.ltxindustries.lib.upgrades.Upgrade;
import liedge.ltxindustries.recipe.RecipeMode;
import liedge.ltxindustries.registry.LTXIRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;

import static liedge.limacore.lib.ModResources.COMMON;
import static liedge.ltxindustries.LTXIndustries.RESOURCES;

public final class LTXITags
{
    private LTXITags() {}

    public static final class Blocks
    {
        private Blocks() {}

        public static final TagKey<Block> TITANIUM_ORES = COMMON.blockTag("ores/titanium");
        public static final TagKey<Block> SILVER_ORES = COMMON.blockTag("ores/silver");
        public static final TagKey<Block> NIOBIUM_ORES = COMMON.blockTag("ores/niobium");
        public static final TagKey<Block> RAW_TITANIUM_STORAGE_BLOCKS = COMMON.blockTag("storage_blocks/raw_titanium");
        public static final TagKey<Block> RAW_SILVER_STORAGE_BLOCKS = COMMON.blockTag("storage_blocks/raw_silver");
        public static final TagKey<Block> RAW_NIOBIUM_STORAGE_BLOCKS = COMMON.blockTag("storage_blocks/raw_niobium");
        public static final TagKey<Block> TITANIUM_STORAGE_BLOCKS = COMMON.blockTag("storage_blocks/titanium");
        public static final TagKey<Block> SILVER_STORAGE_BLOCKS = COMMON.blockTag("storage_blocks/silver");
        public static final TagKey<Block> NIOBIUM_STORAGE_BLOCKS = COMMON.blockTag("storage_blocks/niobium");
        public static final TagKey<Block> SLATESTEEL_STORAGE_BLOCKS = COMMON.blockTag("storage_blocks/slatesteel");
        public static final TagKey<Block> SHEARS_HARVESTABLE = COMMON.blockTag("shears_harvestable");

        // Mod Tags
        public static final TagKey<Block> ORE_CLUSTERS = RESOURCES.blockTag("ore_clusters");
        public static final TagKey<Block> NEON_LIGHT_BLOCKS = RESOURCES.blockTag("neon_lights");
        public static final TagKey<Block> SUPPORTS_SPARK_FRUIT = RESOURCES.blockTag("supports_spark_fruit");
        public static final TagKey<Block> SUPPORTS_GLOOM_SHROOM = RESOURCES.blockTag("supports_gloom_shroom");
        public static final TagKey<Block> DEEPSLATE_GRINDABLES = RESOURCES.blockTag("deepslate_grindables");
        public static final TagKey<Block> WRENCH_BREAKABLE = RESOURCES.blockTag("wrench_breakable");
        public static final TagKey<Block> EPSILON_HOE_BOOSTABLE = RESOURCES.blockTag("epsilon_hoe_boostable");
    }

    public static final class Items
    {
        private Items() {}

        // Block tags
        public static final TagKey<Item> TITANIUM_ORES = copy(Blocks.TITANIUM_ORES);
        public static final TagKey<Item> SILVER_ORES = copy(Blocks.SILVER_ORES);
        public static final TagKey<Item> NIOBIUM_ORES = copy(Blocks.NIOBIUM_ORES);
        public static final TagKey<Item> RAW_TITANIUM_STORAGE_BLOCKS = copy(Blocks.RAW_TITANIUM_STORAGE_BLOCKS);
        public static final TagKey<Item> RAW_SILVER_STORAGE_BLOCKS = copy(Blocks.RAW_SILVER_STORAGE_BLOCKS);
        public static final TagKey<Item> RAW_NIOBIUM_STORAGE_BLOCKS = copy(Blocks.RAW_NIOBIUM_STORAGE_BLOCKS);
        public static final TagKey<Item> TITANIUM_STORAGE_BLOCKS = copy(Blocks.TITANIUM_STORAGE_BLOCKS);
        public static final TagKey<Item> SILVER_STORAGE_BLOCKS = copy(Blocks.SILVER_STORAGE_BLOCKS);
        public static final TagKey<Item> NIOBIUM_STORAGE_BLOCKS = copy(Blocks.NIOBIUM_STORAGE_BLOCKS);
        public static final TagKey<Item> SLATESTEEL_STORAGE_BLOCKS = copy(Blocks.SLATESTEEL_STORAGE_BLOCKS);
        public static final TagKey<Item> ORE_CLUSTERS = copy(Blocks.ORE_CLUSTERS);
        public static final TagKey<Item> NEON_LIGHT_BLOCKS = copy(Blocks.NEON_LIGHT_BLOCKS);
        public static final TagKey<Item> DEEPSLATE_GRINDABLES = copy(Blocks.DEEPSLATE_GRINDABLES);
        public static final TagKey<Item> WRENCH_BREAKABLE = copy(Blocks.WRENCH_BREAKABLE);

        // Raw materials
        public static final TagKey<Item> RAW_TITANIUM_MATERIALS = COMMON.itemTag("raw_materials/titanium");
        public static final TagKey<Item> RAW_SILVER_MATERIALS = COMMON.itemTag("raw_materials/silver");
        public static final TagKey<Item> RAW_OLIVINE_MATERIALS = COMMON.itemTag("raw_materials/olivine");
        public static final TagKey<Item> RAW_FLUORITE_MATERIALS = COMMON.itemTag("raw_materials/fluorite");
        public static final TagKey<Item> RAW_NIOBIUM_MATERIALS = COMMON.itemTag("raw_materials/niobium");
        public static final TagKey<Item> RAW_TUNGSTITE_MATERIALS = COMMON.itemTag("raw_materials/tungstite");
        public static final TagKey<Item> RAW_RHENIITE_MATERIALS = COMMON.itemTag("raw_materials/rheniite");

        // Ingots
        public static final TagKey<Item> TITANIUM_INGOTS = COMMON.itemTag("ingots/titanium");
        public static final TagKey<Item> SILVER_INGOTS = COMMON.itemTag("ingots/silver");
        public static final TagKey<Item> NIOBIUM_INGOTS = COMMON.itemTag("ingots/niobium");
        public static final TagKey<Item> RHENIUM_INGOTS = COMMON.itemTag("ingots/rhenium");
        public static final TagKey<Item> SILICON_INGOTS = COMMON.itemTag("ingots/silicon");
        public static final TagKey<Item> SLATESTEEL_INGOTS = COMMON.itemTag("ingots/slatesteel");
        public static final TagKey<Item> TUNGSTEN_SLATESTEEL_INGOTS = COMMON.itemTag("ingots/tungsten_slatesteel");

        // Gems
        public static final TagKey<Item> OLIVINE_GEMS = COMMON.itemTag("gems/olivine");
        public static final TagKey<Item> FLUORITE_GEMS = COMMON.itemTag("gems/fluorite");

        // Nuggets
        public static final TagKey<Item> TITANIUM_NUGGETS = COMMON.itemTag("nuggets/titanium");
        public static final TagKey<Item> SILVER_NUGGETS = COMMON.itemTag("nuggets/silver");
        public static final TagKey<Item> NIOBIUM_NUGGETS = COMMON.itemTag("nuggets/niobium");
        public static final TagKey<Item> SLATESTEEL_NUGGETS = COMMON.itemTag("nuggets/slatesteel");

        // Plates
        public static final TagKey<Item> COPPER_PLATES = COMMON.itemTag("plates/copper");
        public static final TagKey<Item> GOLD_PLATES = COMMON.itemTag("plates/gold");
        public static final TagKey<Item> TITANIUM_PLATES = COMMON.itemTag("plates/titanium");
        public static final TagKey<Item> SILVER_PLATES = COMMON.itemTag("plates/silver");
        public static final TagKey<Item> NIOBIUM_PLATES = COMMON.itemTag("plates/niobium");
        public static final TagKey<Item> RHENIUM_PLATES = COMMON.itemTag("plates/rhenium");
        public static final TagKey<Item> SILICON_PLATES = COMMON.itemTag("plates/silicon");
        public static final TagKey<Item> SLATESTEEL_PLATES = COMMON.itemTag("plates/slatesteel");
        public static final TagKey<Item> TUNGSTEN_SLATESTEEL_PLATES = COMMON.itemTag("plates/tungsten_slatesteel");

        // Dusts
        public static final TagKey<Item> TITANIUM_DUSTS = COMMON.itemTag("dusts/titanium");
        public static final TagKey<Item> SILVER_DUSTS = COMMON.itemTag("dusts/silver");
        public static final TagKey<Item> NIOBIUM_DUSTS = COMMON.itemTag("dusts/niobium");
        public static final TagKey<Item> RHENIUM_DUSTS = COMMON.itemTag("dusts/rhenium");
        public static final TagKey<Item> CARBON_DUSTS = COMMON.itemTag("dusts/carbon");
        public static final TagKey<Item> SODIUM_DUSTS = COMMON.itemTag("dusts/sodium");
        public static final TagKey<Item> SILICON_DUSTS = COMMON.itemTag("dusts/silicon");
        public static final TagKey<Item> PHOSPHORUS_DUSTS = COMMON.itemTag("dusts/phosphorus");
        public static final TagKey<Item> SULFUR_DUSTS = COMMON.itemTag("dusts/sulfur");
        public static final TagKey<Item> SLATESTEEL_DUSTS = COMMON.itemTag("dusts/slatesteel");
        public static final TagKey<Item> TUNGSTEN_SLATESTEEL_DUSTS = COMMON.itemTag("dusts/tungsten_slatesteel");
        public static final TagKey<Item> DEEPSLATE_DUSTS = COMMON.itemTag("dusts/deepslate");
        public static final TagKey<Item> PERIDOTITE_DUSTS = COMMON.itemTag("dusts/peridotite");

        // Ore processing
        public static final TagKey<Item> CRUSHED_ORE_ITEMS = RESOURCES.itemTag("crushed_ores");
        public static final TagKey<Item> WASHED_ORE_ITEMS = RESOURCES.itemTag("washed_ores");
        public static final TagKey<Item> ORE_CHUNK_ITEMS = RESOURCES.itemTag("ore_chunks");
        public static final TagKey<Item> ORE_SOLUTION_ITEMS = RESOURCES.itemTag("ore_solutions");
        public static final TagKey<Item> ORE_CRYSTAL_ITEMS = RESOURCES.itemTag("ore_crystals");

        // Misc common tags
        public static final TagKey<Item> TITANIUM_GEARS = COMMON.itemTag("gears/titanium");
        public static final TagKey<Item> SLATESTEEL_GEARS = COMMON.itemTag("gears/slatesteel");

        // Mod material tags
        public static final TagKey<Item> POLYMERS = RESOURCES.itemTag("polymers");
        public static final TagKey<Item> POLYMER_SHEETS = RESOURCES.itemTag("polymer_sheets");
        public static final TagKey<Item> GREEN_GROUP_DYE_SOURCES = RESOURCES.itemTag("dye_sources/green_group");
        public static final TagKey<Item> PHOSPHORUS_SOURCES = RESOURCES.itemTag("phosphorus_sources");
        public static final TagKey<Item> APPLE_SAPLINGS = RESOURCES.itemTag("apple_saplings");

        // Technical tags
        public static final TagKey<Item> REPAIR_BLACKLIST = RESOURCES.itemTag("repair_blacklist");

        // Equipment tags
        public static final TagKey<Item> EQUIPMENT_ITEMS = RESOURCES.itemTag("equipment");
        public static final TagKey<Item> HANDHELD_EQUIPMENT = RESOURCES.itemTag("equipment/handheld");
        public static final TagKey<Item> ENERGY_UPGRADABLE_EQUIPMENT = RESOURCES.itemTag("equipment/energy_upgradable");

        public static final TagKey<Item> WONDERLAND_ARMOR = RESOURCES.itemTag("wonderland_armor");

        public static final TagKey<Item> TOOL_EQUIPMENT = RESOURCES.itemTag("tools");
        public static final TagKey<Item> MINING_TOOLS = RESOURCES.itemTag("tools/mining");
        public static final TagKey<Item> MODULAR_MINING_TOOLS = RESOURCES.itemTag("tools/modular_mining");

        public static final TagKey<Item> WEAPON_EQUIPMENT = RESOURCES.itemTag("weapons");
        public static final TagKey<Item> ENERGY_PROJECTILE_WEAPONS = RESOURCES.itemTag("weapons/energy_projectile");
        public static final TagKey<Item> MELEE_WEAPONS = RESOURCES.itemTag("weapons/melee");
        public static final TagKey<Item> LIGHTWEIGHT_WEAPONS = RESOURCES.itemTag("weapons/lightweight");
        public static final TagKey<Item> SPECIALIST_WEAPONS = RESOURCES.itemTag("weapons/specialist");
        public static final TagKey<Item> EXPLOSIVE_WEAPONS = RESOURCES.itemTag("weapons/explosive");
        public static final TagKey<Item> HEAVY_WEAPONS = RESOURCES.itemTag("weapons/heavy");

        private static TagKey<Item> copy(TagKey<Block> blockTag)
        {
            return ItemTags.create(blockTag.location());
        }
    }

    public static final class Fluids
    {
        private Fluids() {}

        public static final TagKey<Fluid> HYDROGEN_FLUIDS = COMMON.fluidTag(LTXIIdentifiers.ID_HYDROGEN);
        public static final TagKey<Fluid> OXYGEN_FLUIDS = COMMON.fluidTag(LTXIIdentifiers.ID_OXYGEN);
        public static final TagKey<Fluid> SULFURIC_ACIDS = COMMON.fluidTag(LTXIIdentifiers.ID_SULFURIC_ACID);
    }

    public static final class EntityTypes
    {
        private EntityTypes() {}

        public static final TagKey<EntityType<?>> INVALID_TARGETS = tag("targets/invalid");
        public static final TagKey<EntityType<?>> MEDIUM_THREAT_TARGETS = tag("targets/medium_threat");
        public static final TagKey<EntityType<?>> HIGH_THREAT_TARGETS = tag("targets/high_threat");
        public static final TagKey<EntityType<?>> FLYING_TARGETS = tag("targets/flying");
        public static final TagKey<EntityType<?>> AQUATIC_TARGETS = tag("targets/aquatic");

        public static final TagKey<EntityType<?>> WEAK_TO_FLAME = tag("weak_to_flame");
        public static final TagKey<EntityType<?>> WEAK_TO_CRYO = tag("weak_to_cryo");
        public static final TagKey<EntityType<?>> WEAK_TO_ELECTRIC = tag("weak_to_electric");

        private static TagKey<EntityType<?>> tag(String name)
        {
            return RESOURCES.entityTypeTag(name);
        }
    }

    public static final class BlockEntities
    {
        private BlockEntities() {}

        public static final TagKey<BlockEntityType<?>> DIGITAL_COOKERS = tag("digital_cookers");
        public static final TagKey<BlockEntityType<?>> STANDARD_UPGRADABLE_MACHINES = tag("upgradable/standard");
        public static final TagKey<BlockEntityType<?>> STANDARD_PARALLEL_UPGRADABLE = tag("upgradable/standard_parallel");
        public static final TagKey<BlockEntityType<?>> TURRETS = tag("turrets");

        private static TagKey<BlockEntityType<?>> tag(String name)
        {
            return RESOURCES.blockEntityTag(name);
        }
    }

    public static final class Upgrades
    {
        private Upgrades() {}

        public static final TagKey<Upgrade> MINING_DROPS_MODIFIERS = tag("mining_drops_modifiers");
        public static final TagKey<Upgrade> RELOAD_SOURCE_MODIFIERS = tag("reload_source_modifiers");
        public static final TagKey<Upgrade> TARGET_PREDICATES = tag("target_predicates");

        public static final TagKey<Upgrade> MACHINE_TIER = tag("machine_tier");
        public static final TagKey<Upgrade> PARALLEL_OPS_UPGRADES = tag("parallel_ops");
        public static final TagKey<Upgrade> MINING_FOCUS_GROUPS = tag("mining_focus_groups");

        private static TagKey<Upgrade> tag(String name)
        {
            return RESOURCES.tagKey(LTXIRegistries.Keys.UPGRADES, name);
        }
    }

    public static final class RecipeModes
    {
        private RecipeModes() { }

        public static final TagKey<RecipeMode> DEFAULT_GRINDING = defaultModeTag(LTXIIdentifiers.ID_GRINDING_RECIPE);
        public static final TagKey<RecipeMode> DEFAULT_PRESSING = defaultModeTag(LTXIIdentifiers.ID_PRESSING_RECIPE);
        public static final TagKey<RecipeMode> DEFAULT_ARC_SMELTING = defaultModeTag(LTXIIdentifiers.ID_ARC_SMELTING_RECIPE);
        public static final TagKey<RecipeMode> DEFAULT_ELECTRO_CENTRIFUGING = defaultModeTag(LTXIIdentifiers.ID_ELECTRO_CENTRIFUGING_RECIPE);
        public static final TagKey<RecipeMode> DEFAULT_MIXING = defaultModeTag(LTXIIdentifiers.ID_MIXING_RECIPE);
        public static final TagKey<RecipeMode> DEFAULT_ENERGIZING = defaultModeTag(LTXIIdentifiers.ID_ENERGIZING_RECIPE);
        public static final TagKey<RecipeMode> DEFAULT_CHEMICAL_REACTING = defaultModeTag(LTXIIdentifiers.ID_CHEMICAL_REACTING);
        public static final TagKey<RecipeMode> DEFAULT_AIR_SCRUBBING = defaultModeTag(LTXIIdentifiers.ID_AIR_SCRUBBING_RECIPE);
        public static final TagKey<RecipeMode> DEFAULT_GARDEN_SIMULATING = defaultModeTag(LTXIIdentifiers.ID_GARDEN_SIMULATING_RECIPE);

        private static TagKey<RecipeMode> defaultModeTag(String recipeTypeId)
        {
            return RESOURCES.tagKey(LTXIRegistries.Keys.RECIPE_MODES, "default/" + recipeTypeId);
        }
    }

    public static final class GameEvents
    {
        private GameEvents() {}

        public static final TagKey<GameEvent> WEAPON_VIBRATIONS = tag("weapon_vibrations");
        public static final TagKey<GameEvent> TOOL_VIBRATIONS = tag("tool_vibrations");

        private static TagKey<GameEvent> tag(String name)
        {
            return RESOURCES.tagKey(Registries.GAME_EVENT, name);
        }
    }

    public static final class DamageTypes
    {
        private DamageTypes() {}

        public static final TagKey<DamageType> WEAPONS_OR_GADGETS = tag("wepaon_or_gadget");
        public static final TagKey<DamageType> TURRETS = tag("turrets");

        public static final TagKey<DamageType> BYPASS_SURVIVAL_DEFENSES = tag("bypass_survival_defenses");
        public static final TagKey<DamageType> IS_ELECTRIC = tag("is_electric");

        private static TagKey<DamageType> tag(String name)
        {
            return RESOURCES.tagKey(Registries.DAMAGE_TYPE, name);
        }
    }

    public static final class MobEffects
    {
        private MobEffects() {}

        public static final TagKey<MobEffect> VISION_DEBUFF = tag("vision_debuff");
        public static final TagKey<MobEffect> MOVEMENT_DEBUFF = tag("movement_debuff");

        private static TagKey<MobEffect> tag(String name)
        {
            return RESOURCES.tagKey(Registries.MOB_EFFECT, name);
        }
    }
}