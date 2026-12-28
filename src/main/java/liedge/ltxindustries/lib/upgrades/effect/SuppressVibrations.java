package liedge.ltxindustries.lib.upgrades.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import liedge.ltxindustries.lib.upgrades.UpgradedEquipmentInUse;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.level.gameevent.GameEvent;

public record SuppressVibrations(EquipmentSlotGroup slots, HolderSet<GameEvent> vibrations)
{
    public static final Codec<SuppressVibrations> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            EquipmentSlotGroup.CODEC.optionalFieldOf("slot", EquipmentSlotGroup.ANY).forGetter(SuppressVibrations::slots),
            RegistryCodecs.homogeneousList(Registries.GAME_EVENT).fieldOf("target").forGetter(SuppressVibrations::vibrations))
            .apply(instance, SuppressVibrations::new));

    public static SuppressVibrations create(EquipmentSlotGroup slots, HolderSet<GameEvent> vibrations)
    {
        return new SuppressVibrations(slots, vibrations);
    }

    public boolean test(EquipmentSlot slot, Holder<GameEvent> event)
    {
        return slots.test(slot) && vibrations.contains(event);
    }

    public boolean test(Holder<GameEvent> event, UpgradedEquipmentInUse equipmentInUse)
    {
        EquipmentSlot slot = equipmentInUse.slot();
        return slot == null ? slots == EquipmentSlotGroup.ANY : test(slot, event);
    }
}