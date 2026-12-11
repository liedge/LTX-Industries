package liedge.ltxindustries.client.gui.screen;

import liedge.ltxindustries.client.gui.widget.MachineProgressWidget;
import liedge.ltxindustries.menu.ElectroMinerMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ElectroMinerScreen extends MachineBaseScreen<ElectroMinerMenu>
{
    public ElectroMinerScreen(ElectroMinerMenu menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, 180, 170);
    }

    @Override
    protected void addWidgets()
    {
        super.addWidgets();

        addRenderableOnly(new MachineProgressWidget(menu.getMenuContext(), leftPos + 78, topPos + 10));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);

        blitPowerInSlot(graphics, 7, 52);
        blitSlotGrid(graphics, 27, 21, 8, 3);
    }
}