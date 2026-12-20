package liedge.ltxindustries.blockentity.turret;

import it.unimi.dsi.fastutil.ints.IntList;
import liedge.limacore.LimaCommonConstants;
import liedge.limacore.blockentity.BlockContentsType;
import liedge.limacore.blockentity.LimaBlockEntityType;
import liedge.limacore.blockentity.OwnableBlockEntity;
import liedge.limacore.client.gui.TooltipLineConsumer;
import liedge.limacore.client.util.LimaCoreClientUtil;
import liedge.limacore.lib.math.LimaCoreMath;
import liedge.limacore.menu.BlockEntityMenuType;
import liedge.limacore.network.sync.NullableValueTracker;
import liedge.limacore.network.sync.SimpleValueTracker;
import liedge.limacore.network.sync.ValueTracker;
import liedge.limacore.registry.game.LimaCoreDataComponents;
import liedge.limacore.registry.game.LimaCoreNetworkSerializers;
import liedge.ltxindustries.LTXIConstants;
import liedge.ltxindustries.blockentity.base.EnergyConsumerBlockEntity;
import liedge.ltxindustries.blockentity.template.ProductionMachineBlockEntity;
import liedge.ltxindustries.entity.LTXIEntityUtil;
import liedge.ltxindustries.entity.TargetPredicate;
import liedge.ltxindustries.lib.TurretTargetTracker;
import liedge.ltxindustries.lib.upgrades.Upgrades;
import liedge.ltxindustries.registry.game.LTXISounds;
import liedge.ltxindustries.util.LTXITooltipUtil;
import liedge.ltxindustries.world.level.DynamicClipContext;
import liedge.ltxindustries.world.level.FluidCollision;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.Nullable;

import java.util.*;

public abstract class TurretBlockEntity extends ProductionMachineBlockEntity implements EnergyConsumerBlockEntity, OwnableBlockEntity
{
    // General properties
    protected final Vec3 traceStart;
    private final AABB searchArea;
    private final AABB attackArea;
    private final AABB boundingBox;

    private int energyUsage = getBaseEnergyUsage();
    private @Nullable UUID ownerUUID;
    private int serverTimer;
    private TurretState turretState = TurretState.INACTIVE;

    private final TargetPredicate defaultFilter = (level, targetEntity, _) -> this.isValidDefaultTarget(level, targetEntity);
    private TargetPredicate targetFilter = defaultFilter;
    private @Nullable EntityReference<LivingEntity> target;
    private final Queue<LivingEntity> targetQueue = new ArrayDeque<>();

    // Client properties
    private final ValueTracker<IntList> queueTracker;
    private int clientAimTicks;
    private int clientAimTicks0;
    private float turretYRot0;
    protected float turretYRot;
    private float turretXRot0;
    protected float turretXRot;
    private double targetDistance;
    private boolean lookingAtTarget;
    private @Nullable LivingEntity clientTarget;

    protected TurretBlockEntity(LimaBlockEntityType<?> type, BlockPos pos, BlockState state, double traceY, double horizontalSearchRadius, double verticalSearchRadius)
    {
        super(type, pos, state, 2, 0, 24);
        this.traceStart = new Vec3(pos.getX() + 0.5d, pos.getY() + traceY, pos.getZ() + 0.5d);
        this.searchArea = AABB.ofSize(traceStart, horizontalSearchRadius * 2d, verticalSearchRadius * 2d, horizontalSearchRadius * 2d);
        this.attackArea = searchArea.inflate(3d);
        this.boundingBox = new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 2, pos.getZ() + 1);

        this.queueTracker = SimpleValueTracker.create(LimaCoreNetworkSerializers.INT_LIST, () -> LTXIEntityUtil.flattenEntityIds(targetQueue), list ->
        {
            targetQueue.clear();

            for (int eid : list)
            {
                LivingEntity entity = LimaCoreClientUtil.getClientEntity(eid, LivingEntity.class);
                if (entity != null) targetQueue.add(entity);
            }
        });

