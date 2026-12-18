package liedge.ltxindustries.client;

import com.google.common.collect.Multimap;
import com.google.common.collect.MultimapBuilder;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import liedge.ltxindustries.lib.upgrades.Upgrade;
import liedge.ltxindustries.lib.upgrades.UpgradeUsers;
import liedge.ltxindustries.registry.LTXIRegistries;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.slf4j.Logger;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;

public final class ClientUpgradeUsers
{
    private static final Logger LOG = LogUtils.getLogger();
    public static final ClientUpgradeUsers INSTANCE = new ClientUpgradeUsers();

    private final Map<ResourceKey<Item>, List<Holder<Upgrade>>> itemsCache = new Object2ObjectOpenHashMap<>();
    private final Map<ResourceKey<BlockEntityType<?>>, List<Holder<Upgrade>>> beTypeCache = new Object2ObjectOpenHashMap<>();

    private ClientUpgradeUsers() {}

    public List<Holder<Upgrade>> getItemUpgrades(ResourceKey<Item> key)
    {
        return itemsCache.getOrDefault(key, List.of());
    }

    public List<Holder<Upgrade>> getBlockEntityUpgrades(ResourceKey<BlockEntityType<?>> key)
    {
        return beTypeCache.getOrDefault(key, List.of());
    }

    public void forEachItem(BiConsumer<ResourceKey<Item>, List<Holder<Upgrade>>> consumer)
    {
        itemsCache.forEach(consumer);
    }

    public void forEachBlockEntity(BiConsumer<ResourceKey<BlockEntityType<?>>, List<Holder<Upgrade>>> consumer)
    {
        beTypeCache.forEach(consumer);
    }

    void load()
    {
        Level level = Objects.requireNonNull(Minecraft.getInstance().level, "client level not loaded");

        Multimap<ResourceKey<Item>, Holder<Upgrade>> itemBuilder = MultimapBuilder.hashKeys().arrayListValues().build();
        Multimap<ResourceKey<BlockEntityType<?>>, Holder<Upgrade>> beTypeBuilder = MultimapBuilder.hashKeys().arrayListValues().build();

        IdMap<Holder<Upgrade>> registry = level.registryAccess().lookupOrThrow(LTXIRegistries.Keys.UPGRADES).asHolderIdMap();
        for (Holder<Upgrade> holder : registry)
        {
            UpgradeUsers users = holder.value().users();

            users.items().forEach(item -> itemBuilder.put(item.getKey(), holder));
            users.blockEntities().forEach(beType -> beTypeBuilder.put(beType.getKey(), holder));
        }

        for (ResourceKey<Item> key : itemBuilder.keySet())
        {
            itemsCache.put(key, List.copyOf(itemBuilder.get(key)));
        }
        for (ResourceKey<BlockEntityType<?>> key : beTypeBuilder.keySet())
        {
            beTypeCache.put(key, List.copyOf(beTypeBuilder.get(key)));
        }

        LOG.debug("Reloaded client upgrade users cache with {} item users and {} block entity users", itemsCache.size(), beTypeCache.size());
    }

    void clear()
    {
        itemsCache.clear();
        beTypeCache.clear();
    }
}