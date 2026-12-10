package liedge.ltxindustries.recipe;

import liedge.limacore.recipe.input.RecipeFluidInput;
import liedge.limacore.recipe.input.RecipeItemInput;
import liedge.limacore.recipe.result.FluidResult;
import liedge.limacore.recipe.result.ItemResult;
import liedge.ltxindustries.registry.game.LTXIRecipeSerializers;
import liedge.ltxindustries.registry.game.LTXIRecipeTypes;
import liedge.ltxindustries.util.config.LTXIMachinesConfig;
import net.minecraft.core.Holder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jspecify.annotations.Nullable;

import java.util.List;

public final class ElectroCentrifugingRecipe extends LTXIRecipe
{
    public ElectroCentrifugingRecipe(List<RecipeItemInput> itemInputs, List<RecipeFluidInput> fluidInputs, List<ItemResult> itemResults, List<FluidResult> fluidResults, @Nullable Integer craftingTime, @Nullable Holder<RecipeMode> mode)
    {
        super(itemInputs, fluidInputs, itemResults, fluidResults, craftingTime, mode);
    }

    @Override
    public ModConfigSpec.IntValue getDefaultTimeConfig()
    {
        return LTXIMachinesConfig.ELECTROCENTRIFUGE_DEFAULT_TIME;
    }

    @Override
    public RecipeSerializer<ElectroCentrifugingRecipe> getSerializer()
    {
        return LTXIRecipeSerializers.ELECTRO_CENTRIFUGING.get();
    }

    @Override
    public RecipeType<ElectroCentrifugingRecipe> getType()
    {
        return LTXIRecipeTypes.ELECTRO_CENTRIFUGING.get();
    }
}