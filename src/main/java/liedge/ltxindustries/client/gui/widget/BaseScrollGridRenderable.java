package liedge.ltxindustries.client.gui.widget;

import liedge.limacore.util.LimaCollectionsUtil;

public abstract class BaseScrollGridRenderable<T> extends BaseGridRenderable<T> implements ScrollableGUIElement
{
    private int maxScrollRows;
    private int currentScrollRow;

    protected BaseScrollGridRenderable(int x, int y, int elementWidth, int elementHeight, int gridWidth, int gridHeight)
    {
        super(x, y, elementWidth, elementHeight, gridWidth, gridHeight);
    }

    public void reset()
    {
        int maxRows = LimaCollectionsUtil.splitCollectionToSegments(getElements(), gridWidth()) - gridHeight() + 1;
        this.maxScrollRows = Math.max(0, maxRows);
    }

    @Override
    public int elementStart()
    {
        return currentScrollRow * gridWidth();
    }

    @Override
    public boolean canScroll()
    {
        return maxScrollRows > 1;
    }

    @Override
    public int getMaxScrollRows()
    {
        return maxScrollRows;
    }

    @Override
    public void setScrollRow(int scrollRow)
    {
        scrollRow = clampScrollRow(scrollRow);
        if (this.currentScrollRow != scrollRow)
        {
            this.currentScrollRow = scrollRow;
            onScrollRowChanged(scrollRow);
        }
    }

    protected void onScrollRowChanged(int newScrollRow) { }
}