package liedge.ltxindustries.blockentity;

import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import it.unimi.dsi.fastutil.objects.Object2DoubleMaps;
import it.unimi.dsi.fastutil.objects.Object2DoubleOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import liedge.limacore.LimaCommonConstants;
import liedge.limacore.blockentity.BlockContentsType;
import liedge.limacore.client.gui.TooltipLineConsumer;
import liedge.limacore.lib.math.LimaCoreMath;
import liedge.limacore.menu.BlockEntityMenuType;
import liedge.limacore.transfer.energy.EnergyHolderBlockEntity;
import liedge.limacore.transfer.energy.LimaBlockEntityEnergy;
import liedge.limacore.transfer.energy.LimaEnergyHandler;
import liedge.limacore.transfer.item.LimaBlockEntityItems;
import liedge.ltxindustries.block.LTXIBlockProperties;
import liedge.ltxindustries.blockentity.base.EnergyConsumerBlockEntity;
import liedge.ltxindustries.blockentity.base.TimedProcessBlockEntity;
import liedge.ltxindustries.blockentity.template.UpgradableBaseBlockEntity;
import liedge.ltxindustries.client.model.custom.EnergyBoltData;
import liedge.ltxindustries.lib.upgrades.UpgradeContextKeys;
import liedge.ltxindustries.lib.upgrades.Upgrades;
import liedge.ltxindustries.registry.LTXILootTables;
import liedge.ltxindustries.registry.game.LTXIBlockEntities;
import liedge.ltxindustries.registry.game.LTXIUpgradeEffectComponents;
import liedge.ltxindustries.util.LTXITooltipUtil;
import liedge.ltxindustries.util.LTXIUpgradeUtil;
import liedge.ltxindustries.util.SidedResourceUtil;
import liedge.ltxindustries.util.config.LTXIMachinesConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

import java.util.Iterator;
import java.util.List;

public class ElectroMinerBlockEntity extends UpgradableBaseBlockEntity implements EnergyHolderBlockEntity, EnergyConsumerBlockEntity, TimedProcessBlockEntity.FixedBaseDuration
{
    // Resources
    private final LimaBlockEntityItems outputItems;
    private final LimaBlockEntityEnergy energyHandler;
    private final List<ItemStack> overflowBuffer = new ObjectArrayList<>();

    // Technical
    private boolean active;
    private int energyUsage;
    private int ticksPerOperation;
    private int currentProcessTime;
    private LootTable lootTable = LootTable.EMPTY;
    private ItemStack tool = ItemStack.EMPTY;
    private Object2DoubleMap<String> weights = Object2DoubleMaps.emptyMap();
    private boolean checkOp;

    // Client
    public final List<EnergyBoltData> bolts = new ObjectArrayList<>();

    public ElectroMinerBlockEntity(BlockPos pos, BlockState state)
    {
        super(LTXIBlockEntities.ELECTROKINETIC_MINER.get(), pos, state, 2);

        this.outputItems = new LimaBlockEntityItems(this, BlockContentsType.OUTPUT, 24);
        this.energyHandler = new LimaBlockEntityEnergy(this);
    }

