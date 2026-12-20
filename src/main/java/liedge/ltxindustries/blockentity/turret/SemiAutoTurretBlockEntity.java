package liedge.ltxindustries.blockentity.turret;

import liedge.limacore.blockentity.LimaBlockEntityType;
import liedge.ltxindustries.lib.TurretTargetTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public abstract class SemiAutoTurretBlockEntity extends TurretBlockEntity
{
    protected SemiAutoTurretBlockEntity(LimaBlockEntityType<?> type, BlockPos pos, BlockState state, double traceY, double horizontalSearchRadius, double verticalSearchRadius)
    {
        super(type, pos, state, traceY, horizontalSearchRadius, verticalSearchRadius);
    }

    protected abstract void attackTarget(ServerLevel level, BlockPos pos, BlockState state, @Nullable Player owner, LivingEntity target);

    @Override
    protected void turretFiringTick(ServerLevel level, BlockPos pos, BlockState state, @Nullable Player owner, TurretTargetTracker tracker)
    {
        LivingEntity currentTarget = getTarget(level);
        if (targetStillValid(currentTarget))
        {
            if (consumeUsageEnergy())
            {
                attackTarget(level, pos, state, owner, currentTarget);
                setTurretState(TurretState.COOLDOWN);
                setNextTarget(level, tracker);
            }
            else
            {
                purgeTargets(level, tracker);
                setTurretState(TurretState.INACTIVE);
            }
        }
        else
        {
            setNextTarget(level, tracker);
        }
    }
}