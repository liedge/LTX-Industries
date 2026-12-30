package liedge.ltxindustries.lib.weapons;

import liedge.limacore.lib.TickTimer;
import liedge.limacore.util.LimaCoreObjects;
import liedge.limacore.util.LimaEntityUtil;
import liedge.ltxindustries.item.weapon.WeaponItem;
import liedge.ltxindustries.network.packet.ClientboundFocusTargetPacket;
import liedge.ltxindustries.network.packet.ClientboundReloadPacket;
import liedge.ltxindustries.network.packet.ClientboundTriggerTimerPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jspecify.annotations.Nullable;

public final class ServerExtendedInput extends LTXIExtendedInput
{
    private boolean reloadFlag;

    public ServerExtendedInput()
    {
        getReloadTimer().withStopCallback(success -> reloadFlag = success);
    }

    @Override
    public void startReload(Player player, ItemStack stack, WeaponItem weaponItem)
    {
        if (canReloadWeapon(stack, player, weaponItem))
        {
            int duration = weaponItem.getReloadSpeed(stack);
            if (isInfiniteAmmo(stack, player, weaponItem) || duration <= 0)
            {
                weaponItem.setAmmoLoadedMax(stack);
            }
            else
            {
                getReloadTimer().startTimer(duration);
                ServerPlayer sender = LimaCoreObjects.cast(ServerPlayer.class, player);
                sender.connection.send(new ClientboundReloadPacket(getSelectedSlot(), duration));
            }
        }
    }

    @Override
    protected void onTriggerTimerStart(Player player, WeaponItem weaponItem, int duration)
    {
        if (duration > 1)
        {
            LimaCoreObjects.cast(ServerPlayer.class, player).connection.send(new ClientboundTriggerTimerPacket(weaponItem, duration));
        }
    }

    @Override
    protected void onTriggerTimerEnd(Player player, WeaponItem weaponItem)
    {
        LimaCoreObjects.cast(ServerPlayer.class, player).connection.send(new ClientboundTriggerTimerPacket(weaponItem, 0));
    }

    @Override
    public void setFocusedTarget(Player player, @Nullable LivingEntity focusedTarget)
    {
        super.setFocusedTarget(player, focusedTarget);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new ClientboundFocusTargetPacket(player.getId(), LimaEntityUtil.getEntityId(focusedTarget)));
    }

    @Override
    public void shootWeapon(ItemStack heldItem, Player player, WeaponItem weaponItem)
    {
        super.shootWeapon(heldItem, player, weaponItem);

        if (!isInfiniteAmmo(heldItem, player, weaponItem))
        {
            int ammo = weaponItem.getAmmoLoaded(heldItem);
            weaponItem.setAmmoLoaded(heldItem, ammo - 1);
        }
    }

    @Override
    protected void tickTrigger(Player player)
    {
        int selectedSlot = getSelectedSlot();
        ItemStack selectedItem = player.getInventory().getItem(selectedSlot);
        WeaponItem weaponItem = LimaCoreObjects.tryCast(WeaponItem.class, selectedItem.getItem());
        updateTriggerState(player, selectedItem, weaponItem);

        if (getReloadTimer().getTimerState() == TickTimer.State.STOPPED && reloadFlag)
        {
            if (weaponItem != null && weaponItem.getReloadSource(selectedItem).performReload(selectedItem, player, weaponItem))
            {
                weaponItem.setAmmoLoadedMax(selectedItem);
            }

            reloadFlag = false;
        }
    }
}