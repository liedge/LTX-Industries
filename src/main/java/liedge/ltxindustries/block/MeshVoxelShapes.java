package liedge.ltxindustries.block;

import com.mojang.math.OctahedralGroup;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import liedge.limacore.util.LimaShapesUtil;
import liedge.ltxindustries.block.mesh.BlockMesh;
import liedge.ltxindustries.block.mesh.MeshPosition;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

public final class MeshVoxelShapes
{
    private final Map<Direction, VoxelShape> identityShapes;
    private final Int2ObjectMap<VoxelShape> shapes;

    public MeshVoxelShapes(BlockMesh mesh, VoxelShape identity, boolean slice)
    {
        this.identityShapes = new EnumMap<>(Direction.class);
        this.shapes = new Int2ObjectOpenHashMap<>();

        for (Direction side : Direction.Plane.HORIZONTAL)
        {
            for (MeshPosition position : mesh.getMeshPositions())
            {
                OctahedralGroup rotation = LimaShapesUtil.getYRotation(side);

                if (position == MeshPosition.PRIMARY)
                {
                    VoxelShape ri = Shapes.rotate(identity, rotation).optimize();
                    identityShapes.put(side, ri);
                }

                VoxelShape shape = slice ? sliceShape(position, identity) : identity;
                shape = Shapes.rotate(shape, rotation);

                int key = shapeKey(position.pos(), side);
                Vec3i offset = mesh.computeMeshOffset(position, MeshPosition.PRIMARY, side.getOpposite());
                shapes.put(key, shape.move(offset).optimize());
            }
        }
    }

    public VoxelShape getIdentity(Direction facing)
    {
        return identityShapes.getOrDefault(facing, Shapes.empty());
    }

    public VoxelShape get(MeshPosition meshPos, Direction facing)
    {
        return shapes.getOrDefault(shapeKey(meshPos.pos(), facing), Shapes.empty());
    }

    private static int shapeKey(Vec3i pos, Direction facing)
    {
        int x = pos.getX() + 15;
        int y = pos.getY() + 15;
        int z = pos.getZ() + 15;
        return x << 12 | y << 7 | z << 2 | facing.get2DDataValue();
    }

    private static VoxelShape sliceShape(MeshPosition meshPos, VoxelShape identity)
    {
        Vec3i pos = meshPos.pos();
        VoxelShape cutter =  Shapes.box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1);

        return Shapes.joinUnoptimized(identity, cutter, BooleanOp.AND);
    }
}