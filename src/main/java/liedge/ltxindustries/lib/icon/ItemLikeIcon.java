package liedge.ltxindustries.lib.icon;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;

import java.util.List;

public interface ItemLikeIcon
{
    Codec<ItemLikeIcon> CODEC = Codec.lazyInitialized(() ->
    {
        Codec<ItemLikeIcon> dispatchCodec = ItemLikeIconType.CODEC.dispatch(ItemLikeIcon::getType, ItemLikeIconType::getCodec);
        return Codec.either(SpriteIcon.INLINE_CODEC, dispatchCodec).xmap(Either::unwrap, SpriteIcon::encodeAutoInline);
    });

    ItemLikeIconType getType();

    default ItemLikeIcon add(ItemLikeIcon foreground)
    {
        return new CompositeIcon(List.of(this, foreground));
    }
}