package liedge.ltxindustries.blockentity;

import liedge.limacore.recipe.RecipeInputAccess;
import liedge.ltxindustries.recipe.FabricatingRecipe;
import liedge.ltxindustries.registry.game.LTXIBlockEntities;
import liedge.ltxindustries.registry.game.LTXIItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class FabricatorBlockEntity extends BaseFabricatorBlockEntity
{
    public FabricatorBlockEntity(BlockPos pos, BlockState state)
    {
        super(LTXIBlockEntities.FABRICATOR.get(), pos, state, 0);
    }

    public void startCrafting(ServerLevel level, RecipeHolder<FabricatingRecipe> holder, RecipeInputAccess inputAccess, boolean forceStart)
    {
        FabricatingRecipe recipe = holder.value();

        if (!isCrafting() && canInsertResults(recipe, null))
        {
            if (forceStart)
            {
                setCrafting(true);
                getLookup().setLastUsedRecipe(holder);
            }
            else if (recipe.matches(inputAccess, level) && recipe.consumeItemInputs(inputAccess, level.getRandom(), null))
            {
                setCrafting(true);
                getLookup().setLastUsedRecipe(holder);
            }
        }
    }

    private void stopCrafting(ServerLevel level, BlockPos pos, boolean success)
    {
        energyCraftProgress = 0;
        setCrafting(false);

        getLookup().getLastUsedRecipe(level).ifPresent(holder ->
        {
            if (success) fabricateItem(level, pos, holder.value());
        });
    }

    @Override
    protected void tickServerFabricator(ServerLevel level, BlockPos pos, BlockState state)
    {
        // Try progressing crafting recipe
        FabricatingRecipe recipe = getLookup().getLastUsedRecipe(level).map(RecipeHolder::value).orElse(null);
        if (isCrafting() && recipe != null)
        {
            if (energyCraftProgress < recipe.getEnergyRequired())
            {
                int toExtract = Math.min(getEnergyUsage(), recipe.getEnergyRequired() - energyCraftProgress);
                try (Transaction tx = Transaction.openRoot())
                {
                    energyCraftProgress += getEnergy().extract(toExtract, tx);
                    tx.commit();
                }
            }
            else
            {
                stopCrafting(level, pos, true);
            }
        }
        else
        {
            stopCrafting(level, pos, false);
        }
    }

    @Override
    public boolean isValidBlueprintItem(ItemResource resource)
    {
        return resource.is(LTXIItems.EMPTY_FABRICATION_BLUEPRINT.get());
    }
}