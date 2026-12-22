package liedge.ltxindustries.registry.game;

import liedge.limacore.blockentity.LimaBlockEntityAccess;
import liedge.limacore.menu.BlockEntityMenu;
import liedge.limacore.menu.BlockEntityMenuType;
import liedge.limacore.menu.LimaMenuType;
import liedge.ltxindustries.LTXIIdentifiers;
import liedge.ltxindustries.LTXIndustries;
import liedge.ltxindustries.blockentity.*;
import liedge.ltxindustries.blockentity.base.RecipeModeHolderBlockEntity;
import liedge.ltxindustries.blockentity.base.UpgradesHolderBlockEntity;
import liedge.ltxindustries.blockentity.template.BaseRecipeMachineBlockEntity;
import liedge.ltxindustries.blockentity.turret.ArcTurretBlockEntity;
import liedge.ltxindustries.blockentity.turret.RailgunTurretBlockEntity;
import liedge.ltxindustries.blockentity.turret.RocketTurretBlockEntity;
import liedge.ltxindustries.blockentity.turret.TurretBlockEntity;
import liedge.ltxindustries.menu.*;
import liedge.ltxindustries.menu.layout.RecipeLayout;
import liedge.ltxindustries.menu.layout.RecipeLayouts;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class LTXIMenus
{
    private LTXIMenus() {}

    private static final DeferredRegister<MenuType<?>> TYPES = LTXIndustries.RESOURCES.deferredRegister(Registries.MENU);

    public static void register(IEventBus bus)
    {
        TYPES.register(bus);
    }

    public static final DeferredHolder<MenuType<?>, LimaMenuType<BlockIOConfigurationMenu>> BLOCK_IO_CONFIGURATION = TYPES.register("block_io_configuration", id -> LimaMenuType.create(id, BlockIOConfigurationMenu::new));
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<UpgradesHolderBlockEntity, MachineUpgradeMenu>> MACHINE_UPGRADES = registerBE("machine_upgrades", UpgradesHolderBlockEntity.class, MachineUpgradeMenu::new);
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<RecipeModeHolderBlockEntity, RecipeModeMenu>> RECIPE_MODE_SELECT = registerBE("recipe_modes", RecipeModeHolderBlockEntity.class, RecipeModeMenu::new);

    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<UpgradeStationBlockEntity, UpgradeStationMenu>> UPGRADE_STATION = registerBE(LTXIIdentifiers.ID_UPGRADE_STATION, UpgradeStationBlockEntity.class, UpgradeStationMenu::new);
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<UpgradeStationBlockEntity, EquipmentUpgradeMenu>> EQUIPMENT_UPGRADES = registerBE("equipment_upgrades", UpgradeStationBlockEntity.class, EquipmentUpgradeMenu::new);
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<UpgradeStationBlockEntity, LightColorsMenu>> LIGHT_COLORS_CONFIG = registerBE("light_colors", UpgradeStationBlockEntity.class, LightColorsMenu::new);

    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<BaseECABlockEntity, EnergyCellArrayMenu>> ENERGY_CELL_ARRAY = registerBE(LTXIIdentifiers.ID_ENERGY_CELL_ARRAY, BaseECABlockEntity.class, EnergyCellArrayMenu::new);
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<PortableTankBlockEntity, PortableTankMenu>> PORTABLE_TANK = registerBE(LTXIIdentifiers.ID_PORTABLE_TANK, PortableTankBlockEntity.class, PortableTankMenu::new);
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<SpecialInfiniteTankBlockEntity, SpecialInfiniteTankMenu>> SPECIAL_INFINITE_TANK = registerBE("special_infinite_tank", SpecialInfiniteTankBlockEntity.class, SpecialInfiniteTankMenu::new);

    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<DigitalFurnaceBlockEntity, MultiCookMenu<DigitalFurnaceBlockEntity>>> DIGITAL_FURNACE = registerMultiCook(LTXIIdentifiers.ID_DIGITAL_FURNACE, DigitalFurnaceBlockEntity.class);
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<DigitalSmokerBlockEntity, MultiCookMenu<DigitalSmokerBlockEntity>>> DIGITAL_SMOKER = registerMultiCook(LTXIIdentifiers.ID_DIGITAL_SMOKER, DigitalSmokerBlockEntity.class);
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<DigitalBlastFurnaceBlockEntity, MultiCookMenu<DigitalBlastFurnaceBlockEntity>>> DIGITAL_BLAST_FURNACE = registerMultiCook(LTXIIdentifiers.ID_DIGITAL_BLAST_FURNACE, DigitalBlastFurnaceBlockEntity.class);
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<GrinderBlockEntity, RecipeLayoutMenu<GrinderBlockEntity>>> GRINDER = registerLayoutRecipeMenu(LTXIIdentifiers.ID_GRINDER, GrinderBlockEntity.class, RecipeLayouts.GRINDING);
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<MaterialPressBlockEntity, RecipeLayoutMenu<MaterialPressBlockEntity>>> MATERIAL_PRESS = registerLayoutRecipeMenu(LTXIIdentifiers.ID_MATERIAL_PRESS, MaterialPressBlockEntity.class, RecipeLayouts.PRESSING);
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<ArcFurnaceBlockEntity, RecipeLayoutMenu<ArcFurnaceBlockEntity>>> ARC_FURNACE = registerLayoutRecipeMenu(LTXIIdentifiers.ID_ARC_FURNACE, ArcFurnaceBlockEntity.class, RecipeLayouts.ARC_SMELTING);
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<HydroSieveBlockEntity, RecipeLayoutMenu<HydroSieveBlockEntity>>> HYDROSIEVE = registerLayoutRecipeMenu(LTXIIdentifiers.ID_HYDROSIEVE, HydroSieveBlockEntity.class, RecipeLayouts.SIEVING);
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<ElectroCentrifugeBlockEntity, RecipeLayoutMenu<ElectroCentrifugeBlockEntity>>> ELECTROCENTRIFUGE = registerLayoutRecipeMenu(LTXIIdentifiers.ID_ELECTROCENTRIFUGE, ElectroCentrifugeBlockEntity.class, RecipeLayouts.ELECTRO_CENTRIFUGING);
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<MixerBlockEntity, RecipeLayoutMenu<MixerBlockEntity>>> MIXER = registerLayoutRecipeMenu(LTXIIdentifiers.ID_MIXER, MixerBlockEntity.class, RecipeLayouts.MIXING);
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<VoltaicInjectorBlockEntity, RecipeLayoutMenu<VoltaicInjectorBlockEntity>>> VOLTAIC_INJECTOR = registerLayoutRecipeMenu(LTXIIdentifiers.ID_VOLTAIC_INJECTOR, VoltaicInjectorBlockEntity.class, RecipeLayouts.ENERGIZING);
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<ChemLabBlockEntity, RecipeLayoutMenu<ChemLabBlockEntity>>> CHEM_LAB = registerLayoutRecipeMenu(LTXIIdentifiers.ID_CHEM_LAB, ChemLabBlockEntity.class, RecipeLayouts.CHEMICAL_REACTING);
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<AssemblerBlockEntity, RecipeLayoutMenu<AssemblerBlockEntity>>> ASSEMBLER = registerLayoutRecipeMenu(LTXIIdentifiers.ID_ASSEMBLER, AssemblerBlockEntity.class, RecipeLayouts.ASSEMBLING);
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<GeoSynthesizerBlockEntity, RecipeLayoutMenu<GeoSynthesizerBlockEntity>>> GEO_SYNTHESIZER = registerLayoutRecipeMenu(LTXIIdentifiers.ID_GEO_SYNTHESIZER, GeoSynthesizerBlockEntity.class, RecipeLayouts.GEO_SYNTHESIS);
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<FabricatorBlockEntity, FabricatorMenu>> FABRICATOR = registerBE(LTXIIdentifiers.ID_FABRICATOR, FabricatorBlockEntity.class, FabricatorMenu::new);
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<AutoFabricatorBlockEntity, AutoFabricatorMenu>> AUTO_FABRICATOR = registerBE(LTXIIdentifiers.ID_AUTO_FABRICATOR, AutoFabricatorBlockEntity.class, AutoFabricatorMenu::new);
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<AirScrubberBlockEntity, RecipeLayoutMenu<AirScrubberBlockEntity>>> ATMOSPHERIC_SCRUBBER = registerLayoutRecipeMenu(LTXIIdentifiers.ID_ATMOSPHERIC_SCRUBBER, AirScrubberBlockEntity.class, RecipeLayouts.AIR_SCRUBBING);
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<DigitalGardenBlockEntity, RecipeLayoutMenu<DigitalGardenBlockEntity>>> DIGITAL_GARDEN = registerLayoutRecipeMenu(LTXIIdentifiers.ID_DIGITAL_GARDEN, DigitalGardenBlockEntity.class, RecipeLayouts.GARDEN_SIMULATING);
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<ElectroMinerBlockEntity, ElectroMinerMenu>> ELECTROKINETIC_MINER = registerBE(LTXIIdentifiers.ID_ELECTROKINETIC_MINER, ElectroMinerBlockEntity.class, ElectroMinerMenu::new);

    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<PortableGeneratorBlockEntity, PortableGeneratorMenu>> PORTABLE_GENERATOR = registerBE(LTXIIdentifiers.ID_PORTABLE_GENERATOR, PortableGeneratorBlockEntity.class, PortableGeneratorMenu::new);
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<SolarPanelBlockEntity, SolarPanelMenu>> SOLAR_PANEL = registerBE(LTXIIdentifiers.ID_SOLAR_PANEL, SolarPanelBlockEntity.class, SolarPanelMenu::new);
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<GasTurbineBlockEntity, GasTurbineMenu>> GAS_TURBINE = registerBE(LTXIIdentifiers.ID_GAS_TURBINE, GasTurbineBlockEntity.class, GasTurbineMenu::new);

    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<RepairStationBlockEntity, RepairStationMenu>> REPAIR_STATION = registerBE(LTXIIdentifiers.ID_REPAIR_STATION, RepairStationBlockEntity.class, RepairStationMenu::new);

    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<ArcTurretBlockEntity, TurretMenu<ArcTurretBlockEntity>>> ARC_TURRET = registerTurret(LTXIIdentifiers.ID_ARC_TURRET, ArcTurretBlockEntity.class);
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<RocketTurretBlockEntity, TurretMenu<RocketTurretBlockEntity>>> ROCKET_TURRET = registerTurret(LTXIIdentifiers.ID_ROCKET_TURRET, RocketTurretBlockEntity.class);
    public static final DeferredHolder<MenuType<?>, BlockEntityMenuType<RailgunTurretBlockEntity, TurretMenu<RailgunTurretBlockEntity>>> RAILGUN_TURRET = registerTurret(LTXIIdentifiers.ID_RAILGUN_TURRET, RailgunTurretBlockEntity.class);

    // Helpers
    private static <BE extends LimaBlockEntityAccess, M extends BlockEntityMenu<BE>> DeferredHolder<MenuType<?>, BlockEntityMenuType<BE, M>> registerBE(String name, Class<BE> beClass, BlockEntityMenuType.TypedFactory<BE, M> factory)
    {
        return TYPES.register(name, id -> BlockEntityMenuType.create(id, beClass, factory));
    }

    private static <BE extends MultiCookBlockEntity<?>> DeferredHolder<MenuType<?>, BlockEntityMenuType<BE, MultiCookMenu<BE>>> registerMultiCook(String name, Class<BE> beClass)
    {
        //noinspection RedundantTypeArguments
        return LTXIMenus.<BE, MultiCookMenu<BE>>registerBE(name, beClass, MultiCookMenu::new);
    }

    private static <BE extends BaseRecipeMachineBlockEntity<?, ?>> DeferredHolder<MenuType<?>, BlockEntityMenuType<BE, RecipeLayoutMenu<BE>>> registerLayoutRecipeMenu(String name, Class<BE> beClass, RecipeLayout layout)
    {
        //noinspection RedundantTypeArguments
        return LTXIMenus.<BE, RecipeLayoutMenu<BE>>registerBE(name, beClass, (type, id, inv, be) -> new RecipeLayoutMenu<>(type, id, inv, be, layout));
    }

    private static <BE extends TurretBlockEntity> DeferredHolder<MenuType<?>, BlockEntityMenuType<BE, TurretMenu<BE>>> registerTurret(String name, Class<BE> beClass)
    {
        //noinspection RedundantTypeArguments
        return LTXIMenus.<BE, TurretMenu<BE>>registerBE(name, beClass, TurretMenu::new);
    }
}