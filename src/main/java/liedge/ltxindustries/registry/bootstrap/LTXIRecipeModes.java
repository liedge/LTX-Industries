package liedge.ltxindustries.registry.bootstrap;

import liedge.ltxindustries.LTXIndustries;
import liedge.ltxindustries.lib.icon.ItemIcon;
import liedge.ltxindustries.lib.icon.SpriteIcon;
import liedge.ltxindustries.recipe.RecipeMode;
import liedge.ltxindustries.registry.LTXIRegistries;
import liedge.ltxindustries.registry.game.LTXIItems;
import net.minecraft.ChatFormatting;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;

import static liedge.ltxindustries.LTXIConstants.ARGON_PURPLE;
import static liedge.ltxindustries.LTXIConstants.ELECTRIC_GREEN;
import static liedge.ltxindustries.data.generation.LTXIBootstrapUtil.*;
import static liedge.ltxindustries.recipe.RecipeMode.builder;

public final class LTXIRecipeModes
{
    private LTXIRecipeModes() {}

    public static final ResourceKey<RecipeMode> ELEMENT_EXTRACTION = key("element_extraction");
    public static final ResourceKey<RecipeMode> ENHANCED_ELEMENT_EXTRACTION = key("enhanced_element_extraction");
    public static final ResourceKey<RecipeMode> DYE_EXTRACTION = key("dye_extraction");
    public static final ResourceKey<RecipeMode> CHEM_DISSOLUTION = key("chemical_dissolve");

    // Material Press modes
    public static final ResourceKey<RecipeMode> PLATE_PRESSING = key("plate_pressing");
    public static final ResourceKey<RecipeMode> GEAR_PRESSING = key("gear_pressing");

    // Arc Furnace modes
    public static final ResourceKey<RecipeMode> UNSHIELDED_SMELTING = key("unshielded_smelting");
    public static final ResourceKey<RecipeMode> INERT_SMELTING = key("inert_smelting");

    // Atmospheric Scrubber modes
    public static final ResourceKey<RecipeMode> AMBIENT_FLUIDS = key("ambient_fluids");
    public static final ResourceKey<RecipeMode> LOCALIZED_FLUIDS = key("localized_fluids");
    public static final ResourceKey<RecipeMode> LOCALIZED_GASES = key("localized_gases");
    public static final ResourceKey<RecipeMode> AIR_FILTRATION = key("air_filtration");
    public static final ResourceKey<RecipeMode> INERT_GAS_FILTER = key("inert_gas_filter");
    public static final ResourceKey<RecipeMode> ENHANCED_INERT_GAS_FILTER = key("enhanced_inert_gas_filter");

    // Bio/ARU Garden modes
    public static final ResourceKey<RecipeMode> GS_FARMING = key("farming");
    public static final ResourceKey<RecipeMode> GS_WOODS = key("lumber");
    public static final ResourceKey<RecipeMode> GS_ORCHARD = key("orchard");
    public static final ResourceKey<RecipeMode> GS_FOLIAGE = key("foliage");

    private static ResourceKey<RecipeMode> key(String name)
    {
        return LTXIndustries.RESOURCES.resourceKey(LTXIRegistries.Keys.RECIPE_MODES, name);
    }

    public static void bootstrap(BootstrapContext<RecipeMode> context)
    {
        builder(ELEMENT_EXTRACTION).icon(SpriteIcon.create("sodium_ion")).styledName(ELECTRIC_GREEN).register(context);
        builder(ENHANCED_ELEMENT_EXTRACTION).icon(SpriteIcon.create("sodium_ion").add(plusOverlay(ELECTRIC_GREEN))).styledName(ELECTRIC_GREEN).register(context);
        builder(DYE_EXTRACTION).icon(ItemIcon.of(Items.LIME_DYE)).register(context);
        builder(CHEM_DISSOLUTION).icon(ItemIcon.of(LTXIItems.SULFURIC_ACID_BUCKET)).register(context);

        builder(PLATE_PRESSING).icon(ItemIcon.of(LTXIItems.TITANIUM_PLATE)).register(context);
        builder(GEAR_PRESSING).icon(ItemIcon.of(LTXIItems.TITANIUM_GEAR)).register(context);

        builder(UNSHIELDED_SMELTING).icon(ItemIcon.of(LTXIItems.SLATESTEEL_INGOT)).register(context);
        builder(INERT_SMELTING).icon(SpriteIcon.create("gas_smelting")).styledName(ARGON_PURPLE).register(context);

        builder(AMBIENT_FLUIDS).icon(ItemIcon.of(Items.WATER_BUCKET).add(defaultRing())).register(context);
        builder(LOCALIZED_FLUIDS).icon(ItemIcon.of(Items.WATER_BUCKET).add(ring(0xdeff70))).styledName(ChatFormatting.YELLOW).register(context);
        builder(LOCALIZED_GASES).icon(ItemIcon.of(LTXIItems.ARGON_BUCKET).add(ring(0xdeff70))).styledName(ChatFormatting.YELLOW).register(context);
        builder(AIR_FILTRATION).icon(SpriteIcon.create("respirator").add(defaultRing())).register(context);
        builder(INERT_GAS_FILTER).icon(SpriteIcon.create("inert_gas_filter")).register(context);
        builder(ENHANCED_INERT_GAS_FILTER).icon(SpriteIcon.create("inert_gas_filter").add(plusOverlay(ARGON_PURPLE))).styledName(ARGON_PURPLE).register(context);

        builder(GS_FARMING).icon(ItemIcon.of(Items.WHEAT)).register(context);
        builder(GS_WOODS).icon(ItemIcon.of(Items.OAK_LOG)).register(context);
        builder(GS_ORCHARD).icon(ItemIcon.of(Items.APPLE)).register(context);
        builder(GS_FOLIAGE).icon(ItemIcon.of(Items.OAK_LEAVES)).register(context);
    }
}