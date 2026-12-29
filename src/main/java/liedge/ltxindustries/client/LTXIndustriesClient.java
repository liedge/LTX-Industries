package liedge.ltxindustries.client;

import liedge.limacore.client.SimpleFogFluidExtension;
import liedge.limacore.client.util.LimaModelsUtil;
import liedge.limacore.lib.ModResources;
import liedge.ltxindustries.LTXIConstants;
import liedge.ltxindustries.LTXIndustries;
import liedge.ltxindustries.block.LTXIBlockProperties;
import liedge.ltxindustries.client.gui.ClientFabricatingInputsTooltip;
import liedge.ltxindustries.client.gui.ClientItemStacksTooltip;
import liedge.ltxindustries.client.gui.layer.BubbleShieldLayer;
import liedge.ltxindustries.client.gui.layer.EquipmentHUDLayer;
import liedge.ltxindustries.client.gui.layer.WeaponCrosshairLayer;
import liedge.ltxindustries.client.gui.screen.*;
import liedge.ltxindustries.client.item.*;
import liedge.ltxindustries.client.model.LTXIModelPartKeys;
import liedge.ltxindustries.client.model.entity.*;
import liedge.ltxindustries.client.model.item.LightColorTint;
import liedge.ltxindustries.client.model.item.WeaponItemModel;
import liedge.ltxindustries.client.particle.*;
import liedge.ltxindustries.client.renderer.blockentity.*;
import liedge.ltxindustries.client.renderer.entity.*;
import liedge.ltxindustries.client.renderer.item.EnergyDisplaysSpecialRenderer;
import liedge.ltxindustries.client.renderer.item.StargazerSightRenderer;
import liedge.ltxindustries.client.renderer.item.TankSpecialRenderer;
import liedge.ltxindustries.data.LTXIReloadListeners;
import liedge.ltxindustries.integration.guideme.GuideMEIntegration;
import liedge.ltxindustries.menu.tooltip.FabricatingInputsTooltip;
import liedge.ltxindustries.menu.tooltip.ItemStacksTooltip;
import liedge.ltxindustries.registry.game.*;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.PlayerModelType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSources;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.List;
import java.util.function.IntFunction;

import static liedge.ltxindustries.registry.game.LTXIParticles.*;

@Mod(value = LTXIndustries.MODID, dist = Dist.CLIENT)
public class LTXIndustriesClient
{
    public LTXIndustriesClient(IEventBus modBus, ModContainer modContainer)
    {
        modBus.register(new ClientSetup());

        GuideMEIntegration.register();
    }

    private static class ClientSetup
    {
        @SubscribeEvent
        private void registerStandaloneModels(final ModelEvent.RegisterStandalone event)
        {
            LTXIModelPartKeys.register(event);
        }

        @SubscribeEvent
        private void registerItemModelTypes(final RegisterItemModelsEvent event)
        {
            event.register(LTXIndustries.RESOURCES.id("weapon"), WeaponItemModel.Unbaked.CODEC);
        }

        @SubscribeEvent
        private void registerSpecialRenderers(final RegisterSpecialModelRendererEvent event)
        {
            event.register(LTXIndustries.RESOURCES.id("tank"), TankSpecialRenderer.Unbaked.CODEC);
            event.register(LTXIndustries.RESOURCES.id("energy_displays"), EnergyDisplaysSpecialRenderer.Unbaked.CODEC);
            event.register(LTXIndustries.RESOURCES.id("stargazer_sight"), StargazerSightRenderer.Unbaked.CODEC);
        }

        @SubscribeEvent
        private void registerTextureAtlas(final RegisterTextureAtlasesEvent event)
        {
            event.register(new AtlasManager.AtlasConfig(LTXIAtlasIds.MODULAR_ICONS_TEXTURE, LTXIAtlasIds.MODULAR_ICONS_ID, false));
        }

