package liedge.ltxindustries.registry.game;

import liedge.limacore.item.EnergyHolderItem;
import liedge.limacore.item.FluidHolderItem;
import liedge.limacore.registry.LimaDeferredItems;
import liedge.limacore.registry.game.LimaCoreDataComponents;
import liedge.limacore.transfer.LimaTransferUtil;
import liedge.limacore.util.LimaCollectionsUtil;
import liedge.limacore.util.LimaRegistryUtil;
import liedge.ltxindustries.LTXIIdentifiers;
import liedge.ltxindustries.block.NeonLightColor;
import liedge.ltxindustries.block.PrimaryMeshBlock;
import liedge.ltxindustries.blockentity.base.ResourceType;
import liedge.ltxindustries.client.LTXILangKeys;
import liedge.ltxindustries.data.LightChannels;
import liedge.ltxindustries.data.LightColors;
import liedge.ltxindustries.item.*;
import liedge.ltxindustries.item.tool.*;
import liedge.ltxindustries.item.weapon.*;
import liedge.ltxindustries.lib.BuiltInOres;
import liedge.ltxindustries.lib.upgrades.Upgrades;
import liedge.ltxindustries.lib.weapons.GrenadeType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.UseEffects;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStackTemplate;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.UnaryOperator;

import static liedge.ltxindustries.LTXIndustries.RESOURCES;

public final class LTXIItems
{
    private LTXIItems() {}

    private static final LimaDeferredItems ITEMS = RESOURCES.deferredItems();

