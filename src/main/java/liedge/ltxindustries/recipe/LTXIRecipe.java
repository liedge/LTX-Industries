package liedge.ltxindustries.recipe;

import com.mojang.logging.LogUtils;
import liedge.limacore.recipe.LimaCustomRecipe;
import liedge.limacore.recipe.input.RecipeFluidInput;
import liedge.limacore.recipe.input.RecipeItemInput;
import liedge.limacore.recipe.result.FluidResult;
import liedge.limacore.recipe.result.ItemResult;
import liedge.ltxindustries.util.config.LTXIMachinesConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Util;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.util.List;
import java.util.Objects;

public abstract class LTXIRecipe extends LimaCustomRecipe<LTXIRecipeInput>
{
    private static final Logger LOG = LogUtils.getLogger();

    private final @Nullable Integer craftingTime;
    private final @Nullable Holder<RecipeMode> mode;

    protected LTXIRecipe(List<RecipeItemInput> itemInputs, List<RecipeFluidInput> fluidInputs, List<ItemResult> itemResults, List<FluidResult> fluidResults, @Nullable Integer craftingTime, @Nullable Holder<RecipeMode> mode)
    {
        super(itemInputs, fluidInputs, itemResults, fluidResults);
        this.craftingTime = craftingTime;
        this.mode = mode;
    }

    public abstract ModConfigSpec.IntValue getDefaultTimeConfig();

    public int getCraftingTimeOrDefault()
    {
        if (craftingTime != null) return craftingTime;

        if (LTXIMachinesConfig.MACHINES_CONFIG_SPEC.isLoaded())
        {
            return getDefaultTimeConfig().getAsInt();
        }
        else
        {
            LOG.warn("Tried accessing default crafting time for recipe of type {} before server config loaded.", Util.getRegisteredName(BuiltInRegistries.RECIPE_TYPE, getType()));
            return 200;
        }
    }

    public @Nullable Integer getCraftingTime()
    {
        return craftingTime;
    }

    public @Nullable Holder<RecipeMode> getMode()
    {
        return mode;
    }

    @Override
    public boolean matches(LTXIRecipeInput input, Level level)
    {
        if (this.mode != null)
        {
            Holder<RecipeMode> inputMode = input.mode();
            if (!Objects.equals(this.mode, inputMode)) return false;
        }

        return super.matches(input, level);
    }
}