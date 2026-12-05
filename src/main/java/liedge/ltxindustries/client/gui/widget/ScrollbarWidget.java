package liedge.ltxindustries.client.gui.widget;

import com.mojang.blaze3d.platform.InputConstants;
import liedge.limacore.client.gui.BaseLimaRenderable;
import liedge.limacore.lib.math.LimaCoreMath;
import liedge.ltxindustries.LTXIndustries;
import liedge.ltxindustries.client.gui.screen.LTXIScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class ScrollbarWidget extends BaseLimaRenderable implements NarratableEntry, GuiEventListener
{
    private static final int SCROLLER_WIDTH = 8;
    private static final int SCROLLER_HEIGHT = 13;
    private static final double HALF_SCROLLER_HEIGHT = SCROLLER_HEIGHT * 0.5d;
    private static final Identifier SCROLLER_SPRITE = LTXIndustries.RESOURCES.id("widget/scroller");

    private final ScrollableGUIElement element;
    private final double scrollRange;
    private final int visualScrollRange;

    private boolean scrolling;
    private boolean focused;
    private int currentScrollRow;

    public ScrollbarWidget(int x, int y, int height, ScrollableGUIElement element)
    {
        super(x, y, SCROLLER_WIDTH, height);

        this.element = element;
        this.scrollRange = height - HALF_SCROLLER_HEIGHT;
        this.visualScrollRange = height - SCROLLER_HEIGHT;
    }

    private void setScrollRow(int scrollRow, boolean forceUpdate)
    {
        scrollRow = element.clampScrollRow(scrollRow);
        if (this.currentScrollRow != scrollRow || forceUpdate)
        {
            this.currentScrollRow = scrollRow;
            element.setScrollRow(scrollRow);
        }
    }

    private void setScrollRowFromMouse(double mouseY)
    {
        double adjustedY = mouseY - getY() - HALF_SCROLLER_HEIGHT;
        double delta = LimaCoreMath.divideDouble(scrollRange, element.getMaxScrollRows());

        int newRow = LimaCoreMath.roundInt(LimaCoreMath.divideDouble(adjustedY, delta));

        setScrollRow(newRow, false);
    }

    public void reset()
    {
        this.scrolling = false;
        setScrollRow(0, true);
        setFocused(false);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY)
    {
        if (!scrolling && element.canScroll())
        {
            int delta = (int) -Math.signum(scrollY);
            setScrollRow(currentScrollRow + delta, false);
            return true;
        }

        return GuiEventListener.super.mouseScrolled(x, y, scrollX, scrollY);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a)
    {
        int x = getX();
        int y = getY();

        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, LTXIScreen.LIGHT_PANEL, x - 1, y - 1, getWidth() + 2, getHeight() + 2);

        double dist = LimaCoreMath.divideDouble(currentScrollRow, element.getMaxScrollRows() - 1);
        int scrollerY = Mth.ceil(visualScrollRange * dist);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER_SPRITE, x, y + scrollerY, SCROLLER_WIDTH, SCROLLER_HEIGHT);
    }

    @Override
    public void setFocused(boolean focused)
    {
        this.focused = focused;
    }

    @Override
    public boolean isFocused()
    {
        return focused;
    }

    @Override
    public NarrationPriority narrationPriority()
    {
        return NarrationPriority.NONE;
    }

    @Override
    public void updateNarration(NarrationElementOutput narrationElementOutput) {}

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick)
    {
        if (isMouseOver(event.x(), event.y()) && event.button() == InputConstants.MOUSE_BUTTON_LEFT && element.canScroll())
        {
            setScrollRowFromMouse(event.y());
            this.scrolling = true;
            return true;
        }

        return GuiEventListener.super.mouseClicked(event, isDoubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event)
    {
        this.scrolling = false;
        return GuiEventListener.super.mouseReleased(event);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy)
    {
        if (scrolling && element.canScroll())
        {
            setScrollRowFromMouse(event.y());
            return true;
        }

        return GuiEventListener.super.mouseDragged(event, dx, dy);
    }
}