    public static void register(IEventBus bus)
    {
        ITEMS.register(bus);
        ITEMS.addAlias(RESOURCES.id("polymer_ingot"), RESOURCES.id(LTXIIdentifiers.ID_POLYMER));
        ITEMS.addAlias(RESOURCES.id("fluoropolymer_ingot"), RESOURCES.id(LTXIIdentifiers.ID_FLUOROPOLYMER));
        ITEMS.addAlias(RESOURCES.id("polymer_plate"), RESOURCES.id(LTXIIdentifiers.ID_POLYMER_SHEET));
        ITEMS.addAlias(RESOURCES.id("fluoropolymer_plate"), RESOURCES.id(LTXIIdentifiers.ID_FLUOROPOLYMER_SHEET));

        bus.addListener(RegisterCapabilitiesEvent.class, LTXIItems::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event)
    {
        // Auto-register all capable items
        for (Holder<Item> holder : ITEMS.getEntries())
        {
            ItemLike item = holder.value();

            // Energy
            if (item instanceof EnergyHolderItem)
            {
                event.registerItem(Capabilities.Energy.ITEM, EnergyHolderItem::createItemEnergy, item);
            }

            // Fluids
            if (item instanceof FluidHolderItem)
            {
                event.registerItem(Capabilities.Fluid.ITEM, FluidHolderItem::createItemFluids, item);
            }

            // Special fluid items
            event.registerItem(Capabilities.Fluid.ITEM, (stack, _) -> LimaTransferUtil.createInfiniteItemFluids(stack), INFINITE_WATER_TANK, INFINITE_LAVA_TANK);
        }
    }

    static Collection<DeferredHolder<Item, ? extends Item>> getRegisteredItems()
    {
        return ITEMS.getEntries();
    }

    // #region Block items
    public static final DeferredItem<BlockItem> TITANIUM_ORE = ITEMS.registerSimpleBlockItem(LTXIBlocks.TITANIUM_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_TITANIUM_ORE = ITEMS.registerSimpleBlockItem(LTXIBlocks.DEEPSLATE_TITANIUM_ORE);
    public static final DeferredItem<BlockItem> SILVER_ORE = ITEMS.registerSimpleBlockItem(LTXIBlocks.SILVER_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_SILVER_ORE = ITEMS.registerSimpleBlockItem(LTXIBlocks.DEEPSLATE_SILVER_ORE);
    public static final DeferredItem<BlockItem> NIOBIUM_ORE = ITEMS.registerSimpleBlockItem(LTXIBlocks.NIOBIUM_ORE);
    public static final DeferredItem<BlockItem> RAW_TITANIUM_BLOCK = ITEMS.registerSimpleBlockItem(LTXIBlocks.RAW_TITANIUM_BLOCK);
    public static final DeferredItem<BlockItem> RAW_SILVER_BLOCK = ITEMS.registerSimpleBlockItem(LTXIBlocks.RAW_SILVER_BLOCK);
    public static final DeferredItem<BlockItem> RAW_NIOBIUM_BLOCK = ITEMS.registerSimpleBlockItem(LTXIBlocks.RAW_NIOBIUM_BLOCK);
    public static final DeferredItem<BlockItem> RAW_TITANIUM_CLUSTER = ITEMS.registerSimpleBlockItem(LTXIBlocks.RAW_TITANIUM_CLUSTER);
    public static final DeferredItem<BlockItem> RAW_SILVER_CLUSTER = ITEMS.registerSimpleBlockItem(LTXIBlocks.RAW_SILVER_CLUSTER);
    public static final DeferredItem<BlockItem> RAW_NIOBIUM_CLUSTER = ITEMS.registerSimpleBlockItem(LTXIBlocks.RAW_NIOBIUM_CLUSTER);
    public static final DeferredItem<BlockItem> TITANIUM_BLOCK = ITEMS.registerSimpleBlockItem(LTXIBlocks.TITANIUM_BLOCK);
    public static final DeferredItem<BlockItem> SILVER_BLOCK = ITEMS.registerSimpleBlockItem(LTXIBlocks.SILVER_BLOCK);
    public static final DeferredItem<BlockItem> NIOBIUM_BLOCK = ITEMS.registerSimpleBlockItem(LTXIBlocks.NIOBIUM_BLOCK);
    public static final DeferredItem<BlockItem> SLATESTEEL_BLOCK = ITEMS.registerSimpleBlockItem(LTXIBlocks.SLATESTEEL_BLOCK);
    public static final DeferredItem<BlockItem> PERIDOTITE = ITEMS.registerSimpleBlockItem(LTXIBlocks.PERIDOTITE);
    public static final DeferredItem<BlockItem> PERIDOTITE_STAIRS = ITEMS.registerSimpleBlockItem(LTXIBlocks.PERIDOTITE_STAIRS);
    public static final DeferredItem<BlockItem> PERIDOTITE_SLAB = ITEMS.registerSimpleBlockItem(LTXIBlocks.PERIDOTITE_SLAB);
    public static final DeferredItem<BlockItem> PERIDOTITE_WALL = ITEMS.registerSimpleBlockItem(LTXIBlocks.PERIDOTITE_WALL);
    public static final DeferredItem<BlockItem> POLISHED_PERIDOTITE = ITEMS.registerSimpleBlockItem(LTXIBlocks.POLISHED_PERIDOTITE);
    public static final DeferredItem<BlockItem> POLISHED_PERIDOTITE_STAIRS = ITEMS.registerSimpleBlockItem(LTXIBlocks.POLISHED_PERIDOTITE_STAIRS);
    public static final DeferredItem<BlockItem> POLISHED_PERIDOTITE_SLAB = ITEMS.registerSimpleBlockItem(LTXIBlocks.POLISHED_PERIDOTITE_SLAB);
    public static final DeferredItem<BlockItem> POLISHED_PERIDOTITE_WALL = ITEMS.registerSimpleBlockItem(LTXIBlocks.POLISHED_PERIDOTITE_WALL);
    public static final Map<NeonLightColor, DeferredItem<BlockItem>> NEON_LIGHTS = LimaCollectionsUtil.fillAndCreateImmutableEnumMap(NeonLightColor.class, color -> ITEMS.registerSimpleBlockItem(LTXIBlocks.NEON_LIGHTS.get(color)));
    public static final DeferredItem<BlockItem> TITANIUM_PANEL = ITEMS.registerSimpleBlockItem(LTXIBlocks.TITANIUM_PANEL);
    public static final DeferredItem<BlockItem> SMOOTH_TITANIUM_PANEL = ITEMS.registerSimpleBlockItem(LTXIBlocks.SMOOTH_TITANIUM_PANEL);
    public static final DeferredItem<BlockItem> TILED_TITANIUM_PANEL = ITEMS.registerSimpleBlockItem(LTXIBlocks.TILED_TITANIUM_PANEL);
    public static final DeferredItem<BlockItem> TITANIUM_GLASS = ITEMS.registerSimpleBlockItem(LTXIBlocks.TITANIUM_GLASS);
    public static final DeferredItem<BlockItem> GLACIA_GLASS = ITEMS.registerSimpleBlockItem(LTXIBlocks.GLACIA_GLASS);
    public static final DeferredItem<BlockItem> SLATESTEEL_PANEL = ITEMS.registerSimpleBlockItem(LTXIBlocks.SLATESTEEL_PANEL);
    public static final DeferredItem<BlockItem> SMOOTH_SLATESTEEL_PANEL = ITEMS.registerSimpleBlockItem(LTXIBlocks.SMOOTH_SLATESTEEL_PANEL);
    public static final DeferredItem<BlockItem> TILED_SLATESTEEL_PANEL = ITEMS.registerSimpleBlockItem(LTXIBlocks.TILED_SLATESTEEL_PANEL);
    public static final DeferredItem<BlockItem> UPGRADE_STATION = ITEMS.registerSimpleBlockItem(LTXIBlocks.UPGRADE_STATION, properties -> properties.stacksTo(1));
    public static final DeferredItem<ECABlockItem> ENERGY_CELL_ARRAY = upgradableBlockItem(LTXIBlocks.ENERGY_CELL_ARRAY, ECABlockItem::new, UnaryOperator.identity());
    public static final DeferredItem<InfiniteECABlockItem> INFINITE_ENERGY_CELL_ARRAY = upgradableBlockItem(LTXIBlocks.INFINITE_ENERGY_CELL_ARRAY, InfiniteECABlockItem::new, properties -> properties.rarity(Rarity.EPIC));
    public static final DeferredItem<BlockItem> PORTABLE_TANK = upgradableBlockItem(LTXIBlocks.PORTABLE_TANK, PortableTankItem::new, properties -> properties.component(LimaCoreDataComponents.FLUID_CONTENT, SimpleFluidContent.EMPTY));
    public static final DeferredItem<BlockItem> INFINITE_WATER_TANK = upgradableBlockItem(LTXIBlocks.INFINITE_WATER_TANK, BlockItem::new, properties -> properties
            .rarity(Rarity.RARE)
            .component(LimaCoreDataComponents.INFINITE_FLUID, new FluidStackTemplate(Fluids.WATER, 1)));
    public static final DeferredItem<BlockItem> INFINITE_LAVA_TANK = upgradableBlockItem(LTXIBlocks.INFINITE_LAVA_TANK, BlockItem::new, properties -> properties
            .rarity(Rarity.EPIC)
            .component(LimaCoreDataComponents.INFINITE_FLUID, new FluidStackTemplate(Fluids.LAVA, 1)));
    public static final DeferredItem<MachineBlockItem> DIGITAL_FURNACE = simpleMachineBlock(LTXIBlocks.DIGITAL_FURNACE);
    public static final DeferredItem<MachineBlockItem> DIGITAL_SMOKER = simpleMachineBlock(LTXIBlocks.DIGITAL_SMOKER);
    public static final DeferredItem<MachineBlockItem> DIGITAL_BLAST_FURNACE = simpleMachineBlock(LTXIBlocks.DIGITAL_BLAST_FURNACE);
    public static final DeferredItem<MachineBlockItem> GRINDER = simpleMachineBlock(LTXIBlocks.GRINDER);
    public static final DeferredItem<MachineBlockItem> MATERIAL_PRESS = simpleMachineBlock(LTXIBlocks.MATERIAL_PRESS);
    public static final DeferredItem<MachineBlockItem> ARC_FURNACE = simpleMachineBlock(LTXIBlocks.ARC_FURNACE);
    public static final DeferredItem<MachineBlockItem> HYDROSIEVE = simpleMachineBlock(LTXIBlocks.HYDROSIEVE);
    public static final DeferredItem<MachineBlockItem> ELECTROCENTRIFUGE = simpleMachineBlock(LTXIBlocks.ELECTROCENTRIFUGE);
    public static final DeferredItem<MachineBlockItem> MIXER = simpleMachineBlock(LTXIBlocks.MIXER);
    public static final DeferredItem<MachineBlockItem> VOLTAIC_INJECTOR = simpleMachineBlock(LTXIBlocks.VOLTAIC_INJECTOR);
    public static final DeferredItem<MachineBlockItem> CHEM_LAB = simpleMachineBlock(LTXIBlocks.CHEM_LAB);
    public static final DeferredItem<MachineBlockItem> ASSEMBLER = simpleMachineBlock(LTXIBlocks.ASSEMBLER);
    public static final DeferredItem<MachineBlockItem> GEO_SYNTHESIZER = simpleMachineBlock(LTXIBlocks.GEO_SYNTHESIZER);
    public static final DeferredItem<MeshMachineBlockItem> FABRICATOR = meshMachineBlock(LTXIBlocks.FABRICATOR);
    public static final DeferredItem<MachineBlockItem> AUTO_FABRICATOR = simpleMachineBlock(LTXIBlocks.AUTO_FABRICATOR);
    public static final DeferredItem<MachineBlockItem> ATMOSPHERIC_SCRUBBER = simpleMachineBlock(LTXIBlocks.ATMOSPHERIC_SCRUBBER);
    public static final DeferredItem<MeshMachineBlockItem> DIGITAL_GARDEN = meshMachineBlock(LTXIBlocks.DIGITAL_GARDEN);
    public static final DeferredItem<MeshMachineBlockItem> ELECTROKINETIC_MINER = meshMachineBlock(LTXIBlocks.ELECTROKINETIC_MINER);
    public static final DeferredItem<MachineBlockItem> PORTABLE_GENERATOR = simpleMachineBlock(LTXIBlocks.PORTABLE_GENERATOR);
    public static final DeferredItem<MachineBlockItem> SOLAR_PANEL = simpleMachineBlock(LTXIBlocks.SOLAR_PANEL);
    public static final DeferredItem<MeshMachineBlockItem> GAS_TURBINE = meshMachineBlock(LTXIBlocks.GAS_TURBINE);
    public static final DeferredItem<MachineBlockItem> REPAIR_STATION = simpleMachineBlock(LTXIBlocks.REPAIR_STATION);
    public static final DeferredItem<MachineBlockItem> ARC_TURRET = turretBlockItem(LTXIBlocks.ARC_TURRET);
    public static final DeferredItem<MachineBlockItem> ROCKET_TURRET = turretBlockItem(LTXIBlocks.ROCKET_TURRET);
    public static final DeferredItem<MachineBlockItem> RAILGUN_TURRET = turretBlockItem(LTXIBlocks.RAILGUN_TURRET);
    // #endregion

    // Raw ores
    public static final DeferredItem<Item> RAW_TITANIUM = ITEMS.registerSimpleItem("raw_titanium");
    public static final DeferredItem<Item> RAW_SILVER = ITEMS.registerSimpleItem("raw_silver");
    public static final DeferredItem<Item> RAW_OLIVINE = ITEMS.registerSimpleItem("raw_olivine");
    public static final DeferredItem<Item> RAW_FLUORITE = ITEMS.registerSimpleItem("raw_fluorite");
    public static final DeferredItem<Item> RAW_NIOBIUM = ITEMS.registerSimpleItem("raw_niobium");
    public static final DeferredItem<Item> RAW_TUNGSTITE = ITEMS.registerSimpleItem("raw_tungstite");
    public static final DeferredItem<Item> RAW_RHENIITE = ITEMS.registerSimpleItem("raw_rheniite");

    // Ingots
    public static final DeferredItem<Item> TITANIUM_INGOT = ITEMS.registerSimpleItem("titanium_ingot");
    public static final DeferredItem<Item> SILVER_INGOT = ITEMS.registerSimpleItem("silver_ingot");
    public static final DeferredItem<Item> NIOBIUM_INGOT = ITEMS.registerSimpleItem("niobium_ingot");
    public static final DeferredItem<Item> RHENIUM_INGOT = ITEMS.registerSimpleItem("rhenium_ingot");
    public static final DeferredItem<Item> SILICON_INGOT = ITEMS.registerSimpleItem("silicon_ingot");
    public static final DeferredItem<Item> SLATESTEEL_INGOT = ITEMS.registerSimpleItem("slatesteel_ingot");
    public static final DeferredItem<Item> TUNGSTEN_SLATESTEEL_INGOT = ITEMS.registerSimpleItem("tungsten_slatesteel_ingot");

    // Synthetic Resources
    public static final DeferredItem<Item> POLYMER = ITEMS.registerSimpleItem(LTXIIdentifiers.ID_POLYMER);
    public static final DeferredItem<Item> FLUOROPOLYMER = ITEMS.registerSimpleItem(LTXIIdentifiers.ID_FLUOROPOLYMER);
    public static final DeferredItem<Item> SILICONE_RUBBER = ITEMS.registerSimpleItem("silicone_rubber");

    // Gems
    public static final DeferredItem<Item> OLIVINE = ITEMS.registerSimpleItem("olivine");
    public static final DeferredItem<Item> FLUORITE = ITEMS.registerSimpleItem("fluorite");
    public static final DeferredItem<Item> PYROXENE = ITEMS.registerSimpleItem("pyroxene");

    // Nuggets
    public static final DeferredItem<Item> TITANIUM_NUGGET = ITEMS.registerSimpleItem("titanium_nugget");
    public static final DeferredItem<Item> SILVER_NUGGET = ITEMS.registerSimpleItem("silver_nugget");
    public static final DeferredItem<Item> NIOBIUM_NUGGET = ITEMS.registerSimpleItem("niobium_nugget");
    public static final DeferredItem<Item> SLATESTEEL_NUGGET = ITEMS.registerSimpleItem("slatesteel_nugget");

    // Dusts
    public static final DeferredItem<Item> TITANIUM_DUST = ITEMS.registerSimpleItem("titanium_dust");
    public static final DeferredItem<Item> SILVER_DUST = ITEMS.registerSimpleItem("silver_dust");
    public static final DeferredItem<Item> NIOBIUM_DUST = ITEMS.registerSimpleItem("niobium_dust");
    public static final DeferredItem<Item> RHENIUM_DUST = ITEMS.registerSimpleItem("rhenium_dust");
    public static final DeferredItem<Item> CARBON_DUST = ITEMS.registerSimpleItem("carbon_dust");
    public static final DeferredItem<Item> SODIUM_DUST = ITEMS.registerSimpleItem("sodium_dust");
    public static final DeferredItem<Item> SILICON_DUST = ITEMS.registerSimpleItem("silicon_dust");
    public static final DeferredItem<Item> PHOSPHORUS_DUST = ITEMS.registerSimpleItem("phosphorus_dust");
    public static final DeferredItem<Item> SULFUR_DUST = ITEMS.registerSimpleItem("sulfur_dust");
    public static final DeferredItem<Item> SLATESTEEL_DUST = ITEMS.registerSimpleItem("slatesteel_dust");
    public static final DeferredItem<Item> TUNGSTEN_SLATESTEEL_DUST = ITEMS.registerSimpleItem("tungsten_slatesteel_dust");
    public static final DeferredItem<Item> DEEPSLATE_DUST = ITEMS.registerSimpleItem("deepslate_dust");
    public static final DeferredItem<Item> PERIDOTITE_DUST = ITEMS.registerSimpleItem("peridotite_dust");
    public static final DeferredItem<Item> RESINOUS_BIOMASS = ITEMS.registerSimpleItem("resinous_biomass");
    public static final DeferredItem<Item> ACIDIC_BIOMASS = ITEMS.registerSimpleItem("acidic_biomass", properties -> properties
            .component(DataComponents.LORE, ItemLore.EMPTY.withLineAdded(Component.literal("Deprecated").setStyle(Style.EMPTY.withColor(ChatFormatting.RED).withItalic(false)))));

    // Plants
    public static final DeferredItem<BlockItem> SPARK_FRUIT = ITEMS.registerSimpleBlockItem(LTXIBlocks.SPARK_FRUIT, properties -> properties.food(
            new FoodProperties(3, 2, true),
            Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.SPEED, 200))).build()));
    public static final DeferredItem<BlockItem> VITRIOL_BERRIES = ITEMS.registerSimpleBlockItem("vitriol_berries", LTXIBlocks.BILEVINE, Item.Properties::useItemDescriptionPrefix);
    public static final DeferredItem<BlockItem> GLOOM_SHROOM = ITEMS.registerSimpleBlockItem(LTXIBlocks.GLOOM_SHROOM);

