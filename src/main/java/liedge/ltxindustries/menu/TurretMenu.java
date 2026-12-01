package liedge.ltxindustries.menu;

import liedge.ltxindustries.blockentity.turret.TurretBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

public class TurretMenu<BE extends TurretBlockEntity> extends LTXIMachineMenu<BE>
{
    public TurretMenu(MenuType<?> type, int containerId, Inventory inventory, BE menuContext)
    {
        super(type, containerId, inventory, menuContext);

        addOutputSlotsGrid(0, 28, 22, 8, 3);
        addDefaultPlayerSlots(180, 170);

        menuContext.getEnergy().syncAllProperties(this);
        addDataWatcher(menuContext.syncOwner());
    }
}