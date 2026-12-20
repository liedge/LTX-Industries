package liedge.ltxindustries.blockentity.template;

import liedge.limacore.LimaCommonConstants;
import liedge.limacore.blockentity.BlockContentsType;
import liedge.limacore.blockentity.LimaBlockEntityType;
import liedge.limacore.transfer.energy.EnergyHolderBlockEntity;
import liedge.limacore.transfer.energy.LimaBlockEntityEnergy;
import liedge.limacore.transfer.energy.LimaEnergyHandler;
import liedge.ltxindustries.lib.upgrades.Upgrades;
import liedge.ltxindustries.util.LTXIUpgradeUtil;
import liedge.ltxindustries.util.SidedResourceUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootContext;
import org.jspecify.annotations.Nullable;

public abstract class LTXIMachineBlockEntity extends ConfigurableSidesBlockEntity implements EnergyHolderBlockEntity
{
    private final LimaEnergyHandler energy;

    protected LTXIMachineBlockEntity(LimaBlockEntityType<?> type, BlockPos pos, BlockState state, int auxInventorySize, @Nullable LimaEnergyHandler energy)
    {
        super(type, pos, state, auxInventorySize);
        this.energy = energy != null ? energy : new LimaBlockEntityEnergy(this);
    }

    protected LTXIMachineBlockEntity(LimaBlockEntityType<?> type, BlockPos pos, BlockState state, @Nullable LimaEnergyHandler energyStorage)
    {
        this(type, pos, state, 2, energyStorage);
    }

    //#region Energy holder implementation

    @Override
    public final LimaEnergyHandler getEnergy()
    {
        return energy;
    }

    @Override
    public int getBaseEnergyTransferRate()
    {
        return getBaseEnergyCapacity() / 20;
    }

    //#endregion

    //#region Serialization

    @Override
    protected void applyImplicitComponents(DataComponentGetter components)
    {
        super.applyImplicitComponents(components);
        energy.readComponents(components);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components)
    {
        super.collectImplicitComponents(components);
        energy.writeComponents(components);
    }

    @Override
    public void removeComponentsFromTag(ValueOutput output)
    {
        super.removeComponentsFromTag(output);
        output.discard(LimaCommonConstants.KEY_ENERGY_CONTAINER);
    }

    @Override
    public void onUpgradeRefresh(LootContext context, Upgrades upgrades)
    {
        LTXIUpgradeUtil.applyEnergyMachineUpgrades(this, context, upgrades);
    }

    @Override
    protected void loadAdditional(ValueInput input)
    {
        super.loadAdditional(input);
        loadEnergyStorage(input);
    }

    @Override
    protected void saveAdditional(ValueOutput output)
    {
        super.saveAdditional(output);
        saveEnergyStorage(output);
    }

    //#endregion

    // Misc/Helpers

    protected void pullEnergyFromAux()
    {
        SidedResourceUtil.pullEnergyFromItem(energy, getItems(BlockContentsType.AUXILIARY), AUX_ENERGY_ITEM_SLOT);
    }
}