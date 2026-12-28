package liedge.ltxindustries.data.generation;

import liedge.limacore.data.generation.LimaTagsProvider;
import liedge.limacore.lib.ModResources;
import liedge.ltxindustries.LTXITags.Blocks;
import liedge.ltxindustries.LTXIndustries;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;

import java.util.concurrent.CompletableFuture;

import static liedge.ltxindustries.LTXITags.Items.*;
import static liedge.ltxindustries.registry.game.LTXIItems.*;
import static net.minecraft.tags.ItemTags.*;
import static net.minecraft.world.item.Items.*;
import static net.neoforged.neoforge.common.Tags.Items.*;

class ItemTagsGen extends LimaTagsProvider.ItemTags
{
    ItemTagsGen(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, CompletableFuture<TagLookup<Block>> blockTags)
    {
        super(output, LTXIndustries.MODID, blockTags, lookupProvider);
    }

    @Override
    protected void addTags(HolderLookup.Provider lookup)
    {
        copyTag(Tags.Blocks.STONES, STONES);
        copyTag(BlockTags.STAIRS, STAIRS);
        copyTag(BlockTags.SLABS, SLABS);
        copyTag(BlockTags.WALLS, WALLS);
        copyTag(Blocks.TITANIUM_ORES, TITANIUM_ORES);
        copyTag(Blocks.SILVER_ORES, SILVER_ORES);
        copyTag(Blocks.NIOBIUM_ORES, NIOBIUM_ORES);

        copyTag(Blocks.RAW_TITANIUM_STORAGE_BLOCKS, RAW_TITANIUM_STORAGE_BLOCKS);
        copyTag(Blocks.RAW_SILVER_STORAGE_BLOCKS, RAW_SILVER_STORAGE_BLOCKS);
        copyTag(Blocks.RAW_NIOBIUM_STORAGE_BLOCKS, RAW_NIOBIUM_STORAGE_BLOCKS);
        copyTag(Blocks.TITANIUM_STORAGE_BLOCKS, TITANIUM_STORAGE_BLOCKS);
        copyTag(Blocks.SILVER_STORAGE_BLOCKS, SILVER_STORAGE_BLOCKS);
        copyTag(Blocks.NIOBIUM_STORAGE_BLOCKS, NIOBIUM_STORAGE_BLOCKS);
        copyTag(Blocks.SLATESTEEL_STORAGE_BLOCKS, SLATESTEEL_STORAGE_BLOCKS);

        copyTag(Blocks.NEON_LIGHT_BLOCKS, NEON_LIGHT_BLOCKS);
        copyTag(Blocks.DEEPSLATE_GRINDABLES, DEEPSLATE_GRINDABLES);
        copyTag(Blocks.WRENCH_BREAKABLE, WRENCH_BREAKABLE);

        copyTag(Tags.Blocks.ORES, ORES);
        copyTag(Blocks.ORE_CLUSTERS, ORE_CLUSTERS);
        copyTag(Tags.Blocks.ORE_RATES_SINGULAR, ORE_RATES_SINGULAR);
        copyTag(Tags.Blocks.ORE_RATES_DENSE, ORE_RATES_DENSE);
        copyTag(Tags.Blocks.ORES_IN_GROUND_STONE, ORES_IN_GROUND_STONE);
        copyTag(Tags.Blocks.ORES_IN_GROUND_DEEPSLATE, ORES_IN_GROUND_DEEPSLATE);

        buildTag(RAW_TITANIUM_MATERIALS).add(RAW_TITANIUM).copyTo(RAW_MATERIALS);
        buildTag(RAW_SILVER_MATERIALS).add(RAW_SILVER).copyTo(RAW_MATERIALS);
        buildTag(RAW_OLIVINE_MATERIALS).add(RAW_OLIVINE).copyTo(RAW_MATERIALS);
        buildTag(RAW_FLUORITE_MATERIALS).add(RAW_FLUORITE).copyTo(RAW_MATERIALS);
        buildTag(RAW_NIOBIUM_MATERIALS).add(RAW_NIOBIUM).copyTo(RAW_MATERIALS);
        buildTag(RAW_TUNGSTITE_MATERIALS).add(RAW_TUNGSTITE).copyTo(RAW_MATERIALS);
        buildTag(RAW_RHENIITE_MATERIALS).add(RAW_RHENIITE).copyTo(RAW_MATERIALS);

        buildTag(TITANIUM_INGOTS).add(TITANIUM_INGOT).copyTo(INGOTS);
        buildTag(SILVER_INGOTS).add(SILVER_INGOT).copyTo(INGOTS);
        buildTag(NIOBIUM_INGOTS).add(NIOBIUM_INGOT).copyTo(INGOTS);
        buildTag(RHENIUM_INGOTS).add(RHENIUM_INGOT).copyTo(INGOTS);
        buildTag(SILICON_INGOTS).add(SILICON_INGOT).copyTo(INGOTS);
        buildTag(SLATESTEEL_INGOTS).add(SLATESTEEL_INGOT).copyTo(INGOTS);
        buildTag(TUNGSTEN_SLATESTEEL_INGOTS).add(TUNGSTEN_SLATESTEEL_INGOT).copyTo(INGOTS);

        buildTag(TITANIUM_NUGGETS).add(TITANIUM_NUGGET).copyTo(NUGGETS);
        buildTag(SILVER_NUGGETS).add(SILVER_NUGGET).copyTo(NUGGETS);
        buildTag(NIOBIUM_NUGGETS).add(NIOBIUM_NUGGET).copyTo(NUGGETS);
        buildTag(SLATESTEEL_NUGGETS).add(SLATESTEEL_NUGGET).copyTo(NUGGETS);

        buildTag(OLIVINE_GEMS).add(OLIVINE).copyTo(GEMS);
        buildTag(FLUORITE_GEMS).add(FLUORITE).copyTo(GEMS);
        buildTag(GEMS).add(PYROXENE);

        TagKey<Item> plateTag = ModResources.COMMON.itemTag("plates");
        buildTag(COPPER_PLATES).add(COPPER_PLATE).copyTo(plateTag);
        buildTag(GOLD_PLATES).add(GOLD_PLATE).copyTo(plateTag);
        buildTag(TITANIUM_PLATES).add(TITANIUM_PLATE).copyTo(plateTag);
        buildTag(SILVER_PLATES).add(SILVER_PLATE).copyTo(plateTag);
        buildTag(NIOBIUM_PLATES).add(NIOBIUM_PLATE).copyTo(plateTag);
        buildTag(RHENIUM_PLATES).add(RHENIUM_PLATE).copyTo(plateTag);
        buildTag(SILICON_PLATES).add(SILICON_PLATE).copyTo(plateTag);
        buildTag(SLATESTEEL_PLATES).add(SLATESTEEL_PLATE).copyTo(plateTag);
        buildTag(TUNGSTEN_SLATESTEEL_PLATES).add(TUNGSTEN_SLATESTEEL_PLATE).copyTo(plateTag);

        final TagKey<Item> gearsTag = ModResources.COMMON.itemTag("gears");
        buildTag(TITANIUM_GEARS).add(TITANIUM_GEAR).copyTo(gearsTag);
        buildTag(SLATESTEEL_GEARS).add(SLATESTEEL_GEAR).copyTo(gearsTag);

        buildTag(SWORDS).add(EPSILON_SWORD);
        buildTag(SHOVELS).add(EPSILON_SHOVEL);
        buildTag(AXES).add(EPSILON_AXE);
        buildTag(HOES).add(EPSILON_HOE);
        buildTag(TOOLS_SHEAR).add(EPSILON_SHEARS);
        buildTag(TOOLS_BRUSH).add(EPSILON_BRUSH);
        buildTag(TOOLS_FISHING_ROD).add(EPSILON_FISHING_ROD);
        buildTag(TOOLS_WRENCH).add(EPSILON_WRENCH);
        buildTag(TOOLS_IGNITER).add(EPSILON_LIGHTER);
        buildTag(CREEPER_IGNITERS).add(EPSILON_LIGHTER);

        buildTag(BEACON_PAYMENT_ITEMS).add(TITANIUM_INGOT, SILVER_INGOT, NIOBIUM_INGOT); // Only add this mod's ingots

        buildTag(TITANIUM_DUSTS).add(TITANIUM_DUST).copyTo(DUSTS);
        buildTag(SILVER_DUSTS).add(SILVER_DUST).copyTo(DUSTS);
        buildTag(NIOBIUM_DUSTS).add(NIOBIUM_DUST).copyTo(DUSTS);
        buildTag(RHENIUM_DUSTS).add(RHENIUM_DUST).copyTo(DUSTS);
        buildTag(CARBON_DUSTS).add(CARBON_DUST).copyTo(DUSTS);
        buildTag(SODIUM_DUSTS).add(SODIUM_DUST).copyTo(DUSTS);
        buildTag(SILICON_DUSTS).add(SILICON_DUST).copyTo(DUSTS);
        buildTag(PHOSPHORUS_DUSTS).add(PHOSPHORUS_DUST).copyTo(DUSTS);
        buildTag(SULFUR_DUSTS).add(SULFUR_DUST).copyTo(DUSTS);
        buildTag(SLATESTEEL_DUSTS).add(SLATESTEEL_DUST).copyTo(DUSTS);
        buildTag(TUNGSTEN_SLATESTEEL_DUSTS).add(TUNGSTEN_SLATESTEEL_DUST).copyTo(DUSTS);
        buildTag(DEEPSLATE_DUSTS).add(DEEPSLATE_DUST).copyTo(DUSTS);
        buildTag(PERIDOTITE_DUSTS).add(PERIDOTITE_DUST).copyTo(DUSTS);

        buildTag(CRUSHED_ORE_ITEMS).add(CRUSHED_ORES.values());
        buildTag(WASHED_ORE_ITEMS).add(WASHED_ORES.values());
        buildTag(ORE_CHUNK_ITEMS).add(ORE_CHUNKS.values());
        buildTag(ORE_SOLUTION_ITEMS).add(ORE_SOLUTIONS.values());
        buildTag(ORE_CRYSTAL_ITEMS).add(ORE_CRYSTALS.values());

        buildTag(POLYMERS).add(POLYMER, FLUOROPOLYMER);
        buildTag(POLYMER_SHEETS).add(POLYMER_SHEET, FLUOROPOLYMER_SHEET);
        buildTag(GREEN_GROUP_DYE_SOURCES).add(SHORT_GRASS, TALL_GRASS, FERN, LARGE_FERN).addTags(LEAVES, SAPLINGS);
        buildTag(PHOSPHORUS_SOURCES).add(BLAZE_POWDER, GLOW_BERRIES).addTag(DUSTS_GLOWSTONE);
        buildTag(APPLE_SAPLINGS).add(OAK_SAPLING, DARK_OAK_SAPLING);

        // Weapon equipment definitions
        buildTag(LIGHTWEIGHT_WEAPONS).add(WAYFINDER, SERENITY, MIRAGE);
        buildTag(SPECIALIST_WEAPONS).add(AURORA, STARGAZER);
        buildTag(EXPLOSIVE_WEAPONS).add(HANABI, DAYBREAK);
        buildTag(HEAVY_WEAPONS).add(NOVA);
        buildTag(ENERGY_PROJECTILE_WEAPONS).addTags(LIGHTWEIGHT_WEAPONS, SPECIALIST_WEAPONS, EXPLOSIVE_WEAPONS, HEAVY_WEAPONS);
        buildTag(MELEE_WEAPONS).add(EPSILON_SWORD, EPSILON_AXE);
        buildTag(WEAPON_EQUIPMENT).addTags(MELEE_WEAPONS, ENERGY_PROJECTILE_WEAPONS);

        // Tool equipment definitions
        buildTag(TOOL_EQUIPMENT).add(
                EPSILON_DRILL,
                EPSILON_SWORD,
                EPSILON_SHOVEL,
                EPSILON_AXE,
                EPSILON_HOE,
                EPSILON_WRENCH,
                EPSILON_SHEARS,
                EPSILON_BRUSH,
                EPSILON_FISHING_ROD,
                EPSILON_LIGHTER);
        buildTag(MODULAR_MINING_TOOLS).add(EPSILON_DRILL, EPSILON_SHOVEL, EPSILON_AXE, EPSILON_HOE);
        buildTag(MINING_TOOLS).addTag(MODULAR_MINING_TOOLS).add(EPSILON_SHEARS, EPSILON_WRENCH);

        // Armor definitions
        buildTag(HEAD_ARMOR).add(WONDERLAND_HEAD);
        buildTag(CHEST_ARMOR).add(WONDERLAND_BODY);
        buildTag(LEG_ARMOR).add(WONDERLAND_LEGS);
        buildTag(FOOT_ARMOR).add(WONDERLAND_FEET);
        buildTag(WONDERLAND_ARMOR).add(WONDERLAND_HEAD, WONDERLAND_BODY, WONDERLAND_LEGS, WONDERLAND_FEET).copyTo(ARMORS, ARMORS_HUMANOID);

        // Global equipment
        buildTag(EQUIPMENT_ITEMS).addTags(TOOL_EQUIPMENT, WONDERLAND_ARMOR, WEAPON_EQUIPMENT);

        // Equipment-related tags
        buildTag(FREEZE_IMMUNE_WEARABLES).addTag(WONDERLAND_ARMOR);
        buildTag(ENERGY_UPGRADABLE_EQUIPMENT).addTags(WONDERLAND_ARMOR, TOOL_EQUIPMENT);
        buildTag(HANDHELD_EQUIPMENT).addTags(TOOL_EQUIPMENT, WEAPON_EQUIPMENT);

        // Tag removals
        buildTag(TRIMMABLE_ARMOR).removeTag(WONDERLAND_ARMOR);

        buildTag(HEAD_ARMOR_ENCHANTABLE).remove(WONDERLAND_HEAD);
        buildTag(CHEST_ARMOR_ENCHANTABLE).remove(WONDERLAND_BODY);
        buildTag(LEG_ARMOR_ENCHANTABLE).remove(WONDERLAND_LEGS);
        buildTag(FOOT_ARMOR_ENCHANTABLE).remove(WONDERLAND_FEET);

        buildTag(EQUIPPABLE_ENCHANTABLE).removeTag(WONDERLAND_ARMOR);
        buildTag(DURABILITY_ENCHANTABLE).removeTag(EQUIPMENT_ITEMS);
        buildTag(MINING_ENCHANTABLE).removeTag(EQUIPMENT_ITEMS);
        buildTag(MINING_LOOT_ENCHANTABLE).removeTag(EQUIPMENT_ITEMS);
        buildTag(SWEEPING_ENCHANTABLE).removeTag(MELEE_WEAPONS);
        buildTag(MELEE_WEAPON_ENCHANTABLE).removeTag(MELEE_WEAPONS);
        buildTag(SHARP_WEAPON_ENCHANTABLE).removeTag(MELEE_WEAPONS);
    }
}