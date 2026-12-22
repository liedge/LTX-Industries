package liedge.ltxindustries.blockentity;

import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import liedge.limacore.LimaCommonConstants;
import liedge.limacore.blockentity.BlockContentsType;
import liedge.limacore.blockentity.LimaBlockEntityType;
import liedge.limacore.client.gui.TooltipLineConsumer;
import liedge.limacore.lib.math.LimaCoreMath;
import liedge.limacore.network.sync.DataWatcherHolder;
import liedge.limacore.network.sync.SimpleValueTracker;
import liedge.limacore.recipe.LimaRecipeCheck;
import liedge.limacore.registry.game.LimaCoreNetworkSerializers;
import liedge.limacore.transfer.item.LimaBlockEntityItems;
import liedge.ltxindustries.block.LTXIBlockProperties;
import liedge.ltxindustries.blockentity.base.EnergyConsumerBlockEntity;
import liedge.ltxindustries.blockentity.base.RecipeMachineBlockEntity;
import liedge.ltxindustries.blockentity.template.ProductionMachineBlockEntity;
import liedge.ltxindustries.lib.upgrades.Upgrades;
import liedge.ltxindustries.util.LTXITooltipUtil;
import liedge.ltxindustries.util.LTXIUpgradeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootContext;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.function.IntUnaryOperator;

public abstract class MultiCookBlockEntity<R extends AbstractCookingRecipe> extends ProductionMachineBlockEntity implements RecipeMachineBlockEntity<SingleRecipeInput, R>
{
    private static final String KEY_STATES = "states";
    private static final int COOKING_SLOTS = 6;

    private final RecipeType<R> recipeType;
    private final List<CookingState<R>> cookingStates;

    private int energyUsage = getBaseEnergyUsage();
    private IntUnaryOperator durationFunction = IntUnaryOperator.identity();
    private int opsPerCycle;
    private boolean crafting;
    private boolean updateState;

    protected MultiCookBlockEntity(LimaBlockEntityType<?> type, RecipeType<R> recipeType, BlockPos pos, BlockState state)
    {
        super(type, pos, state, 2, COOKING_SLOTS, 9);
        this.recipeType = recipeType;
        this.cookingStates = new ObjectArrayList<>(COOKING_SLOTS);

        for (int i = 0; i < COOKING_SLOTS; i++)
        {
            cookingStates.add(new CookingState<>(this, i));
        }
    }

    protected abstract double getBaseDurationMultiplier();

    public CookingState<R> getCookingState(int index)
    {
        Preconditions.checkElementIndex(index, cookingStates.size());
        return cookingStates.get(index);
    }

    public void keepProgressesSynced(DataWatcherHolder holder)
    {
        for (CookingState<R> state : cookingStates)
        {
            holder.addDataWatcher(SimpleValueTracker.create(LimaCoreNetworkSerializers.VAR_INT, state::getProgress, state::setProgress).setAutomatic());
            holder.addDataWatcher(SimpleValueTracker.create(LimaCoreNetworkSerializers.VAR_INT, state::getDuration, state::setDuration).setAutomatic());
        }
    }

    private int getBaseCookTime(R recipe)
    {
        int time = recipe.cookingTime();
        double mul = getBaseDurationMultiplier();

        return mul == 1 ? time : LimaCoreMath.roundInt(time * mul);
    }

    // Recipe machine impl

    @Override
    public RecipeType<R> getRecipeType()
    {
        return recipeType;
    }

    @Override
    public boolean isCrafting()
    {
        return crafting;
    }

    @Override
    public void setCrafting(boolean crafting)
    {
        if (this.crafting != crafting)
        {
            setChanged();
            this.crafting = crafting;
        }

        if (level != null) LTXIBlockProperties.updateBinaryState(level, getBlockPos(), getBlockState(), crafting);
    }

    @Override
    public boolean canInsertResults(R recipe, @Nullable SingleRecipeInput inputAccess)
    {
        if (inputAccess == null) return false;

        ItemStack result = recipe.assemble(inputAccess);
        if (result.isEmpty()) return true;

        try (Transaction tx = Transaction.openRoot())
        {
            int inserted = ResourceHandlerUtil.insertStacking(getItems(BlockContentsType.OUTPUT), ItemResource.of(result), result.count(), tx);
            if (inserted != result.count()) return false;
        }

        return true;
    }

