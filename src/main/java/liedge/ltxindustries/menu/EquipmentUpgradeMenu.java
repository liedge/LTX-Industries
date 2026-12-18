package liedge.ltxindustries.menu;

import liedge.limacore.blockentity.BlockContentsType;
import liedge.limacore.util.LimaLootUtil;
import liedge.limacore.util.LimaRegistryUtil;
import liedge.ltxindustries.blockentity.UpgradeStationBlockEntity;
import liedge.ltxindustries.client.ClientUpgradeUsers;
import liedge.ltxindustries.item.UpgradableEquipmentItem;
import liedge.ltxindustries.lib.upgrades.Upgrade;
import liedge.ltxindustries.lib.upgrades.UpgradeEntry;
import liedge.ltxindustries.lib.upgrades.Upgrades;
import liedge.ltxindustries.registry.LTXIRegistries;
import liedge.ltxindustries.registry.game.LTXIDataComponents;
import liedge.ltxindustries.registry.game.LTXISounds;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jspecify.annotations.Nullable;

import java.util.List;

import static liedge.ltxindustries.blockentity.UpgradeStationBlockEntity.EQUIPMENT_ITEM_SLOT;
import static liedge.ltxindustries.blockentity.UpgradeStationBlockEntity.UPGRADE_MODULE_SLOT;

public class EquipmentUpgradeMenu extends UpgradesConfigMenu<UpgradeStationBlockEntity>
{
    public EquipmentUpgradeMenu(MenuType<?> type, int containerId, Inventory inventory, UpgradeStationBlockEntity menuContext)
    {
        super(type, containerId, inventory, menuContext, menuContext.getItemsOrThrow(BlockContentsType.GENERAL), UPGRADE_MODULE_SLOT);
    }

    @Override
    public boolean stillValid(Player player)
    {
        if (player.level().isClientSide())
        {
            return true;
        }
        else
        {
            return menuContext.getAsLimaBlockEntity().validForMenu(player) && menuContext.hasValidItem();
        }
    }

    @Override
    public @Nullable List<Holder<Upgrade>> getCompatibleUpgrades()
    {
        ItemResource resource = moduleSourceInventory.getResource(EQUIPMENT_ITEM_SLOT);

        if (resource.getItem() instanceof UpgradableEquipmentItem)
            return ClientUpgradeUsers.INSTANCE.getItemUpgrades(LimaRegistryUtil.getNonNullResourceKey(resource.typeHolder()));
        else
            return null;
    }

    @Override
    protected Upgrades getUpgrades()
    {
        return UpgradableEquipmentItem.getUpgradesFrom(moduleSourceInventory.getResource(EQUIPMENT_ITEM_SLOT));
    }

    @Override
    protected boolean canInstallUpgrade(ItemStack upgradeModuleItem)
    {
        ItemStack equipmentStack = moduleSourceInventory.getResource(EQUIPMENT_ITEM_SLOT).toStack();

        if (equipmentStack.getItem() instanceof UpgradableEquipmentItem equipmentItem)
        {
            Upgrades upgrades = equipmentItem.getUpgrades(equipmentStack);
            UpgradeEntry entry = upgradeModuleItem.get(LTXIDataComponents.UPGRADE_ENTRY);

            return entry != null && upgrades.canInstallUpgrade(equipmentStack, entry);
        }

        return false;
    }

    @Override
    protected boolean installUpgrade(ServerLevel level, ItemStack moduleItem)
    {
        ItemStack equipmentStack = moduleSourceInventory.getResource(EQUIPMENT_ITEM_SLOT).toStack();

        if (equipmentStack.getItem() instanceof UpgradableEquipmentItem equipmentItem)
        {
            Upgrades currentUpgrades = equipmentItem.getUpgrades(equipmentStack);
            UpgradeEntry moduleEntry = moduleItem.get(LTXIDataComponents.UPGRADE_ENTRY);

            if (moduleEntry != null && currentUpgrades.canInstallUpgrade(equipmentStack, moduleEntry))
            {
                int previousRank = currentUpgrades.getUpgradeRank(moduleEntry.upgrade());

                Upgrades newUpgrades = currentUpgrades.mutable().set(moduleEntry).build();
                setUpgradesAndRefresh(level, equipmentStack, equipmentItem, newUpgrades);
                moduleSourceInventory.set(EQUIPMENT_ITEM_SLOT, ItemResource.of(equipmentStack), 1);

                if (previousRank > 0) ejectModuleItem(getServerUser(), moduleEntry.upgrade(), previousRank, false);

                sendSoundToPlayer(getServerUser(), LTXISounds.UPGRADE_INSTALL, 1f, 1f);

                return true;
            }
        }

        return false;
    }

    @Override
    protected void tryRemoveUpgrade(ServerPlayer sender, Identifier upgradeId)
    {
        ItemStack equipmentStack = moduleSourceInventory.getResource(EQUIPMENT_ITEM_SLOT).toStack();

        if (equipmentStack.getItem() instanceof UpgradableEquipmentItem equipmentItem)
        {
            Upgrades currentUpgrades = equipmentItem.getUpgrades(equipmentStack);
            Holder<Upgrade> holder = level().registryAccess().holderOrThrow(ResourceKey.create(LTXIRegistries.Keys.UPGRADES, upgradeId));

            int rank = currentUpgrades.getUpgradeRank(holder);
            if (rank > 0)
            {
                Upgrades newUpgrades = currentUpgrades.mutable().remove(holder).build();
                setUpgradesAndRefresh(sender.level(), equipmentStack, equipmentItem, newUpgrades);
                moduleSourceInventory.set(EQUIPMENT_ITEM_SLOT, ItemResource.of(equipmentStack), 1);

                ejectModuleItem(sender, holder, rank, true);
                sendSoundToPlayer(sender, LTXISounds.UPGRADE_REMOVE, 1f, 1f);
            }
        }
    }

    private void setUpgradesAndRefresh(ServerLevel level, ItemStack stack, UpgradableEquipmentItem equipmentItem, Upgrades newUpgrades)
    {
        equipmentItem.setUpgrades(stack, newUpgrades);
        equipmentItem.onUpgradeRefresh(LimaLootUtil.emptyLootContext(level), stack, newUpgrades);
    }
}