        addDataWatcher(SimpleValueTracker.createEnum(TurretState.class, this::getTurretState, this::setTurretState).setAutomatic());
        addDataWatcher(NullableValueTracker.createClientEntity(LivingEntity.class, this::getTarget, this::setClientTarget).setAutomatic());
        addDataWatcher(queueTracker);
    }

    public Vec3 getTraceStart()
    {
        return traceStart;
    }

    public AABB getBoundingBox()
    {
        return boundingBox;
    }

    public TurretState getTurretState()
    {
        return turretState;
    }

    protected void setTurretState(TurretState turretState)
    {
        this.turretState = turretState;
        setChanged();
    }

    public @Nullable LivingEntity getTarget(ServerLevel level)
    {
        return EntityReference.getLivingEntity(target, level);
    }

    public void setTarget(@Nullable LivingEntity target)
    {
        this.target = EntityReference.of(target);
    }

    public Queue<LivingEntity> getTargetQueue()
    {
        return targetQueue;
    }

    protected boolean advanceServerTimer(int interval)
    {
        if (serverTimer >= interval)
        {
            serverTimer = 0;
            return true;
        }
        else
        {
            serverTimer++;
            return false;
        }
    }

    protected abstract int getMaxTargetsPerSearch();

    protected abstract int getSearchInterval();

    protected abstract int getChargingDuration();

    protected abstract boolean isValidDefaultTarget(ServerLevel level, Entity targetEntity);

    protected int getCooldownDuration()
    {
        return 4;
    }

    @Contract("null->false")
    protected boolean targetStillValid(@Nullable Entity entity)
    {
        return entity != null && LTXIEntityUtil.isEntityAlive(entity) && attackArea.intersects(entity.getBoundingBox());
    }

    protected void setNextTarget(ServerLevel level, TurretTargetTracker tracker)
    {
        tracker.remove(getTarget(level));
        setTarget(null);

        while (!targetQueue.isEmpty())
        {
            LivingEntity next = targetQueue.poll();
            queueTracker.setChanged(true);

            if (targetStillValid(next))
            {
                setTarget(next);
                return;
            }
            else
            {
                tracker.remove(next);
            }
        }

        setTurretState(TurretState.SEARCHING);
    }

    protected void purgeTargets(ServerLevel level, TurretTargetTracker tracker)
    {
        tracker.remove(getTarget(level));
        tracker.removeAll(targetQueue);

        setTarget(null);
        targetQueue.clear();
        queueTracker.setChanged(true);
    }

    @Override
    public void onPlacedByPlayer(Level level, Player player, ItemStack blockItem)
    {
        setOwner(player);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state)
    {
        super.preRemoveSideEffects(pos, state);
        if (level instanceof ServerLevel sl) purgeTargets(sl, TurretTargetTracker.getOrDefault(getOwner()));
    }

    @Override
    public @Nullable UUID getOwnerUUID()
    {
        return ownerUUID;
    }

    @Override
    public void setOwnerUUID(@Nullable UUID ownerUUID)
    {
        this.ownerUUID = ownerUUID;
        setChanged();
    }

    //#region Energy User implementation

    @Override
    public int getEnergyUsage()
    {
        return energyUsage;
    }

    @Override
    public void setEnergyUsage(int energyUsage)
    {
        this.energyUsage = energyUsage;
    }

    //#endregion

    //#region Upgrades User implementation

    @Override
    public void appendStatsTooltips(TooltipLineConsumer consumer)
    {
        consumer.accept(LTXITooltipUtil.makeOwnerComponent(ownerUUID));
        LTXITooltipUtil.appendEnergyUsageTooltip(consumer, getEnergyUsage());
    }

    @Override
    public void onUpgradeRefresh(LootContext context, Upgrades upgrades)
    {
        super.onUpgradeRefresh(context, upgrades);
        EnergyConsumerBlockEntity.onUpgradeRefresh(this, context, upgrades);
        this.targetFilter = TargetPredicate.create(upgrades, defaultFilter);
    }

    //#endregion

    protected abstract void turretFiringTick(ServerLevel level, BlockPos pos, BlockState state, @Nullable Player owner, TurretTargetTracker tracker);

    @Override
    protected void tickServer(ServerLevel level, BlockPos pos, BlockState state)
    {
        // Fill internal energy buffer from energy item slot
        pullEnergyFromAux();

        // Auto eject items
        tickAutoResourceOutput(100, getItems(BlockContentsType.OUTPUT), null);

        Player owner = getOwner();
        TurretTargetTracker tracker = TurretTargetTracker.getOrDefault(owner);

        switch (turretState)
        {
            case INACTIVE ->
            {
                if (advanceServerTimer(20) && hasMinimumEnergy())
                {
                    setTurretState(TurretState.SEARCHING);
                }
            }
            case SEARCHING ->
            {
                if (advanceServerTimer(getSearchInterval()))
                {
                    if (hasMinimumEnergy())
                    {
                        if (!targetQueue.isEmpty()) purgeTargets(level, tracker);

                        List<LivingEntity> foundTargets = level.getEntities(owner, searchArea, e -> e instanceof LivingEntity && LTXIEntityUtil.isValidContextTarget(e, owner, targetFilter) && !tracker.contains(e))
                                .stream()
                                .sorted(Comparator.comparingDouble(e -> e.distanceToSqr(traceStart)))
                                .filter(e -> {
                                    if (tracker.add(e))
                                    {
                                        HitResult blockTrace = level.clip(new DynamicClipContext(traceStart, e.getBoundingBox().getCenter(), e, FluidCollision.NONE, 0d, boundingBox.inflate(0.1d)));
                                        if (blockTrace.getType() != HitResult.Type.BLOCK) return true;
                                    }

                                    tracker.remove(e);
                                    return false;
                                })
                                .limit(getMaxTargetsPerSearch())
                                .map(e -> (LivingEntity) e)
                                .toList();

                        if (!foundTargets.isEmpty())
                        {
                            targetQueue.addAll(foundTargets);

                            level.playSound(null, traceStart.x, traceStart.y, traceStart.z, LTXISounds.TURRET_TARGET_FOUND, SoundSource.BLOCKS, 2f, Mth.randomBetween(level.getRandom(), 0.875f, 0.95f));
                            setTarget(targetQueue.poll());
                            queueTracker.setChanged(true);

                            int chargeTime = getChargingDuration();
                            TurretState nextState = chargeTime > 0 ? TurretState.CHARGING : TurretState.FIRING;
                            setTurretState(nextState);
                        }
                    }
                    else
                    {
                        setTurretState(TurretState.INACTIVE);
                    }
                }
            }
            case CHARGING, COOLDOWN ->
            {
                int duration = turretState == TurretState.CHARGING ? getChargingDuration() : getCooldownDuration();

                if (targetStillValid(getTarget(level)))
                {
                    if (advanceServerTimer(duration))
                    {
                        setTurretState(TurretState.FIRING);
                    }
                }
                else
                {
                    setNextTarget(level, tracker);
                }
            }
            case FIRING -> turretFiringTick(level, pos, state, owner, tracker);
        }
    }

    @Override
    public Component getMenuTitle(BlockEntityMenuType<?, ?> menuType)
    {
        return Component.translatable(menuType.getDescriptionId());
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components)
    {
        super.applyImplicitComponents(components);
        setOwnerUUID(components.get(LimaCoreDataComponents.OWNER));
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components)
    {
        super.collectImplicitComponents(components);
        components.set(LimaCoreDataComponents.OWNER, getOwnerUUID());
    }

    @Override
    public void removeComponentsFromTag(ValueOutput output)
    {
        super.removeComponentsFromTag(output);
        output.discard(LimaCommonConstants.KEY_OWNER);
    }

    @Override
    protected void loadAdditional(ValueInput input)
    {
        super.loadAdditional(input);
        loadOwnerID(input);
        this.turretState = input.read("turret_state", TurretState.CODEC).orElse(TurretState.SEARCHING);
        this.target = EntityReference.read(input, LTXIConstants.KEY_TARGET);
    }

    @Override
    protected void saveAdditional(ValueOutput output)
    {
        super.saveAdditional(output);
        saveOwnerID(output);
        output.store("turret_state", TurretState.CODEC, turretState);
        EntityReference.store(target, output, LTXIConstants.KEY_TARGET);
    }

    //#region Client functions

    @Override
    protected void tickClient(Level level, BlockPos pos, BlockState state)
    {
        // Set old rotations
        turretYRot0 = turretYRot;
        turretXRot0 = turretXRot;

        // Point towards active target
        if (targetStillValid(clientTarget))
        {
            Vec3 dir = clientTarget.getBoundingBox().getCenter().subtract(traceStart);
            targetDistance = dir.length();

            float nextYRot = 180f - LimaCoreMath.getYRot(dir);
            float nextXRot = -LimaCoreMath.getXRot(dir);

            turretYRot = Mth.approachDegrees(turretYRot, nextYRot, 20f);
            turretXRot = Mth.approachDegrees(turretXRot, nextXRot, 10f);

            lookingAtTarget = Mth.degreesDifferenceAbs(turretYRot0, turretYRot) <= 10f;

            clientAimTicks0 = clientAimTicks;
            clientAimTicks++;
        }
        else // Idle animation
        {
            setClientTarget(null);
            targetDistance = 0d;
            lookingAtTarget = false;

            if (targetQueue.isEmpty())
            {
                clientAimTicks0 = 0;
                clientAimTicks = 0;
            }

            if (turretState != TurretState.INACTIVE)
            {
                turretXRot = Mth.approachDegrees(turretXRot, 0, 5f);
                turretYRot = (turretYRot + 2) % 360;
            }
            else
            {
                turretXRot = Mth.approachDegrees(turretXRot, -30, 10f);
                turretYRot = Mth.approachDegrees(turretYRot, -getFacing().toYRot(), 15f);
            }
        }
    }

    public @Nullable LivingEntity getClientTarget()
    {
        return clientTarget;
    }

    private void setClientTarget(@Nullable LivingEntity target)
    {
        if (target != null && LTXIEntityUtil.isEntityAlive(target))
            this.clientTarget = target;
        else
            this.clientTarget = null;
    }

    public double getTargetDistance()
    {
        return targetDistance;
    }

    public boolean isLookingAtTarget()
    {
        return lookingAtTarget;
    }

    public float lerpYRot(float partialTick)
    {
        return Mth.rotLerp(partialTick, turretYRot0, turretYRot);
    }

    public float lerpXRot(float partialTick)
    {
        return Mth.rotLerp(partialTick, turretXRot0, turretXRot);
    }

    public float lerpAimTicks(float partialTick, float maxTicks)
    {
        return Math.min(Mth.lerp(partialTick, clientAimTicks0, clientAimTicks) / maxTicks, 1f);
    }

    //#endregion
}