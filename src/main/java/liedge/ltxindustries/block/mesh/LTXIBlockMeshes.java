package liedge.ltxindustries.block.mesh;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import liedge.limacore.blockentity.IOAccess;
import liedge.limacore.blockentity.RelativeHorizontalSide;
import liedge.ltxindustries.LTXIIdentifiers;
import liedge.ltxindustries.LTXIndustries;
import liedge.ltxindustries.blockentity.base.IORules;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Util;
import org.slf4j.Logger;

import java.util.Set;

public final class LTXIBlockMeshes
{
    private LTXIBlockMeshes() {}

    private static final Logger LOG = LogUtils.getLogger();
    private static final ExtraCodecs.LateBoundIdMapper<Identifier, BlockMesh> ID_MAPPER = new ExtraCodecs.LateBoundIdMapper<>();
    public static final Codec<BlockMesh> CODEC = ID_MAPPER.codec(Identifier.CODEC);

    private static final Set<RelativeHorizontalSide> DRILL_SIDES = Util.allOfEnumExcept(RelativeHorizontalSide.BOTTOM);

    // note to self: neg x is right, pos z is forward (rel to player facing when place)

    public static final BlockMesh FABRICATOR = BlockMesh.builder()
            .add(0, 1, 0)
            .add(-1, 0, 0)
            .add(-1, 1, 0)
            .build();
    public static final BlockMesh DIGITAL_GARDEN = BlockMesh.builder().add(0, 1, 0).build();
    public static final BlockMesh ELECTROKINETIC_MINER = BlockMesh.builder()
            .fill(-1, -1, -1, 1, -1, 1)
            .add(0, 0, -1) // screen
            .placement(0, -1, -1)
            .addPort(0, 1, 0, b -> b
                    .items(IORules.builder().autoOutputByDefault().onlyAllow(IOAccess.OUTPUT_ONLY).forSides(DRILL_SIDES))
                    .energy(IORules.builder().onlyAllow(IOAccess.INPUT_ONLY).forSides(DRILL_SIDES)))
            .build();
    public static final BlockMesh TURRET = BlockMesh.builder().add(0, 1, 0).build();
    public static final BlockMesh GAS_TURBINE = BlockMesh.builder()
            .addPort(1, 0, 1, b -> b
                    .energy(IORules.builder().autoOutputByDefault().onlyAllow(IOAccess.OUTPUT_ONLY).forSides(RelativeHorizontalSide.LEFT))
                    .fluids(IORules.builder().onlyAllow(IOAccess.INPUT_ONLY).forSides(RelativeHorizontalSide.LEFT)))
            .addPort(1, 1, 1, b -> b
                    .energy(IORules.builder().autoOutputByDefault().onlyAllow(IOAccess.OUTPUT_ONLY).forSides(RelativeHorizontalSide.TOP))
                    .fluids(IORules.builder().onlyAllow(IOAccess.INPUT_ONLY).forSides(RelativeHorizontalSide.TOP)))
            .fill(-1, 0, 0, 1, 1, 2)
            .build();

    public static void bootstrap()
    {
        register(LTXIIdentifiers.ID_FABRICATOR, FABRICATOR);
        register(LTXIIdentifiers.ID_DIGITAL_GARDEN, DIGITAL_GARDEN);
        register(LTXIIdentifiers.ID_ELECTROKINETIC_MINER, ELECTROKINETIC_MINER);
        register("turret", TURRET);
        register(LTXIIdentifiers.ID_GAS_TURBINE, GAS_TURBINE);

        LOG.info("Initialized {} block meshes", ID_MAPPER.values().size());
    }

    private static void register(String name, BlockMesh mesh)
    {
        ID_MAPPER.put(LTXIndustries.RESOURCES.id(name), mesh);
    }
}