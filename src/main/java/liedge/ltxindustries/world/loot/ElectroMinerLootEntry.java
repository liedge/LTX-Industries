package liedge.ltxindustries.world.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import liedge.limacore.lib.math.LimaCoreMath;
import liedge.limacore.world.loot.DynamicWeightLootEntry;
import liedge.ltxindustries.lib.upgrades.UpgradeContextKeys;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntry;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;

public final class ElectroMinerLootEntry extends DynamicWeightLootEntry
{
    public static final MapCodec<ElectroMinerLootEntry> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            CHILD_FIELD.forGetter(DynamicWeightLootEntry::getChild),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("weight").forGetter(o -> o.weight),
            ExtraCodecs.NON_EMPTY_STRING.fieldOf("group").forGetter(o -> o.group),
            ExtraCodecs.POSITIVE_INT.fieldOf("group_quality").forGetter(o -> o.groupQuality))
            .and(commonFields(i).t1())
            .apply(i, ElectroMinerLootEntry::new));

    private final int weight;
    private final String group;
    private final int groupQuality;

    public static Builder create(LootPoolEntryContainer.Builder<?> child)
    {
        return new Builder(child.build());
    }

    private ElectroMinerLootEntry(LootPoolEntryContainer child, int weight, String group, int groupQuality, List<LootItemCondition> conditions)
    {
        super(conditions, child);
        this.weight = weight;
        this.group = group;
        this.groupQuality = groupQuality;
    }

    @Override
    public MapCodec<? extends LootPoolEntryContainer> codec()
    {
        return CODEC;
    }

    @Override
    protected int getWeight(LootContext context, float luck, LootPoolEntry original)
    {
        Object2DoubleMap<String> weights = context.getOptionalParameter(UpgradeContextKeys.MINING_WEIGHTS);
        if (weights == null) return 0;

        int groupWeight = LimaCoreMath.roundInt(groupQuality * weights.getOrDefault(group, 0d));
        return weight + groupWeight;
    }

    public static final class Builder extends LootPoolEntryContainer.Builder<Builder>
    {
        private final LootPoolEntryContainer child;
        private int weight;
        private String group = "";
        private int groupQuality;

        private Builder(LootPoolEntryContainer child)
        {
            this.child = child;
        }

        public Builder setWeight(int weight)
        {
            this.weight = weight;
            return this;
        }

        public Builder setGroup(String group, int groupQuality)
        {
            this.group = group;
            this.groupQuality = groupQuality;
            return this;
        }

        @Override
        protected Builder getThis()
        {
            return this;
        }

        @Override
        public LootPoolEntryContainer build()
        {
            return new ElectroMinerLootEntry(child, weight, group, groupQuality, getConditions());
        }
    }
}