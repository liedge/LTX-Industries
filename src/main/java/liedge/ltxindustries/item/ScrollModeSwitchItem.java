package liedge.ltxindustries.item;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public interface ScrollModeSwitchItem extends ItemLike
{
    void switchItemMode(Player player, ItemStack stack, boolean forward);

    int getSwitchCooldown();
}