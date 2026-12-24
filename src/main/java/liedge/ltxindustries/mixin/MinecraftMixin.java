package liedge.ltxindustries.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import liedge.ltxindustries.client.LTXIKeyMappings;
import liedge.ltxindustries.item.weapon.WeaponItem;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin
{
    @Unique
    private int ltxi$aimDelay;

    // Only redirect use-key state while a weapon is being aimed, not while using other items.
    @WrapOperation(method = "handleKeybinds", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;isDown()Z"))
    private boolean retainWeaponAim(KeyMapping mapping, Operation<Boolean> original)
    {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (mapping == minecraft.options.keyUse && !LTXIKeyMappings.AIM_KEY.isUnbound()
                && player != null && player.isUsingItem() && player.getUsedItemHand() == InteractionHand.MAIN_HAND
                && player.getUseItem().getItem() instanceof WeaponItem)
        {
            return LTXIKeyMappings.AIM_KEY.isDown();
        }

        return original.call(mapping);
    }

    // Leave vanilla block/entity interactions and offhand item use alone.
    @WrapOperation(method = "startUseItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;useItem(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;"))
    private InteractionResult skipVanillaWeaponAim(MultiPlayerGameMode gameMode, Player player, InteractionHand hand, Operation<InteractionResult> original)
    {
        if (!LTXIKeyMappings.AIM_KEY.isUnbound() && hand == InteractionHand.MAIN_HAND
                && player.getMainHandItem().getItem() instanceof WeaponItem)
        {
            return InteractionResult.PASS;
        }

        return original.call(gameMode, player, hand);
    }

    // Use the normal client/server item-use path directly, without interacting with the looked-at block or entity.
    @Inject(method = "handleKeybinds", at = @At("TAIL"))
    private void handleWeaponAim(CallbackInfo ci)
    {
        if (ltxi$aimDelay > 0) ltxi$aimDelay--;
        while (LTXIKeyMappings.AIM_KEY.consumeClick()) {}
        if (LTXIKeyMappings.AIM_KEY.isUnbound() || !LTXIKeyMappings.AIM_KEY.isDown() || ltxi$aimDelay > 0) return;

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        MultiPlayerGameMode gameMode = minecraft.gameMode;
        if (player == null || gameMode == null || minecraft.screen != null || player.isSpectator()
                || player.isUsingItem() || player.isHandsBusy() || gameMode.isDestroying()) return;

        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() instanceof WeaponItem && stack.isItemEnabled(player.level().enabledFeatures()))
        {
            ltxi$aimDelay = 4;
            gameMode.useItem(player, InteractionHand.MAIN_HAND);
        }
    }

    @WrapWithCondition(method = "startUseItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;itemUsed(Lnet/minecraft/world/InteractionHand;)V", ordinal = 1))
    private boolean interceptStartUseItemForWeapons(ItemInHandRenderer instance, InteractionHand hand, @Local(ordinal = 0) ItemStack stack)
    {
        return !(stack.getItem() instanceof WeaponItem);
    }
}