    private boolean craftRecipe(ServerLevel level, R recipe, int index)
    {
        LimaBlockEntityItems inputItems = getItemsOrThrow(BlockContentsType.INPUT);
        int crafted = 0;

        for (int i = 0; i < this.opsPerCycle; i++)
        {
            SingleRecipeInput input = inputItems.getSingleRecipeInput(index);
            if (i > 0)
            {
                boolean canContinue = recipe.matches(input, level) && canInsertResults(recipe, input);
                if (!canContinue) break;
            }

            if (craftSingle(recipe, input, index)) crafted++;
        }

        return crafted > 0;
    }

    private boolean craftSingle(R recipe, SingleRecipeInput recipeInput, int index)
    {
        try (Transaction tx = Transaction.openRoot())
        {
            ResourceHandler<ItemResource> inputItems = getItemsOrThrow(BlockContentsType.INPUT);
            ResourceHandler<ItemResource> outputItems = getItemsOrThrow(BlockContentsType.OUTPUT);

            int extracted = inputItems.extract(index, inputItems.getResource(index), 1, tx);
            if (extracted != 1) return false;

            ItemStack result = recipe.assemble(recipeInput);
            int inserted = ResourceHandlerUtil.insertStacking(outputItems, ItemResource.of(result), result.count(), tx);

            if (inserted != result.count()) return false;

            tx.commit();
            return true;
        }
    }

    @Override
    protected void tickServer(ServerLevel level, BlockPos pos, BlockState state)
    {
        pullEnergyFromAux();

        boolean wasActiveThisTick = false;
        for (CookingState<R> cookingState : cookingStates)
        {
            cookingState.tick(level);
            if (cookingState.crafting) wasActiveThisTick = true;
        }

        if (updateState)
        {
            setCrafting(wasActiveThisTick);
            updateState = false;
        }


        tickAutoResourceInput(20, getItems(BlockContentsType.INPUT), null);
        tickAutoResourceOutput(20, getItems(BlockContentsType.OUTPUT), null);
    }

    // Item holder

    @Override
    public void onItemChanged(BlockContentsType contentsType, int index, ItemStack previousContents)
    {
        if (!checkServerSide()) return;

        setChanged();

        if (contentsType == BlockContentsType.OUTPUT)
        {
            for (CookingState<R> state : cookingStates)
            {
                if (!state.crafting)
                {
                    state.checkRecipe = true;
                }
            }
        }
        else if (contentsType == BlockContentsType.INPUT && index < cookingStates.size())
        {
            cookingStates.get(index).checkRecipe = true;
        }
    }

    // Energy holder

    @Override
    public void onEnergyChanged(int previousAmount)
    {
        if (!checkServerSide()) return;

        setChanged();

        if (previousAmount < getEnergyUsage() && hasMinimumEnergy())
        {
            for (CookingState<R> state : cookingStates)
            {
                state.checkRecipe = true;
            }
        }
    }

    @Override
    public int getBaseEnergyTransferRate(int capacity)
    {
        return EnergyConsumerBlockEntity.autoEnergyTransferRate(this, 7, capacity);
    }

    // Energy user

    @Override
    public int getEnergyUsage()
    {
        return energyUsage;
    }

    @Override
    public void setEnergyUsage(int energyUsage)
    {
        this.energyUsage = energyUsage;
    }

    @Override
    public void appendStatsTooltips(TooltipLineConsumer consumer)
    {
        LTXITooltipUtil.appendEnergyUsagePerTickTooltip(consumer, getEnergyUsage());
    }

    // Save/load

    @Override
    public void onUpgradeRefresh(LootContext context, Upgrades upgrades)
    {
        super.onUpgradeRefresh(context, upgrades);

        this.durationFunction = LTXIUpgradeUtil.createMachineSpeedFunction(upgrades, context);
        this.opsPerCycle = LTXIUpgradeUtil.calculateCycleOperations(context, upgrades);

        this.updateState = true;
        for (CookingState<R> state : cookingStates)
        {
            state.checkRecipe = true;
            state.checkDuration = true;
        }
    }

