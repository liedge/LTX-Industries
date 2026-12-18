package liedge.ltxindustries.integration.guideme;

import guideme.document.LytRect;
import guideme.document.block.LytBlock;
import guideme.document.interaction.GuideTooltip;
import guideme.document.interaction.InteractiveElement;
import guideme.document.interaction.TextTooltip;
import guideme.layout.LayoutContext;
import guideme.render.RenderContext;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import liedge.ltxindustries.client.gui.screen.UpgradesConfigScreen;
import liedge.ltxindustries.lib.upgrades.UpgradeEntry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Optional;

final class LytUpgradeEntry extends LytBlock implements InteractiveElement
{
    private static final int WIDTH = 24;
    private static final int HEIGHT = 20;

    private final UpgradeEntry entry;

    LytUpgradeEntry(UpgradeEntry entry)
    {
        this.entry = entry;
    }

    @Override
    protected LytRect computeLayout(LayoutContext context, int x, int y, int availableWidth)
    {
        return new LytRect(x, y, WIDTH, HEIGHT);
    }

    @Override
    protected void onLayoutMoved(int deltaX, int deltaY) { }

    @Override
    public void render(RenderContext context)
    {
        int x = bounds.x();
        int y = bounds.y();

        GuiGraphicsExtractor graphics = context.guiGraphics();
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, UpgradesConfigScreen.SELECTOR_SPRITE, x, y, WIDTH, HEIGHT);
        UpgradesConfigScreen.extractIcon(graphics, entry.upgrade().value().display().icon(), x + 2, y + 2);
        UpgradesConfigScreen.extractRankBar(graphics, entry.upgrade(), entry.rank(), x + 20, y + 2);
    }

    @Override
    public Optional<GuideTooltip> getTooltip(float x, float y)
    {
        List<Component> lines = new ObjectArrayList<>();

        UpgradesConfigScreen.extractUpgradeTooltip(lines::add, entry.upgrade(), entry.rank());

        return Optional.of(new TextTooltip(lines));
    }
}