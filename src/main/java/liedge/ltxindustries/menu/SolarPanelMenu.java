package liedge.ltxindustries.menu;

import liedge.ltxindustries.blockentity.SolarPanelBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

public class SolarPanelMenu extends MachineBaseMenu<SolarPanelBlockEntity>
{
    public SolarPanelMenu(MenuType<?> type, int containerId, Inventory inventory, SolarPanelBlockEntity menuContext)
    {
        super(type, containerId, inventory, menuContext);

        addDefaultPlayerSlots(DEFAULT_SCREEN_WIDTH, 148);

        menuContext.getEnergy().syncAllProperties(this);
        menuContext.syncEnergyGeneration(this);
    }
}