    @Override
    protected void tickServer(ServerLevel level, BlockPos pos, BlockState state)
    {
        // Energy
        SidedResourceUtil.pullEnergyFromItem(energyHandler, getItems(BlockContentsType.AUXILIARY), AUX_ENERGY_ITEM_SLOT);

        if (checkOp)
        {
            if (lootTable == LootTable.EMPTY) lootTable = level.getServer().reloadableRegistries().getLootTable(LTXILootTables.ELECTROKINETIC_MINER_ORES);

            boolean isValid = lootTable != LootTable.EMPTY;

            if (!overflowBuffer.isEmpty())
            {
                // try dump overflow
                try (Transaction tx = Transaction.openRoot())
                {
                    Iterator<ItemStack> iterator = overflowBuffer.iterator();
                    while (iterator.hasNext())
                    {
                        ItemStack stack = iterator.next();
                        int inserted = ResourceHandlerUtil.insertStacking(outputItems, ItemResource.of(stack), stack.count(), tx);

                        if (inserted > 0)
                        {
                            stack.shrink(inserted);
                        }

                        if (stack.isEmpty()) iterator.remove();
                    }

                    tx.commit();
                }

                isValid = overflowBuffer.isEmpty();
            }

            if (!isValid) currentProcessTime = 0;

            setActive(isValid && hasMinimumEnergy());

            checkOp = false;
        }

        if (active)
        {
            if (consumeUsageEnergy())
            {
                currentProcessTime++;

                if (currentProcessTime >= getTicksPerOperation())
                {
                    LootParams params = new LootParams.Builder(level)
                            .withParameter(LootContextParams.BLOCK_STATE, state)
                            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                            .withParameter(LootContextParams.TOOL, tool)
                            .withParameter(LootContextParams.BLOCK_ENTITY, this)
                            .withParameter(UpgradeContextKeys.MINING_WEIGHTS, weights)
                            .create(LootContextParamSets.BLOCK);
                    List<ItemStack> loot = lootTable.getRandomItems(params);

                    try (Transaction tx = Transaction.openRoot())
                    {
                        for (ItemStack stack : loot)
                        {
                            int inserted = ResourceHandlerUtil.insertStacking(outputItems, ItemResource.of(stack), stack.count(), tx);
                            int rem = stack.count() - inserted;

                            if (rem > 0) overflowBuffer.add(stack.copyWithCount(rem));
                        }

                        tx.commit();
                    }

                    currentProcessTime = 0;
                    checkOp = true;
                }
            }
            else
            {
                setActive(false);
            }
        }
    }

    // Item holder impl

    @Override
    public @Nullable LimaBlockEntityItems getItems(BlockContentsType contentsType)
    {
        return contentsType == BlockContentsType.OUTPUT ? outputItems : super.getItems(contentsType);
    }

    @Override
    public void onItemChanged(BlockContentsType contentsType, int index, ItemStack previousContents)
    {
        setChanged();
        if (contentsType == BlockContentsType.OUTPUT) checkOp = true;
    }

    // Timed process impl

    @Override
    public boolean isActive()
    {
        return active;
    }

    @Override
    public void setActive(boolean active)
    {
        if (this.active != active)
        {
            this.active = active;
            setChanged();
        }

        LTXIBlockProperties.updateBinaryState(nonNullLevel(), getBlockPos(), getBlockState(), active);
    }

    @Override
    public int getCurrentProcessTime()
    {
        return currentProcessTime;
    }

    @Override
    public void setCurrentProcessTime(int currentProcessTime)
    {
        this.currentProcessTime = currentProcessTime;
    }

    @Override
    public int getBaseTicksPerOperation()
    {
        return LTXIMachinesConfig.ELECTROKINETIC_MINER_TPO.getAsInt();
    }

    @Override
    public int getTicksPerOperation()
    {
        return ticksPerOperation;
    }

    @Override
    public void setTicksPerOperation(int ticksPerOperation)
    {
        this.ticksPerOperation = ticksPerOperation;
    }

    // Energy holder impl

    @Override
    public LimaEnergyHandler getEnergy()
    {
        return energyHandler;
    }

    @Override
    public void onEnergyChanged(int previousAmount)
    {
        setChanged();
        if (previousAmount < energyUsage && hasMinimumEnergy()) checkOp = true;
    }

    @Override
    public int getBaseEnergyCapacity()
    {
        return LTXIMachinesConfig.ELECTROKINETIC_MINER_ENERGY_CAPACITY.getAsInt();
    }

    @Override
    public int getBaseEnergyTransferRate(int capacity)
    {
        return EnergyConsumerBlockEntity.autoEnergyTransferRate(this, 2, capacity);
    }

    // Energy consumer impl

    @Override
    public int getBaseEnergyUsage()
    {
        return LTXIMachinesConfig.ELECTROKINETIC_MINER_ENERGY_USAGE.getAsInt();
    }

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

    // Save/load stuff