        @SubscribeEvent
        private void registerFluidModels(final RegisterFluidModelsEvent event)
        {
            final Material gasSprite = new Material(LTXIndustries.RESOURCES.id("block/gas"));
            final IntFunction<FluidModel.Unbaked> gas = rgb -> new FluidModel.Unbaked(gasSprite, gasSprite, null, FluidTintSources.constant(ARGB.opaque(rgb)));
            final IntFunction<FluidModel.Unbaked> waterBase = rgb -> LimaModelsUtil.fluidModel(ModResources.MC, "block/water_still", "block/water_flow", FluidTintSources.constant(ARGB.opaque(rgb)));
            final IntFunction<FluidModel.Unbaked> moltenLight = rgb -> LimaModelsUtil.fluidModel(LTXIndustries.RESOURCES, "block/light_molten_still", "block/light_molten_flow", FluidTintSources.constant(ARGB.opaque(rgb)));
            final IntFunction<FluidModel.Unbaked> brightWater = rgb -> LimaModelsUtil.fluidModel(LTXIndustries.RESOURCES, "block/bright_water_still", "block/bright_water_flow", FluidTintSources.constant(ARGB.opaque(rgb)));

            event.register(gas.apply(0xe7e7e7), LTXIFluids.HYDROGEN, LTXIFluids.FLOWING_HYDROGEN);
            event.register(gas.apply(0x27306e), LTXIFluids.NITROGEN, LTXIFluids.FLOWING_NITROGEN);
            event.register(gas.apply(0x91a5d5), LTXIFluids.OXYGEN, LTXIFluids.FLOWING_OXYGEN);
            event.register(gas.apply(0xccf76f), LTXIFluids.CHLORINE, LTXIFluids.FLOWING_CHLORINE);
            event.register(gas.apply(LTXIConstants.ARGON_PURPLE), LTXIFluids.ARGON, LTXIFluids.FLOWING_ARGON);
            event.register(gas.apply(0x50acf2), LTXIFluids.METHANE, LTXIFluids.FLOWING_METHANE);
            event.register(gas.apply(0x71ff5e), LTXIFluids.SULPHURINE, LTXIFluids.FLOWING_SULPHURINE);
            event.register(waterBase.apply(0x43d5ee), LTXIFluids.SEA_WATER, LTXIFluids.FLOWING_SEA_WATER);
            event.register(gas.apply(0x73faa5), LTXIFluids.AMMONIA, LTXIFluids.FLOWING_AMMONIA);
            event.register(brightWater.apply(0xd5fc7e), LTXIFluids.HYDROCHLORIC_ACID, LTXIFluids.FLOWING_HYDROCHLORIC_ACID);
            event.register(brightWater.apply(LTXIConstants.ACID_GREEN), LTXIFluids.SULFURIC_ACID, LTXIFluids.FLOWING_SULFURIC_ACID);
            event.register(brightWater.apply(0xffbae6), LTXIFluids.HYDROFLUORIC_ACID, LTXIFluids.FLOWING_HYDROFLUORIC_ACID);
            event.register(moltenLight.apply(0x5f6c72), LTXIFluids.SILICONE_OIL, LTXIFluids.FLOWING_SILICONE_OIL);
        }

        @SubscribeEvent
        public void registerClientExtensions(final RegisterClientExtensionsEvent event)
        {
            event.registerItem(UpgradeModuleClientItem.INSTANCE, LTXIItems.UPGRADE_MODULE);
            event.registerItem(BlueprintClientItem.INSTANCE, LTXIItems.FABRICATION_BLUEPRINT);
            event.registerItem(MiningToolClientItem.INSTANCE, LTXIItems.EPSILON_DRILL, LTXIItems.EPSILON_SHOVEL, LTXIItems.EPSILON_AXE, LTXIItems.EPSILON_HOE);

            event.registerItem(new WayfinderClientItem(), LTXIItems.WAYFINDER);
            event.registerItem(new SerenityClientItem(), LTXIItems.SERENITY);
            event.registerItem(new MirageClientItem(), LTXIItems.MIRAGE);
            event.registerItem(new AuroraClientItem(), LTXIItems.AURORA);
            event.registerItem(new HanabiClientItem(), LTXIItems.HANABI);
            event.registerItem(new StargazerClientItem(), LTXIItems.STARGAZER);
            event.registerItem(new DaybreakClientItem(), LTXIItems.DAYBREAK);
            event.registerItem(new NovaClientItem(), LTXIItems.NOVA);

            event.registerFluidType(SimpleFogFluidExtension.create(LTXIConstants.LIME_GREEN, 13f), LTXIFluids.SULFURIC_ACID_TYPE);
        }

