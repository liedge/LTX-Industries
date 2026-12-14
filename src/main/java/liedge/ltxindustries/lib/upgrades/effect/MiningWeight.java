package liedge.ltxindustries.lib.upgrades.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import liedge.ltxindustries.LTXIndustries;
import liedge.ltxindustries.client.LTXILangKeys;
import liedge.ltxindustries.lib.upgrades.tooltip.UpgradeTooltipsProvider;
import liedge.ltxindustries.lib.upgrades.tooltip.ValueFormat;
import liedge.ltxindustries.lib.upgrades.tooltip.ValueSentiment;
import liedge.ltxindustries.lib.upgrades.value.ContextlessValue;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ExtraCodecs;

import java.util.function.Consumer;

public record MiningWeight(String group, ContextlessValue weight) implements UpgradeTooltipsProvider
{
    public static final Codec<MiningWeight> CODEC = RecordCodecBuilder.create(i -> i.group(
            ExtraCodecs.NON_EMPTY_STRING.fieldOf("group").forGetter(MiningWeight::group),
            ContextlessValue.CODEC.fieldOf("weight").forGetter(MiningWeight::weight))
            .apply(i, MiningWeight::new));

    public static final String COMMON_MINERAL_GROUP = "common_minerals";
    public static final String COMMON_METAL_GROUP = "common_metals";
    public static final String PRECIOUS_METAL_GROUP = "precious_metals";
    public static final String GEM_GROUP = "gems";
    public static final String RARE_METAL_GROUP = "rare_metals";

    public static String groupTranslationKey(String group)
    {
        return LTXIndustries.RESOURCES.translationKey("mining_group.{}", group);
    }

    @Override
    public void addUpgradeTooltips(int upgradeRank, Consumer<Component> lines)
    {
        Component weightStr = ValueFormat.SIGNED_FLAT_NUMBER.apply(weight.calculate(upgradeRank), ValueSentiment.NEUTRAL);
        Component groupStr = Component.translatable(groupTranslationKey(group)).withColor(-1);

        lines.accept(LTXILangKeys.MINING_WEIGHT_EFFECT.translateArgs(weightStr, groupStr));
    }
}