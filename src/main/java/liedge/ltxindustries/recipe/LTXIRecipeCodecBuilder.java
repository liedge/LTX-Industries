package liedge.ltxindustries.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import liedge.limacore.recipe.LimaCustomRecipe;
import liedge.limacore.recipe.LimaRecipeSerializerBuilder;
import liedge.limacore.recipe.input.RecipeFluidInput;
import liedge.limacore.recipe.input.RecipeItemInput;
import liedge.limacore.recipe.result.FluidResult;
import liedge.limacore.recipe.result.ItemResult;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;

import java.util.Optional;

public final class LTXIRecipeCodecBuilder<R extends LTXIRecipe> extends LimaRecipeSerializerBuilder<R, LTXIRecipeCodecBuilder<R>>
{
    public static final MapCodec<Optional<Integer>> TIME_FIELD_CODEC = ExtraCodecs.POSITIVE_INT.optionalFieldOf("craft_time");
    public static final MapCodec<Optional<Holder<RecipeMode>>> MODE_FIELD_CODEC = RecipeMode.CODEC.optionalFieldOf("mode");

    private final LTXIRecipeSupplier<R> factory;

    public LTXIRecipeCodecBuilder(LTXIRecipeSupplier<R> factory)
    {
        this.factory = factory;
    }

    @Override
    protected MapCodec<R> buildCodec()
    {
        return RecordCodecBuilder.mapCodec(instance -> commonFields(instance)
                .and(TIME_FIELD_CODEC.forGetter(o -> Optional.ofNullable(o.getCraftingTime())))
                .and(MODE_FIELD_CODEC.forGetter(o -> Optional.ofNullable(o.getMode())))
                .apply(instance, factory));
    }

    @Override
    protected StreamCodec<RegistryFriendlyByteBuf, R> buildStreamCodec()
    {
        return StreamCodec.composite(
                RecipeItemInput.LIST_STREAM_CODEC,
                LimaCustomRecipe::getItemInputs,
                RecipeFluidInput.LIST_STREAM_CODEC,
                LimaCustomRecipe::getFluidInputs,
                ItemResult.LIST_STREAM_CODEC,
                LimaCustomRecipe::getItemResults,
                FluidResult.LIST_STREAM_CODEC,
                LimaCustomRecipe::getFluidResults,
                ByteBufCodecs.VAR_INT,
                LTXIRecipe::getCraftingTimeOrDefault, // always encode time to client
                ByteBufCodecs.optional(RecipeMode.STREAM_CODEC),
                o -> Optional.ofNullable(o.getMode()),
                (p1, p2, p3, p4, p5, p6) ->
                        factory.apply(p1, p2, p3, p4, Optional.of(p5), p6));
    }
}