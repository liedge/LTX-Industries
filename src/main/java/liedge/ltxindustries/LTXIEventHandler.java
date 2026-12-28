package liedge.ltxindustries;

import liedge.limacore.event.DamageAttributeModifiersEvent;
import liedge.limacore.util.LimaLootUtil;
import liedge.ltxindustries.entity.LTXIEntityUtil;
import liedge.ltxindustries.entity.damage.LTXIDamageSource;
import liedge.ltxindustries.item.UpgradableEquipmentItem;
import liedge.ltxindustries.lib.shield.EntityBubbleShield;
import liedge.ltxindustries.lib.upgrades.DropsCapture;
import liedge.ltxindustries.lib.upgrades.UpgradeContexts;
import liedge.ltxindustries.lib.upgrades.Upgrades;
import liedge.ltxindustries.lib.upgrades.effect.EffectTarget;
import liedge.ltxindustries.lib.weapons.LTXIExtendedInput;
import liedge.ltxindustries.registry.game.LTXIAttachmentTypes;
import liedge.ltxindustries.registry.game.LTXIMobEffects;
import liedge.ltxindustries.registry.game.LTXIRecipeTypes;
import liedge.ltxindustries.registry.game.LTXIUpgradeEffectComponents;
import liedge.ltxindustries.util.LTXIUpgradeUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.VanillaGameEvent;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerSpawnPhantomsEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.apache.commons.lang3.mutable.MutableFloat;

import java.util.List;

@EventBusSubscriber(modid = LTXIndustries.MODID)
public final class LTXIEventHandler
{
    private LTXIEventHandler() {}

    @SubscribeEvent
    public static void onDataPackSync(final OnDatapackSyncEvent event)
    {
        event.sendRecipes(LTXIRecipeTypes.getTypes());
    }

