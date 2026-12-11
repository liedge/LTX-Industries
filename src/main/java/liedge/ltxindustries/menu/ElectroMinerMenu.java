package liedge.ltxindustries.menu;

import liedge.limacore.blockentity.BlockContentsType;
import liedge.ltxindustries.blockentity.ElectroMinerBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

public class ElectroMinerMenu extends MachineBaseMenu<ElectroMinerBlockEntity>
{
    public ElectroMinerMenu(MenuType<?> type, int containerId, Inventory inventory, ElectroMinerBlockEntity menuContext)
    {
        super(type, containerId, inventory, menuContext);

        addSlot(BlockContentsType.AUXILIARY, ElectroMinerBlockEntity.AUX_ENERGY_ITEM_SLOT, 8, 53);
        addOutputSlotsGrid(0, 28, 22, 8, 3);
        addDefaultPlayerSlots(180, 170);

        menuContext.getEnergy().syncAllProperties(this);
        menuContext.keepEnergyConsumerPropertiesSynced(this);
        menuContext.keepTimedProcessSynced(this);
    }
}