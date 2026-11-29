package liedge.ltxindustries.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import liedge.limacore.lib.math.LimaCoreMath;
import liedge.limacore.util.LimaEntityUtil;
import liedge.ltxindustries.LTXIConstants;
import liedge.ltxindustries.client.LTXIRenderer;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3fc;

public record LockOnRenderData(Vector3fc pos, float xRot, float yRot, float size, float progress) implements SubmitNodeCollector.CustomGeometryRenderer
{
    public static LockOnRenderData of(Entity entity, double originX, double originY, double originZ, Camera camera, float progress, float partialTick)
    {
        Vector3fc pos = LTXIRenderer.lerpEntityCenter(entity, originX, originY, originZ, partialTick);
        float size = (float) LimaEntityUtil.getLargestBBDimension(entity);
        float xRot = camera.xRot();
        float yRot = -camera.yRot();

        return new LockOnRenderData(pos, xRot, yRot, size, progress);
    }

    public static LockOnRenderData of(Entity entity, Camera camera, float progress, float partialTick)
    {
        Vec3 pos = camera.position();
        return of(entity, pos.x, pos.y, pos.z, camera, progress, partialTick);
    }

    @Override
    public void render(PoseStack.Pose pose, VertexConsumer consumer)
    {
        pose.translate(pos.x(), pos.y(), pos.z());

        Quaternionf q = new Quaternionf().rotationYXZ(LimaCoreMath.toRad(yRot), LimaCoreMath.toRad(xRot - 180f), -Mth.HALF_PI);
        pose.rotate(q);

        pose.scale(size, size, size);

        float progress = Math.clamp(this.progress, 0f, 1f);
        int color = progress >= 1 ? LTXIConstants.LIME_GREEN : LTXIConstants.HOSTILE_ORANGE;
        float spin = (Util.getMillis() % 4000L) / 4000f * 360f;

        float arcEnd = progress * 360f;
        int segments = Math.max(4, (int) arcEnd / 10);
        LTXIRenderer.submitArcRing(pose, consumer, 0.875f, 0.0625f, 0f, arcEnd, segments, color);

        LTXIRenderer.submitSplitArcsRing(pose, consumer, spin, 9, 26f, 0.0625f, 0.984375f, 4, 0xff000000);
        LTXIRenderer.submitSplitArcsRing(pose, consumer, spin, 9, 25f, 0.03125f, 1, 4, color);

        LTXIRenderer.submitSplitArcsRing(pose, consumer, 0, 3, 48f, 0.0625f, 0.296875f, 4, 0xff000000);
        LTXIRenderer.submitSplitArcsRing(pose, consumer, 0, 3, 45f, 0.03125f, 0.3125f, 4, color);
    }
}