        @SubscribeEvent
        public void registerMenuScreens(final RegisterMenuScreensEvent event)
        {
            event.register(LTXIMenus.BLOCK_IO_CONFIGURATION.get(), BlockIOConfigurationScreen::new);
            event.register(LTXIMenus.MACHINE_UPGRADES.get(), UpgradesConfigScreen::new);
            event.register(LTXIMenus.RECIPE_MODE_SELECT.get(), RecipeModeScreen::new);

            event.register(LTXIMenus.ENERGY_CELL_ARRAY.get(), EnergyCellArrayScreen::new);
            event.register(LTXIMenus.PORTABLE_TANK.get(), PortableTankScreen::new);
            event.register(LTXIMenus.SPECIAL_INFINITE_TANK.get(), SpecialInfiniteTankScreen::new);
            event.register(LTXIMenus.DIGITAL_FURNACE.get(), MultiCookScreen::new);
            event.register(LTXIMenus.DIGITAL_SMOKER.get(), MultiCookScreen::new);
            event.register(LTXIMenus.DIGITAL_BLAST_FURNACE.get(), MultiCookScreen::new);
            event.register(LTXIMenus.GRINDER.get(), RecipeLayoutScreen::new);
            event.register(LTXIMenus.MATERIAL_PRESS.get(), RecipeLayoutScreen::new);
            event.register(LTXIMenus.ARC_FURNACE.get(), RecipeLayoutScreen::new);
            event.register(LTXIMenus.HYDROSIEVE.get(), RecipeLayoutScreen::new);
            event.register(LTXIMenus.ELECTROCENTRIFUGE.get(), RecipeLayoutScreen::new);
            event.register(LTXIMenus.MIXER.get(), RecipeLayoutScreen::new);
            event.register(LTXIMenus.VOLTAIC_INJECTOR.get(), RecipeLayoutScreen::new);
            event.register(LTXIMenus.CHEM_LAB.get(), RecipeLayoutScreen::new);
            event.register(LTXIMenus.ASSEMBLER.get(), RecipeLayoutScreen::new);
            event.register(LTXIMenus.GEO_SYNTHESIZER.get(), RecipeLayoutScreen::new);
            event.register(LTXIMenus.FABRICATOR.get(), FabricatorScreen::new);
            event.register(LTXIMenus.AUTO_FABRICATOR.get(), AutoFabricatorScreen::new);
            event.register(LTXIMenus.UPGRADE_STATION.get(), UpgradeStationScreen::new);
            event.register(LTXIMenus.EQUIPMENT_UPGRADES.get(), UpgradesConfigScreen::new);
            event.register(LTXIMenus.LIGHT_COLORS_CONFIG.get(), LightColorsScreen::new);
            event.register(LTXIMenus.ATMOSPHERIC_SCRUBBER.get(), RecipeLayoutScreen::new);
            event.register(LTXIMenus.DIGITAL_GARDEN.get(), RecipeLayoutScreen::new);
            event.register(LTXIMenus.ELECTROKINETIC_MINER.get(), ElectroMinerScreen::new);
            event.register(LTXIMenus.PORTABLE_GENERATOR.get(), PortableGeneratorScreen::new);
            event.register(LTXIMenus.SOLAR_PANEL.get(), SolarPanelScreen::new);
            event.register(LTXIMenus.GAS_TURBINE.get(), GasTurbineScreen::new);
            event.register(LTXIMenus.REPAIR_STATION.get(), RepairStationScreen::new);
            event.register(LTXIMenus.ARC_TURRET.get(), TurretScreen::new);
            event.register(LTXIMenus.ROCKET_TURRET.get(), TurretScreen::new);
            event.register(LTXIMenus.RAILGUN_TURRET.get(), TurretScreen::new);
        }

