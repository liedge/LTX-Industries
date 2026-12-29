package liedge.ltxindustries.data.generation;

import liedge.limacore.data.generation.LimaLanguageProvider;
import liedge.limacore.lib.ModResources;
import liedge.ltxindustries.LTXITags;
import liedge.ltxindustries.LTXIndustries;
import liedge.ltxindustries.block.NeonLightColor;
import liedge.ltxindustries.blockentity.base.ResourceType;
import liedge.ltxindustries.client.LTXIKeyMappings;
import liedge.ltxindustries.data.LightColors;
import liedge.ltxindustries.integration.jade.LTXIJadePlugin;
import liedge.ltxindustries.item.tool.ToolSpeed;
import liedge.ltxindustries.item.weapon.HanabiItem;
import liedge.ltxindustries.item.weapon.WeaponItem;
import liedge.ltxindustries.lib.BuiltInOres;
import liedge.ltxindustries.lib.upgrades.Upgrade;
import liedge.ltxindustries.lib.upgrades.UpgradeBuilder;
import liedge.ltxindustries.lib.upgrades.effect.MiningWeight;
import liedge.ltxindustries.lib.weapons.GrenadeType;
import liedge.ltxindustries.lib.weapons.WeaponReloadSource;
import liedge.ltxindustries.recipe.RecipeMode;
import liedge.ltxindustries.registry.bootstrap.LTXIDamageTypes;
import liedge.ltxindustries.registry.bootstrap.LTXIEnchantments;
import liedge.ltxindustries.registry.bootstrap.LTXIRecipeModes;
import liedge.ltxindustries.registry.bootstrap.LTXIUpgrades;
import liedge.ltxindustries.registry.game.*;
import liedge.ltxindustries.util.LTXITooltipUtil;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import net.neoforged.neoforge.registries.DeferredItem;

import static liedge.ltxindustries.client.LTXILangKeys.*;
import static liedge.ltxindustries.registry.game.LTXICreativeTabs.MAIN_TAB;
import static liedge.ltxindustries.registry.game.LTXICreativeTabs.UPGRADE_MODULES_TAB;
import static liedge.ltxindustries.registry.game.LTXIItems.*;
import static liedge.ltxindustries.registry.game.LTXIRecipeTypes.*;
import static liedge.ltxindustries.registry.game.LTXISounds.*;

class LanguageGen extends LimaLanguageProvider
{
    LanguageGen(PackOutput output)
    {
        super(output, LTXIndustries.RESOURCES);
    }

