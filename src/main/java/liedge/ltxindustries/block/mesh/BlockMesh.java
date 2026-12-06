package liedge.ltxindustries.block.mesh;

import com.google.common.base.Preconditions;
import com.google.common.collect.AbstractIterator;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import liedge.ltxindustries.blockentity.base.IORuleSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public final class BlockMesh
{
    public static Builder builder()
    {
        return new Builder();
    }

    private final List<MeshPosition> meshPositions;
    private final MeshPosition placementOrigin;

    private BlockMesh(List<MeshPosition> meshPositions, MeshPosition placementOrigin)
    {
        this.meshPositions = meshPositions;
        this.placementOrigin = placementOrigin;
    }

    public List<MeshPosition> getMeshPositions()
    {
        return meshPositions;
    }

    public MeshPosition getMeshPosition(int index)
    {
        Preconditions.checkElementIndex(index, meshPositions.size(), "Mesh Positions");
        return meshPositions.get(index);
    }

    public MeshPosition getPlacementOrigin()
    {
        return placementOrigin;
    }

    public boolean canPlaceMesh(Level level, BlockPos origin, MeshPosition meshPosition, Direction zAxis)
    {
        int buildLimit = level.getMaxY() - 1;
        return meshStream(origin, meshPosition, zAxis).allMatch(mp -> mp.getY() < buildLimit && level.getBlockState(mp).canBeReplaced());
    }

    public BlockPos getPrimaryBlockPos(BlockPos pos, MeshPosition from, Direction zAxis)
    {
        return getRelativeBlockPos(pos, from, MeshPosition.PRIMARY, zAxis);
    }

    public BlockPos getRelativeBlockPos(BlockPos blockPos, MeshPosition from, MeshPosition to, Direction zAxis)
    {
        Vec3i offset = computeMeshOffset(from, to, zAxis);
        return blockPos.offset(offset);
    }

    public Vec3i computeMeshOffset(MeshPosition from, MeshPosition to, Direction zAxis)
    {
        Direction xAxis = zAxis.getCounterClockWise();
        Vec3i delta = to.subtract(from);

        int x = xAxis.getStepX() * delta.getX() + zAxis.getStepX() * delta.getZ();
        int y = delta.getY();
        int z = xAxis.getStepZ() * delta.getX() + zAxis.getStepZ() * delta.getZ();

        return new Vec3i(x, y, z);
    }

    public Stream<MeshBlockPos> meshStream(BlockPos blockPos, MeshPosition meshPosition, Direction zAxis)
    {
        return StreamSupport.stream(meshIterable(blockPos, meshPosition, zAxis).spliterator(), false);
    }

    public Iterable<MeshBlockPos> meshIterable(BlockPos blockPos, MeshPosition meshPosition, Direction zAxis)
    {
        final BlockPos primaryPos = getPrimaryBlockPos(blockPos, meshPosition, zAxis);
        Direction xAxis = zAxis.getCounterClockWise();

        return () -> new AbstractIterator<>()
        {
            private @Nullable MeshBlockPos cursor;
            private int current = 0;

            @Override
            protected @Nullable MeshBlockPos computeNext()
            {
                if (current >= meshPositions.size()) return endOfData();

                MeshPosition next = meshPositions.get(current);

                int x = primaryPos.getX() + (xAxis.getStepX() * next.pos().getX()) + (zAxis.getStepX() * next.pos().getZ());
                int y = primaryPos.getY() + next.pos().getY();
                int z = primaryPos.getZ() + (xAxis.getStepZ() * next.pos().getX()) + (zAxis.getStepZ() * next.pos().getZ());

                if (cursor == null)
                    cursor = new MeshBlockPos(next);
                else
                    cursor.setMeshPosition(next);

                cursor.set(x, y, z);
                current++;

                return cursor;
            }
        };
    }

    public static final class MeshBlockPos extends BlockPos.MutableBlockPos
    {
        private MeshPosition meshPosition;

        private MeshBlockPos(MeshPosition initial)
        {
            this.meshPosition = initial;
        }

        public void setMeshPosition(MeshPosition meshPosition)
        {
            this.meshPosition = meshPosition;
        }

        public MeshPosition getMeshPosition()
        {
            return meshPosition;
        }
    }

    public static final class Builder
    {
        private final Map<Vec3i, MeshPosition> meshPositions = new Object2ObjectLinkedOpenHashMap<>();

        private @Nullable MeshPosition placementOrigin;

        private Builder()
        {
            meshPositions.put(Vec3i.ZERO, MeshPosition.PRIMARY);
        }

        public Builder add(int x, int y, int z, @Nullable IORuleSet portRules)
        {
            Vec3i key = new Vec3i(x, y, z);
            if (meshPositions.containsKey(key)) throw new IllegalArgumentException("Mesh position " + key + " already used.");

            MeshPosition position = new MeshPosition.SecondaryPos(meshPositions.size(), key, portRules);
            meshPositions.put(key, position);

            return this;
        }

        public Builder remove(int x, int y, int z)
        {
            meshPositions.remove(new Vec3i(x, y, z));
            return this;
        }

        public Builder add(int x, int y, int z)
        {
            return add(x, y, z, null);
        }

        public Builder addPort(int x, int y, int z, UnaryOperator<IORuleSet.Builder> builder)
        {
            return add(x, y, z, builder.apply(IORuleSet.builder()).build());
        }

        public Builder placement(int x, int y, int z)
        {
            Vec3i key = new Vec3i(x, y, z);
            this.placementOrigin = Objects.requireNonNull(meshPositions.get(key), "Mesh position " + key + " not defined.");

            return this;
        }

        public Builder fill(int minX, int minY, int minZ, int maxX, int maxY, int maxZ)
        {
            Iterable<BlockPos> iterable = BlockPos.betweenClosed(minX, minY, minZ, maxX, maxY, maxZ);

            for (BlockPos c : iterable)
            {
                if (!meshPositions.containsKey(c)) add(c.getX(), c.getY(), c.getZ());
            }

            return this;
        }

        public BlockMesh build()
        {
            Preconditions.checkState(meshPositions.size() > 1, "Empty mesh");
            return new BlockMesh(List.copyOf(meshPositions.values()), Objects.requireNonNullElse(placementOrigin, MeshPosition.PRIMARY));
        }
    }
}