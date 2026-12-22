package liedge.ltxindustries.client.gui.screen;

import com.mojang.blaze3d.platform.InputConstants;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import liedge.limacore.client.gui.LimaGuiUtil;
import liedge.limacore.client.gui.TooltipLineConsumer;
import liedge.limacore.lib.math.LimaCoreMath;
import liedge.limacore.registry.game.LimaCoreNetworkSerializers;
import liedge.limacore.util.LimaCollectionsUtil;
import liedge.limacore.util.LimaRegistryUtil;
import liedge.ltxindustries.LTXIndustries;
import liedge.ltxindustries.client.LTXILangKeys;
import liedge.ltxindustries.client.gui.ItemLikeIconsRenderer;
import liedge.ltxindustries.client.gui.widget.BaseGridRenderable;
import liedge.ltxindustries.client.gui.widget.BaseScrollGridRenderable;
import liedge.ltxindustries.client.gui.widget.ScrollbarWidget;
import liedge.ltxindustries.client.gui.widget.SubMenuBackButton;
import liedge.ltxindustries.lib.icon.ItemLikeIcon;
import liedge.ltxindustries.lib.upgrades.Upgrade;
import liedge.ltxindustries.menu.UpgradesConfigMenu;
import liedge.ltxindustries.util.LTXIChatStyles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public final class UpgradesConfigScreen extends LTXIScreen<UpgradesConfigMenu<?>>
{
    public static final Identifier SELECTOR_SPRITE = LTXIndustries.RESOURCES.id("widget/upgrade_selector");
    private static final Identifier SELECTOR_SPRITE_FOCUS = LTXIndustries.RESOURCES.id("widget/upgrade_selector_focus");
    private static final Identifier RANK_BAR_SPRITE = LTXIndustries.RESOURCES.id("widget/upgrade_selector_rank");
    private static final Identifier SLOT_SPRITE = LTXIndustries.RESOURCES.id("slot/upgrade_module");
    public static final Identifier MODULE_SPRITE = LTXIndustries.RESOURCES.id("upgrade_module");

    private @Nullable ScrollbarWidget scrollbar;
    private @Nullable SelectorList selectorList;
    private @Nullable UpgradeUsersWidget usersWidget;

    private @Nullable List<Holder<Upgrade>> compatibleUpgrades;

    public UpgradesConfigScreen(UpgradesConfigMenu<?> menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, 176, 170, 18, 0, 0);
    }

    @Override
    protected void addWidgets()
    {
        addRenderableWidget(new SubMenuBackButton(leftPos - leftPadding, topPos + 3, this));

        this.selectorList = addRenderableOnly(new SelectorList(leftPos + 8, topPos + 10, this));
        this.scrollbar = addRenderableWidget(new ScrollbarWidget(leftPos + 106, topPos + 10, 60, selectorList));
        scrollbar.reset();
        selectorList.reset();

        this.usersWidget = addRenderableOnly(new UpgradeUsersWidget(leftPos + 120, topPos + 38, this));
        usersWidget.reset();
    }

    @Override
    protected void containerTick()
    {
        if (compatibleUpgrades == null && usersWidget != null)
        {
            compatibleUpgrades = menu.getCompatibleUpgrades();
            usersWidget.reset();
        }

        if (menu.shouldUpdateScreen() && selectorList != null && scrollbar != null)
        {
            selectorList.reset();
            scrollbar.reset();
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);

        // Background sprites
        blitSlotSprite(graphics, SLOT_SPRITE, 116, 9);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick)
    {
        if (Minecraft.getInstance().hasShiftDown() && event.button() == InputConstants.MOUSE_BUTTON_LEFT && selectorList != null)
        {
            if (selectorList.onGridClicked(event.x(), event.y(), 0)) return true;
        }

        return super.mouseClicked(event, isDoubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY)
    {
        if (selectorList != null && scrollbar != null && selectorList.isMouseOver(mouseX, mouseY))
        {
            if (scrollbar.mouseScrolled(mouseX, mouseY, scrollX, scrollY)) return true;
        }

        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    public static void extractIcon(GuiGraphicsExtractor graphics, ItemLikeIcon icon, int x, int y)
    {
        if (ItemLikeIconsRenderer.render(graphics, icon, x, y) == 0)
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, MODULE_SPRITE, x, y, 16, 16);
    }

    public static void extractRankBar(GuiGraphicsExtractor graphics, Holder<Upgrade> holder, int rank, int x, int y)
    {
        float fill = LimaCoreMath.divideFloat(rank, holder.value().maxRank());
        LimaGuiUtil.verticalProgressSprite(graphics, RenderPipelines.GUI_TEXTURED, RANK_BAR_SPRITE, x, y, 2, 16, fill, -1);
    }

    public static void extractUpgradeTooltip(Consumer<Component> consumer, Holder<Upgrade> holder, int rank)
    {
        Upgrade upgrade = holder.value();

        consumer.accept(upgrade.display().title());
        consumer.accept(LTXILangKeys.UPGRADE_RANK_TOOLTIP.translateArgs(rank, upgrade.maxRank()).withStyle(LTXIChatStyles.UPGRADE_RANK_MAGENTA));
        consumer.accept(upgrade.display().description());
        upgrade.appendEffectTooltips(rank, consumer);
    }

    private static class SelectorList extends BaseScrollGridRenderable<Object2IntMap.Entry<Holder<Upgrade>>>
    {
        private final UpgradesConfigScreen parent;

        SelectorList(int x, int y, UpgradesConfigScreen parent)
        {
            super(x, y, 24, 20, 4, 3);
            this.parent = parent;
        }

        @Override
        public List<Object2IntMap.Entry<Holder<Upgrade>>> getElements()
        {
            return parent.menu.getRemoteUpgrades();
        }

        @Override
        public void renderElement(GuiGraphicsExtractor graphics, Object2IntMap.Entry<Holder<Upgrade>> element, int posX, int posY, int gridIndex, int elementIndex, int mouseX, int mouseY)
        {
            Identifier sprite = isMouseOverElement(mouseX, mouseY, posX, posY) ? SELECTOR_SPRITE_FOCUS : SELECTOR_SPRITE;
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, posX, posY, elementWidth(), elementHeight());

            // Render icon
            Holder<Upgrade> holder = element.getKey();
            extractIcon(graphics, holder.value().display().icon(), posX + 2, posY + 2);
            extractRankBar(graphics, holder, element.getIntValue(), posX + 20, posY + 2);
        }

        @Override
        public void extractElementTooltip(TooltipLineConsumer consumer, Object2IntMap.Entry<Holder<Upgrade>> element, int mouseX, int mouseY, int gridIndex, int elementIndex)
        {
            extractUpgradeTooltip(consumer::accept, element.getKey(), element.getIntValue());
            consumer.accept(LTXILangKeys.UPGRADE_REMOVE_HINT.translate().withStyle(LTXIChatStyles.OUTPUT_ORANGE));
        }

        @Override
        public void onElementClicked(Object2IntMap.Entry<Holder<Upgrade>> element, double mouseX, double mouseY, int button, int gridIndex, int elementIndex)
        {
            if (Minecraft.getInstance().hasShiftDown())
            {
                parent.sendCustomButtonData(UpgradesConfigMenu.UPGRADE_REMOVAL_BUTTON_ID, LimaRegistryUtil.getNonNullRegistryId(element.getKey()), LimaCoreNetworkSerializers.IDENTIFIER);
            }
        }
    }

    private static class UpgradeUsersWidget extends BaseGridRenderable<Holder<Upgrade>>
    {
        private final UpgradesConfigScreen parent;
        private int pages = 1;

        UpgradeUsersWidget(int x, int y, UpgradesConfigScreen parent)
        {
            super(x, y, 16, 16, 3, 2);
            this.parent = parent;
        }

        private void reset()
        {
            this.pages = LimaCollectionsUtil.splitCollectionToSegments(getElements(), 6);
        }

        @Override
        public int elementStart()
        {
            if (pages <= 1) return 0;

            int page = (int) (LimaCoreMath.calcMsInterval(7000) * pages);
            return gridSize() * Math.clamp(page, 0, pages - 1);
        }

        @Override
        public List<Holder<Upgrade>> getElements()
        {
            List<Holder<Upgrade>> list = parent.compatibleUpgrades;
            return list != null ? list : List.of();
        }

        @Override
        public void renderElement(GuiGraphicsExtractor graphics, Holder<Upgrade> element, int posX, int posY, int gridIndex, int elementIndex, int mouseX, int mouseY)
        {
            extractIcon(graphics, element.value().display().icon(), posX, posY);
        }

        @Override
        public void extractElementTooltip(TooltipLineConsumer consumer, Holder<Upgrade> element, int mouseX, int mouseY, int gridIndex, int elementIndex)
        {
            extractUpgradeTooltip(consumer::accept, element, element.value().maxRank());
        }

        @Override
        public void onElementClicked(Holder<Upgrade> element, double mouseX, double mouseY, int button, int gridIndex, int elementIndex) { }

        @Override
        public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a)
        {
            Matrix3x2fStack matrixStack = graphics.pose();

            matrixStack.pushMatrix();

            matrixStack.translate(getX(), getY() - 6);
            matrixStack.scale(0.5f, 0.5f);

            graphics.text(Minecraft.getInstance().font, LTXILangKeys.GUI_COMPATIBLE.translate(), 0, 0, parent.labelColor);

            matrixStack.popMatrix();


            super.extractRenderState(graphics, mouseX, mouseY, a);
        }

        @Override
        public boolean isDarkPanel()
        {
            return false;
        }
    }
}