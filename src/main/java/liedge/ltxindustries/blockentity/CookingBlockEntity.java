package liedge.ltxindustries.blockentity;

import liedge.limacore.blockentity.BlockContentsType;
import liedge.limacore.blockentity.LimaBlockEntityType;
import liedge.limacore.lib.math.LimaCoreMath;
import liedge.limacore.transfer.item.LimaBlockEntityItems;
import liedge.ltxindustries.blockentity.template.BaseRecipeMachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

@Deprecated(forRemoval = true)
public abstract class CookingBlockEntity<R extends AbstractCookingRecipe> extends BaseRecipeMachineBlockEntity<SingleRecipeInput, R>
{
    protected CookingBlockEntity(LimaBlockEntityType<?> type, RecipeType<R> recipeType, BlockPos pos, BlockState state)
    {
        super(type, recipeType, pos, state, 1, 1, 0, 0);
    }

    protected abstract double getBaseDurationMultiplier();

    @Override
    protected SingleRecipeInput getRecipeInput(Level level)
    {
        LimaBlockEntityItems inputs = getItemsOrThrow(BlockContentsType.INPUT);

        int amount = inputs.getAmountAsInt(0);
        ItemStack current = inputs.getResource(0).toStack(amount);

        return new SingleRecipeInput(current);
    }

    @Override
    protected final int getBaseRecipeCraftingTime(R recipe)
    {
        int time = recipe.cookingTime();
        double mul = getBaseDurationMultiplier();

        return mul == 1 ? time : LimaCoreMath.roundInt(time * mul);
    }

    @Override
    public boolean canInsertResults(R recipe, @Nullable SingleRecipeInput inputAccess)
    {
        return false;
    }

    @Override
    protected boolean craftRecipe(ServerLevel level, R recipe, int maxOperations)
    {
        return false;
    }
}