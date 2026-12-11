package liedge.ltxindustries.data.generation;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.math.Axis;
import com.mojang.math.Transformation;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import liedge.limacore.client.model.ExtendedCuboidBuilder;
import liedge.limacore.client.model.ItemModelPipeline;
import liedge.limacore.client.renderer.LimaSpecialModelRenderer;
import liedge.limacore.client.util.LimaModelsUtil;
import liedge.limacore.data.LimaCoreCodecs;
import liedge.limacore.lib.ModResources;
import liedge.limacore.util.LimaRegistryUtil;
import liedge.ltxindustries.LTXIConstants;
import liedge.ltxindustries.block.LTXIBlockProperties;
import liedge.ltxindustries.block.MachineState;
import liedge.ltxindustries.client.model.custom.EnergyDisplayModel;
import liedge.ltxindustries.client.model.item.LightColorTint;
import liedge.ltxindustries.client.model.item.WeaponItemModel;
import liedge.ltxindustries.client.renderer.LimaKeyframeTrack;
import liedge.ltxindustries.client.renderer.blockentity.EnergyCellArrayRenderer;
import liedge.ltxindustries.client.renderer.item.EnergyDisplaysSpecialRenderer;
import liedge.ltxindustries.client.renderer.item.StargazerSightRenderer;
import liedge.ltxindustries.client.renderer.item.TankSpecialRenderer;
import liedge.ltxindustries.client.renderer.item.WeaponSpecialRenderer;
import liedge.ltxindustries.data.LightColors;
import liedge.ltxindustries.item.weapon.WeaponItem;
import liedge.ltxindustries.lib.BuiltInOres;
import liedge.ltxindustries.registry.game.LTXIBlocks;
import liedge.ltxindustries.registry.game.LTXIFluids;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.*;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.properties.conditional.FishingRodCast;
import net.minecraft.client.renderer.item.properties.numeric.UseCycle;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.data.BlockFamily;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.util.EasingType;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.client.model.generators.loaders.CompositeModelBuilder;
import net.neoforged.neoforge.client.model.generators.template.CustomLoaderBuilder;
import net.neoforged.neoforge.client.model.generators.template.ExtendedModelTemplateBuilder;
import net.neoforged.neoforge.client.model.item.DynamicFluidContainerModel;
import net.neoforged.neoforge.registries.DeferredItem;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Stream;

import static liedge.ltxindustries.LTXIndustries.RESOURCES;
import static liedge.ltxindustries.registry.game.LTXIItems.*;

class ModelsGen extends ModelProvider
{
    // Common resources
    private final ModResources resources;
    private final int waterTint = 0x3f76e4;

    // Block families
    private final BlockFamily peridotiteFamily = new BlockFamily.Builder(LTXIBlocks.PERIDOTITE.get())
            .stairs(LTXIBlocks.PERIDOTITE_STAIRS.get())
            .slab(LTXIBlocks.PERIDOTITE_SLAB.get())
            .wall(LTXIBlocks.PERIDOTITE_WALL.get())
            .getFamily();
    private final BlockFamily polishedPeridotiteFamily = new BlockFamily.Builder(LTXIBlocks.POLISHED_PERIDOTITE.get())
            .stairs(LTXIBlocks.POLISHED_PERIDOTITE_STAIRS.get())
            .slab(LTXIBlocks.POLISHED_PERIDOTITE_SLAB.get())
            .wall(LTXIBlocks.POLISHED_PERIDOTITE_WALL.get())
            .getFamily();

    ModelsGen(PackOutput output, ModResources resources)
    {
        super(output, resources.modid());
        this.resources = resources;
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels)
    {
        registerBlockModels(blockModels);
        registerItemModels(itemModels);
    }

