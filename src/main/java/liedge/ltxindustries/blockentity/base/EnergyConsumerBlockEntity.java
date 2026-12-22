package liedge.ltxindustries.blockentity.base;

import com.google.common.primitives.Ints;
import liedge.limacore.lib.math.LimaCoreMath;
import liedge.limacore.network.sync.DataWatcherHolder;
import liedge.limacore.network.sync.SimpleValueTracker;
import liedge.limacore.registry.game.LimaCoreNetworkSerializers;
import liedge.limacore.transfer.LimaEnergyUtil;
import liedge.limacore.transfer.energy.EnergyHolderBlockEntity;
import liedge.ltxindustries.lib.upgrades.Upgrades;
import liedge.ltxindustries.registry.game.LTXIUpgradeEffectComponents;
import net.minecraft.world.level.storage.loot.LootContext;

public interface EnergyConsumerBlockEntity extends EnergyHolderBlockEntity
{
    static void onUpgradeRefresh(EnergyConsumerBlockEntity blockEntity, LootContext context, Upgrades upgrades)
    {
        double newEnergyUsage = upgrades.runValueOps(LTXIUpgradeEffectComponents.ENERGY_USAGE, context, blockEntity.getBaseEnergyUsage());
        blockEntity.setEnergyUsage(Math.max(0, LimaCoreMath.roundInt(newEnergyUsage)));
    }

    static int autoEnergyTransferRate(EnergyConsumerBlockEntity blockEntity, int usageFactor, int capacity)
    {
        long a = blockEntity.getEnergyUsage() * (long) usageFactor;
        long b = capacity / 20;

        return Ints.saturatedCast(Math.max(a, b));
    }

    int getBaseEnergyUsage();

    int getEnergyUsage();

    void setEnergyUsage(int energyUsage);

    default boolean hasMinimumEnergy()
    {
        return getEnergy().getAmountAsInt() >= getEnergyUsage();
    }

    default boolean consumeUsageEnergy()
    {
        return LimaEnergyUtil.useExact(getEnergy(), getEnergyUsage(), null);
    }

    default void keepEnergyConsumerPropertiesSynced(DataWatcherHolder holder)
    {
        holder.addDataWatcher(SimpleValueTracker.create(LimaCoreNetworkSerializers.VAR_INT, this::getEnergyUsage, this::setEnergyUsage).setAutomatic());
    }
}