        @SubscribeEvent
        public void registerParticleProviders(final RegisterParticleProvidersEvent event)
        {
            event.registerSpecial(LIGHTFRAG_TRACER.get(), new LightfragTracerParticle.Provider());
            event.registerSpriteSet(COLOR_GLITTER.get(), AnimatedGlowParticle.ColorGlitterProvider::new);
            event.registerSpriteSet(COLOR_FLASH.get(), ColorFlashParticle.Provider::new);
            event.registerSpriteSet(COLOR_FULL_SONIC_BOOM.get(), ColorExplosionParticle.FullSonicBoomProvider::new);
            event.registerSpriteSet(COLOR_HALF_SONIC_BOOM.get(), ColorExplosionParticle.HalfSonicBoomProvider::new);
            event.registerSpecial(GROUND_ICICLE.get(), new GroundIcicleParticle.Provider());
            event.registerSpriteSet(SNOWFLAKE.get(), sprites -> new SnowflakeParticle.Provider(sprites, true));
            event.registerSpriteSet(FREEZING_SNOWFLAKE.get(), sprites -> new SnowflakeParticle.Provider(sprites, false));
            event.registerSpriteSet(COLOR_SPARK.get(), sprites -> new AnimatedGlowParticle.ColorSparkProvider(sprites, false));
            event.registerSpriteSet(COLOR_TWINKLE_SPARK.get(), sprites -> new AnimatedGlowParticle.ColorSparkProvider(sprites, true));
            event.registerSpecial(ROCKET_BURST.get(), new RocketBurstParticle.Provider());
            event.registerSpecial(ENERGY_BOLT.get(), new EnergyBoltParticle.Provider());
            event.registerSpriteSet(CORROSIVE_DRIP.get(), sprites -> new AcidDripParticle.Provider(sprites, true, false));
            event.registerSpriteSet(ACID_FALL.get(), sprites -> new AcidDripParticle.Provider(sprites, true, true));
            event.registerSpriteSet(ACID_LAND.get(), sprites -> new AcidDripParticle.Provider(sprites, false, false));
            event.registerSpriteSet(GLOOM_BURST.get(), ColorExplosionParticle.GloomBurstProvider::new);
            event.registerSpriteSet(SMALL_GLOOM_PUFF.get(), SmallGloomPuffParticle.Provider::new);
            event.registerSpecial(GLOOM_BURST_EMITTER.get(), new ColorExplosionParticle.GloomBurstEmitterProvider());
            event.registerSpecial(HANABI_EXPLOSION.get(), new HanabiExplosionParticle.Provider());
            event.registerSpecial(RAILGUN_BOLT.get(), new RailgunBoltParticle.Provider());
            event.registerSpecial(SHIELD_BREAK.get(), new ShieldBreakParticle.Provider());
        }