    @Override
    public void onUpgradeRefresh(LootContext context, Upgrades upgrades)
    {
        EnergyConsumerBlockEntity.onUpgradeRefresh(this, context, upgrades);
        LTXIUpgradeUtil.applyEnergyMachineUpgrades(this, context, upgrades);
        TimedProcessBlockEntity.FixedBaseDuration.onUpgradeRefresh(this, context, upgrades);

        this.tool = new ItemStack(Items.STICK);
        upgrades.applyEnchantments(tool);

        Object2DoubleMap<String> weights = new Object2DoubleOpenHashMap<>();
        upgrades.forEachEffect(LTXIUpgradeEffectComponents.MINING_WEIGHTS, (effect, rank) ->
                weights.mergeDouble(effect.group(), effect.weight().calculate(rank), Double::sum));
        this.weights = !weights.isEmpty() ? Object2DoubleMaps.unmodifiable(weights) : Object2DoubleMaps.emptyMap();

        this.checkOp = true;
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components)
    {
        super.applyImplicitComponents(components);
        energyHandler.readComponents(components);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components)
    {
        super.collectImplicitComponents(components);
        energyHandler.writeComponents(components);
    }

    @Override
    public void removeComponentsFromTag(ValueOutput output)
    {
        super.removeComponentsFromTag(output);
        output.discard(LimaCommonConstants.KEY_ENERGY_CONTAINER);
    }

    @Override
    protected void loadAdditional(ValueInput input)
    {
        super.loadAdditional(input);

        loadItemResources(input);
        loadEnergyStorage(input);
        this.currentProcessTime = input.getIntOr(LimaCommonConstants.KEY_PROGRESS, 0);

        input.listOrEmpty("overflow", ItemStack.CODEC).forEach(overflowBuffer::add);
    }

    @Override
    protected void saveAdditional(ValueOutput output)
    {
        super.saveAdditional(output);

        saveItemResources(output);
        saveEnergyStorage(output);
        output.putInt(LimaCommonConstants.KEY_PROGRESS, currentProcessTime);

        if (!overflowBuffer.isEmpty())
        {
            ValueOutput.TypedOutputList<ItemStack> listOut = output.list("overflow", ItemStack.CODEC);
            for (ItemStack stack : overflowBuffer)
            {
                if (!stack.isEmpty()) listOut.add(stack);
            }
        }
    }

    // Misc

    @Override
    public void appendStatsTooltips(TooltipLineConsumer consumer)
    {
        appendOperationTicksTooltip(consumer);
        LTXITooltipUtil.appendEnergyUsagePerTickTooltip(consumer, getEnergyUsage());
    }

    @Override
    public Component getMenuTitle(BlockEntityMenuType<?, ?> menuType)
    {
        return Component.translatable(menuType.getDescriptionId());
    }

    // Client

    @Override
    protected void tickClient(Level level, BlockPos pos, BlockState state)
    {
        bolts.clear();

        if (LTXIBlockProperties.isMachineActive(state))
        {
            RandomSource rnd = level.getRandom();

            bolts.add(EnergyBoltData.create(0.5d, -1d, 0.5d, 0f, 0f, 0.65625d, 0.0125f, 0.05f, rnd));

            float boltXR = LimaCoreMath.toRad(30f);
            double boltY = -0.359375d;
            double boltLen = 0.28125d;

            bolts.add(EnergyBoltData.create(0.5d, boltY, 0.5d, -boltXR, 0f, boltLen, 0.00625f, 0.015f, rnd));
            bolts.add(EnergyBoltData.create(0.5d, boltY, 0.5d, boltXR, 0f, boltLen, 0.00625f, 0.015f, rnd));
            bolts.add(EnergyBoltData.create(0.5d, boltY, 0.5d, -boltXR, Mth.HALF_PI, boltLen, 0.00625f, 0.015f, rnd));
            bolts.add(EnergyBoltData.create(0.5d, boltY, 0.5d, boltXR, Mth.HALF_PI, boltLen, 0.00625f, 0.015f, rnd));
        }
    }
}