    @SubscribeEvent
    public static void onVanillaGameEvent(final VanillaGameEvent event)
    {
        // Players only
        if (event.getCause() instanceof Player player)
        {
            boolean cancel = LTXIUpgradeUtil.iterateEquipmentSlots(player, LTXIUpgradeUtil.HUMAN_ARMOR_HANDS, (upgrades, equipmentInUse) ->
                    upgrades.anyMatch(LTXIUpgradeEffectComponents.SUPPRESS_VIBRATIONS, (effect, _) -> effect.test(event.getVanillaEvent(), equipmentInUse)));

            if (cancel) event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onEquipmentChanged(final LivingEquipmentChangeEvent event)
    {
        if (event.getEntity().level() instanceof ServerLevel level)
        {
            ItemStack oldStack = event.getFrom();
            ItemStack newStack = event.getTo();
            EquipmentSlot slot = event.getSlot();

            if (newStack.getItem() instanceof UpgradableEquipmentItem newItem && newItem.isInCorrectSlot(slot))
            {
                Upgrades newUpgrades = newItem.getUpgrades(newStack);

                boolean refresh = !(oldStack.getItem() instanceof UpgradableEquipmentItem oldItem)
                        || oldItem != newItem
                        || oldItem.getUpgrades(oldStack).hashCode() != newUpgrades.hashCode();

                if (refresh)
                {
                    newItem.onUpgradeRefresh(LimaLootUtil.emptyLootContext(level), newStack, newUpgrades);
                }
            }
        }
    }

    @SubscribeEvent
    private static void onPlayerPreTick(final PlayerTickEvent.Pre event)
    {
        Player player = event.getEntity();

        // Extended input tick
        LTXIExtendedInput.of(player).tick(player);

        // Shield & equipment tick
        if (player.level() instanceof ServerLevel level)
        {
            player.getData(LTXIAttachmentTypes.PLAYER_SHIELD).tick(player);

            LootContext tickContext = UpgradeContexts.entityContext(level, player);
            LTXIUpgradeUtil.runOnEquipmentSlots(player, EquipmentSlot.values(), (upgrades, equipmentInUse) ->
                    upgrades.tickEquipment(level, tickContext, player, equipmentInUse));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockDrops(final BlockDropsEvent event)
    {
        // Only for players and qualifying upgradable equipment
        if (event.getBreaker() instanceof Player player && event.getTool().getItem() instanceof UpgradableEquipmentItem equipmentItem)
        {
            Upgrades upgrades = equipmentItem.getUpgrades(event.getTool());
            DropsCapture capture = DropsCapture.blockDropsToPlayer(player, upgrades);
            if (capture != null)
            {
                capture.run(event.getDrops());
                int xp = event.getDroppedExperience();
                event.setDroppedExperience(0);
                player.giveExperiencePoints(xp);
            }
        }
    }

    @SubscribeEvent
    private static void checkEffectApplicable(final MobEffectEvent.Applicable event)
    {
        MobEffectInstance effectInstance = event.getEffectInstance();
        LivingEntity targetEntity = event.getEntity();
        boolean beneficialEffect = effectInstance.getEffect().value().isBeneficial();

        // Stop self-application of beneficial effects under Gloom effect
        if (beneficialEffect && targetEntity.hasEffect(LTXIMobEffects.GLOOM))
        {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }

        // Stop outgoing effects of 'attackers' with Gloom effect
        if (event.getEffectSource() instanceof LivingEntity attacker && attacker.hasEffect(LTXIMobEffects.GLOOM))
        {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }

        // Block effects with armor and bubble shield
        if (event.getApplicationResult() && !beneficialEffect && targetEntity.level() instanceof ServerLevel level)
        {
            // Armor immunity block
            boolean blockEffect = LTXIUpgradeUtil.iterateEquipmentSlots(targetEntity, LTXIUpgradeUtil.ARMOR_SLOTS, (upgrades, equipmentInUse) ->
                    upgrades.anyMatch(LTXIUpgradeEffectComponents.MOB_EFFECT_IMMUNITY, (effect, upgradeRank) -> effect.blockEffect(effectInstance, upgradeRank, equipmentInUse)));
            if (blockEffect)
            {
                event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
                return;
            }

            // Bubble shield block
            EntityBubbleShield shield = targetEntity.getCapability(LTXICapabilities.ENTITY_BUBBLE_SHIELD);
            if (shield != null && shield.blockMobEffect(targetEntity, level, effectInstance))
            {
                event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
            }
        }
    }

    private static void checkAndCancelGloomTeleport(final EntityTeleportEvent event)
    {
        Entity entity = event.getEntity();
        if (entity instanceof LivingEntity livingEntity && livingEntity.hasEffect(LTXIMobEffects.GLOOM)) event.setCanceled(true);
    }

    @SubscribeEvent
    private static void onEnderEntityTeleport(final EntityTeleportEvent.EnderEntity event)
    {
        checkAndCancelGloomTeleport(event);
    }

    @SubscribeEvent
    private static void onEnderPearlTeleport(final EntityTeleportEvent.EnderPearl event)
    {
        checkAndCancelGloomTeleport(event);
    }

    @SubscribeEvent
    public static void onLivingFall(final LivingFallEvent event)
    {
        LivingEntity entity = event.getEntity();
        if (!entity.level().isClientSide())
        {
            boolean cancelFall = LTXIUpgradeUtil.iterateEquipmentSlot(entity, EquipmentSlot.FEET, (upgrades, equipmentInUse) ->
                    upgrades.anySpecialMatch(LTXIUpgradeEffectComponents.CANCEL_FALLS, (effect, upgradeRank) -> effect.apply(upgradeRank, equipmentInUse, entity, event.getDistance())));
            if (cancelFall) event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPlayerAttackEntity(final AttackEntityEvent event)
    {
        Player player = event.getEntity();
        if (!player.level().isClientSide())
        {
            ItemStack stack = player.getMainHandItem();
            if (stack.getItem() instanceof UpgradableEquipmentItem equipmentItem)
            {
                if (!LTXIEntityUtil.isValidContextTarget(event.getTarget(), player, equipmentItem.getUpgrades(stack)))
                {
                    event.setCanceled(true);
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    private static void onLivingExperienceDrops(final LivingExperienceDropEvent event)
    {
        Player player = event.getAttackingPlayer();
        if (player == null) return;

        boolean captureXP = LTXIUpgradeUtil.iterateEquipmentSlots(player, EquipmentSlot.values(), (upgrades, _) -> upgrades.upgradeEffectTypePresent(LTXIUpgradeEffectComponents.CAPTURE_MOB_EXPERIENCE));
        if (captureXP)
        {
            player.giveExperiencePoints(event.getDroppedExperience());
            event.setDroppedExperience(0);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDrops(final LivingDropsEvent event)
    {
        DamageSource damageSource = event.getSource();
        DropsCapture dropsCapture = null;

        // First attempt to get from upgradable damage source. Most likely case
        if (damageSource instanceof LTXIDamageSource upgradableSource)
        {
            dropsCapture = upgradableSource.getDropsCapture();
        }
        // Otherwise make drops redirect (if possible) from a melee attacks
        else if (damageSource.getDirectEntity() instanceof Player player && player.getWeaponItem().getItem() instanceof UpgradableEquipmentItem equipmentItem && damageSource.is(DamageTypeTags.IS_PLAYER_ATTACK))
        {
            Upgrades upgrades = equipmentItem.getUpgrades(player.getWeaponItem());
            dropsCapture = DropsCapture.mobDropsToPlayer(player, upgrades);
        }

        // Perform redirection if one was found
        if (dropsCapture != null) dropsCapture.run(event.getDrops());
    }

    @SubscribeEvent
    public static void onInvulnerabilityCheck(final EntityInvulnerabilityCheckEvent event)
    {
        if (event.getOriginalInvulnerability() ||
        !(event.getEntity() instanceof LivingEntity entity) ||
        !(entity.level() instanceof ServerLevel level)) return;

        LootContext context = LimaLootUtil.entityLootContext(level, entity, event.getSource());
        for (EquipmentSlot slot : LTXIUpgradeUtil.ARMOR_SLOTS)
        {
            Upgrades upgrades = UpgradableEquipmentItem.getUpgradesFrom(entity.getItemBySlot(slot));
            boolean match = upgrades.anyMatch(LTXIUpgradeEffectComponents.DAMAGE_IMMUNITY, (effect, _) -> effect.test(context));
            if (match)
            {
                event.setInvulnerable(true);
                return;
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingIncomingDamageHighest(final LivingIncomingDamageEvent event)
    {
        LivingEntity hurtEntity = event.getEntity();
        if (!hurtEntity.level().isClientSide())
        {
            LTXIUpgradeUtil.iterateDamageUpgrades(event.getSource(), (level, upgrades, equipmentInUse) ->
            {
                LootContext context = UpgradeContexts.damageContext(level, hurtEntity, event.getSource(), event.getAmount());
                upgrades.applyDamageEntityEffects(LTXIUpgradeEffectComponents.PRE_ATTACK, level, context, EffectTarget.ATTACKER, equipmentInUse);
                upgrades.applyReductionBreaches(context, event);
            });
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingIncomingDamageLowest(final LivingIncomingDamageEvent event)
    {
        LivingEntity hurtEntity = event.getEntity();
        if (!(hurtEntity.level() instanceof ServerLevel level)) return;

        EntityBubbleShield shield = hurtEntity.getCapability(LTXICapabilities.ENTITY_BUBBLE_SHIELD);
        if (shield != null && shield.getShieldHealth(hurtEntity) > 0f)
        {
            float newDamage = shield.blockDamage(hurtEntity, level, event.getSource(), event.getAmount());
            if (newDamage <= 0f) event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPreLivingDamage(final LivingDamageEvent.Pre event)
    {
        LivingEntity hurtEntity = event.getEntity();
        float eventDamage = event.getNewDamage();

        if (hurtEntity.level() instanceof ServerLevel level && eventDamage > 0f)
        {
            if (!Float.isFinite(eventDamage)) eventDamage = Float.MAX_VALUE;

            LootContext context = UpgradeContexts.damageContext(level, hurtEntity, event.getSource(), eventDamage);
            MutableFloat reduction = new MutableFloat();

            LTXIUpgradeUtil.runOnEquipmentSlots(hurtEntity, LTXIUpgradeUtil.ARMOR_SLOTS, (upgrades, equipmentInUse) ->
            {
                upgrades.applyDamageEntityEffects(LTXIUpgradeEffectComponents.PRE_ATTACK, level, context, EffectTarget.VICTIM, equipmentInUse);
                if (reduction.floatValue() < 1f) reduction.add(upgrades.applyDamageReduction(context, equipmentInUse));
            });

            float reductionMul = Math.clamp(reduction.floatValue(), 0f, 1f);
            if (reductionMul > 0)
            {
                event.setNewDamage(eventDamage * (1f - reductionMul));
            }
        }
    }

    @SubscribeEvent
    public static void onDamageAttributesAndTags(final DamageAttributeModifiersEvent event)
    {
        LTXIUpgradeUtil.iterateDamageUpgrades(event.getDamageSource(), (_, upgrades, _) ->
        {
            List<TagKey<DamageType>> extraTags = upgrades.listEffectStream(LTXIUpgradeEffectComponents.EXTRA_DAMAGE_TAGS).toList();
            if (!extraTags.isEmpty()) event.getDamageSource().limaCore$addExtraTags(extraTags);

            upgrades.forEachEffect(LTXIUpgradeEffectComponents.ADD_DAMAGE_ATTRIBUTES, (effect, rank) -> event.addAttributeModifier(effect.attribute(), effect.createModifier(rank)));
        });
    }

    @SubscribeEvent
    public static void onLivingDeath(final LivingDeathEvent event)
    {
        LTXIUpgradeUtil.iterateDamageUpgrades(event.getSource(), (level, upgrades, equipmentInUse) ->
        {
            LootContext context = LimaLootUtil.entityLootContext(level, event.getEntity(), event.getSource());
            upgrades.applyDamageEntityEffects(LTXIUpgradeEffectComponents.ENTITY_KILLED, level, context, EffectTarget.ATTACKER, equipmentInUse);
        });
    }

    @SubscribeEvent
    private static void onPhantomSpawn(final PlayerSpawnPhantomsEvent event)
    {
        Player player = event.getEntity();
        if (player.level() instanceof ServerLevel level)
        {
            LootContext context = UpgradeContexts.entityContext(level, player);

            boolean cancel = LTXIUpgradeUtil.iterateEquipmentSlots(player, LTXIUpgradeUtil.ARMOR_SLOTS, (upgrades, _) ->
                    upgrades.anyMatch(LTXIUpgradeEffectComponents.BLOCK_PHANTOM_SPAWNS, (effect, _) -> effect.test(context)));

            if (cancel) event.setResult(PlayerSpawnPhantomsEvent.Result.DENY);
        }
    }
}