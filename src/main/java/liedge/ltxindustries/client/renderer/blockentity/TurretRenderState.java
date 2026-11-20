package liedge.ltxindustries.client.renderer.blockentity;

import liedge.ltxindustries.client.model.custom.EnergyBoltData;
import liedge.ltxindustries.client.renderer.LockOnRenderData;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.util.List;

public final class TurretRenderState extends BlockEntityRenderState
{
    float xRot;
    float yRot;
    boolean lookingAtTarget;
    double targetDistance;

    List<LockOnRenderData> rocketTargets = List.of();
    int railgunBeamColor = -1;

    @Nullable EnergyBoltData primaryBolt;
    @Nullable Vector3fc chainOffset;
    List<EnergyBoltData> secondaryBolts = List.of();
}