        @SubscribeEvent
        public void registerEntityRenderers(final EntityRenderersEvent.RegisterRenderers event)
        {
            // Entities
            event.registerEntityRenderer(LTXIEntities.GLOWSTICK_PROJECTILE.get(), GlowstickProjectileRenderer::new);
            event.registerEntityRenderer(LTXIEntities.SHELL_GRENADE.get(), ShellGrenadeRenderer::new);
            event.registerEntityRenderer(LTXIEntities.DAYBREAK_ROCKET.get(), RocketRenderer::new);
            event.registerEntityRenderer(LTXIEntities.TURRET_ROCKET.get(), RocketRenderer::new);
            event.registerEntityRenderer(LTXIEntities.BOMBLET.get(), BombletRenderer::new);
            event.registerEntityRenderer(LTXIEntities.HOMING_BOMBLET.get(), HomingBombletRenderer::new);
            event.registerEntityRenderer(LTXIEntities.FLAME_FIELD.get(), NoopRenderer::new);

            // Block entities
            event.registerBlockEntityRenderer(LTXIBlockEntities.ENERGY_CELL_ARRAY.get(), ctx -> new EnergyCellArrayRenderer(ctx, LTXIConstants.REM_BLUE));
            event.registerBlockEntityRenderer(LTXIBlockEntities.INFINITE_ENERGY_CELL_ARRAY.get(), ctx -> new EnergyCellArrayRenderer(ctx, LTXIConstants.CREATIVE_PINK));
            event.registerBlockEntityRenderer(LTXIBlockEntities.PORTABLE_TANK.get(), TankRenderer::new);
            event.registerBlockEntityRenderer(LTXIBlockEntities.GRINDER.get(), GrinderRenderer::new);
            event.registerBlockEntityRenderer(LTXIBlockEntities.MATERIAL_PRESS.get(), MaterialPressRenderer::new);
            event.registerBlockEntityRenderer(LTXIBlockEntities.HYDROSIEVE.get(), HydroSieveRenderer::new);
            event.registerBlockEntityRenderer(LTXIBlockEntities.ELECTROCENTRIFUGE.get(), ElectroCentrifugeRenderer::new);
            event.registerBlockEntityRenderer(LTXIBlockEntities.MIXER.get(), MixerRenderer::new);
            event.registerBlockEntityRenderer(LTXIBlockEntities.VOLTAIC_INJECTOR.get(), VoltaicInjectorRenderer::new);
            event.registerBlockEntityRenderer(LTXIBlockEntities.FABRICATOR.get(), ctx -> new BaseFabricatorRenderer(ctx, -0.1875d, 1.0625d));
            event.registerBlockEntityRenderer(LTXIBlockEntities.AUTO_FABRICATOR.get(), ctx -> new BaseFabricatorRenderer(ctx, 0, 0.375d));
            event.registerBlockEntityRenderer(LTXIBlockEntities.UPGRADE_STATION.get(), UpgradeStationRenderer::new);
            event.registerBlockEntityRenderer(LTXIBlockEntities.ATMOSPHERIC_SCRUBBER.get(), AirScrubberRenderer::new);
            event.registerBlockEntityRenderer(LTXIBlockEntities.DIGITAL_GARDEN.get(), DigitalGardenRenderer::new);
            event.registerBlockEntityRenderer(LTXIBlockEntities.ELECTROKINETIC_MINER.get(), ElectroMinerRenderer::new);
            event.registerBlockEntityRenderer(LTXIBlockEntities.GAS_TURBINE.get(), GasTurbineRenderer::new);
            event.registerBlockEntityRenderer(LTXIBlockEntities.ARC_TURRET.get(), ArcTurretRenderer::new);
            event.registerBlockEntityRenderer(LTXIBlockEntities.ROCKET_TURRET.get(), RocketTurretRenderer::new);
            event.registerBlockEntityRenderer(LTXIBlockEntities.RAILGUN_TURRET.get(), RailgunTurretRenderer::new);
        }

        @SubscribeEvent
        public void registerLayerDefinitions(final EntityRenderersEvent.RegisterLayerDefinitions event)
        {
            event.registerLayerDefinition(LTXIModelLayers.GLOWSTICK_PROJECTILE, GlowstickProjectileModel::defineLayer);
            event.registerLayerDefinition(LTXIModelLayers.SHELL_GRENADE_BASE, ShellGrenadeModel::defineBaseLayer);
            event.registerLayerDefinition(LTXIModelLayers.SHELL_GRENADE_EMISSIVE, ShellGrenadeModel::defineEmissiveLayer);
            event.registerLayerDefinition(LTXIModelLayers.SMALL_ROCKET_BASE, SmallRocketModel::defineBaseLayer);
            event.registerLayerDefinition(LTXIModelLayers.SMALL_ROCKET_EMISSIVE, SmallRocketModel::defineEmissiveLayer);
            event.registerLayerDefinition(LTXIModelLayers.BOMBLET, BombletModel::defineLayer);
            event.registerLayerDefinition(LTXIModelLayers.WONDERLAND_VISOR, WonderlandArmorModel::defineVisorLayer);
            WonderlandArmorModel.registerLayers(event, LTXIModelLayers.WONDERLAND_BASE, WonderlandArmorModel::createBaseMesh);
            WonderlandArmorModel.registerLayers(event, LTXIModelLayers.WONDERLAND_EMISSIVE, WonderlandArmorModel::createEmissiveMesh);
        }

