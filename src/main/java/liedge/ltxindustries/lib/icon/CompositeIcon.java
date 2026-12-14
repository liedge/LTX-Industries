package liedge.ltxindustries.lib.icon;

import com.google.common.base.Preconditions;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import net.minecraft.util.Util;

import java.util.List;

public record CompositeIcon(List<ItemLikeIcon> layers) implements ItemLikeIcon
{
    public static final int MAX_LAYERS = 5;
    public static final MapCodec<CompositeIcon> CODEC = ItemLikeIcon.CODEC.listOf(1, MAX_LAYERS).fieldOf("layers").xmap(CompositeIcon::new, CompositeIcon::layers).validate(CompositeIcon::validate);

    public static CompositeIcon of(ItemLikeIcon... layers)
    {
        return new CompositeIcon(List.of(layers));
    }

    public CompositeIcon
    {
        Preconditions.checkArgument(layers.size() <= MAX_LAYERS, "composite icon cannot have more than 4 layers");

        boolean check2 = layers.stream().noneMatch(o -> o instanceof CompositeIcon);
        Preconditions.checkArgument(check2, "recursive composite icon");
    }

    @Override
    public ItemLikeIcon add(ItemLikeIcon foreground)
    {
        return new CompositeIcon(Util.copyAndAdd(layers, foreground));
    }

    @Override
    public ItemLikeIconType getType()
    {
        return ItemLikeIconType.COMPOSITE;
    }

    private DataResult<CompositeIcon> validate()
    {
        if (layers.stream().noneMatch(o -> o instanceof CompositeIcon))
            return DataResult.success(this);
        else
            return DataResult.error(() -> "Composite icon cannot have another composite icon as layer");
    }
}