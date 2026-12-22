package liedge.ltxindustries.client.gui.screen;

import liedge.limacore.client.gui.BaseLimaRenderable;
import liedge.limacore.client.gui.LimaGuiUtil;
import liedge.limacore.lib.math.LimaCoreMath;
import liedge.ltxindustries.LTXIConstants;
import liedge.ltxindustries.LTXIndustries;
import liedge.ltxindustries.blockentity.MultiCookBlockEntity;
import liedge.ltxindustries.menu.MultiCookMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class MultiCookScreen extends MachineBaseScreen<MultiCookMenu<?>>
{
    private static final Identifier INPUT_SLOT_SPRITE = LTXIndustries.RESOURCES.id("slot/cooking");

    public MultiCookScreen(MultiCookMenu menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    @Override
    protected void addWidgets()
    {
        super.addWidgets();

        for (int y = 0; y < 2; y++)
        {
            for (int x = 0; x < 3; x++)
            {
                int index = 3 * y + x;
                addRenderableOnly(new ProgressWidget(leftPos + 53 + x * 22, topPos + 26 + y * 18, menu.getMenuContext().getCookingState(index)));
            }
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);

        blitPowerInSlot(graphics, 7, 52);

        for (int y = 0; y < 2; y++)
        {
            for (int x = 0; x < 3; x++)
            {
                blitSprite(graphics, INPUT_SLOT_SPRITE, 34 + x * 22, 25 + y * 18, 22, 18);
            }
        }

        blitSlotGrid(graphics, 109, 16, 3, 3);
    }

    private static class ProgressWidget extends BaseLimaRenderable
    {
        private final MultiCookBlockEntity.CookingState<?> state;

        ProgressWidget(int x, int y, MultiCookBlockEntity.CookingState<?> state)
        {
            super(x, y, 2, 16);
            this.state = state;
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a)
        {
            float fill = LimaCoreMath.divideFloat(state.getProgress(), state.getDuration());
            LimaGuiUtil.verticalGradientProgress(graphics, RenderPipelines.GUI, getX(), getY(), 2, 16, fill, LTXIConstants.LIME_GREEN, LTXIConstants.SECONDARY_LIME);
        }
    }
}