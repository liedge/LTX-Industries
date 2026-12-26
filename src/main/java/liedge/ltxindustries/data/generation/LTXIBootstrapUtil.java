package liedge.ltxindustries.data.generation;

import liedge.ltxindustries.client.LTXILangKeys;
import liedge.ltxindustries.lib.icon.ItemIcon;
import liedge.ltxindustries.lib.icon.ItemLikeIcon;
import liedge.ltxindustries.lib.icon.SpriteIcon;
import liedge.ltxindustries.lib.upgrades.tooltip.*;
import liedge.ltxindustries.lib.upgrades.value.ContextlessValue;
import net.minecraft.network.chat.Style;
import net.minecraft.world.level.ItemLike;

import static liedge.ltxindustries.LTXIConstants.REM_BLUE;

public final class LTXIBootstrapUtil
{
    private LTXIBootstrapUtil() {}

    // Helper UpgradeIcon factories
    public static ItemLikeIcon bottomRightOverlay(String sprite, int width, int height, int tint)
    {
        int xo = 16 - width - 1;
        int yo = 16 - height - 1;
        return SpriteIcon.create(sprite, width, height, xo, yo, tint);
    }

    public static ItemLikeIcon defaultModuleIcon(ItemLike item)
    {
        return ItemIcon.of(item).add(defaultRing());
    }

    public static ItemLikeIcon ring(int tint)
    {
        return bottomRightOverlay("ring", 7, 7, tint);
    }

    public static ItemLikeIcon defaultRing()
    {
        return ring(0x0ea5eb);
    }

    public static ItemLikeIcon squareBracketFrame(int tint)
    {
        return bottomRightOverlay("square_bracket_frame", 8, 8, tint);
    }

    public static ItemLikeIcon plusOverlay(int tint)
    {
        return bottomRightOverlay("plus", 9, 9, tint);
    }

    public static ItemLikeIcon rightArrow(int tint)
    {
        return bottomRightOverlay("right_arrow", 9, 9, tint);
    }

    public static ItemLikeIcon upArrow(int tint)
    {
        return bottomRightOverlay("up_arrow", 9, 9, tint);
    }

    public static ItemLikeIcon zigzagRightArrow(int tint)
    {
        return bottomRightOverlay("zigzag_right_arrow", 10, 7, tint);
    }

    public static ItemLikeIcon luckOverlay(ItemLike item)
    {
        return ItemIcon.of(item).add(bottomRightOverlay("luck_overlay", 7, 7, -1));
    }

    public static ItemLikeIcon redXOverlay(ItemLikeIcon bg)
    {
        return bg.add(bottomRightOverlay("red_x_overlay", 9, 9, -1));
    }

    // Upgrade tooltips
    public static UpgradeComponentLike energyCapacityTooltip(ContextlessValue value, ValueFormat format, ValueSentiment sentiment)
    {
        return TranslatableTooltip.create(LTXILangKeys.ENERGY_CAPACITY_UPGRADE, Style.EMPTY.withColor(REM_BLUE), ValueComponent.of(value, format, sentiment));
    }

    public static UpgradeComponentLike energyTransferTooltip(ContextlessValue value, ValueFormat format, ValueSentiment sentiment)
    {
        return TranslatableTooltip.create(LTXILangKeys.ENERGY_TRANSFER_UPGRADE, Style.EMPTY.withColor(REM_BLUE), ValueComponent.of(value, format, sentiment));
    }

    public static UpgradeComponentLike energyUsageTooltip(ContextlessValue value, ValueFormat format, ValueSentiment sentiment)
    {
        return TranslatableTooltip.create(LTXILangKeys.ENERGY_USAGE_UPGRADE, Style.EMPTY.withColor(REM_BLUE), ValueComponent.of(value, format, sentiment));
    }

    public static UpgradeComponentLike energyGenerationTooltip(ContextlessValue value, ValueFormat format, ValueSentiment sentiment)
    {
        return TranslatableTooltip.create(LTXILangKeys.ENERGY_GENERATION_UPGRADE, Style.EMPTY.withColor(REM_BLUE), ValueComponent.of(value, format, sentiment));
    }

    public static UpgradeComponentLike fluidCapacityTooltip(ContextlessValue value, ValueFormat format, ValueSentiment sentiment)
    {
        return TranslatableTooltip.create(LTXILangKeys.FLUID_CAPACITY_UPGRADE, ValueComponent.of(value, format, sentiment));
    }

    public static UpgradeComponentLike machineSpeedTooltip(ContextlessValue value, ValueFormat format, ValueSentiment sentiment)
    {
        return TranslatableTooltip.create(LTXILangKeys.MACHINE_SPEED_UPGRADE, ValueComponent.of(value, format, sentiment));
    }

    public static UpgradeComponentLike parallelOpsTooltip(ContextlessValue value, ValueFormat format, ValueSentiment sentiment)
    {
        return TranslatableTooltip.create(LTXILangKeys.PARALLEL_OPERATIONS_UPGRADE, ValueComponent.of(value, format, sentiment));
    }

    public static UpgradeComponentLike energyActionsTooltip(ContextlessValue value)
    {
        return TranslatableTooltip.create(LTXILangKeys.ENERGY_ACTIONS_TOOLTIP, Style.EMPTY.withColor(REM_BLUE), ValueComponent.of(value, ValueFormat.FLAT_NUMBER, ValueSentiment.NEGATIVE));
    }
}