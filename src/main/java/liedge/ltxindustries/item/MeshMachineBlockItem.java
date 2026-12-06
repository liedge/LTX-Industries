package liedge.ltxindustries.item;

import liedge.ltxindustries.block.PrimaryMeshBlock;
import liedge.ltxindustries.block.mesh.BlockMesh;
import liedge.ltxindustries.block.mesh.MeshPosition;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.jspecify.annotations.Nullable;

public class MeshMachineBlockItem extends MachineBlockItem
{
    private final BlockMesh blockMesh;

    public MeshMachineBlockItem(PrimaryMeshBlock block, Properties properties)
    {
        super(block, properties, false);

        this.blockMesh = block.getBlockMesh();
    }

    @Override
    public @Nullable BlockPlaceContext updatePlacementContext(BlockPlaceContext context)
    {
        MeshPosition placementOrigin = blockMesh.getPlacementOrigin();

        if (placementOrigin == MeshPosition.PRIMARY)
        {
            return context;
        }
        else
        {
            BlockPos pos = context.getClickedPos();
            Direction zAxis = context.getHorizontalDirection();

            BlockPos primaryPos = blockMesh.getPrimaryBlockPos(pos, placementOrigin, zAxis);

            return BlockPlaceContext.at(context, primaryPos, zAxis);
        }
    }
}