    // Buckets
    public static final DeferredItem<BucketItem> HYDROGEN_BUCKET = registerBucket(LTXIFluids.HYDROGEN);
    public static final DeferredItem<BucketItem> NITROGEN_BUCKET = registerBucket(LTXIFluids.NITROGEN);
    public static final DeferredItem<BucketItem> OXYGEN_BUCKET = registerBucket(LTXIFluids.OXYGEN);
    public static final DeferredItem<BucketItem> CHLORINE_BUCKET = registerBucket(LTXIFluids.CHLORINE);
    public static final DeferredItem<BucketItem> ARGON_BUCKET = registerBucket(LTXIFluids.ARGON);
    public static final DeferredItem<BucketItem> METHANE_BUCKET = registerBucket(LTXIFluids.METHANE);
    public static final DeferredItem<BucketItem> SULPHURINE_BUCKET = registerBucket(LTXIFluids.SULPHURINE);
    public static final DeferredItem<BucketItem> SEA_WATER_BUCKET = registerBucket(LTXIFluids.SEA_WATER);
    public static final DeferredItem<BucketItem> AMMONIA_BUCKET = registerBucket(LTXIFluids.AMMONIA);
    public static final DeferredItem<BucketItem> HYDROCHLORIC_ACID_BUCKET = registerBucket(LTXIFluids.HYDROCHLORIC_ACID);
    public static final DeferredItem<BucketItem> SULFURIC_ACID_BUCKET = registerBucket(LTXIFluids.SULFURIC_ACID);
    public static final DeferredItem<BucketItem> HYDROFLUORIC_ACID_BUCKET = registerBucket(LTXIFluids.HYDROFLUORIC_ACID);
    public static final DeferredItem<BucketItem> SILICONE_OIL_BUCKET = registerBucket(LTXIFluids.SILICONE_OIL);

