package liedge.ltxindustries.blockentity.template;

import liedge.limacore.blockentity.BlockContentsType;
import liedge.limacore.blockentity.LimaBlockEntityType;
import liedge.limacore.recipe.LimaRecipeUtil;
import liedge.ltxindustries.blockentity.base.RecipeModeHolderBlockEntity;
import liedge.ltxindustries.lib.upgrades.Upgrades;
import liedge.ltxindustries.recipe.LTXIRecipe;
import liedge.ltxindustries.recipe.LTXIRecipeInput;
import liedge.ltxindustries.recipe.RecipeMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootContext;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

public abstract class LTXIRecipeMachineBlockEntity<R extends LTXIRecipe> extends BaseRecipeMachineBlockEntity<LTXIRecipeInput, R> implements RecipeModeHolderBlockEntity
{
    private @Nullable Holder<RecipeMode> mode;
    private HolderSet<RecipeMode> availableModes = HolderSet.empty();

    protected LTXIRecipeMachineBlockEntity(LimaBlockEntityType<?> type, RecipeType<R> recipeType, BlockPos pos, BlockState state, int inputSlots, int outputSlots, int inputTanks, int outputTanks)
    {
        super(type, recipeType, pos, state, inputSlots, outputSlots, inputTanks, outputTanks);
    }

    @Override
    public @Nullable Holder<RecipeMode> getMode()
    {
        return mode;
    }

    @Override
    public void setMode(@Nullable Holder<RecipeMode> mode)
    {
        this.mode = mode;

        if (checkServerSide())
        {
            setChanged();
            reCheckRecipe();
        }
    }

    @Override
    public HolderSet<RecipeMode> getAvailableRecipeModes()
    {
        return availableModes;
    }

    @Override
    public void setAvailableRecipeModes(HolderSet<RecipeMode> availableModes)
    {
        this.availableModes = availableModes;
    }

    @Override
    protected LTXIRecipeInput getRecipeInput(Level level)
    {
        return new LTXIRecipeInput(getItems(BlockContentsType.INPUT), getFluids(BlockContentsType.INPUT), mode, getBlockPos());
    }

    @Override
    protected int getBaseRecipeCraftingTime(R recipe)
    {
        return recipe.getCraftingTimeOrDefault();
    }

    @Override
    public boolean canInsertResults(R recipe, @Nullable LTXIRecipeInput inputAccess)
    {
        return LimaRecipeUtil.canInsertResults(getItems(BlockContentsType.OUTPUT), recipe.getItemResults()) && LimaRecipeUtil.canInsertResults(getFluids(BlockContentsType.OUTPUT), recipe.getFluidResults());
    }

    @Override
    protected boolean craftRecipe(ServerLevel level, R recipe, int maxOperations)
    {
        LTXIRecipeInput input = getRecipeInput(level);
        boolean skipInputCheck = recipe.inputsNotConsumed();

        int crafted = 0;
        for (int i = 0 ; i < maxOperations; i++)
        {
            if (i > 0)
            {
                boolean canContinue = (skipInputCheck || recipe.matches(input, level)) && canInsertResults(recipe, null);
                if (!canContinue) break;
            }

            if (craftSingle(level.getRandom(), recipe, input))
                crafted++;
            else
                break;
        }

        return crafted > 0;
    }

    private boolean craftSingle(RandomSource random, R recipe, LTXIRecipeInput input)
    {
        try (Transaction tx = Transaction.openRoot())
        {
            if (!(recipe.consumeItemInputs(input, random, tx) && recipe.consumeFluidInputs(input, random, tx)))
                return false;

            if (LimaRecipeUtil.insertResults(getItems(BlockContentsType.OUTPUT), recipe.getItemResults(), random, tx)
                    && LimaRecipeUtil.insertResults(getFluids(BlockContentsType.OUTPUT), recipe.getFluidResults(), random, tx))
            {
                tx.commit();
                return true;
            }
            else
            {
                return false;
            }
        }
    }

    @Override
    protected void loadAdditional(ValueInput input)
    {
        super.loadAdditional(input);
        this.mode = input.read(TAG_KEY_RECIPE_MODE, RecipeMode.CODEC).orElse(null);
    }

    @Override
    protected void saveAdditional(ValueOutput output)
    {
        super.saveAdditional(output);
        output.storeNullable(TAG_KEY_RECIPE_MODE, RecipeMode.CODEC, mode);
    }

    @Override
    public void onUpgradeRefresh(LootContext context, Upgrades upgrades)
    {
        super.onUpgradeRefresh(context, upgrades);
        RecipeModeHolderBlockEntity.onUpgradeRefresh(this, upgrades);
    }
}