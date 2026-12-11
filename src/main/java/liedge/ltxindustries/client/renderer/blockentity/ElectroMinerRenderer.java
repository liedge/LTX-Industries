package liedge.ltxindustries.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import liedge.ltxindustries.LTXIConstants;
import liedge.ltxindustries.blockentity.ElectroMinerBlockEntity;
import liedge.ltxindustries.client.LTXIRenderer;
import liedge.ltxindustries.client.model.custom.EnergyBoltData;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class ElectroMinerRenderer extends MachineBaseRenderer<ElectroMinerBlockEntity, ElectroMinerRenderer.State>
{
    public ElectroMinerRenderer(BlockEntityRendererProvider.Context context)
    {
        super(context);
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    protected void extractAdditional(ElectroMinerBlockEntity blockEntity, State state, float partialTick)
    {
        if (!blockEntity.bolts.isEmpty())
        {
            state.bolts = List.copyOf(blockEntity.bolts);
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector nodeCollector, CameraRenderState camera)
    {
        if (!state.bolts.isEmpty())
        {
            poseStack.pushPose();

            nodeCollector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, buffer) ->
            {
                for (EnergyBoltData data : state.bolts)
                {
                    LTXIRenderer.submitEnergyBolt(pose, buffer, data, LTXIConstants.ELECTRIC_GREEN, 0.85f);
                }
            });

            poseStack.popPose();
        }
    }

    @Override
    public AABB getRenderBoundingBox(ElectroMinerBlockEntity blockEntity)
    {
        BlockPos pos = blockEntity.getBlockPos();
        return new AABB(pos.getX(), pos.getY() - 1, pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1);
    }

    public static final class State extends MachineRenderState
    {
        List<EnergyBoltData> bolts = List.of();
    }
}