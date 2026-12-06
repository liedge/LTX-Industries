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
import org.slf4j.Logger;

public final class LTXIBlockMeshes
{
    private LTXIBlockMeshes() {}

    private static final Logger LOG = LogUtils.getLogger();
    private static final ExtraCodecs.LateBoundIdMapper<Identifier, BlockMesh> ID_MAPPER = new ExtraCodecs.LateBoundIdMapper<>();
    public static final Codec<BlockMesh> CODEC = ID_MAPPER.codec(Identifier.CODEC);

    // note to self: neg x is right, pos z is forward (rel to player facing when place)

    public static final BlockMesh FABRICATOR = BlockMesh.builder()
            .add(0, 1, 0)
            .add(-1, 0, 0)
            .add(-1, 1, 0)
            .build();
    public static final BlockMesh DIGITAL_GARDEN = BlockMesh.builder().add(0, 1, 0).build();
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
        register("turret", TURRET);
        register(LTXIIdentifiers.ID_GAS_TURBINE, GAS_TURBINE);

        LOG.info("Initialized {} block meshes", ID_MAPPER.values().size());
    }

    private static void register(String name, BlockMesh mesh)
    {
        ID_MAPPER.put(LTXIndustries.RESOURCES.id(name), mesh);
    }
}