    // Pigments
    public static final DeferredItem<Item> LTX_LIME_PIGMENT = ITEMS.registerSimpleItem("ltx_lime_pigment");
    public static final DeferredItem<Item> ENERGY_BLUE_PIGMENT = ITEMS.registerSimpleItem("energy_blue_pigment");
    public static final DeferredItem<Item> ELECTRIC_CHARTREUSE_PIGMENT = ITEMS.registerSimpleItem("electric_chartreuse_pigment");
    public static final DeferredItem<Item> CORROSIVE_GREEN_PIGMENT = ITEMS.registerSimpleItem("corrosive_green_pigment");
    public static final DeferredItem<Item> GLOOM_BLUE_PIGMENT = ITEMS.registerSimpleItem("gloom_blue_pigment");

    // Gears
    public static final DeferredItem<Item> TITANIUM_GEAR = ITEMS.registerSimpleItem("titanium_gear");
    public static final DeferredItem<Item> SLATESTEEL_GEAR = ITEMS.registerSimpleItem("slatesteel_gear");

    // Plates
    public static final DeferredItem<Item> COPPER_PLATE = ITEMS.registerSimpleItem("copper_plate");
    public static final DeferredItem<Item> GOLD_PLATE = ITEMS.registerSimpleItem("gold_plate");
    public static final DeferredItem<Item> TITANIUM_PLATE = ITEMS.registerSimpleItem("titanium_plate");
    public static final DeferredItem<Item> SILVER_PLATE = ITEMS.registerSimpleItem("silver_plate");
    public static final DeferredItem<Item> NIOBIUM_PLATE = ITEMS.registerSimpleItem("niobium_plate");
    public static final DeferredItem<Item> RHENIUM_PLATE = ITEMS.registerSimpleItem("rhenium_plate");
    public static final DeferredItem<Item> SILICON_PLATE = ITEMS.registerSimpleItem("silicon_plate");
    public static final DeferredItem<Item> SLATESTEEL_PLATE = ITEMS.registerSimpleItem("slatesteel_plate");
    public static final DeferredItem<Item> TUNGSTEN_SLATESTEEL_PLATE = ITEMS.registerSimpleItem("tungsten_slatesteel_plate");