    private void registerItemModels(ItemModelGenerators models)
    {
        registerFlatModels(models,
                // Raw ores
                RAW_TITANIUM,
                RAW_SILVER,
                RAW_OLIVINE,
                RAW_FLUORITE,
                RAW_NIOBIUM,
                RAW_TUNGSTITE,
                RAW_RHENIITE,
                // Ingots
                TITANIUM_INGOT,
                SILVER_INGOT,
                NIOBIUM_INGOT,
                RHENIUM_INGOT,
                SILICON_INGOT,
                SLATESTEEL_INGOT,
                TUNGSTEN_SLATESTEEL_INGOT,
                // Synthetic Resources
                POLYMER,
                FLUOROPOLYMER,
                SILICONE_RUBBER,
                // Gems
                OLIVINE,
                FLUORITE,
                PYROXENE,
                // Nuggets
                TITANIUM_NUGGET,
                SILVER_NUGGET,
                NIOBIUM_NUGGET,
                SLATESTEEL_NUGGET,
                // Dusts
                TITANIUM_DUST,
                SILVER_DUST,
                NIOBIUM_DUST,
                RHENIUM_DUST,
                CARBON_DUST,
                SODIUM_DUST,
                SILICON_DUST,
                PHOSPHORUS_DUST,
                SULFUR_DUST,
                SLATESTEEL_DUST,
                TUNGSTEN_SLATESTEEL_DUST,
                DEEPSLATE_DUST,
                PERIDOTITE_DUST,
                RESINOUS_BIOMASS,
                ACIDIC_BIOMASS,
                // Plants
                SPARK_FRUIT,
                VITRIOL_BERRIES,
                LTX_LIME_PIGMENT,
                ENERGY_BLUE_PIGMENT,
                ELECTRIC_CHARTREUSE_PIGMENT,
                CORROSIVE_GREEN_PIGMENT,
                GLOOM_BLUE_PIGMENT,
                // Gears
                TITANIUM_GEAR,
                SLATESTEEL_GEAR,
                // Plates
                COPPER_PLATE,
                GOLD_PLATE,
                TITANIUM_PLATE,
                SILVER_PLATE,
                NIOBIUM_PLATE,
                RHENIUM_PLATE,
                SILICON_PLATE,
                SLATESTEEL_PLATE,
                TUNGSTEN_SLATESTEEL_PLATE,
                // Polymer/Rubber Sheets
                POLYMER_SHEET,
                FLUOROPOLYMER_SHEET,
                // Components
                SMALL_VOLTAIC_CELL,
                MEDIUM_VOLTAIC_CELL,
                LARGE_VOLTAIC_CELL,
                CIRCUIT_BOARD,
                ELITE_CIRCUIT_BOARD,
                LOGIC_CORE,
                NANO_LOGIC_CORE,
                T1_CIRCUIT,
                T2_CIRCUIT,
                T3_CIRCUIT,
                T4_CIRCUIT,
                T5_CIRCUIT,
                OPTICAL_TECH_PART,
                IMPULSE_TECH_PART,
                LASER_TECH_PART,
                WONDERLAND_HEAD,
                WONDERLAND_BODY,
                WONDERLAND_LEGS,
                WONDERLAND_FEET,
                CORROSIVE_WEAPON_CHEMICAL,
                CHORUS_CHEMICAL,
                SCULK_CHEMICAL,
                GLOOM_WEAPON_CHEMICAL,
                TUNGSTEN_TRIOXIDE,
                RHENIUM_7_OXIDE,
                AMMONIUM_PERRHENATE,
                EMPTY_UPGRADE_MODULE,
                UPGRADE_MODULE,
                EMPTY_FABRICATION_BLUEPRINT,
                FABRICATION_BLUEPRINT,
                ITEMS_IO_CONFIG_CARD,
                ENERGY_IO_CONFIG_CARD,
                FLUIDS_IO_CONFIG_CARD);

        existingItem(models, MACHINE_HOUSING);

        oreGroupModels(models, CRUSHED_ORES, "crushed_ore");
        oreGroupModels(models, WASHED_ORES, "washed_ore");
        oreGroupModels(models, ORE_CHUNKS, "ore_chunk");
        oreGroupModels(models, ORE_SOLUTIONS, "ore_solution");
        oreGroupModels(models, ORE_CRYSTALS, "ore_crystal");

        // Common tints
        ItemTintSource frameTint = new LightColorTint(LightColors.Channel.PRIMARY);
        ItemTintSource energyTint = new LightColorTint(LightColors.Channel.ENERGY);

        emissiveFlatItem(models, GUIDE_TABLET, null);
        emissiveFlatItem(models, ModelTemplates.FLAT_HANDHELD_ITEM, EPSILON_DRILL, energyTint);
        emissiveFlatItem(models, ModelTemplates.FLAT_HANDHELD_ITEM, EPSILON_SWORD, energyTint);
        emissiveFlatItem(models, ModelTemplates.FLAT_HANDHELD_ITEM, EPSILON_SHOVEL, energyTint);
        emissiveFlatItem(models, ModelTemplates.FLAT_HANDHELD_ITEM, EPSILON_AXE, energyTint);
        emissiveFlatItem(models, ModelTemplates.FLAT_HANDHELD_ITEM, EPSILON_HOE, energyTint);
        emissiveFlatItem(models, ModelTemplates.FLAT_HANDHELD_ITEM, EPSILON_WRENCH, energyTint);
        emissiveFlatItem(models, EPSILON_SHEARS, energyTint);
        emissiveBrush(models, energyTint);
        emissiveFishingRod(models, energyTint);
        emissiveFlatItem(models, ModelTemplates.FLAT_HANDHELD_ITEM, EPSILON_LIGHTER, energyTint);

        LimaKeyframeTrack defRecoilAnim = LimaKeyframeTrack.builder()
                .start(0f, EasingType.OUT_CIRC)
                .frame(0.2f, 1f, EasingType.IN_SINE)
                .end(0f);
        weapon(WAYFINDER)
                .setFrameTint(frameTint)
                .setChamberTint(energyTint)
                .addEnergyDisplays(energyTint, EnergyDisplayModel.create(6.75f, 9f, 13f, 2.5f, 2.5f, 5f, Direction.Axis.Z))
                .setChamberPos(8f, 10.25f, 8.5f)
                .setRecoilProperties(defRecoilAnim, 0.5f, 2.5f)
                .build(models);
        EnergyDisplayModel autoFrameED = EnergyDisplayModel.create(6.75f, -1f, 4f, 2.5f, 7f, 3f, Direction.Axis.Y, EnergyDisplayModel.Rotation.axisAngle(6.75f, 9f, 4f, Direction.Axis.X, -15f));
        weapon(SERENITY)
                .setFrameTint(frameTint)
                .setChamberTint(energyTint)
                .addEnergyDisplays(energyTint, autoFrameED)
                .setChamberPos(8f, 11f, 12.5f)
                .setRecoilProperties(defRecoilAnim, 0.03125f, 0.4f)
                .build(models);
        weapon(MIRAGE)
                .setFrameTint(frameTint)
                .setChamberTint(energyTint)
                .addEnergyDisplays(energyTint, autoFrameED)
                .setChamberPos(8f, 11f, 12.5f)
                .setRecoilProperties(defRecoilAnim, 0.03125f, 0.4f)
                .build(models);
        weapon(AURORA)
                .setFrameTint(frameTint)
                .setChamberTint(energyTint)
                .addEnergyDisplays(energyTint, EnergyDisplayModel.create(6.75f, 0f, 3f, 2.5f, 6f, 3f, Direction.Axis.Y, EnergyDisplayModel.Rotation.axisAngle(6.75f, 9f, 3f, Direction.Axis.X, -15f)))
                .setChamberPos(8f, 11f, 11f)
                .setRecoilProperties(defRecoilAnim, 0.5f, 2.5f)
                .build(models);
        weapon(HANABI)
                .setFrameTint(frameTint)
                .setChamberTint(energyTint)
                .addEnergyDisplays(energyTint, EnergyDisplayModel.create(6.25f, 14.5f, 13f, 3.5f, 5f, 3.5f, Direction.Axis.Y, EnergyDisplayModel.Rotation.axisAngle(8, 13, 13, Direction.Axis.X, 45f)))
                .setChamberPos(8f, 10.75f, 8.5f)
                .setRecoilProperties(defRecoilAnim, 0.5f, 2.5f)
                .build(models);
        weapon(STARGAZER)
                .setFrameTint(frameTint)
                .setChamberTint(energyTint)
                .addExtra(new StargazerSightRenderer.Unbaked(new Vector3f(8f, 14.75f, 12.75f).mul(0.0625f), frameTint))
                .addEnergyDisplays(energyTint, EnergyDisplayModel.create(6.75f, 0f, 4f, 2.5f, 5f, 4f, Direction.Axis.Y, EnergyDisplayModel.Rotation.axisAngle(6.75f, 7f, 4f, Direction.Axis.X, -15f)))
                .setChamberPos(8f, 10f, 6.5f)
                .setRecoilProperties(defRecoilAnim, 0.4f, 3f)
                .build(models);
        weapon(DAYBREAK)
                .setFrameTint(frameTint)
                .setChamberTint(energyTint)
                .addEnergyDisplays(energyTint, EnergyDisplayModel.create(6f, 17f, 11f, 4f, 5f, 4f, Direction.Axis.Y, EnergyDisplayModel.Rotation.axisAngle(8f, 14f, 11f, Direction.Axis.X, 45f)))
                .setChamberPos(8f, 12f, 5.5f)
                .setRecoilProperties(defRecoilAnim, 0.625f, 2f)
                .build(models);
        LimaKeyframeTrack novaRecoil = LimaKeyframeTrack.builder()
                .start(0f, EasingType.OUT_CIRC)
                .frame(0.2f, 1f, EasingType.CONSTANT)
                .frame(0.3f, 1f, EasingType.IN_SINE)
                .end(0f);
        weapon(NOVA)
                .setFrameTint(frameTint)
                .setChamberTint(energyTint)
                .setChamberPos(8f, 10f, 9.5f)
                .setRecoilProperties(novaRecoil, 0.375f, 15f)
                .build(models);

        bucket(models, HYDROGEN_BUCKET, LTXIFluids.HYDROGEN);
        bucket(models, NITROGEN_BUCKET, LTXIFluids.NITROGEN);
        bucket(models, OXYGEN_BUCKET, LTXIFluids.OXYGEN);
        bucket(models, CHLORINE_BUCKET, LTXIFluids.CHLORINE);
        bucket(models, ARGON_BUCKET, LTXIFluids.ARGON);
        bucket(models, METHANE_BUCKET, LTXIFluids.METHANE);
        bucket(models, SULPHURINE_BUCKET, LTXIFluids.SULPHURINE);
        bucket(models, SEA_WATER_BUCKET, LTXIFluids.SEA_WATER);
        bucket(models, AMMONIA_BUCKET, LTXIFluids.AMMONIA);
        bucket(models, HYDROCHLORIC_ACID_BUCKET, LTXIFluids.HYDROCHLORIC_ACID);
        bucket(models, SULFURIC_ACID_BUCKET, LTXIFluids.SULFURIC_ACID);
        bucket(models, HYDROFLUORIC_ACID_BUCKET, LTXIFluids.HYDROFLUORIC_ACID);
        bucket(models, SILICONE_OIL_BUCKET, LTXIFluids.SILICONE_OIL);
    }