    @Override
    protected void loadAdditional(ValueInput input)
    {
        super.loadAdditional(input);

        ValueInput.ValueInputList statesInput = input.childrenListOrEmpty(KEY_STATES);
        int i = 0;
        for (ValueInput stateInput : statesInput)
        {
            if (i == cookingStates.size()) break;
            cookingStates.get(i).deserialize(stateInput);
            i++;
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output)
    {
        super.saveAdditional(output);

        ValueOutput.ValueOutputList statesOutput = output.childrenList(KEY_STATES);
        for (CookingState<R> state : cookingStates)
        {
            state.serialize(statesOutput.addChild());
        }
    }

    public static final class CookingState<R extends AbstractCookingRecipe> implements ValueIOSerializable
    {
        private final MultiCookBlockEntity<R> parent;
        private final int index;
        private final LimaRecipeCheck<SingleRecipeInput, R> lookup;

        private int progress;
        private int duration;
        private boolean checkRecipe;
        private boolean checkDuration;
        private boolean crafting;

        private CookingState(MultiCookBlockEntity<R> parent, int index)
        {
            this.parent = parent;
            this.index = index;
            this.lookup = LimaRecipeCheck.create(parent.recipeType);
        }

        public int getProgress()
        {
            return progress;
        }

        public int getDuration()
        {
            return duration;
        }

        public void setProgress(int progress)
        {
            this.progress = progress;
        }

        public void setDuration(int duration)
        {
            this.duration = duration;
        }

        private void tick(ServerLevel level)
        {
            if (checkRecipe)
            {
                checkRecipe = false;

                Optional<RecipeHolder<R>> lastUsed = lookup.getLastUsedRecipe(level);
                SingleRecipeInput recipeInput = parent.getItemsOrThrow(BlockContentsType.INPUT).getSingleRecipeInput(index);
                Optional<RecipeHolder<R>> result = lookup.getRecipeFor(recipeInput, level);

                if (result.isEmpty())
                {
                    setCrafting(false);
                    progress = 0;
                }
                else
                {
                    RecipeHolder<R> holder = result.get();
                    boolean recipeChanged = lastUsed.filter(holder::equals).isEmpty();

                    if (recipeChanged)
                    {
                        progress = 0;
                        checkDuration = true;
                    }

                    if (checkDuration)
                    {
                        int baseDuration = parent.getBaseCookTime(holder.value());
                        this.duration = parent.durationFunction.applyAsInt(baseDuration);
                        checkDuration = false;
                    }

                    boolean continueCraft = this.crafting && !recipeChanged && progress > 0;
                    setCrafting(parent.hasMinimumEnergy() && (continueCraft || parent.canInsertResults(holder.value(), recipeInput)));
                }
            }

            RecipeHolder<R> lastUsedRecipe = lookup.getLastUsedRecipe(level).orElse(null);
            if (crafting && lastUsedRecipe != null)
            {
                if (progress < duration)
                {
                    if (parent.consumeUsageEnergy())
                        progress++;
                    else
                        setCrafting(false);
                }

                if (progress >= duration)
                {
                    if (parent.craftRecipe(level, lastUsedRecipe.value(), index))
                    {
                        progress = 0;
                        checkRecipe = true;
                    }
                    else
                    {
                        setCrafting(false);
                    }
                }
            }
        }

        private void setCrafting(boolean crafting)
        {
            if (this.crafting != crafting)
            {
                this.crafting = crafting;
                parent.updateState = true;
            }
        }

        @Override
        public void serialize(ValueOutput output)
        {
            if (progress > 0) output.putInt(LimaCommonConstants.KEY_PROGRESS, progress);
            lookup.serialize(output);
        }

        @Override
        public void deserialize(ValueInput input)
        {
            progress = input.getIntOr(LimaCommonConstants.KEY_PROGRESS, 0);
            lookup.deserialize(input);
        }
    }
}