package liedge.ltxindustries.block;

import liedge.limacore.util.LimaBlockUtil;
import liedge.ltxindustries.block.mesh.BlockMesh;
import liedge.ltxindustries.block.mesh.MeshPosition;
import liedge.ltxindustries.blockentity.MeshBlockEntity;
import liedge.ltxindustries.registry.game.LTXIBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED;

public class PrimaryMeshBlock extends BaseMeshBlock
{
    private final BlockMesh blockMesh;
    private final MeshVoxelShapes shapes;
    private final boolean tickClient;

    public PrimaryMeshBlock(Properties properties, BlockMesh blockMesh, VoxelShape identityShape, boolean sliceShape, boolean tickClient)
    {
        super(properties);
        this.blockMesh = blockMesh;
        this.shapes = new MeshVoxelShapes(blockMesh, identityShape, sliceShape);
        this.tickClient = tickClient;

        registerDefaultState(getStateDefinition().any()
                .setValue(HORIZONTAL_FACING, Direction.NORTH)
                .setValue(WATERLOGGED, false));
    }

    public BlockMesh getBlockMesh()
    {
        return blockMesh;
    }

    public MeshVoxelShapes getShapes()
    {
        return shapes;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        Direction facing = state.getValue(HORIZONTAL_FACING);
        return context.isPlacement() ? shapes.getIdentity(facing) : shapes.get(MeshPosition.PRIMARY, facing);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return getShape(state, level, pos, context);
    }

    @Override
    protected boolean shouldTickServer(BlockState state)
    {
        return true;
    }

    @Override
    protected boolean shouldTickClient(BlockState state)
    {
        return tickClient;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context)
    {
        Level level = context.getLevel();
        BlockPos origin = context.getClickedPos();
        Direction zAxis = context.getHorizontalDirection();
        BlockMesh mesh = getBlockMesh();

        if (mesh.canPlaceMesh(level, origin, MeshPosition.PRIMARY, zAxis))
        {
            return defaultBlockState()
                    .setValue(HORIZONTAL_FACING, zAxis.getOpposite())
                    .setValue(WATERLOGGED, level.getFluidState(origin).is(Fluids.WATER));
        }
        else
        {
            return null;
        }
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack)
    {
        BlockMesh mesh = getBlockMesh();
        Direction facing = state.getValue(HORIZONTAL_FACING);

        mesh.meshStream(pos, MeshPosition.PRIMARY, facing.getOpposite()).filter(cursor -> !cursor.equals(pos)).forEach(cursor ->
        {
            BlockState cursorState = LTXIBlocks.MESH_BLOCK.get().defaultBlockState()
                    .setValue(HORIZONTAL_FACING, facing)
                    .setValue(WATERLOGGED, level.getFluidState(cursor).is(Fluids.WATER))
                    .setValue(LTXIBlockProperties.MESH_PORT, cursor.getMeshPosition().isPort());
            level.setBlockAndUpdate(cursor, cursorState);

            MeshBlockEntity blockEntity = LimaBlockUtil.getSafeBlockEntity(level, cursor, MeshBlockEntity.class);
            if (blockEntity != null)
            {
                blockEntity.setMesh(mesh);
                blockEntity.setMeshPos(cursor.getMeshPosition());
                blockEntity.setChanged();
            }
        });

        super.setPlacedBy(level, pos, state, placer, stack);
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston)
    {
        BlockMesh mesh = getBlockMesh();
        mesh.meshStream(pos, MeshPosition.PRIMARY, state.getValue(HORIZONTAL_FACING).getOpposite())
                .filter(cursor -> !cursor.equals(pos))
                .forEach(cursor -> {
                    MeshBlockEntity blockEntity = LimaBlockUtil.getBlockEntity(level, cursor, MeshBlockEntity.class);
                    if (blockEntity != null && mesh.equals(blockEntity.getMesh())) level.removeBlock(cursor, false);
                });
    }
}