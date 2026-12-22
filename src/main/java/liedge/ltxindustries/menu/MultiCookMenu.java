package liedge.ltxindustries.menu;

import liedge.limacore.blockentity.BlockContentsType;
import liedge.ltxindustries.blockentity.MultiCookBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

public final class MultiCookMenu<BE extends MultiCookBlockEntity<?>> extends LTXIMachineMenu<BE>
{
    public MultiCookMenu(MenuType<?> type, int containerId, Inventory inventory, BE menuContext)
    {
        super(type, containerId, inventory, menuContext, true);

        addSlotsGrid(BlockContentsType.INPUT, 0, 35, 26, 3, 2, 22, 18);
        addOutputSlotsGrid(0, 110, 17, 3, 3);

        addDefaultPlayerSlots(DEFAULT_SCREEN_WIDTH, DEFAULT_SCREEN_HEIGHT);

        menuContext.getEnergy().syncAllProperties(this);
        menuContext.keepEnergyConsumerPropertiesSynced(this);
        menuContext.keepProgressesSynced(this);
    }
}