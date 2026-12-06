package liedge.ltxindustries.item;

import liedge.limacore.client.gui.TooltipLineConsumer;
import liedge.limacore.registry.game.LimaCoreDataComponents;
import liedge.ltxindustries.util.LTXITooltipUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

public class MachineBlockItem extends BlockItem implements TooltipShiftHintItem
{
    private final boolean showOwner;

    public MachineBlockItem(Block block, Properties properties, boolean showOwner)
    {
        super(block, properties);
        this.showOwner = showOwner;
    }

    @Override
    public void appendTooltipHintComponents(@Nullable Level level, ItemStack stack, TooltipLineConsumer consumer)
    {
        LTXITooltipUtil.appendEnergyOnlyTooltip(consumer, stack.getOrDefault(LimaCoreDataComponents.ENERGY, 0));

        if (showOwner) consumer.accept(LTXITooltipUtil.makeOwnerComponent(stack.get(LimaCoreDataComponents.OWNER)).withStyle(ChatFormatting.GRAY));
    }
}