    private void registerBlockModels(BlockModelGenerators models)
    {
        models.createTrivialCube(LTXIBlocks.TITANIUM_ORE.get());
        models.createTrivialCube(LTXIBlocks.DEEPSLATE_TITANIUM_ORE.get());
        models.createTrivialCube(LTXIBlocks.SILVER_ORE.get());
        models.createTrivialCube(LTXIBlocks.DEEPSLATE_SILVER_ORE.get());
        createEmissiveOre(models, Blocks.END_STONE, LTXIBlocks.NIOBIUM_ORE);
        models.createTrivialCube(LTXIBlocks.RAW_TITANIUM_BLOCK.get());
        models.createTrivialCube(LTXIBlocks.RAW_SILVER_BLOCK.get());
        models.createTrivialCube(LTXIBlocks.RAW_NIOBIUM_BLOCK.get());
        createOreCluster(models, LTXIBlocks.RAW_TITANIUM_CLUSTER, Blocks.SMOOTH_BASALT, LTXIBlocks.RAW_TITANIUM_BLOCK.get());
        createOreCluster(models, LTXIBlocks.RAW_SILVER_CLUSTER, Blocks.STONE, LTXIBlocks.RAW_SILVER_BLOCK.get());
        createOreCluster(models, LTXIBlocks.RAW_NIOBIUM_CLUSTER, Blocks.END_STONE, LTXIBlocks.RAW_NIOBIUM_BLOCK.get());
        models.createTrivialCube(LTXIBlocks.TITANIUM_BLOCK.get());
        models.createTrivialCube(LTXIBlocks.SILVER_BLOCK.get());
        models.createTrivialCube(LTXIBlocks.NIOBIUM_BLOCK.get());
        models.createTrivialCube(LTXIBlocks.SLATESTEEL_BLOCK.get());
        models.family(peridotiteFamily.getBaseBlock()).generateFor(peridotiteFamily);
        models.family(polishedPeridotiteFamily.getBaseBlock()).generateFor(polishedPeridotiteFamily);
        createNeonLights(models);
        models.createTrivialCube(LTXIBlocks.TITANIUM_PANEL.get());
        models.createTrivialCube(LTXIBlocks.SMOOTH_TITANIUM_PANEL.get());
        models.createTrivialCube(LTXIBlocks.TILED_TITANIUM_PANEL.get());
        models.createTrivialCube(LTXIBlocks.TITANIUM_GLASS.get());
        models.createTrivialCube(LTXIBlocks.GLACIA_GLASS.get());
        models.createTrivialCube(LTXIBlocks.SLATESTEEL_PANEL.get());
        models.createTrivialCube(LTXIBlocks.SMOOTH_SLATESTEEL_PANEL.get());
        models.createTrivialCube(LTXIBlocks.TILED_SLATESTEEL_PANEL.get());

        createSparkFruit(models);
        createBerryVines(models, LTXIBlocks.BILEVINE);
        createBerryVines(models, LTXIBlocks.BILEVINE_PLANT);
        createGloomShroom(models);

        createIdentityMachine(models, LTXIBlocks.UPGRADE_STATION);
        createEnergyCellArray(models, LTXIBlocks.ENERGY_CELL_ARRAY, LTXIConstants.REM_BLUE);
        createEnergyCellArray(models, LTXIBlocks.INFINITE_ENERGY_CELL_ARRAY, LTXIConstants.CREATIVE_PINK);
        createIdentityMachine(models, LTXIBlocks.PORTABLE_TANK, id ->
                ItemModelUtils.composite(ItemModelUtils.plainModel(id), ItemModelUtils.specialModel(id, TankSpecialRenderer.Unbaked.INSTANCE)));
        createIdentityMachine(models, LTXIBlocks.INFINITE_WATER_TANK, id -> ItemModelUtils.tintedModel(id, ItemModelUtils.constantTint(waterTint)));
        createIdentityMachine(models, LTXIBlocks.INFINITE_LAVA_TANK);

        createBasicBinaryMachine(models, LTXIBlocks.DIGITAL_FURNACE, Templates.BASIC_MACHINE_IDLE, Templates.BASIC_MACHINE_ACTIVE);
        createBasicBinaryMachine(models, LTXIBlocks.DIGITAL_SMOKER, Templates.BASIC_MACHINE_IDLE, Templates.BASIC_MACHINE_ACTIVE);
        createBasicBinaryMachine(models, LTXIBlocks.DIGITAL_BLAST_FURNACE, Templates.BASIC_MACHINE_IDLE, Templates.BASIC_MACHINE_ACTIVE);
        createCompositeBinaryMachine(models, LTXIBlocks.GRINDER,
                List.of(Parts.EMISSIVE_ACTIVE, "front_crusher", "rear_crusher"), List.of("front_crusher", "rear_crusher"), List.of(Parts.EMISSIVE_ACTIVE));
        createCompositeBinaryMachine(models, LTXIBlocks.MATERIAL_PRESS, List.of(Parts.EMISSIVE_ACTIVE, "hammer"), List.of("hammer"), List.of(Parts.EMISSIVE_ACTIVE));
        createCompositeBinaryMachine(models, LTXIBlocks.ARC_FURNACE, List.of(Parts.EMISSIVE_ACTIVE), List.of(), List.of(Parts.EMISSIVE_ACTIVE));
        createCompositeBinaryMachine(models, LTXIBlocks.HYDROSIEVE,
                List.of(Parts.EMISSIVE_ACTIVE, Parts.IMPELLER, "water"), List.of(Parts.IMPELLER), List.of(Parts.EMISSIVE_ACTIVE, "water"));
        createCompositeBinaryMachine(models, LTXIBlocks.ELECTROCENTRIFUGE, List.of(Parts.EMISSIVE_ACTIVE, "tubes"), List.of("tubes"), List.of(Parts.EMISSIVE_ACTIVE));
        createCompositeBinaryMachine(models, LTXIBlocks.MIXER, List.of(Parts.EMISSIVE_ACTIVE, "blades"), List.of("blades"), List.of(Parts.EMISSIVE_ACTIVE));
        createCompositeBinaryMachine(models, LTXIBlocks.VOLTAIC_INJECTOR, List.of(Parts.EMISSIVE_ACTIVE), List.of(), List.of(Parts.EMISSIVE_ACTIVE));
        createCompositeBinaryMachine(models, LTXIBlocks.CHEM_LAB, List.of(Parts.EMISSIVE_ACTIVE, "fluid"), List.of(), List.of("fluid", Parts.EMISSIVE_ACTIVE));
        createCompositeBinaryMachine(models, LTXIBlocks.ASSEMBLER, List.of(Parts.EMISSIVE_ACTIVE, "belt_active"), List.of("belt_idle"), List.of(Parts.EMISSIVE_ACTIVE, "belt_active"));
        createCompositeBinaryMachine(models, LTXIBlocks.GEO_SYNTHESIZER, List.of(Parts.EMISSIVE_ACTIVE), List.of(), List.of(Parts.EMISSIVE_ACTIVE), null, id -> ItemModelUtils.tintedModel(id, ItemModelUtils.constantTint(waterTint)));
        createIdentityMachine(models, LTXIBlocks.FABRICATOR);
        createIdentityMachine(models, LTXIBlocks.AUTO_FABRICATOR);
        createCompositeBinaryMachine(models, LTXIBlocks.ATMOSPHERIC_SCRUBBER, List.of(Parts.EMISSIVE_ACTIVE, Parts.IMPELLER), List.of(Parts.IMPELLER), List.of(Parts.EMISSIVE_ACTIVE));
        createCompositeBinaryMachine(models, LTXIBlocks.DIGITAL_GARDEN, List.of(Parts.EMISSIVE_ACTIVE, "water"), List.of(), List.of(Parts.EMISSIVE_ACTIVE, "water"));
        createCompositeBinaryMachine(models, LTXIBlocks.ELECTROKINETIC_MINER, List.of(Parts.EMISSIVE_ACTIVE), List.of(), List.of(Parts.EMISSIVE_ACTIVE));
        createCompositeBinaryMachine(models, LTXIBlocks.PORTABLE_GENERATOR, List.of(Parts.EMISSIVE_ACTIVE), List.of(), List.of(Parts.EMISSIVE_ACTIVE));
        createCompositeBinaryMachine(models, LTXIBlocks.SOLAR_PANEL, List.of(Parts.EMISSIVE_ACTIVE), List.of(), List.of(Parts.EMISSIVE_ACTIVE));
        Transformation turbineTransform = new Transformation(new Vector3f(-1, 0, 1), Axis.YP.rotationDegrees(-90f), null, null);
        createCompositeBinaryMachine(models, LTXIBlocks.GAS_TURBINE, List.of(Parts.EMISSIVE_ACTIVE, "blades"), List.of("blades"), List.of(Parts.EMISSIVE_ACTIVE), turbineTransform, ItemModelUtils::plainModel);
        createCompositeBinaryMachine(models, LTXIBlocks.REPAIR_STATION, List.of(Parts.EMISSIVE_ACTIVE), List.of(), List.of(Parts.EMISSIVE_ACTIVE));

        createTurretBlock(models, LTXIBlocks.ARC_TURRET);
        createTurretBlock(models, LTXIBlocks.ROCKET_TURRET);
        createTurretBlock(models, LTXIBlocks.RAILGUN_TURRET);

        createGlowstick(models);
        models.blockStateOutput.accept(MultiVariantGenerator.dispatch(LTXIBlocks.MESH_BLOCK.get(), BlockModelGenerators.plainVariant(Templates.MACHINE_BLOCK.model.orElseThrow())));

        // Block entity parts
        createBEPart(models, LTXIBlocks.GRINDER.get(), "_front_crusher", false, Parts.FRAME, Parts.EMISSIVE_IDLE, Parts.EMISSIVE_ACTIVE, "rear_crusher");
        createBEPart(models, LTXIBlocks.GRINDER.get(), "_rear_crusher", false, Parts.FRAME, Parts.EMISSIVE_IDLE, Parts.EMISSIVE_ACTIVE, "front_crusher");
        createBEPart(models, LTXIBlocks.MATERIAL_PRESS.get(), "_hammer", true, Parts.FRAME, Parts.EMISSIVE_IDLE, Parts.EMISSIVE_ACTIVE);
        createBEPart(models, LTXIBlocks.HYDROSIEVE.get(), "_impeller", false, Parts.FRAME, Parts.EMISSIVE_IDLE, Parts.EMISSIVE_ACTIVE, "water");
        createBEPart(models, LTXIBlocks.ELECTROCENTRIFUGE.get(), "_tubes", true, Parts.FRAME, Parts.EMISSIVE_IDLE, Parts.EMISSIVE_ACTIVE);
        createBEPart(models, LTXIBlocks.MIXER.get(), "_blades", false, Parts.FRAME, Parts.EMISSIVE_IDLE, Parts.EMISSIVE_ACTIVE);
        createBEPart(models, LTXIBlocks.ATMOSPHERIC_SCRUBBER.get(), "_impeller", false, Parts.FRAME, Parts.EMISSIVE_IDLE, Parts.EMISSIVE_ACTIVE);
        createBEPart(models, LTXIBlocks.GAS_TURBINE.get(), "_blades", false, Parts.FRAME, Parts.EMISSIVE_IDLE, Parts.EMISSIVE_ACTIVE);
    }

