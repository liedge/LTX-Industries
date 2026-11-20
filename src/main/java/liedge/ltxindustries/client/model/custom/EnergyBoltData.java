package liedge.ltxindustries.client.model.custom;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import liedge.limacore.lib.math.LimaCoreMath;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.List;

public final class EnergyBoltData
{
    private static final double MIN_LENGTH = 0.0625d;
    public static final double MAX_LENGTH = 64d;

    private final List<Vector3fc[]> segments;

    private EnergyBoltData(List<Vector3fc[]> segments)
    {
        this.segments = segments;
    }

    public List<Vector3fc[]> getSegments()
    {
        return segments;
    }

    // Factories

    public static EnergyBoltData create(double x, double y, double z, float xRot, float yRot, double length, float thickness, float amplitude, RandomSource random)
    {
        float boltLength = (float) Math.clamp(length, MIN_LENGTH, MAX_LENGTH);
        int arcs = Math.clamp(Mth.ceil(boltLength), 4, 32);
        float distBetweenArcs = boltLength / arcs;

        // Pre-transform arc points
        List<Vector3f> arcPoints = new ObjectArrayList<>();
        arcPoints.add(new Vector3f());
        amplitude = Mth.clamp(amplitude, 0f, 0.75f);
        for (int i = 1; i < arcs; i++)
        {
            float dx = (random.nextFloat() - random.nextFloat()) * amplitude;
            float dy = distBetweenArcs * i;
            float dz = (random.nextFloat() - random.nextFloat()) * amplitude;
            arcPoints.add(new Vector3f(dx, dy, dz));
        }
        arcPoints.add(new Vector3f(0, boltLength, 0));

        // Segment geometry
        Matrix4f origin = new Matrix4f().translate((float) x, (float) y, (float) z).rotateYXZ(yRot, xRot, 0);

        List<Vector3fc[]> segments = new ObjectArrayList<>();
        Matrix4f pointMatrix = new Matrix4f();
        for (int i = 0; i < (arcPoints.size() - 1); i++)
        {
            pointMatrix.set(origin);

            Vector3f a = arcPoints.get(i);
            Vector3f b = arcPoints.get(i + 1);
            Vector2f arcDirection = LimaCoreMath.xyRotBetweenPoints(a.x, a.y, a.z, b.x, b.y, b.z);
            float arcLength = (float) LimaCoreMath.distanceBetween(a.x, a.y, a.z, b.x, b.y, b.z);

            pointMatrix.translate(a);
            pointMatrix.rotateYXZ(LimaCoreMath.toRad(-arcDirection.y), LimaCoreMath.toRad(arcDirection.x + 90f), 0);
            segments.add(vertices(pointMatrix, thickness, arcLength));
        }

        return new EnergyBoltData(segments);
    }

    public static EnergyBoltData create(float xRot, float yRot, double length, float thickness, float amplitude, RandomSource random)
    {
        return create(0, 0, 0, xRot, yRot, length, thickness, amplitude, random);
    }

    public static EnergyBoltData fromEndpoints(double x, double y, double z, Vec3 start, Vec3 end, float thickness, float amplitude, RandomSource random)
    {
        double dist = start.distanceTo(end);
        Vector2f ang = LimaCoreMath.xyRotBetweenPoints(start, end);

        return create(x, y, z, LimaCoreMath.toRad(ang.x + 90f), LimaCoreMath.toRad(-ang.y), dist, thickness, amplitude, random);
    }

    private static Vector3f vertex(Matrix4f mx4, float x, float y, float z)
    {
        Vector3f result = new Vector3f(x, y, z);
        return result.mulPosition(mx4);
    }

    private static Vector3f[] vertices(Matrix4f mx4, float t, float length)
    {
        return new Vector3f[] {
                vertex(mx4, -t, 0, -t),
                vertex(mx4, t, 0, -t),
                vertex(mx4, t, length, -t),
                vertex(mx4, -t, length, -t),

                vertex(mx4, -t, 0, t),
                vertex(mx4, t, 0, t),
                vertex(mx4, t, length, t),
                vertex(mx4, -t, length, t)
        };
    }
}