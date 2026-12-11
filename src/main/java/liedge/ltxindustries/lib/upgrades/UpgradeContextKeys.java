package liedge.ltxindustries.lib.upgrades;

import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import liedge.ltxindustries.LTXIndustries;
import net.minecraft.util.context.ContextKey;

public final class UpgradeContextKeys
{
    private UpgradeContextKeys() {}

    public static final ContextKey<Object2DoubleMap<String>> MINING_WEIGHTS = key("mining_weights");
    public static final ContextKey<Float> DAMAGE = key("damage");

    private static <T> ContextKey<T> key(String path)
    {
        return LTXIndustries.RESOURCES.contextKey(path);
    }
}