    private void createEmissiveOre(BlockModelGenerators models, Block particleBlock, Holder<Block> holder)
    {
        Block block = holder.value();
        TextureMapping textures = new TextureMapping()
                .put(Textures.BASE, TextureMapping.getBlockTexture(block, "_base"))
                .put(Textures.EMISSIVE, TextureMapping.getBlockTexture(block, "_emissive"))
                .put(TextureSlot.PARTICLE, TextureMapping.getBlockTexture(particleBlock));
        models.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(
                Templates.EMISSIVE_ORE.create(block, textures, models.modelOutput))));
    }

    private void createOreCluster(BlockModelGenerators models, Holder<Block> holder, Block baseBlock, Block rawOreBlock)
    {
        Block block = holder.value();
        TextureMapping textures = new TextureMapping()
                .put(Textures.BASE, TextureMapping.getBlockTexture(baseBlock))
                .put(Textures.ORE, TextureMapping.getBlockTexture(rawOreBlock));
        models.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(
                Templates.ORE_CLUSTER.create(block, textures, models.modelOutput))).with(BlockModelGenerators.ROTATIONS_COLUMN_WITH_FACING));
    }

    private void createNeonLights(BlockModelGenerators models)
    {
        ModelTemplate template = new ModelTemplate(Optional.of(resources.id("block/neon_light")), Optional.empty(), TextureSlot.ALL);

        for (Holder<Block> holder : LTXIBlocks.NEON_LIGHTS.values())
        {
            Block block = holder.value();
            Identifier model = template.create(block, TextureMapping.cube(block), models.modelOutput);
            models.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(model)));
            models.registerSimpleItemModel(block, model);
        }
    }

    private void createGlowstick(BlockModelGenerators models)
    {
        Block block = LTXIBlocks.GLOWSTICK.get();
        MultiVariant variant = BlockModelGenerators.plainVariant(resources.id("block/glowstick"));
        models.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, variant).with(BlockModelGenerators.ROTATIONS_COLUMN_WITH_FACING));
    }

    @Override
    protected Stream<? extends Holder<Item>> getKnownItems()
    {
        return super.getKnownItems().filter(o -> !(o.value() instanceof WeaponItem));
    }

    // Helpers
    private void registerFlatModels(ItemModelGenerators models, ItemLike... items)
    {
        for (ItemLike item : items)
        {
            models.generateFlatItem(item.asItem(), ModelTemplates.FLAT_ITEM);
        }
    }

    private void existingItem(ItemModelGenerators models, ItemLike item)
    {
        models.itemModelOutput.accept(item.asItem(), ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(item.asItem())));
    }

    private ItemModel.Unbaked emissiveFlatModel(BiConsumer<Identifier, ModelInstance> output, ModelTemplate template, Identifier rootPath, @Nullable Identifier baseTexture, @Nullable Identifier emissiveTexture, @Nullable ItemTintSource emissiveTint)
    {
        Identifier modelPath = rootPath.withPrefix("item/");
        Identifier basePath = modelPath.withSuffix("_base");
        Identifier emissivePath = modelPath.withSuffix("_emissive");

        basePath = template.create(basePath, Textures.layer0(basePath, baseTexture), output);
        emissivePath = template.extend().customLoader(ExtendedCuboidBuilder::new, ExtendedCuboidBuilder::forceEmissiveQuads).build()
                .create(emissivePath, Textures.layer0(emissivePath, emissiveTexture), output);

        ItemModel.Unbaked emissiveModel = emissiveTint != null ? ItemModelUtils.tintedModel(emissivePath, emissiveTint) : ItemModelUtils.plainModel(emissivePath);
        return ItemModelUtils.composite(ItemModelUtils.plainModel(basePath), emissiveModel);
    }

    private void emissiveFlatItem(ItemModelGenerators models, ModelTemplate template, Holder<Item> holder, @Nullable ItemTintSource emissiveTint)
    {
        Item item = holder.value();
        Identifier id = LimaRegistryUtil.getItemId(item);

        models.itemModelOutput.accept(item, emissiveFlatModel(models.modelOutput, template, id, null, null, emissiveTint));
    }

    private void emissiveFlatItem(ItemModelGenerators models, Holder<Item> holder, @Nullable ItemTintSource emissiveTint)
    {
        emissiveFlatItem(models, ModelTemplates.FLAT_ITEM, holder, emissiveTint);
    }

    private void emissiveFishingRod(ItemModelGenerators models, ItemTintSource emissiveTint)
    {
        Item item = EPSILON_FISHING_ROD.asItem();
        Identifier id = LimaRegistryUtil.getItemId(item);

        models.generateBooleanDispatch(item, new FishingRodCast(),
                emissiveFlatModel(models.modelOutput, ModelTemplates.FLAT_HANDHELD_ROD_ITEM, id.withSuffix("_cast"), null, null, emissiveTint),
                emissiveFlatModel(models.modelOutput, ModelTemplates.FLAT_HANDHELD_ROD_ITEM, id, null, null, emissiveTint));
    }

    private void emissiveBrush(ItemModelGenerators models, ItemTintSource emissiveTint)
    {
        Item item = EPSILON_BRUSH.asItem();
        Identifier id = LimaRegistryUtil.getItemId(item);

        Identifier baseTexture = id.withPath(s -> "item/" + s + "_base");
        Identifier emissiveTexture = id.withPath(s -> "item/" + s + "_emissive");

        ItemModel.Unbaked[] brushModels = new ItemModel.Unbaked[4];

        for (int i = 0; i < 4; i++)
        {
            String suffix = i > 0 ? "_brushing_" + (i - 1) : "";
            ModelTemplate template = new ModelTemplate(Optional.of(ModResources.MC.id("item/brush" + suffix)), Optional.empty(), TextureSlot.LAYER0);
            brushModels[i] = emissiveFlatModel(models.modelOutput, template, id.withSuffix(suffix), baseTexture, emissiveTexture, emissiveTint);
        }

        models.itemModelOutput.accept(item, ItemModelUtils.rangeSelect(new UseCycle(10f), 0.1f,
                brushModels[0],
                ItemModelUtils.override(brushModels[1], 0.25f),
                ItemModelUtils.override(brushModels[2], 0.5f),
                ItemModelUtils.override(brushModels[3], 0.75f)));
    }

    private void bucket(ItemModelGenerators models, ItemLike item, Holder<Fluid> fluidHolder)
    {
        DynamicFluidContainerModel.Textures textures = new DynamicFluidContainerModel.Textures(
                Optional.empty(),
                Optional.of(new Material(ModResources.MC.id("item/bucket"))),
                Optional.of(new Material(ModResources.NEOFORGE.id("item/mask/bucket_fluid"))),
                Optional.empty());

        DynamicFluidContainerModel.Unbaked unbaked = new DynamicFluidContainerModel.Unbaked(
                textures,
                fluidHolder.value(),
                true,
                false,
                true);

        models.itemModelOutput.accept(item.asItem(), unbaked);
    }

    private void oreGroupModels(ItemModelGenerators models, Map<BuiltInOres, DeferredItem<Item>> registrations, String texturePrefix)
    {
        registrations.forEach((key, holder) ->
        {
            Item item = holder.value();
            Material material = new Material(resources.id("item/" + texturePrefix + "_" + key.getSerializedName()));
            Identifier model = ModelTemplates.FLAT_ITEM.create(item, TextureMapping.layer0(material), models.modelOutput);

            models.itemModelOutput.accept(item, ItemModelUtils.plainModel(model));
        });
    }

    private WeaponBuilder weapon(Holder<Item> holder)
    {
        Item item = holder.value();
        Identifier id = LimaRegistryUtil.getItemId(item);
        Identifier template = id.withPrefix("item/template/");
        Identifier frame = id.withPath(s -> "item/" + s + "_frame");
        Identifier chamber = id.withPath(s -> "item/" + s + "_chamber");

        return new WeaponBuilder(item, template, frame, chamber);
    }

    private void createSparkFruit(BlockModelGenerators models)
    {
        Block block = LTXIBlocks.SPARK_FRUIT.get();
        MultiVariantGenerator blockState = MultiVariantGenerator.dispatch(block).with(PropertyDispatch.initial(BlockStateProperties.AGE_2).generate(age -> {
            Identifier model = ModelLocationUtils.getModelLocation(block, "_" + age);
            return BlockModelGenerators.plainVariant(model);
        }));
        models.blockStateOutput.accept(blockState);
    }

    private void createBerryVines(BlockModelGenerators models, Holder<Block> holder)
    {
        Block block = holder.value();

        MultiVariant emptyVines = BlockModelGenerators.plainVariant(models.createSuffixedVariant(block, "", ModelTemplates.CROSS, TextureMapping::cross));
        MultiVariant berryVines = BlockModelGenerators.plainVariant(models.createSuffixedVariant(block, "_lit", ModelTemplates.CROSS, TextureMapping::cross));

        MultiVariantGenerator blockState = MultiVariantGenerator.dispatch(block)
                .with(BlockModelGenerators.createBooleanModelDispatch(BlockStateProperties.BERRIES, berryVines, emptyVines));
        models.blockStateOutput.accept(blockState);
    }

    private void createGloomShroom(BlockModelGenerators models)
    {
        Block block = LTXIBlocks.GLOOM_SHROOM.get();
        MultiVariant variant = BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(block));
        models.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, variant));

        Identifier itemModel = ModelTemplates.FLAT_ITEM.create(block.asItem(), TextureMapping.layer0(block), models.modelOutput);
        models.itemModelOutput.accept(block.asItem(), ItemModelUtils.plainModel(itemModel));
    }

    private void createBasicBinaryMachine(BlockModelGenerators models, Holder<Block> holder, ModelTemplate idleTemplate, @Nullable ModelTemplate activeTemplate)
    {
        Block block = holder.value();

        Identifier idleModel = idleTemplate.createWithSuffix(block, idleTemplate.suffix.orElse("_idle"), Textures.idleFront(block), models.modelOutput);
        if (activeTemplate == null) activeTemplate = idleTemplate;
        Identifier activeModel = activeTemplate.createWithSuffix(block, activeTemplate.suffix.orElse("_active"), Textures.activeFront(block), models.modelOutput);

        models.blockStateOutput.accept(binaryMachineState(block, idleModel, activeModel));
        createEmissiveParentItem(models, block, idleModel);
    }

    private void createCompositeBinaryMachine(BlockModelGenerators models, Holder<Block> holder, List<String> idleExclusions, List<String> activeExclusions, List<String> itemExclusions)
    {
        createCompositeBinaryMachine(models, holder, idleExclusions, activeExclusions, itemExclusions, null, ItemModelUtils::plainModel);
    }

    private void createCompositeBinaryMachine(BlockModelGenerators models, Holder<Block> holder, List<String> idleExclusions, List<String> activeExclusions, List<String> itemExclusions,
                                              @Nullable Transformation rootTransform, Function<Identifier, ItemModel.Unbaked> itemMapper)
    {
        Block block = holder.value();
        Identifier parent = ModelLocationUtils.getModelLocation(block);

        Identifier idleModel = ExclusionTemplate.of(parent).exclude(idleExclusions).rt(rootTransform).create(block, "_idle", models.modelOutput);
        Identifier activeModel = ExclusionTemplate.of(parent).exclude(activeExclusions).rt(rootTransform).create(block, "_active", models.modelOutput);
        models.blockStateOutput.accept(binaryMachineState(block, idleModel, activeModel));

        Identifier itemModel = ExclusionTemplate.of(parent).exclude(itemExclusions).emissive().create(block.asItem(), models.modelOutput);
        models.itemModelOutput.accept(block.asItem(), itemMapper.apply(itemModel));
    }

    private void createTurretBlock(BlockModelGenerators models, Holder<Block> holder)
    {
        Block block = holder.value();
        Identifier baseModel = RESOURCES.id("block/turret_base");

        models.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(baseModel)).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));

        Identifier blockModel = ModelLocationUtils.getModelLocation(block);
        Identifier itemModel = Templates.TURRET.extend().customLoader(CompositeModelBuilder::new, o -> o
                .inlineChild("base", unlitParent(baseModel), new TextureMapping())
                .inlineChild("weapons", unlitParent(blockModel), new TextureMapping()))
                .build()
                .create(block.asItem(), new TextureMapping(), models.modelOutput);
        models.itemModelOutput.accept(block.asItem(), ItemModelUtils.plainModel(itemModel));

        createBEPart(models, block, "_swivel", true, "weapons_base", "weapons_emissive");
        createBEPart(models, block, "_weapons", true, "swivel_base", "swivel_emissive");
    }

    private MultiVariantGenerator binaryMachineState(Block block, Identifier idleModel, Identifier activeModel)
    {
        return MultiVariantGenerator.dispatch(block)
                .with(PropertyDispatch.initial(LTXIBlockProperties.BINARY_MACHINE_STATE)
                        .select(MachineState.IDLE, BlockModelGenerators.plainVariant(idleModel))
                        .select(MachineState.ACTIVE, BlockModelGenerators.plainVariant(activeModel)))
                .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING);
    }

    private void createEmissiveParentItem(BlockModelGenerators models, Block block, Identifier blockModel)
    {
        Identifier model = unlitParent(blockModel).create(block.asItem(), new TextureMapping(), models.modelOutput);
        models.itemModelOutput.accept(block.asItem(), ItemModelUtils.plainModel(model));
    }

    private void createIdentityMachine(BlockModelGenerators models, Holder<Block> holder, Function<Identifier, ItemModel.Unbaked> itemModelMapper)
    {
        Block block = holder.value();

        Identifier blockModel = ModelLocationUtils.getModelLocation(block);
        models.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(blockModel))
                .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));

        Identifier itemModel = unlitParent(blockModel).create(block.asItem(), new TextureMapping(), models.modelOutput);
        models.itemModelOutput.accept(block.asItem(), itemModelMapper.apply(itemModel));
    }

    private void createIdentityMachine(BlockModelGenerators models, Holder<Block> holder)
    {
        createIdentityMachine(models, holder, ItemModelUtils::plainModel);
    }

    private void createEnergyCellArray(BlockModelGenerators models, Holder<Block> holder, int tintColor)
    {
        Block block = holder.value();
        Identifier blockModel = ModelLocationUtils.getModelLocation(block);
        models.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(blockModel))
                .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));

        Identifier itemModel = unlitParent(blockModel, true).create(block.asItem(), new TextureMapping(), models.modelOutput);
        LimaSpecialModelRenderer.LimaUnbaked<?> specialModel = new EnergyDisplaysSpecialRenderer.Unbaked(EnergyDisplaysSpecialRenderer.FillSource.ECA, EnergyCellArrayRenderer.createDisplays(), ItemModelUtils.constantTint(tintColor));
        models.itemModelOutput.accept(block.asItem(), ItemModelUtils.composite(ItemModelUtils.plainModel(itemModel), LimaModelsUtil.specialModel(itemModel, specialModel)));
    }

    private ModelTemplate unlitParent(Identifier parent, boolean useEntityPipeline)
    {
        return ExtendedModelTemplateBuilder.builder().parent(parent).customLoader(ExtendedCuboidBuilder::new, builder ->
        {
            if (useEntityPipeline) builder.setModelPipeline(ItemModelPipeline.ENTITY_PIPELINE);
        }).build();
    }

    private ModelTemplate unlitParent(Identifier parent)
    {
        return unlitParent(parent, false);
    }

    private void createBEPart(BlockModelGenerators models, Block block, String suffix, boolean emissive, String... excludedParts)
    {
        ExclusionTemplate template = ExclusionTemplate.of(block).exclude(excludedParts).emissive(emissive);
        Identifier path = LimaRegistryUtil.getBlockId(block).withPath(s -> "block_entity/" + s + suffix);
        template.create(path, new TextureMapping(), models.modelOutput);
    }

    private static class ExclusionTemplate extends ModelTemplate
    {
        static ExclusionTemplate of(Identifier parent)
        {
            return new ExclusionTemplate(parent);
        }

        static ExclusionTemplate of(Block block)
        {
            return new ExclusionTemplate(ModelLocationUtils.getModelLocation(block));
        }

        private static final Codec<Transformation> TRANSFORM_CODEC = RecordCodecBuilder.create(i -> i.group(
                ExtraCodecs.VECTOR3F.optionalFieldOf("translation", new Vector3f()).forGetter(Transformation::translation),
                ExtraCodecs.QUATERNIONF.optionalFieldOf("left_rotation", new Quaternionf()).forGetter(Transformation::leftRotation))
                .apply(i, (t, lr) -> new Transformation(t, lr, null, null)));

        private final List<String> hiddenParts = new ObjectArrayList<>();
        private @Nullable CustomLoaderBuilder custom;
        private @Nullable Transformation rootTransform;

        ExclusionTemplate(Identifier parent)
        {
            super(Optional.of(parent), Optional.empty());
        }

        ExclusionTemplate exclude(List<String> parts)
        {
            hiddenParts.addAll(parts);
            return this;
        }

        ExclusionTemplate exclude(String... parts)
        {
            return exclude(Arrays.asList(parts));
        }

        ExclusionTemplate emissive(boolean emissive)
        {
            this.custom = emissive ? new ExtendedCuboidBuilder() : null;
            return this;
        }

        ExclusionTemplate emissive()
        {
            return emissive(true);
        }

        ExclusionTemplate rt(@Nullable Transformation rootTransform)
        {
            this.rootTransform = rootTransform;
            return this;
        }

        Identifier create(Block block, String suffix, BiConsumer<Identifier, ModelInstance> output)
        {
            return createWithSuffix(block, suffix, new TextureMapping(), output);
        }

        Identifier create(Item item, BiConsumer<Identifier, ModelInstance> output)
        {
            return create(item, new TextureMapping(), output);
        }

        @Override
        public JsonObject createBaseTemplate(Identifier target, Map<TextureSlot, Material> slots)
        {
            JsonObject json = super.createBaseTemplate(target, slots);

            if (custom != null) json = custom.toJson(json);

            if (!hiddenParts.isEmpty())
            {
                JsonObject visibility = new JsonObject();
                hiddenParts.forEach(part -> visibility.addProperty(part, false));
                json.add("visibility", visibility);
            }

            if (rootTransform != null)
            {
                JsonElement rtJson = LimaCoreCodecs.strictEncode(TRANSFORM_CODEC, JsonOps.INSTANCE, rootTransform);
                json.add("transform", rtJson);
            }

            return json;
        }
    }

    private static class WeaponBuilder
    {
        private final Item item;
        private final Identifier template;
        private final Identifier frame;
        private final Identifier chamber;

        private final List<LimaSpecialModelRenderer.LimaUnbaked<?>> frameExtras = new ObjectArrayList<>();
        private @Nullable Vector3fc chamberPos;
        private WeaponSpecialRenderer.@Nullable SpecialUnbaked specialModel;
        private @Nullable ItemTintSource frameTint;
        private @Nullable ItemTintSource chamberTint;

        private WeaponBuilder(Item item, Identifier template, Identifier frame, Identifier chamber)
        {
            this.item = item;
            this.template = template;
            this.frame = frame;
            this.chamber = chamber;
        }

        WeaponBuilder addExtra(LimaSpecialModelRenderer.LimaUnbaked<?> extra)
        {
            frameExtras.add(extra);
            return this;
        }

        WeaponBuilder addEnergyDisplays(ItemTintSource energyTint, EnergyDisplayModel... displays)
        {
            frameExtras.addFirst(new EnergyDisplaysSpecialRenderer.Unbaked(EnergyDisplaysSpecialRenderer.FillSource.WEAPONS, List.of(displays), energyTint));
            return this;
        }

        WeaponBuilder setFrameTint(ItemTintSource frameTint)
        {
            this.frameTint = frameTint;
            return this;
        }

        WeaponBuilder setChamberTint(ItemTintSource chamberTint)
        {
            this.chamberTint = chamberTint;
            return this;
        }

        WeaponBuilder setChamberPos(float x, float y, float z)
        {
            chamberPos = new Vector3f(x, y, z).mul(0.0625f);
            return this;
        }

        WeaponBuilder setRecoilProperties(LimaKeyframeTrack recoilAnimation, float recoilDistance, float recoilAngle)
        {
            this.specialModel = new WeaponSpecialRenderer.SpecialUnbaked(Objects.requireNonNull(chamberPos), recoilAnimation, recoilDistance, recoilAngle);
            return this;
        }

        void build(ItemModelGenerators models)
        {
            models.itemModelOutput.accept(item, new WeaponItemModel.Unbaked(template, frame, chamber, frameExtras,
                    Objects.requireNonNull(specialModel), Objects.requireNonNull(frameTint), Objects.requireNonNull(chamberTint)));
        }
    }

    private static class Templates
    {
        private static final ModelTemplate ORE_CLUSTER = builder("block/raw_ore_cluster").requiredTextureSlot(Textures.BASE).requiredTextureSlot(Textures.ORE).build();
        private static final ModelTemplate EMISSIVE_ORE = builder("block/emissive_ore").requiredTextureSlot(Textures.BASE).requiredTextureSlot(Textures.EMISSIVE)
                .requiredTextureSlot(TextureSlot.PARTICLE).build();

        private static final ModelTemplate MACHINE_BLOCK = builder("block/template/machine").build();
        private static final ModelTemplate BASIC_MACHINE_IDLE = builder("block/basic_machine_idle").requiredTextureSlot(TextureSlot.FRONT).build();
        private static final ModelTemplate BASIC_MACHINE_ACTIVE = builder("block/basic_machine_active").requiredTextureSlot(TextureSlot.FRONT)
                .requiredTextureSlot(Textures.FRONT_EMISSIVE).build();
        private static final ModelTemplate TURRET = builder("block/template/turret").build();

        private static ExtendedModelTemplateBuilder builder(String path)
        {
            return ExtendedModelTemplateBuilder.builder().parent(RESOURCES.id(path));
        }
    }

    private static class Textures
    {
        private static final TextureSlot BASE = TextureSlot.create("base");
        private static final TextureSlot ORE = TextureSlot.create("ore");
        private static final TextureSlot EMISSIVE = TextureSlot.create("emissive");
        private static final TextureSlot FRONT_EMISSIVE = TextureSlot.create("front_emissive");

        private static TextureMapping idleFront(Block block)
        {
            return new TextureMapping().put(TextureSlot.FRONT, TextureMapping.getBlockTexture(block, "_idle"));
        }

        private static TextureMapping activeFront(Block block)
        {
            return new TextureMapping()
                    .put(TextureSlot.FRONT, TextureMapping.getBlockTexture(block, "_active"))
                    .put(FRONT_EMISSIVE, TextureMapping.getBlockTexture(block, "_active_emissive"));
        }

        private static TextureMapping layer0(Identifier path, @Nullable Identifier texture)
        {
            Material material = new Material(Objects.requireNonNullElse(texture, path));
            return TextureMapping.layer0(material);
        }
    }

    private static class Parts
    {
        private static final String FRAME = "frame";
        private static final String EMISSIVE_IDLE = "emissive_idle";
        private static final String EMISSIVE_ACTIVE = "emissive_active";
        private static final String IMPELLER = "impeller";
    }
}