    // Polymer/Rubber Sheets
    public static final DeferredItem<Item> POLYMER_SHEET = ITEMS.registerSimpleItem(LTXIIdentifiers.ID_POLYMER_SHEET);
    public static final DeferredItem<Item> FLUOROPOLYMER_SHEET = ITEMS.registerSimpleItem(LTXIIdentifiers.ID_FLUOROPOLYMER_SHEET);

    // Components
    public static final DeferredItem<Item> MACHINE_HOUSING = ITEMS.registerSimpleItem("machine_housing");
    public static final DeferredItem<Item> SMALL_VOLTAIC_CELL = ITEMS.registerSimpleItem("small_voltaic_cell");
    public static final DeferredItem<Item> MEDIUM_VOLTAIC_CELL = ITEMS.registerSimpleItem("medium_voltaic_cell");
    public static final DeferredItem<Item> LARGE_VOLTAIC_CELL = ITEMS.registerSimpleItem("large_voltaic_cell");
    public static final DeferredItem<Item> CIRCUIT_BOARD = ITEMS.registerSimpleItem("circuit_board");
    public static final DeferredItem<Item> ELITE_CIRCUIT_BOARD = ITEMS.registerSimpleItem("elite_circuit_board", properties -> properties.rarity(Rarity.RARE));
    public static final DeferredItem<Item> LOGIC_CORE = ITEMS.registerSimpleItem("logic_core");
    public static final DeferredItem<Item> NANO_LOGIC_CORE = ITEMS.registerSimpleItem("nano_logic_core");
    public static final DeferredItem<Item> T1_CIRCUIT = registerSimpleLore("t1_circuit");
    public static final DeferredItem<Item> T2_CIRCUIT = registerSimpleLore("t2_circuit");
    public static final DeferredItem<Item> T3_CIRCUIT = registerSimpleLore("t3_circuit");
    public static final DeferredItem<Item> T4_CIRCUIT = registerSimpleLore("t4_circuit", properties -> properties.rarity(Rarity.RARE));
    public static final DeferredItem<Item> T5_CIRCUIT = registerSimpleLore("t5_circuit", properties -> properties.rarity(LTXIItemRarities.ltxGearRarity()));
    public static final DeferredItem<Item> OPTICAL_TECH_PART = registerSimpleLore("optical_tech_part", properties -> properties.rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> IMPULSE_TECH_PART = registerSimpleLore("impulse_tech_part", properties -> properties.rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> LASER_TECH_PART = registerSimpleLore("laser_tech_part", properties -> properties.rarity(Rarity.RARE));

    // Guide and Epsilon series tools
    public static final DeferredItem<GuideTabletItem> GUIDE_TABLET = upgradableGear("guide_tablet", GuideTabletItem::new);
    public static final DeferredItem<EnergyDrillItem> EPSILON_DRILL = epsilonTool(LTXIIdentifiers.ID_EPSILON_DRILL, properties -> new EnergyDrillItem(properties, 5f, -2f));
    public static final DeferredItem<EnergySwordItem> EPSILON_SWORD = epsilonTool(LTXIIdentifiers.ID_EPSILON_SWORD, properties -> new EnergySwordItem(properties, 9f, -1.5f));
    public static final DeferredItem<EnergyShovelItem> EPSILON_SHOVEL = epsilonTool(LTXIIdentifiers.ID_EPSILON_SHOVEL, properties -> new EnergyShovelItem(properties, 7.5f, -2.2f));
    public static final DeferredItem<EnergyAxeItem> EPSILON_AXE = epsilonTool(LTXIIdentifiers.ID_EPSILON_AXE, properties -> new EnergyAxeItem(properties, 12f, -2.8f));
    public static final DeferredItem<EnergyHoeItem> EPSILON_HOE = epsilonTool(LTXIIdentifiers.ID_EPSILON_HOE, properties -> new EnergyHoeItem(properties, 3f, -1f));
    public static final DeferredItem<EnergyWrenchItem> EPSILON_WRENCH = epsilonTool(LTXIIdentifiers.ID_EPSILON_WRENCH, EnergyWrenchItem::new);
    public static final DeferredItem<EnergyShearsItem> EPSILON_SHEARS = epsilonTool(LTXIIdentifiers.ID_EPSILON_SHEARS, EnergyShearsItem::new);
    public static final DeferredItem<EnergyBrushItem> EPSILON_BRUSH = epsilonTool(LTXIIdentifiers.ID_EPSILON_BRUSH, EnergyBrushItem::new);
    public static final DeferredItem<EnergyFishingRodItem> EPSILON_FISHING_ROD = epsilonTool(LTXIIdentifiers.ID_EPSILON_FISHING_ROD, EnergyFishingRodItem::new);
    public static final DeferredItem<EnergyLighterItem> EPSILON_LIGHTER = epsilonTool(LTXIIdentifiers.ID_EPSILON_LIGHTER, EnergyLighterItem::new);

    // LTX armor set
    public static final DeferredItem<EnergyArmorItem> WONDERLAND_HEAD = upgradableGear(LTXIIdentifiers.ID_WONDERLAND_HEAD, properties -> new EnergyArmorItem(properties, EquipmentSlot.HEAD, 3f));
    public static final DeferredItem<EnergyArmorItem> WONDERLAND_BODY = upgradableGear(LTXIIdentifiers.ID_WONDERLAND_BODY, properties -> new EnergyArmorItem(properties, EquipmentSlot.CHEST, 8f));
    public static final DeferredItem<EnergyArmorItem> WONDERLAND_LEGS = upgradableGear(LTXIIdentifiers.ID_WONDERLAND_LEGS, properties -> new EnergyArmorItem(properties, EquipmentSlot.LEGS, 6f));
    public static final DeferredItem<EnergyArmorItem> WONDERLAND_FEET = upgradableGear(LTXIIdentifiers.ID_WONDERLAND_FEET, properties -> new EnergyArmorItem(properties, EquipmentSlot.FEET, 3f));

    // Chemicals
    public static final DeferredItem<Item> CORROSIVE_WEAPON_CHEMICAL = ITEMS.registerSimpleItem("corrosive_weapon_chemical");
    public static final DeferredItem<Item> CHORUS_CHEMICAL = ITEMS.registerSimpleItem("chorus_chemical");
    public static final DeferredItem<Item> SCULK_CHEMICAL = ITEMS.registerSimpleItem("sculk_chemical");
    public static final DeferredItem<Item> GLOOM_WEAPON_CHEMICAL = ITEMS.registerSimpleItem("gloom_weapon_chemical");
    public static final DeferredItem<Item> TUNGSTEN_TRIOXIDE = ITEMS.registerSimpleItem("tungsten_trioxide");
    public static final DeferredItem<Item> RHENIUM_7_OXIDE = ITEMS.registerSimpleItem("rhenium_7_oxide");
    public static final DeferredItem<Item> AMMONIUM_PERRHENATE = ITEMS.registerSimpleItem("ammonium_perrhenate");

    // Upgrade
    public static final DeferredItem<Item> EMPTY_UPGRADE_MODULE = ITEMS.registerSimpleItem("empty_upgrade_module");
    public static final DeferredItem<UpgradeModuleItem> UPGRADE_MODULE = ITEMS.registerItem("upgrade_module", UpgradeModuleItem::new, Item.Properties::fireResistant);

    // Data holding 'cards'
    public static final DeferredItem<Item> EMPTY_FABRICATION_BLUEPRINT = registerSimpleLore("empty_fabrication_blueprint");
    public static final DeferredItem<FabricationBlueprintItem> FABRICATION_BLUEPRINT = ITEMS.registerItem("fabrication_blueprint", FabricationBlueprintItem::new, properties -> properties.stacksTo(1));
    public static final DeferredItem<IOConfigCardItem> ITEMS_IO_CONFIG_CARD = ITEMS.registerItem("items_io_config_card", properties -> new IOConfigCardItem(properties, ResourceType.ITEMS), properties -> properties.stacksTo(1));
    public static final DeferredItem<IOConfigCardItem> ENERGY_IO_CONFIG_CARD = ITEMS.registerItem("energy_io_config_card", properties -> new IOConfigCardItem(properties, ResourceType.ENERGY), properties -> properties.stacksTo(1));
    public static final DeferredItem<IOConfigCardItem> FLUIDS_IO_CONFIG_CARD = ITEMS.registerItem("fluids_io_config_card", properties -> new IOConfigCardItem(properties, ResourceType.FLUIDS), properties -> properties.stacksTo(1));

    // Signature weapons
    public static final DeferredItem<WayfinderItem> WAYFINDER = upgradableGear(LTXIIdentifiers.ID_WAYFINDER, WayfinderItem::new, properties -> properties
            .component(LimaCoreDataComponents.ENERGY_CAPACITY, 50_000)
            .component(LimaCoreDataComponents.ENERGY_USAGE, 5000)
            .component(LTXIDataComponents.LIGHT_COLORS, LightColors.DEFAULT_WEAPON_COLORS)
            .component(LTXIDataComponents.LIGHT_CHANNELS, LightChannels.DEFAULT_WEAPON_CHANNELS));
    public static final DeferredItem<SerenityItem> SERENITY = upgradableGear(LTXIIdentifiers.ID_SERENITY, SerenityItem::new, properties -> properties
            .component(DataComponents.USE_EFFECTS, new UseEffects(true, true, 1f))
            .component(LimaCoreDataComponents.ENERGY_CAPACITY, 100_000)
            .component(LimaCoreDataComponents.ENERGY_USAGE, 10_000)
            .component(LTXIDataComponents.LIGHT_COLORS, LightColors.DEFAULT_WEAPON_COLORS)
            .component(LTXIDataComponents.LIGHT_CHANNELS, LightChannels.DEFAULT_WEAPON_CHANNELS));
    public static final DeferredItem<MirageItem> MIRAGE = upgradableGear(LTXIIdentifiers.ID_MIRAGE, MirageItem::new, properties -> properties
            .component(LimaCoreDataComponents.ENERGY_CAPACITY, 150_000)
            .component(LimaCoreDataComponents.ENERGY_USAGE, 10_000)
            .component(LTXIDataComponents.LIGHT_COLORS, LightColors.DEFAULT_WEAPON_COLORS)
            .component(LTXIDataComponents.LIGHT_CHANNELS, LightChannels.DEFAULT_WEAPON_CHANNELS));
    public static final DeferredItem<AuroraItem> AURORA = upgradableGear(LTXIIdentifiers.ID_AURORA, AuroraItem::new, properties -> properties
            .component(LimaCoreDataComponents.ENERGY_CAPACITY, 2_500_000)
            .component(LimaCoreDataComponents.ENERGY_USAGE, 500_000)
            .component(LTXIDataComponents.MAX_HITS, 5)
            .component(LTXIDataComponents.BLOCK_PIERCE, 0.5d)
            .component(LTXIDataComponents.LIGHT_COLORS, LightColors.DEFAULT_WEAPON_COLORS)
            .component(LTXIDataComponents.LIGHT_CHANNELS, LightChannels.DEFAULT_WEAPON_CHANNELS));
    public static final DeferredItem<HanabiItem> HANABI = upgradableGear(LTXIIdentifiers.ID_HANABI, HanabiItem::new, properties -> properties
            .component(LimaCoreDataComponents.ENERGY_CAPACITY, 20_000_000)
            .component(LimaCoreDataComponents.ENERGY_USAGE, 10_000_000)
            .component(LTXIDataComponents.LIGHT_COLORS, LightColors.DEFAULT_WEAPON_COLORS)
            .component(LTXIDataComponents.LIGHT_CHANNELS, LightChannels.DEFAULT_WEAPON_CHANNELS)
            .component(LTXIDataComponents.GRENADE_TYPE, GrenadeType.SPARKLER));
    public static final DeferredItem<StargazerItem> STARGAZER = upgradableGear(LTXIIdentifiers.ID_STARGAZER, StargazerItem::new, properties -> properties
            .component(LimaCoreDataComponents.ENERGY_CAPACITY, 2_500_000)
            .component(LimaCoreDataComponents.ENERGY_USAGE, 500_000)
            .component(LTXIDataComponents.MAX_HITS, 2)
            .component(LTXIDataComponents.BLOCK_PIERCE, 0.34d)
            .component(LTXIDataComponents.LIGHT_COLORS, LightColors.DEFAULT_WEAPON_COLORS)
            .component(LTXIDataComponents.LIGHT_CHANNELS, LightChannels.DEFAULT_WEAPON_CHANNELS));
    public static final DeferredItem<DaybreakItem> DAYBREAK = upgradableGear(LTXIIdentifiers.ID_DAYBREAK, DaybreakItem::new, properties -> properties
            .component(LimaCoreDataComponents.ENERGY_CAPACITY, 20_000_000)
            .component(LimaCoreDataComponents.ENERGY_USAGE, 10_000_000)
            .component(LTXIDataComponents.LIGHT_COLORS, LightColors.DEFAULT_WEAPON_COLORS)
            .component(LTXIDataComponents.LIGHT_CHANNELS, LightChannels.DEFAULT_WEAPON_CHANNELS));
    public static final DeferredItem<NovaItem> NOVA = upgradableGear(LTXIIdentifiers.ID_NOVA, NovaItem::new, properties -> properties
            .component(LimaCoreDataComponents.ENERGY_CAPACITY, 50_000_000)
            .component(LimaCoreDataComponents.ENERGY_USAGE, 25_000_000)
            .component(LTXIDataComponents.MAX_HITS, 100)
            .component(LTXIDataComponents.BLOCK_PIERCE, 1.4143d)
            .component(LTXIDataComponents.LIGHT_COLORS, LightColors.DEFAULT_WEAPON_COLORS)
            .component(LTXIDataComponents.LIGHT_CHANNELS, LightChannels.DEFAULT_WEAPON_CHANNELS));

    // Ore group materials
    public static final Map<BuiltInOres, DeferredItem<Item>> CRUSHED_ORES = registerOreGroup(s -> "crushed_" + s + "_ore");
    public static final Map<BuiltInOres, DeferredItem<Item>> WASHED_ORES = registerOreGroup(s -> "washed_" + s + "_ore");
    public static final Map<BuiltInOres, DeferredItem<Item>> ORE_CHUNKS = registerOreGroup(s -> s + "_ore_chunk");
    public static final Map<BuiltInOres, DeferredItem<Item>> ORE_SOLUTIONS = registerOreGroup(s -> s + "_ore_solution");
    public static final Map<BuiltInOres, DeferredItem<Item>> ORE_CRYSTALS = registerOreGroup(s -> s + "_ore_crystal");

    // Helpers

    private static <B extends Block, I extends BlockItem> DeferredItem<I> upgradableBlockItem(DeferredBlock<B> holder, BiFunction<B, Item.Properties, I> factory, UnaryOperator<Item.Properties> properties)
    {
        return ITEMS.registerCustomBlockItem(holder.getId().getPath(), holder, factory, p -> properties.apply(p)
                .stacksTo(1)
                .component(LTXIDataComponents.UPGRADES, Upgrades.EMPTY));
    }

    private static DeferredItem<MachineBlockItem> simpleMachineBlock(DeferredBlock<?> holder)
    {
        return upgradableBlockItem(holder, (b, p) -> new MachineBlockItem(b, p, false), UnaryOperator.identity());
    }

    private static DeferredItem<MeshMachineBlockItem> meshMachineBlock(DeferredBlock<? extends PrimaryMeshBlock> holder)
    {
        return upgradableBlockItem(holder, MeshMachineBlockItem::new, UnaryOperator.identity());
    }

    private static DeferredItem<MachineBlockItem> turretBlockItem(DeferredBlock<?> holder)
    {
        return upgradableBlockItem(holder, (b, p) -> new MachineBlockItem(b, p, true), properties -> properties.rarity(LTXIItemRarities.ltxGearRarity()));
    }

    private static DeferredItem<Item> registerSimpleLore(String name, UnaryOperator<Item.Properties> properties)
    {
        return ITEMS.register(name, key -> new Item(properties.apply(new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM, key))
                .component(DataComponents.LORE, new ItemLore(List.of(Component.translatable(key.toLanguageKey(LTXILangKeys.ITEM_LORE_PREFIX))
                        .withStyle(Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(false))))))));
    }