    @Override
    protected void addTranslations()
    {
        // Attributes
        add(LTXIAttributes.SHIELD_CAPACITY.get().getDescriptionId(), "Passive Bubble Shield");

        //#region Blocks
        addBlock(LTXIBlocks.TITANIUM_ORE, "Titanium Ore");
        addBlock(LTXIBlocks.DEEPSLATE_TITANIUM_ORE, "Deepslate Titanium Ore");
        addBlock(LTXIBlocks.SILVER_ORE, "Silver Ore");
        addBlock(LTXIBlocks.DEEPSLATE_SILVER_ORE, "Deepslate Silver Ore");
        addBlock(LTXIBlocks.NIOBIUM_ORE, "Niobium Ore");
        addBlock(LTXIBlocks.RAW_TITANIUM_BLOCK, "Block of Raw Titanium");
        addBlock(LTXIBlocks.RAW_SILVER_BLOCK, "Block of Raw Silver");
        addBlock(LTXIBlocks.RAW_NIOBIUM_BLOCK, "Block of Raw Niobium");
        addBlock(LTXIBlocks.RAW_TITANIUM_CLUSTER, "Raw Titanium Cluster");
        addBlock(LTXIBlocks.RAW_SILVER_CLUSTER, "Raw Silver Cluster");
        addBlock(LTXIBlocks.RAW_NIOBIUM_CLUSTER, "Raw Niobium Cluster");
        addBlock(LTXIBlocks.TITANIUM_BLOCK, "Block of Titanium");
        addBlock(LTXIBlocks.SILVER_BLOCK, "Block of Silver");
        addBlock(LTXIBlocks.NIOBIUM_BLOCK, "Block of Niobium");
        addBlock(LTXIBlocks.SLATESTEEL_BLOCK, "Block of Slatesteel");
        addBlock(LTXIBlocks.PERIDOTITE, "Peridotite");
        addBlock(LTXIBlocks.PERIDOTITE_STAIRS, "Peridotite Stairs");
        addBlock(LTXIBlocks.PERIDOTITE_SLAB, "Peridotite Slab");
        addBlock(LTXIBlocks.PERIDOTITE_WALL, "Peridotite Wall");
        addBlock(LTXIBlocks.POLISHED_PERIDOTITE, "Polished Peridotite");
        addBlock(LTXIBlocks.POLISHED_PERIDOTITE_STAIRS, "Polished Peridotite Stairs");
        addBlock(LTXIBlocks.POLISHED_PERIDOTITE_SLAB, "Polished Peridotite Slab");
        addBlock(LTXIBlocks.POLISHED_PERIDOTITE_WALL, "Polished Peridotite Wall");

        LTXIBlocks.NEON_LIGHTS.forEach((color, holder) ->
        {
            String name = color == NeonLightColor.LTX_LIME ? "LTXI Lime" : localizeSimpleName(color.toString());
            name += " Neon Light";
            addBlock(holder, name);
        });
        addBlock(LTXIBlocks.TITANIUM_PANEL, "Titanium Panel");
        addBlock(LTXIBlocks.SMOOTH_TITANIUM_PANEL, "Smooth Titanium Panel");
        addBlock(LTXIBlocks.TILED_TITANIUM_PANEL, "Tiled Titanium Panel");
        addBlock(LTXIBlocks.TITANIUM_GLASS, "Titanium Glass");
        addBlock(LTXIBlocks.GLACIA_GLASS, italicName("%s Glass", "Glacia"));
        addBlock(LTXIBlocks.SLATESTEEL_PANEL, "Slatesteel Panel");
        addBlock(LTXIBlocks.SMOOTH_SLATESTEEL_PANEL, "Smooth Slatesteel Panel");
        addBlock(LTXIBlocks.TILED_SLATESTEEL_PANEL, "Tiled Slatesteel Panel");

        addBlock(LTXIBlocks.SPARK_FRUIT, "Spark Fruit");
        addBlock(LTXIBlocks.BILEVINE, "Bilevine");
        addBlock(LTXIBlocks.BILEVINE_PLANT, "Bilevine");
        addBlock(LTXIBlocks.GLOOM_SHROOM, "Gloom Shroom");

        addBlock(LTXIBlocks.ENERGY_CELL_ARRAY, "Energy Cell Array");
        addBlock(LTXIBlocks.INFINITE_ENERGY_CELL_ARRAY, "Energy Cell Array (∞)");
        addBlock(LTXIBlocks.PORTABLE_TANK, "Portable Tank");
        addBlock(LTXIBlocks.INFINITE_WATER_TANK, "Bathyal Water Tank");
        addBlock(LTXIBlocks.INFINITE_LAVA_TANK, "Infernal Lava Tank");
        addBlock(LTXIBlocks.DIGITAL_FURNACE, "Pyro/6U Furnace");
        addBlock(LTXIBlocks.DIGITAL_SMOKER, "Pyro/6U Smoker");
        addBlock(LTXIBlocks.DIGITAL_BLAST_FURNACE, "Pyro/6U Blast Furnace");
        addBlock(LTXIBlocks.GRINDER, "Grinder");
        addBlock(LTXIBlocks.MATERIAL_PRESS, "Material Press");
        addBlock(LTXIBlocks.ARC_FURNACE, "Arc Furnace");
        addBlock(LTXIBlocks.HYDROSIEVE, "HydroSieve");
        addBlock(LTXIBlocks.ELECTROCENTRIFUGE, "ElectroCentrifuge");
        addBlock(LTXIBlocks.MIXER, "Mixer");
        addBlock(LTXIBlocks.VOLTAIC_INJECTOR, "Voltaic Injector");
        addBlock(LTXIBlocks.CHEM_LAB, "Chem Lab");
        addBlock(LTXIBlocks.ASSEMBLER, "Assembler");
        addBlock(LTXIBlocks.GEO_SYNTHESIZER, "Geo Synthesizer");
        addBlock(LTXIBlocks.FABRICATOR, "Fabricator");
        addBlock(LTXIBlocks.AUTO_FABRICATOR, "Auto Fabricator");
        addBlock(LTXIBlocks.UPGRADE_STATION, "Upgrade Station");
        addBlock(LTXIBlocks.ATMOSPHERIC_SCRUBBER, "Atmospheric Scrubber");
        addBlock(LTXIBlocks.DIGITAL_GARDEN, "Bio/ARU Garden");
        addBlock(LTXIBlocks.ELECTROKINETIC_MINER, "Electrokinetic Excavation Unit");

        addBlock(LTXIBlocks.PORTABLE_GENERATOR, "Portable Generator");
        addBlock(LTXIBlocks.SOLAR_PANEL, "Solar Panel");
        addBlock(LTXIBlocks.GAS_TURBINE, "Gas Turbine");

        addBlock(LTXIBlocks.REPAIR_STATION, "Repair Station");

        addBlock(LTXIBlocks.ARC_TURRET, italicName("%s A/DS Turret", "Ionos"));
        addBlock(LTXIBlocks.ROCKET_TURRET, italicName("%s A/DS Turret", "Atmos"));
        addBlock(LTXIBlocks.RAILGUN_TURRET, italicName("%s A/DS Turret", "Noctis"));

        addBlock(LTXIBlocks.GLOWSTICK, "Glowstick");
        //#endregion

        // Fluids
        fluidType(LTXIFluids.HYDROGEN_TYPE, "Hydrogen");
        fluidType(LTXIFluids.NITROGEN_TYPE, "Nitrogen");
        fluidType(LTXIFluids.OXYGEN_TYPE, "Oxygen");
        fluidType(LTXIFluids.CHLORINE_TYPE, "Chlorine");
        fluidType(LTXIFluids.ARGON_TYPE, "Argon");
        fluidType(LTXIFluids.METHANE_TYPE, "Methane");
        fluidType(LTXIFluids.SULPHURINE_TYPE, "Sulphurine");
        fluidType(LTXIFluids.SEA_WATER_TYPE, "Sea Water");
        fluidType(LTXIFluids.AMMONIA_TYPE, "Ammonia");
        fluidType(LTXIFluids.HYDROCHLORIC_ACID_TYPE, "Hydrochloric Acid");
        fluidType(LTXIFluids.SULFURIC_ACID_TYPE, "Sulfuric Acid");
        fluidType(LTXIFluids.HYDROFLUORIC_ACID_TYPE, "Hydrofluoric Acid");
        fluidType(LTXIFluids.SILICONE_OIL_TYPE, "Silicone Oil");

        //#region Items
        addItem(RAW_TITANIUM, "Raw Titanium");
        addItem(RAW_SILVER, "Raw Silver");
        addItem(RAW_OLIVINE, "Raw Olivine");
        addItem(RAW_FLUORITE, "Raw Fluorite");
        addItem(RAW_NIOBIUM, "Raw Niobium");
        addItem(RAW_TUNGSTITE, "Raw Tungstite");
        addItem(RAW_RHENIITE, "Raw Rheniite");

        addItem(TITANIUM_INGOT, "Titanium Ingot");
        addItem(SILVER_INGOT, "Silver Ingot");
        addItem(NIOBIUM_INGOT, "Niobium Ingot");
        addItem(RHENIUM_INGOT, "Rhenium Ingot");
        addItem(SILICON_INGOT, "Silicon Ingot");
        addItem(SLATESTEEL_INGOT, "Slatesteel Ingot");
        addItem(TUNGSTEN_SLATESTEEL_INGOT, "Tungsten-Plated Slatesteel");
        addItem(POLYMER, "Polymer Bar");
        addItem(FLUOROPOLYMER, "Fluoropolymer Bar");
        addItem(SILICONE_RUBBER, "Silicone Rubber");

        addItem(OLIVINE, "Olivine");
        addItem(FLUORITE, "Fluorite");
        addItem(PYROXENE, "Pyroxene");

        addItem(TITANIUM_NUGGET, "Titanium Nugget");
        addItem(SILVER_NUGGET, "Silver Nugget");
        addItem(NIOBIUM_NUGGET, "Niobium Nugget");

        addItem(TITANIUM_DUST, "Titanium Dust");
        addItem(SILVER_DUST, "Silver Dust");
        addItem(NIOBIUM_DUST, "Niobium Dust");
        addItem(RHENIUM_DUST, "Rhenium Dust");
        addItem(CARBON_DUST, "Carbon Dust");
        addItem(SODIUM_DUST, "Sodium Dust");
        addItem(SILICON_DUST, "Silicon Dust");
        addItem(PHOSPHORUS_DUST, "Phosphorus Dust");
        addItem(SULFUR_DUST, "Sulfur Dust");
        addItem(SLATESTEEL_DUST, "Slatesteel Dust");
        addItem(TUNGSTEN_SLATESTEEL_DUST, "Tungsten-Plated Slatesteel Dust");
        addItem(DEEPSLATE_DUST, "Deepslate Dust");
        addItem(PERIDOTITE_DUST, "Peridotite Dust");
        addItem(RESINOUS_BIOMASS, "Resinous Biomass");
        simpleLoreItem(ACIDIC_BIOMASS, "Acidic Biomass", "Obsolete. Grind Vitriol Berries directly to Sulfuric Acid");

        addItem(VITRIOL_BERRIES, "Vitriol Berries");
        addItem(HYDROGEN_BUCKET, "Hydrogen Bucket");
        addItem(NITROGEN_BUCKET, "Nitrogen Bucket");
        addItem(OXYGEN_BUCKET, "Oxygen Bucket");
        addItem(CHLORINE_BUCKET, "Chlorine Bucket");
        addItem(ARGON_BUCKET, "Argon Bucket");
        addItem(METHANE_BUCKET, "Methane Bucket");
        addItem(SULPHURINE_BUCKET, "Sulphurine Bucket");
        addItem(SEA_WATER_BUCKET, "Sea Water Bucket");
        addItem(AMMONIA_BUCKET, "Ammonia Bucket");
        addItem(HYDROCHLORIC_ACID_BUCKET, "Hydrochloric Acid Bucket");
        addItem(SULFURIC_ACID_BUCKET, "Sulfuric Acid Bucket");
        addItem(HYDROFLUORIC_ACID_BUCKET, "Hydrofluoric Acid Bucket");
        addItem(SILICONE_OIL_BUCKET, "Silicone Oil Bucket");
        addItem(LTX_LIME_PIGMENT, "LTXI Lime Pigment");
        addItem(ENERGY_BLUE_PIGMENT, "Energy Blue Pigment");
        addItem(ELECTRIC_CHARTREUSE_PIGMENT, "Electric Chartreuse Pigment");
        addItem(CORROSIVE_GREEN_PIGMENT, "Corrosive Green Pigment");
        addItem(GLOOM_BLUE_PIGMENT, "Gloom Blue Pigment");
        addItem(CORROSIVE_WEAPON_CHEMICAL, "Weapons-Grade Corrosive");
        addItem(CHORUS_CHEMICAL, "Chorus Extract");
        addItem(SCULK_CHEMICAL, "Echo Serum");
        addItem(GLOOM_WEAPON_CHEMICAL, "Weapons-Grade Gloom Serum");
        addItem(TUNGSTEN_TRIOXIDE, "Tungsten Trioxide");
        addItem(RHENIUM_7_OXIDE, "Rhenium(VII) Oxide");
        addItem(AMMONIUM_PERRHENATE, "Ammonium Perrhenate");
        addItem(SLATESTEEL_NUGGET, "Slatesteel Nugget");
        addItem(TITANIUM_GEAR, "Titanium Gear");
        addItem(SLATESTEEL_GEAR, "Slatesteel Gear");
        addItem(COPPER_PLATE, "Copper Plate");
        addItem(GOLD_PLATE, "Gold Plate");
        addItem(TITANIUM_PLATE, "Titanium Plate");
        addItem(SILVER_PLATE, "Silver Plate");
        addItem(NIOBIUM_PLATE, "Niobium Plate");
        addItem(RHENIUM_PLATE, "Rhenium Plate");
        addItem(SILICON_PLATE, "Silicon Plate");
        addItem(SLATESTEEL_PLATE, "Slatesteel Plate");
        addItem(TUNGSTEN_SLATESTEEL_PLATE, "Tungsten-Plated Slatesteel Plate");
        addItem(POLYMER_SHEET, "Polymer Sheet");
        addItem(FLUOROPOLYMER_SHEET, "Fluoropolymer Sheet");
        addItem(MACHINE_HOUSING, "Machine Housing");
        addItem(SMALL_VOLTAIC_CELL, "Basic Voltaic Cell");
        addItem(MEDIUM_VOLTAIC_CELL, "Voltaic Cell");
        addItem(LARGE_VOLTAIC_CELL, "High-Energy Voltaic Cell");
        addItem(CIRCUIT_BOARD, "Circuit Board");
        addItem(ELITE_CIRCUIT_BOARD, "Elite Circuit Board");
        addItem(LOGIC_CORE, "Logic Core");
        addItem(NANO_LOGIC_CORE, "Nano Logic Core");
        simpleLoreItem(T1_CIRCUIT, "Basic Circuit", "First tier circuit. Sufficient energy and data throughput for most entry-level applications.");
        simpleLoreItem(T2_CIRCUIT, "Enhanced Circuit", "Second tier circuit. Improved energy and data efficiency from higher quality conductors.");
        simpleLoreItem(T3_CIRCUIT, "Precision Circuit", "Third tier circuit. Highest performance on conventional materials. Handles all standard engineering and industrial applications.");
        simpleLoreItem(T4_CIRCUIT, "Nano-Core Processor", "Fourth tier circuit. Exotic crystal-metal nanoarchitecture packed into a small form factor. Near unmatched power delivery and data processing.");
        simpleLoreItem(T5_CIRCUIT, "Real Virtuality Processor", "Fifth and final tier circuit. Can create digital microverses where its calculations don't break the laws of physics. Don't question it.");
        simpleLoreItem(OPTICAL_TECH_PART, "Optical Module", "Multi purpose lens with an onboard visual data processor. Useful for target processing and visual aids.");
        simpleLoreItem(LASER_TECH_PART, "Olivine Laser Engine", "Focuses large amounts of energy through an olivine refracting crystal. Capable of producing high power lasers or crystallizing light.");
        simpleLoreItem(IMPULSE_TECH_PART, "Impulse Driver Module", "Hydrogen-fueled device that generates powerful yet precise shock waves. Optimal for propulsion and explosive systems.");

        for (BuiltInOres ore : BuiltInOres.values())
        {
            String localizedName = switch (ore)
            {
                case LAPIS -> "Lapis Lazuli";
                case QUARTZ -> "Nether Quartz";
                default -> localizeSimpleName(ore);
            };

            addItem(CRUSHED_ORES.get(ore), "Crushed " + localizedName + " Ore");
            addItem(WASHED_ORES.get(ore), "Washed " + localizedName + " Ore");
            addItem(ORE_CHUNKS.get(ore), localizedName + " Ore Chunk");
            addItem(ORE_SOLUTIONS.get(ore), localizedName + " Ore Solution");
            addItem(ORE_CRYSTALS.get(ore), localizedName + " Ore Crystal");
        }

        addItem(GUIDE_TABLET, "Guide Tablet");
        addItem(EPSILON_DRILL, "ε-Series Drill");
        addItem(EPSILON_SWORD, "ε-Series Sword");
        addItem(EPSILON_SHOVEL, "ε-Series Shovel");
        addItem(EPSILON_AXE, "ε-Series Axe");
        addItem(EPSILON_HOE, "ε-Series Hoe");
        addItem(EPSILON_SHEARS, "ε-Series Shears");
        addItem(EPSILON_BRUSH, "ε-Series Brush");
        addItem(EPSILON_FISHING_ROD, "ε-Series Fishing Rod");
        addItem(EPSILON_LIGHTER, "ε-Series Lighter");
        addItem(EPSILON_WRENCH, "ε-Series Wrench");
        addItem(WONDERLAND_HEAD, italicName("%s AL/1C Seg.H", "Wonderland"));
        addItem(WONDERLAND_BODY, italicName("%s AL/1C Seg.B", "Wonderland"));
        addItem(WONDERLAND_LEGS, italicName("%s AL/1C Seg.L", "Wonderland"));
        addItem(WONDERLAND_FEET, italicName("%s AL/1C Seg.F", "Wonderland"));

        addItem(EMPTY_UPGRADE_MODULE, "Empty Upgrade Module");
        simpleLoreItem(EMPTY_FABRICATION_BLUEPRINT, "Empty Fabrication Blueprint", "Encode a Fabrication recipe in a Fabricator.");
        addItem(FABRICATION_BLUEPRINT, "Fabrication Blueprint");
        addItem(ITEMS_IO_CONFIG_CARD, "Items IO Config Card");
        addItem(ENERGY_IO_CONFIG_CARD, "Energy IO Config Card");
        addItem(FLUIDS_IO_CONFIG_CARD, "Fluids IO Config Card");

        addItem(WAYFINDER, italicName("%s 05/ID", "Wayfinder"));
        addItem(SERENITY, italicName("%s 11/PX", "Serenity"));
        addItem(MIRAGE, italicName("%s 13/CX", "Mirage"));
        addItem(AURORA, italicName("%s 21/SG", "Aurora"));
        addItem(HANABI, italicName("%s 33/GL", "Hanabi"));
        addItem(STARGAZER, italicName("%s 37/LF", "Stargazer"));
        addItem(DAYBREAK, italicName("%s 41/RL", "Daybreak"));
        addItem(NOVA, italicName("%s 77/HX", "Nova"));
        //#endregion

        //#region Universal upgrades
        upgrade(LTXIUpgrades.ALL_ENTITIES_TARGETING, "Engagement Protocol: Extermination", "Permits engagement of any living target. Not necessary on weaponry.");
        upgrade(LTXIUpgrades.NEUTRAL_ENEMY_TARGETING, "Engagement Protocol: Preemption", "Restricts engagement to neutral enemies and hostile targets.");
        upgrade(LTXIUpgrades.HOSTILE_TARGETING, "Engagement Protocol: Rectification", "Restricts engagement to actively hostile targets.");

        upgrade(LTXIUpgrades.NO_ANGER_ATTACKS, "Biometric Obfuscation", "Traceable identity masking tech derived from ephemeral materials. May not confuse a more discerning target.");
        upgradeTooltip(LTXIUpgrades.NO_ANGER_ATTACKS, 0, "No anger on user/machine attacks");
        upgrade(LTXIUpgrades.MOB_DROPS_CAPTURE, "Combat Subspace Link", "Establishes a matter warp link capable of intercepting loot from defeated targets. Regrettably, cannot collect experience.");
        //#endregion

        //#region Equipment upgrades
        add(TOOL_DEFAULT_UPGRADE_TITLE, "ε Core Systems");
        upgradeDescOnly(LTXIUpgrades.EPSILON_SHOVEL_DEFAULT, "Standard issue operating system. Tool energy cutter preserves topographical integrity.");
        upgradeDescOnly(LTXIUpgrades.EPSILON_WRENCH_DEFAULT, "Standard issue operating system. Enables lossless dismantling and retrieval of machines.");
        upgradeDescOnly(LTXIUpgrades.EPSILON_SHEARS_DEFAULT, "Standard issue operating system. Calibrated for increased base yield of certain flora.");
        upgradeDescOnly(LTXIUpgrades.EPSILON_MELEE_DEFAULT, "Standard issue operating system. Tool energy blade is optimized for efficient severing and disintegration of organic matter.");
        upgradeTooltip(LTXIUpgrades.EPSILON_MELEE_DEFAULT, 0, "%s bonus damage against unarmored targets");
        upgrade(LTXIUpgrades.SERENITY_DEFAULT, "Serenity Intrinsics", "Serenity's small lightfrags zip right through targets without a trace.");
        upgradeTooltip(LTXIUpgrades.SERENITY_DEFAULT, 0, "No anger and knockback on damage");
        upgradeTooltip(LTXIUpgrades.SERENITY_DEFAULT, 1, "No sculk vibrations from firing weapon");
        upgrade(LTXIUpgrades.MIRAGE_DEFAULT, "Mirage Intrinsics", "Mirage's lightfrags pierce without physical impulse for efficient damage output levels.");
        upgradeTooltip(LTXIUpgrades.MIRAGE_DEFAULT, 0, "No knockback on damage");
        upgrade(LTXIUpgrades.AURORA_DEFAULT, "Aurora Intrinsics", "Aurora's combat precepts, specialized in fast assault and scout operations.");
        upgrade(LTXIUpgrades.STARGAZER_DEFAULT, "Stargazer Intrinsics", "Stargazer's systems are calibrated for precise long-range engagements.");
        upgradeTooltip(LTXIUpgrades.STARGAZER_DEFAULT, 0, "%s bonus damage per meter after %sm (%s max bonus)");
        upgradeTooltip(LTXIUpgrades.STARGAZER_DEFAULT, 1, "%s bonus damage when standing still and sneaking");
        upgrade(LTXIUpgrades.NOVA_DEFAULT, "Nova Intrinsics", "Nova's lightfrags may or may not violently deconstruct targets at the atomic level.");
        upgrade(LTXIUpgrades.HEAD_DEFAULT, "AL/1C [H] Unit", "Neural processor core of the AL/1C bodysuit.");
        upgradeTooltip(LTXIUpgrades.HEAD_DEFAULT, 0, "Blocks vision debuff effects (%s)");
        upgrade(LTXIUpgrades.BODY_DEFAULT, "AL/1C [B] Unit", "Vital function management system of the AL/1C bodysuit.");
        upgradeTooltip(LTXIUpgrades.BODY_DEFAULT, 0, "Immunity to fire damage");
        upgrade(LTXIUpgrades.LEGS_DEFAULT, "AL/1C [L] Unit", "Primary locomotion systems of the AL/1C bodysuit.");
        upgradeTooltip(LTXIUpgrades.LEGS_DEFAULT, 0, "Blocks movement debuff effects (%s)");
        upgrade(LTXIUpgrades.FEET_DEFAULT, "AL/1C [F] Unit", "Bipedal stabilization systems of the AL/1C bodysuit.");
        upgradeTooltip(LTXIUpgrades.FEET_DEFAULT, 0, "Immunity to hot floor damage.");

        upgrade(LTXIUpgrades.EQUIPMENT_ENERGY_UPGRADE, "Augmented Equipment Battery", "Maximize your equipment's field uptime with this upgraded battery.");
        upgrade(LTXIUpgrades.EQUIPMENT_ANTI_VIBRATION, "Resonance-Tuned Lining", "Hybrid sound-dampening silicone lining that can conceal ordinary tool and weaponry signatures.");
        upgradeTooltip(LTXIUpgrades.EQUIPMENT_ANTI_VIBRATION, 0, "No sculk vibrations from standard tool use");
        upgradeTooltip(LTXIUpgrades.EQUIPMENT_ANTI_VIBRATION, 1, "No sculk vibrations from firing weapon & projectile impacts");

        upgrade(LTXIUpgrades.EPSILON_FISHING_LURE, "ε Anglers' Kit", "Upgraded lure for the ε-Series fishing rod. Attracts more valuable aquatic specimens faster than regular bait.");
        upgrade(LTXIUpgrades.EPSILON_OMNI_DRILL, "ε Cutter Rev.000", "Restored prototype ε mining tech with bypassed safeties. Makes modular mining tools effective against all material types.");
        upgrade(LTXIUpgrades.TREE_VEIN_MINE, "Lumber Felling Unit", "Automatic harvesting algorithm for the ε-Series Axe's energy cutter. May cause localized deforestation.");
        upgradeTooltip(LTXIUpgrades.TREE_VEIN_MINE, 0, "Vein-mines trees, up to 256 logs. Does not use energy actions for additional blocks.");
        upgrade(LTXIUpgrades.ORE_VEIN_MINE, "Prospector Nanites", "A energy-saving mineral trace unit for the ε-Series Drill.");
        upgradeTooltip(LTXIUpgrades.ORE_VEIN_MINE, 0, "Vein-mines up to 64 ores using %s per additional block broken.");
        upgrade(LTXIUpgrades.EQUIPMENT_BLOCK_DROPS_CAPTURE, "Mining Subspace Link", "Establishes a matter warp link capable of intercepting material harvesting products.");

        upgrade(LTXIUpgrades.INFINITE_AMMO, "//ERR~MAG-Z!!-NE//∞", "Ignore the laws of physics with this never-ending ammo source. Try not to cause a mass extinction event.");
        upgrade(LTXIUpgrades.HANABI_SPEED_BOOST, "Hanabi Launch Boost", "Increases the velocity of the Hanabi grenades.");

        upgrade(LTXIUpgrades.PASSIVE_NIGHT_VISION, "NV Visor", "AL/1C optics modified to work in low light environments.");
        upgrade(LTXIUpgrades.ARMOR_PASSIVE_SHIELD, "Bubble Projection Unit", "Upgrades AL/1C with auto-recharging Bubble Shield engines. Can be installed on all pieces.");
        upgrade(LTXIUpgrades.ARMOR_DEFENSE, "Active Protection Unit", "Upgrades AL/1C's shell with an energy-powered impact and trauma attenuation system.");
        upgradeTooltip(LTXIUpgrades.ARMOR_DEFENSE, 0, "%s non-void damage reduction (%s)");
        upgrade(LTXIUpgrades.HEAD_EXPERIENCE_CAPTURE, "Neural Training Link", "AL/1C's neural processor can parse combat experience in real-time without user input.");
        upgrade(LTXIUpgrades.BREATHING_UNIT, "Atmospheric Regulator", "Allows indefinite operation underwater for the user.");
        upgrade(LTXIUpgrades.PHANTOM_BLOCKER, "Nocturnal Signature Scrambler", "Special issue radar expansion for the Wonderland head. Detects and intercepts Phantom spawns in real time.");
        upgrade(LTXIUpgrades.ARMOR_ANTI_VIBRATION, "AL/1C Echo Engine", "An experimental acoustic dampening module made possible by the para-causal properties of Echo Serum and AL/1C's highly polymorphic systems.");
        upgradeTooltip(LTXIUpgrades.ARMOR_ANTI_VIBRATION, 0, "Suppresses all of user's sculk vibrations");
        upgrade(LTXIUpgrades.PASSIVE_SATURATION, "Metabolic Synthesizer", "Injects a stable mix of nutrients required for healthy function.");
        upgrade(LTXIUpgrades.CREATIVE_FLIGHT, "Fantasia Rulebook", italicName("One of the %s project's most successful experiments. Allows the user to exist outside the laws of gravity.", "Wonderland"));

        upgrade(LTXIUpgrades.SILK_TOUCH_ENCHANTMENT, "Stabilized Harvest Matrix", "Calibrated to extract intact samples from the terrain.");
        upgrade(LTXIUpgrades.FORTUNE_ENCHANTMENT, "Overclocked Harvest Matrix", "Calibrated to extract superior quantities of valuable resources.");
        upgrade(LTXIUpgrades.LOOTING_ENCHANTMENT, "Combat Yield Protocol", "Calibrated to maximize structural integrity of salvageable biomaterials.");
        upgrade(LTXIUpgrades.RAZOR_ENCHANTMENT, "Severance Algorithm", "Weapon systems may occasionally collect anatomical curiosities.");

        upgrade(LTXIUpgrades.FLAME_GRENADE_CORE, "Flame Shells", "Shells are loaded with a long-burning fuel that leaves a lingering blaze.");
        upgrade(LTXIUpgrades.CRYO_GRENADE_CORE, "Cryo Shells", "Shells contain a strong cryogenic compound that can immobilize targets in a large area.");
        upgrade(LTXIUpgrades.ELECTRIC_GRENADE_CORE, "Electric Shells", "Shells are loaded with an electrolytic compound that creates a burst of electric discharge on impact.");
        upgrade(LTXIUpgrades.ACID_GRENADE_CORE, "Acid Shells", "Shells contain a highly corrosive sludge that deal significantly higher damage at the expense of range.");
        upgrade(LTXIUpgrades.GLOOM_GAS_GRENADE_CORE, "Gloom Gas Shells", "Shells unleash a debilitating cloud of Gloom Shroom spores on impact.");
        upgrade(LTXIUpgrades.OMNI_GRENADE_CORE, "ARCOIRIS Engine", "The original project ARCOIRIS engine for the Hanabi.");
        //#endregion

        //#region Machine upgrades
        upgrade(LTXIUpgrades.ECA_CAPACITY_UPGRADE, "Auxiliary Energy Cells", "Increases the energy capacity and transfer rate of the Energy Cell Array.");
        upgrade(LTXIUpgrades.PORTABLE_TANK_UPGRADE, "Ti-Glass Reservoir", "A higher pressure and throughput-rated composite glass chassis for the Portable Tank.");
        upgrade(LTXIUpgrades.POWER_TIERS, "Σ/VM3 Power Supply Unit", "Standard issue SIGMA-VM3 power supplies are compatible with all our powered machinery.");
        upgrade(LTXIUpgrades.PARALLEL_TIERS, "Σ/4D Hypervisor Module", "SIGMA-4D co-processors may be deployed on select machinery for zero-cost parallelization.");
        upgrade(LTXIUpgrades.FABRICATOR_UPGRADE, "Enhanced Tool Head", "Elevate your Fabricator's manufacturing capabilities with superior internal components.");
        upgrade(LTXIUpgrades.TURBINE_TIERS, "Enhanced Turbine Engine", "Improve turbine housing and combustion chamber for higher stable fuel injection rates.");
        upgrade(LTXIUpgrades.ENHANCED_INERT_GAS_FILTER, "Inert Gas Filtration System", "Enhances the Atmospheric Scrubber's inert gas filtration. Produces more inert gas per cycle and in more environments.");
        upgrade(LTXIUpgrades.DIGITAL_SMOKER_PASSIVE, "Self-Powered Dehydrator", "Replaces the standard Pyro/6U engine with a self-sustaining smoke dehydration system. Can run without power at the cost of processing speed.");
        upgradeTooltip(LTXIUpgrades.DIGITAL_SMOKER_PASSIVE, 0, "Removes energy storage");
        upgrade(LTXIUpgrades.GEO_SYNTHESIZER_PARALLEL, "Lithic Co-Processor", "Specialized parallel processor for producing geological material. Much more effective than standard hypervisors.");
        upgrade(LTXIUpgrades.COMMON_MINERALS_MINING_FOCUS, "Mining Focus: Common Minerals", "Excavator sensors target common earth minerals.");
        upgrade(LTXIUpgrades.COMMON_METALS_MINING_FOCUS, "Mining Focus: Common Metals", "Excavator sensors target abundant earth metals.");
        upgrade(LTXIUpgrades.PRECIOUS_METALS_MINING_FOCUS, "Mining Focus: Precious Metals", "Excavator sensors target precious metals such as gold and silver.");
        upgrade(LTXIUpgrades.GEMS_MINING_FOCUS, "Mining Focus: Gems", "Excavator sensors target crystalline minerals. Can excavate specialty gems unable to be found with regular prospecting.");
        upgrade(LTXIUpgrades.RARE_METALS_MINING_FOCUS, "Mining Focus: Rare Metals", "Top-grade electrokinesis drivers and sensors can excavate the most valuable metals and composites.");
        //#endregion

        // Creative tabs
        creativeTab(MAIN_TAB, "LTX Industries");
        creativeTab(UPGRADE_MODULES_TAB, "LTXI Upgrade Modules");

        // Menu titles
        menuTitle(LTXIMenus.BLOCK_IO_CONFIGURATION, "%s IO Config");
        menuTitle(LTXIMenus.ELECTROKINETIC_MINER, "Electrokinetic Excavator");
        menuTitle(LTXIMenus.ARC_TURRET, "Ionos Turret");
        menuTitle(LTXIMenus.ROCKET_TURRET, "Atmos Turret");
        menuTitle(LTXIMenus.RAILGUN_TURRET, "Noctis Turret");

        // Machine input types
        add(ResourceType.ITEMS, "Items");
        add(ResourceType.ENERGY, "Energy");
        add(ResourceType.FLUIDS, "Fluids");
        add(ResourceType.SIDEBAR_TOOLTIP, "Configure %s IO");

        // Recipe types
        add(GRINDING, "Grinding");
        add(PRESSING, "Material Pressing");
        add(ARC_SMELTING, "Arc Smelting");
        add(SIEVING, "Hydro-Sieving");
        add(ELECTRO_CENTRIFUGING, "ElectroCentrifuging");
        add(MIXING, "Mixing");
        add(ENERGIZING, "Energizing");
        add(CHEMICAL_REACTING, "Chemical Reacting");
        add(GARDEN_SIMULATING, "Garden Simulating");
        add(ASSEMBLING, "Assembling");
        add(GEO_SYNTHESIS, "Geo Synthesis");
        add(FABRICATING, "Fabricating");
        add(AIR_SCRUBBING, "Atmospheric Scrubbing");

        // Recipe sub-modes
        recipeMode(LTXIRecipeModes.ELEMENT_EXTRACTION, "Element Extraction");
        recipeMode(LTXIRecipeModes.ENHANCED_ELEMENT_EXTRACTION, "Enhanced Element Extraction");
        recipeMode(LTXIRecipeModes.DYE_EXTRACTION, "Dye Extraction");
        recipeMode(LTXIRecipeModes.CHEM_DISSOLUTION, "Dissolution");
        recipeMode(LTXIRecipeModes.PLATE_PRESSING, "Plate Pressing");
        recipeMode(LTXIRecipeModes.GEAR_PRESSING, "Gear Pressing");
        recipeMode(LTXIRecipeModes.UNSHIELDED_SMELTING, "Unshielded Smelting");
        recipeMode(LTXIRecipeModes.INERT_SMELTING, "Inert Gas Smelting");
        recipeMode(LTXIRecipeModes.AMBIENT_FLUIDS, "Ambient Fluids");
        recipeMode(LTXIRecipeModes.LOCALIZED_FLUIDS, "Localized Fluids");
        recipeMode(LTXIRecipeModes.LOCALIZED_GASES, "Localized Gases");
        recipeMode(LTXIRecipeModes.AIR_FILTRATION, "Air Filtration");
        recipeMode(LTXIRecipeModes.INERT_GAS_FILTER, "Inert Gas Filtration");
        recipeMode(LTXIRecipeModes.ENHANCED_INERT_GAS_FILTER, "Enhanced Inert Gas Filtration");
        recipeMode(LTXIRecipeModes.GS_FARMING, "Farming");
        recipeMode(LTXIRecipeModes.GS_WOODS, "Woods");
        recipeMode(LTXIRecipeModes.GS_ORCHARD, "Orchard");
        recipeMode(LTXIRecipeModes.GS_FOLIAGE, "Foliage");

        // Entity type names
        addEntityType(LTXIEntities.GLOWSTICK_PROJECTILE, "Wayfinder Glowstick");
        addEntityType(LTXIEntities.SHELL_GRENADE, "Orb Grenade");
        addEntityType(LTXIEntities.DAYBREAK_ROCKET, "Daybreak Rocket");
        addEntityType(LTXIEntities.TURRET_ROCKET, "Turret Rocket");
        addEntityType(LTXIEntities.BOMBLET, "Bomblet");
        addEntityType(LTXIEntities.HOMING_BOMBLET, "Homing Bomblet");
        addEntityType(LTXIEntities.FLAME_FIELD, "Flame Field");

        // Mob effects
        addEffect(LTXIMobEffects.FROSTBITE, "Frostbite");
        addEffect(LTXIMobEffects.CORROSIVE, "Corroding");
        addEffect(LTXIMobEffects.GLOOM, "Gloom");

        // Enchantments
        enchantment(LTXIEnchantments.RAZOR, "Razor");

        //#region Lang key translations
        add(GUI_APPLY, "Apply");
        add(GUI_RESET, "Reset");
        add(GUI_ENABLED, "Enabled");
        add(GUI_DISABLED, "Disabled");
        add(GUI_UPGRADES, "Upgrades");
        add(GUI_COMPATIBLE, "Compatible");
        add(GUI_LIGHT_COLORS, "Light Colors");
        add(MANAGE_UPGRADES, "Manage upgrade modules");
        add(MANAGE_LIGHT_COLORS, "Manage light colors");

        add(INLINE_ENERGY, "Energy: %s");
        add(INLINE_ENERGY_TRANSFER_RATE, "Energy I/O: %s");
        add(INLINE_ENERGY_USAGE, "Energy use: %s");
        add(NO_FLUID_STORED, "No fluid");
        add(INLINE_FLUID_TRANSFER_RATE, "Fluid I/O: %s");
        add(DUMP_FLUIDS, "Middle-Click with a wrench to empty tank");
        add(INLINE_NO_OWNER_TOOLTIP, "No Owner");
        add(INLINE_OWNER_TOOLTIP, "Owner: %s");
        add(ENERGY_OVERCHARGE_TOOLTIP, "Energy Overcharged! Your energy stored is more than your current capacity.");
        add(ENERGY_ACTIONS_TOOLTIP, "%s energy actions");

        add(NONE_UNIVERSAL_TOOLTIP, "None");
        add(BACK_BUTTON_LABEL, "Back");
        add(AUTO_OUTPUT_OFF_TOOLTIP, "Auto Output Disabled");
        add(AUTO_OUTPUT_ON_TOOLTIP, "Auto Output Enabled");
        add(AUTO_INPUT_OFF_TOOLTIP, "Auto Input Disabled");
        add(AUTO_INPUT_ON_TOOLTIP, "Auto Input Enabled");
        add(RECIPE_MODES_TITLE_OR_TOOLTIP, "Recipe Modes");
        add(RECIPE_MODE_CURRENT_MODE, "Current mode: %s");
        add(JEI_RECIPE_MODE_NEEDED, "Needs mode: %s");
        add(JEI_NO_RECIPE_MODE_NEEDED, "No recipe mode needed.");
        add(INPUT_FILTER_LOCK, "Toggle input slot lock");

        add(MACHINE_TICKS_PER_OP_TOOLTIP, "Ticks per operation: %s");
        add(FABRICATOR_SELECTED_RECIPE_TOOLTIP, "Left click to craft. Right click to encode blueprint (must have blank blueprint in slot).");
        add(INLINE_ENERGY_REQUIRED_TOOLTIP, "Energy required: %s");
        add(INLINE_ENERGY_GENERATION, "Energy generation: %s");
        add(WORKING_PROGRESS_TOOLTIP, "Working: %s%%");
        add(CRAFTING_PROGRESS_TOOLTIP, "Crafting: %s%%");
        add(FUEL_UNITS_STORED, "Fuel units: %s/%s");
        add(ENERGY_PER_FUEL_UNIT, "Per fuel unit: %s");

        add(JEI_TURBINE_FUELS_TITLE, "Turbine Fuels");
        add(JEI_CRAFTING_TIME_TOOLTIP, "%ss | %st");
        add(JEI_LOCATION_DIMENSION_TOOLTIP, "In dimension: %s");
        add(JEI_LOCATION_BIOMES_TOOLTIP, "In biome(s): %s");
        add(JEI_LOCATION_WATERLOG_TOOLTIP, "Machine must be waterlogged");

        add(INPUT_NOT_CONSUMED_TOOLTIP, "Input not consumed");
        add(INPUT_CONSUME_CHANCE_TOOLTIP, "Input consume chance: %s");
        add(OUTPUT_CHANCE_TOOLTIP, "Output chance: ");
        add(OUTPUT_VARIABLE_COUNT_TOOLTIP, "Outputs between: ");
        add(OUTPUT_REQUIRED_TOOLTIP, "Required Output");
        add(OUTPUT_OPTIONAL_TOOLTIP, "Optional Output. Will be discarded without halting crafting if space is limited.");

        add(UPGRADE_RANK_TOOLTIP, "Rank %s/%s");
        add(UPGRADE_REMOVE_HINT, "Shift + left click to remove upgrade. Must have space in your inventory.");
        add(EQUIPMENT_COMPATIBILITY_TOOLTIP, "Compatible Equipment: ");
        add(MACHINE_COMPATIBILITY_TOOLTIP, "Compatible Machines: ");
        add(DAMAGE_ATTRIBUTES_EFFECT_PREFIX, "Against target: ");

        add(UPGRADE_INSTALL_SUCCESS, "Installed upgrade.");
        add(UPGRADE_INSTALL_FAIL, "Can't install upgrade.");
        add(IO_CARD_CLEARED, "IO config cleared.");
        add(IO_CARD_COPIED, "Machine IO config copied.");
        add(IO_CARD_PASTED, "Applied IO config to machine.");
        add(IO_CARD_SAME_CONFIG, "IO config already applied.");
        add(IO_CARD_INVALID_SETUP, "Machine does not support this IO config.");
        add(IO_CARD_INVALID_TYPE, "Machine does not support %s.");
        add(SHIELD_COMMAND_MSG, "Modified %s entity shields");
        add(GUIDEME_NOT_INSTALLED, "GuideME is not installed. It is required for the Guide Tablet to work.");

        add(SHIFT_HOVER_HINT, "Hold SHIFT for extra info");
        add(INVALID_UPGRADE_HINT, "The upgrade in this module is invalid or corrupted. Shift+Right Click to clear.");
        add(INVALID_BLUEPRINT_HINT, "The recipe in this blueprint is invalid or corrupted. Shift+Right Click to clear.");
        add(EMPTY_IO_CARD_HINT, "No IO configuration data stored. Shift+Right Click a machine to copy.");
        add(ENCODED_IO_CARD_HINT, "Shift+Right Click on a compatible machine to paste settings, or in the air to clear.");

        add(ENERGY_CAPACITY_UPGRADE, "%s energy capacity");
        add(ENERGY_TRANSFER_UPGRADE, "%s energy transfer rate");
        add(ENERGY_USAGE_UPGRADE, "%s energy usage");
        add(ENERGY_GENERATION_UPGRADE, "%s energy generation");
        add(FLUID_CAPACITY_UPGRADE, "%s fluid capacity");
        add(PARALLEL_OPERATIONS_UPGRADE, "%s operations per cycle");
        add(MACHINE_SPEED_UPGRADE, "%s machine speed");
        add(PROJECTILE_SPEED_UPGRADE, "%s projectile speed");
        add(ATTRIBUTE_SCALED_DAMAGE_UPGRADE, "%s of target's %s as extra damage");

        add(MINIMUM_MACHINE_SPEED_EFFECT, "Minimum speed: %s ticks");
        add(CAPTURE_BLOCK_DROPS_EFFECT, "Captures %s block drops to your inventory");
        add(CAPTURE_MOB_DROPS_EFFECT, "Captures mob drops to your inventory");
        add(CAPTURE_MOB_EXPERIENCE_EFFECT, "Captures mob experience from both your and your turrets' mob kills");
        add(REDUCTION_MODIFIER_EFFECT, "%s %s breach");
        add(ENCHANTMENT_UPGRADE_EFFECT, "+%s %s levels");
        add(CAPPED_ENCHANTMENT_UPGRADE_EFFECT, "+%s %s levels (max %s)");
        add(GRENADE_UNLOCK_EFFECT, "Can use %s shells");
        add(CANCEL_FALLS_EFFECT, "Cancels falls (%s)");
        add(UNLOCK_RECIPE_MODE_EFFECT, "Unlocks the %s recipe mode");
        add(MINING_WEIGHT_EFFECT, "%s %s mining focus weight");

        add(WeaponReloadSource.Type.ITEM.getItemTooltip(), "Reloads with %s");
        add(WeaponReloadSource.Type.ITEM.getUpgradeTooltip(), "Replaces reload item: %s");
        add(WeaponReloadSource.Type.COMMON_ENERGY.getItemTooltip(), "Reloads from Common Energy battery");
        add(WeaponReloadSource.Type.COMMON_ENERGY.getUpgradeTooltip(), "Weapon reloads from an internal CE battery");
        add(WeaponReloadSource.Type.INFINITE.getItemTooltip(), "This weapon has infinite ammo!");
        add(WeaponReloadSource.Type.INFINITE.getUpgradeTooltip(), "Grants weapon an infinite, never-draining magazine");

        add(WeaponItem.AMMO_LOADED_TOOLTIP, "Ammo: %s/%s");
        add(WeaponItem.RELOAD_SPEED_TOOLTIP, "Reload speed: %ss");
        add(HanabiItem.GRENADE_TYPE_TOOLTIP, "%s shells equipped");

        add(LTXITooltipUtil.ALL_HOLDER_SET, "all");
        add(LTXITooltipUtil.AMBIGUOUS_HOLDER_SET, "certain");
        //#endregion

        // Sound subtitles
        soundEvent(UPGRADE_INSTALL, "Upgrade module installed");
        soundEvent(UPGRADE_REMOVE, "Upgrade module removed");
        soundEvent(EQUIPMENT_MODE_SWITCH, "Equipment mode switched");
        soundEvent(TURRET_TARGET_FOUND, "Turret finds targets");
        soundEvent(BUBBLE_SHIELD_BREAK, "Bubble shield breaks");
        soundEvent(WAYFINDER_FIRE, "Wayfinder fires");
        soundEvent(SERENITY_FIRE, "Serenity fires");
        soundEvent(MIRAGE_FIRE, "Mirage fires");
        soundEvent(AURORA_FIRE, "Aurora fires");
        soundEvent(HANABI_FIRE, "Hanabi fires");
        soundEvent(STARGAZER_CHARGE, "Stargazer charges");
        soundEvent(STARGAZER_FIRE, "Stargazer fires");
        soundEvent(DAYBREAK_FIRE, "Daybreak fires");
        soundEvent(NOVA_FIRE, "Nova fires");
        soundEvent(BOMBLET_PRIME, "Bomblet primes");
        soundEvent(ROCKET_EXPLODE, "Rocket explodes");
        soundEvent(BOMBLET_EXPLODE, "Bomblet explodes");
        soundEvent(SPARKLER_SHELL_IMPACT, "Sparkler shell impact");
        soundEvent(FLAME_SHELL_IMPACT, "Flame shell impact");
        soundEvent(CRYO_SHELL_IMPACT, "Cryo shell impact");
        soundEvent(ELECTRIC_SHELL_IMPACT, "Electric shell impact");
        soundEvent(ACID_SHELL_IMPACT, "Acid shell impact");
        soundEvent(GLOOM_GAS_SHELL_IMPACT, "Gloom Gas shell impact");
        soundEvent(ROCKET_TURRET_FIRE, "Atmos turret fires");
        soundEvent(RAILGUN_TURRET_FIRE, "Noctis turret fires");

        // Enum types
        addEnum(GrenadeType.class);
        addEnum(ToolSpeed.class);
        addEnum(LightColors.Channel.class, (_, value) -> value + " light channel");

        // Mining weight groups
        add(MiningWeight.groupTranslationKey(MiningWeight.COMMON_MINERAL_GROUP), "Common Minerals");
        add(MiningWeight.groupTranslationKey(MiningWeight.COMMON_METAL_GROUP), "Common Metals");
        add(MiningWeight.groupTranslationKey(MiningWeight.PRECIOUS_METAL_GROUP), "Precious Metals");
        add(MiningWeight.groupTranslationKey(MiningWeight.GEM_GROUP), "Gems");
        add(MiningWeight.groupTranslationKey(MiningWeight.RARE_METAL_GROUP), "Rare Metals");

        // Damage types
        damageType(LTXIDamageTypes.LIGHTFRAG, "%1$s was shot by %2$s");
        damageType(LTXIDamageTypes.EXPLOSIVE, "%1$s was blown up by %2$s");
        damageType(LTXIDamageTypes.FLAME, "%1$s was incinerated by %2$s");
        damageType(LTXIDamageTypes.CRYO, "%1$s was frozen solid by %2$s");
        damageType(LTXIDamageTypes.ELECTRIC, "%1$s was electrocuted by %2$s");
        damageType(LTXIDamageTypes.ACID, "%1$s was corroded by %2$s");
        damageType(LTXIDamageTypes.GLOOM_GAS, "%1$s was gassed out by %2$s");

        noAttackerDamage(LTXIDamageTypes.EXPLOSIVE_TURRET, "%1$s was blown up by %2$s' turret", "%s was blown up by a rogue turret");
        noAttackerDamage(LTXIDamageTypes.ELECTRIC_TURRET, "%1$s was zapped by %2$s's turret", "%s was zapped by a rogue turret");
        noAttackerDamage(LTXIDamageTypes.RAILGUN_TURRET, "%1$s was obliterated by %2$s's turret", "%s was obliterated by a rogue turret");

        //#region Advancements
        //#endregion

        // Named tags
        add(LTXITags.Items.WRENCH_BREAKABLE, "wrench-breakable");

        // Key mapping
        add(LTXIKeyMappings.KEY_CATEGORY.id().toLanguageKey("key.category"), "LTX Industries");
        add(KEYMAP_RELOAD, "Reload Weapon");
        add(KEYMAP_MODE_FORWARD, "Cycle Item Mode (Forward)");
        add(KEYMAP_MODE_REVERSE, "Cycle Item Mode (Reverse)");

        // Jade
        add(LTXIJadePlugin.optionLangKey(LTXIJadePlugin.UID_RECIPE_MODE), "Recipe Mode");
        add(LTXIJadePlugin.optionLangKey(LTXIJadePlugin.UID_PG_FUEL), "Portable Generator Fuel");
    }

    private void simpleLoreItem(DeferredItem<?> item, String name, String hint)
    {
        addItem(item, name);
        add(item.getId().toLanguageKey(ITEM_LORE_PREFIX), hint);
    }

    private String italicName(String pattern, String name)
    {
        name = "§o" + name + "§r";
        return String.format(pattern, name);
    }

    private void noAttackerDamage(ResourceKey<DamageType> key, String value, String noAttacker)
    {
        damageTypeAndVariants(key, value, collector -> collector.accept("noAttacker", noAttacker));
    }

    private void upgrade(ResourceKey<Upgrade> key, String title, String description)
    {
        add(UpgradeBuilder.defaultTitleKey(key), title);
        add(UpgradeBuilder.defaultDescriptionKey(key), description);
    }

    private void upgradeDescOnly(ResourceKey<Upgrade> key, String description)
    {
        add(UpgradeBuilder.defaultDescriptionKey(key), description);
    }

    private void upgradeTooltip(ResourceKey<Upgrade> key, int index, String value)
    {
        add(UpgradeBuilder.tooltipKey(key, index), value);
    }

    private void recipeMode(ResourceKey<RecipeMode> key, String value)
    {
        add(ModResources.registryPrefixedIdLangKey(key), value);
    }
}