        @SubscribeEvent
        public void addRenderLayers(final EntityRenderersEvent.AddLayers event)
        {
            for (PlayerModelType modelType : event.getSkins())
            {
                AvatarRenderer<?> renderer = event.getPlayerRenderer(modelType);
                if (renderer != null)
                {
                    renderer.addLayer(new WonderlandArmorLayer<>(renderer, event.getEntityModels()));
                }
            }

            ArmorStandRenderer armorStandRenderer = event.getRenderer(EntityType.ARMOR_STAND);
            if (armorStandRenderer != null) armorStandRenderer.addLayer(new WonderlandArmorLayer<>(armorStandRenderer, event.getEntityModels()));
        }

        @SubscribeEvent
        private void registerItemTintSources(final RegisterColorHandlersEvent.ItemTintSources event)
        {
            event.register(LTXIndustries.RESOURCES.id("light_colors"), LightColorTint.CODEC);
        }

        @SubscribeEvent
        public void registerBlockColors(final RegisterColorHandlersEvent.BlockTintSources event)
        {
            event.register(List.of(BlockTintSources.constant(0xff3f76e4)), LTXIBlocks.INFINITE_WATER_TANK.get(), LTXIBlocks.GEO_SYNTHESIZER.get());

            event.register(List.of(activeStateTint(0x3f76e4)), LTXIBlocks.HYDROSIEVE.get(), LTXIBlocks.DIGITAL_GARDEN.get());
            event.register(List.of(activeStateTint(LTXIConstants.ACID_GREEN)), LTXIBlocks.CHEM_LAB.get());
        }

        @SubscribeEvent
        public void registerKeyMappings(final RegisterKeyMappingsEvent event)
        {
            event.registerCategory(LTXIKeyMappings.KEY_CATEGORY);
            event.register(LTXIKeyMappings.RELOAD_KEY);
            event.register(LTXIKeyMappings.MODE_FORWARD_KEY);
            event.register(LTXIKeyMappings.MODE_REVERSE_KEY);
        }

        @SubscribeEvent
        public void registerGuiOverlays(final RegisterGuiLayersEvent event)
        {
            BubbleShieldLayer.INSTANCE.registerAbove(event, VanillaGuiLayers.ARMOR_LEVEL);
            EquipmentHUDLayer.INSTANCE.registerAbove(event, VanillaGuiLayers.HOTBAR);
            WeaponCrosshairLayer.INSTANCE.registerAbove(event, VanillaGuiLayers.CROSSHAIR);
        }

        @SubscribeEvent
        public void registerTooltipComponentFactories(final RegisterClientTooltipComponentFactoriesEvent event)
        {
            event.register(ItemStacksTooltip.class, ClientItemStacksTooltip::new);
            event.register(FabricatingInputsTooltip.class, ClientFabricatingInputsTooltip::new);
        }

        @SubscribeEvent
        public void registerClientReloadListeners(final AddClientReloadListenersEvent event)
        {
            event.addListener(LTXIReloadListeners.CLIENT_RESOURCES, LTXIClientResources.INSTANCE);
        }

        // Helpers
        private BlockTintSource activeStateTint(int color)
        {
            int argb = ARGB.opaque(color);
            return state -> LTXIBlockProperties.isMachineActive(state) ? argb : -1;
        }
    }
}