    private static DeferredItem<Item> registerSimpleLore(String name)
    {
        return registerSimpleLore(name, UnaryOperator.identity());
    }

    private static <T extends Item> DeferredItem<T> upgradableGear(String name, Function<Item.Properties, T> constructor, UnaryOperator<Item.Properties> properties)
    {
        return ITEMS.registerItem(name, constructor, p -> properties.apply(p)
                .stacksTo(1).fireResistant().rarity(LTXIItemRarities.ltxGearRarity())
                .component(LTXIDataComponents.UPGRADES, Upgrades.EMPTY));
    }

    private static <T extends Item> DeferredItem<T> upgradableGear(String name, Function<Item.Properties, T> constructor)
    {
        return upgradableGear(name, constructor, UnaryOperator.identity());
    }

    private static <T extends Item> DeferredItem<T> epsilonTool(String name, Function<Item.Properties, T> constructor)
    {
        return upgradableGear(name, constructor, p -> p
                .component(LTXIDataComponents.LIGHT_COLORS, LightColors.DEFAULT_TOOL_COLORS)
                .component(LTXIDataComponents.LIGHT_CHANNELS, LightChannels.DEFAULT_TOOL_CHANNELS));
    }

    private static DeferredItem<BucketItem> registerBucket(Holder<Fluid> holder)
    {
        return ITEMS.registerItem(LimaRegistryUtil.getNonNullRegistryId(holder).getPath() + "_bucket", properties -> new BucketItem(holder.value(), properties), properties -> properties.stacksTo(1));
    }

    private static Map<BuiltInOres, DeferredItem<Item>> registerOreGroup(UnaryOperator<String> nameFunction)
    {
        return LimaCollectionsUtil.fillAndCreateImmutableEnumMap(BuiltInOres.class, e -> ITEMS.registerSimpleItem(nameFunction.apply(e.getSerializedName())));
    }
}