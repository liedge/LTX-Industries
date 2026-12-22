package liedge.ltxindustries.blockentity.base;

import liedge.limacore.transfer.item.ItemHolderBlockEntity;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import org.jspecify.annotations.Nullable;

public interface RecipeMachineBlockEntity<I extends RecipeInput, R extends Recipe<I>> extends ItemHolderBlockEntity
{
    RecipeType<R> getRecipeType();

    boolean isCrafting();

    void setCrafting(boolean crafting);

    boolean canInsertResults(R recipe, @Nullable I inputAccess);

    interface TimedRecipe<I extends RecipeInput, R extends Recipe<I>> extends RecipeMachineBlockEntity<I, R>, TimedProcessBlockEntity
    {
        @Override
        default boolean isActive()
        {
            return isCrafting();
        }

        @Override
        default void setActive(boolean active)
        {
            setCrafting(active);
        }
    }
}