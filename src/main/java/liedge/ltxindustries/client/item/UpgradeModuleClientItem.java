package liedge.ltxindustries.client.item;

import liedge.limacore.client.ItemGuiRenderOverride;
import liedge.limacore.client.gui.LimaGuiUtil;
import liedge.limacore.lib.math.LimaCoreMath;
import liedge.ltxindustries.LTXIndustries;
import liedge.ltxindustries.client.gui.ItemLikeIconsRenderer;
import liedge.ltxindustries.item.UpgradeModuleItem;
import liedge.ltxindustries.lib.icon.ItemLikeIcon;
import liedge.ltxindustries.lib.upgrades.UpgradeEntry;
import liedge.ltxindustries.registry.game.LTXIDataComponents;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class UpgradeModuleClientItem implements ItemGuiRenderOverride
{
    public static final UpgradeModuleClientItem INSTANCE = new UpgradeModuleClientItem();
    private static final Identifier RANK_OVERLAY_BG = LTXIndustries.RESOURCES.id("rank_overlay_bg");
    private static final Identifier RANK_OVERLAY_FG = LTXIndustries.RESOURCES.id("rank_overlay_fg");

    private UpgradeModuleClientItem() {}

    private boolean renderIcon(GuiGraphicsExtractor graphics, UpgradeEntry entry, int x, int y)
    {
        ItemLikeIcon icon = entry.upgrade().value().display().icon();
        if (ItemLikeIconsRenderer.render(graphics, icon, x, y) == 0) return false;

        int rank = entry.rank();
        int maxRank = entry.upgrade().value().maxRank();

        // Render rank bar if applicable
        if (maxRank > 1 && rank < maxRank)
        {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, RANK_OVERLAY_BG, x + 1, y + 1, 2, 14);
            LimaGuiUtil.verticalProgressSprite(graphics, RenderPipelines.GUI_TEXTURED, RANK_OVERLAY_FG, x + 1, y + 1, 2, 14, LimaCoreMath.divideFloat(rank, maxRank), -1);
        }

        return true;
    }

    @Override
    public boolean renderCustomGuiItem(GuiGraphicsExtractor graphics, @Nullable LivingEntity owner, @Nullable Level level, ItemStack stack, int x, int y)
    {
        if (stack.getItem() instanceof UpgradeModuleItem)
        {
            UpgradeEntry entry = stack.get(LTXIDataComponents.UPGRADE_ENTRY);
            if (entry != null) return renderIcon(graphics, entry, x, y);
        }

        return false;
    }
}