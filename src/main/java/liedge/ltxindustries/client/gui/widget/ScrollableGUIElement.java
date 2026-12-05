package liedge.ltxindustries.client.gui.widget;

public interface ScrollableGUIElement
{
    boolean canScroll();

    int getMaxScrollRows();

    void setScrollRow(int scrollRow);

    default int clampScrollRow(int scrollRow)
    {
        return Math.clamp(scrollRow, 0, Math.max(0, getMaxScrollRows() - 1));
    }
}