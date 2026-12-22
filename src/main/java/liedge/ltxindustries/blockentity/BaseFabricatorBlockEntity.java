package liedge.ltxindustries.blockentity;

import liedge.limacore.blockentity.BlockContentsType;
import liedge.limacore.blockentity.LimaBlockEntityType;
import liedge.limacore.client.gui.TooltipLineConsumer;
import liedge.limacore.network.sync.LimaDataWatcher;
import liedge.limacore.network.sync.SimpleValueTracker;
import liedge.limacore.recipe.LimaRecipeCheck;
import liedge.limacore.recipe.LimaRecipeUtil;
import liedge.limacore.recipe.RecipeInputAccess;
import liedge.limacore.registry.game.LimaCoreNetworkSerializers;
import liedge.ltxindustries.blockentity.base.RecipeMachineBlockEntity;
import liedge.ltxindustries.blockentity.template.ProductionMachineBlockEntity;
import liedge.ltxindustries.recipe.FabricatingRecipe;
import liedge.ltxindustries.registry.game.LTXIRecipeTypes;
import liedge.ltxindustries.util.LTXITooltipUtil;
import liedge.ltxindustries.util.config.LTXIMachinesConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jspecify.annotations.Nullable;

public abstract class BaseFabricatorBlockEntity extends ProductionMachineBlockEntity implements RecipeMachineBlockEntity<RecipeInputAccess, FabricatingRecipe>
{
    public static final int AUX_BLUEPRINT_SLOT = 2;

    // Common properties
    private final LimaRecipeCheck<RecipeInputAccess, FabricatingRecipe> lookup = LimaRecipeCheck.create(LTXIRecipeTypes.FABRICATING);
    private int energyUsage = getBaseEnergyUsage();
    private boolean crafting;
    protected int energyCraftProgress;

    // Client properties
    private ItemStack clientPreviewItem = ItemStack.EMPTY;

    protected BaseFabricatorBlockEntity(LimaBlockEntityType<?> type, BlockPos pos, BlockState state, int inputSlots)
    {
        super(type, pos, state, 3, inputSlots, 1);

        addDataWatcher(SimpleValueTracker.create(LimaCoreNetworkSerializers.BOOL, this::isCrafting, this::setCrafting).setAutomatic());
        addDataWatcher(SimpleValueTracker.create(LimaCoreNetworkSerializers.ITEM_RESOURCE, this::writePreviewResource, this::readPreviewResource).setAutomatic());
    }

    public ItemStack getClientPreviewItem()
    {
        return clientPreviewItem;
    }

    public int getEnergyCraftProgress()
    {
        return energyCraftProgress;
    }

    public LimaDataWatcher<Integer> keepProgressSynced()
    {
        return SimpleValueTracker.create(LimaCoreNetworkSerializers.VAR_INT, this::getEnergyCraftProgress, i -> this.energyCraftProgress = i).setAutomatic();
    }

    @Override
    public int getBaseEnergyCapacity()
    {
        return LTXIMachinesConfig.FABRICATOR_ENERGY_CAPACITY.getAsInt();
    }

    @Override
    public void appendStatsTooltips(TooltipLineConsumer consumer)
    {
        LTXITooltipUtil.appendEnergyUsagePerTickTooltip(consumer, getEnergyUsage());
    }

    public LimaRecipeCheck<RecipeInputAccess, FabricatingRecipe> getLookup()
    {
        return lookup;
    }

    @Override
    public RecipeType<FabricatingRecipe> getRecipeType()
    {
        return lookup.getRecipeType();
    }

    @Override
    public boolean canInsertResults(FabricatingRecipe recipe, @Nullable RecipeInputAccess inputAccess)
    {
        return LimaRecipeUtil.canInsertResults(getItems(BlockContentsType.OUTPUT), recipe.getItemResults());
    }

    @Override
    public boolean isCrafting()
    {
        return crafting;
    }

    @Override
    public void setCrafting(boolean crafting)
    {
        this.crafting = crafting;
        setChanged();
    }

    @Override
    public int getBaseEnergyUsage()
    {
        return LTXIMachinesConfig.FABRICATOR_ENERGY_USAGE.getAsInt();
    }

    @Override
    public int getEnergyUsage()
    {
        return energyUsage;
    }

    @Override
    public void setEnergyUsage(int energyUsage)
    {
        this.energyUsage = energyUsage;
    }

    @Override
    protected void tickServer(ServerLevel level, BlockPos pos, BlockState state)
    {
        // Fill energy buffer from energy input slot
        pullEnergyFromAux();

        // Fabricators handle logic differently
        tickServerFabricator(level, pos, state);

        // Auto output item if option available
        tickAutoResourceOutput(20, getItems(BlockContentsType.OUTPUT), null);
    }

    protected void fabricateItem(ServerLevel level, BlockPos pos, FabricatingRecipe recipe)
    {
        Vec3 origin = new Vec3(pos.getX() + 0.5d, pos.getY() + 1d, pos.getZ() + 0.5d);
        LimaRecipeUtil.insertOrDropItemResults(level, origin, getItems(BlockContentsType.OUTPUT), recipe.getItemResults(), level.getRandom());
    }

    protected abstract void tickServerFabricator(ServerLevel level, BlockPos pos, BlockState state);

    public abstract boolean isValidBlueprintItem(ItemResource resource);

    @Override
    protected boolean isItemValidForAuxInventory(int index, ItemResource resource)
    {
        return index == AUX_BLUEPRINT_SLOT ? isValidBlueprintItem(resource) : super.isItemValidForAuxInventory(index, resource);
    }

    @Override
    protected void loadAdditional(ValueInput input)
    {
        super.loadAdditional(input);

        lookup.deserialize(input);
        crafting = input.getBooleanOr("crafting", false);
        energyCraftProgress = input.getIntOr("recipe_energy", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output)
    {
        super.saveAdditional(output);

        lookup.serialize(output);
        output.putBoolean("crafting", crafting);
        output.putInt("recipe_energy", energyCraftProgress);
    }

    // For data watcher use only, called on server
    private ItemResource writePreviewResource()
    {
        ItemResource resource = getItemsOrThrow(BlockContentsType.OUTPUT).getResource(0);

        if (isCrafting() && level instanceof ServerLevel serverLevel)
        {
            return lookup.getLastUsedRecipe(serverLevel).map(holder -> holder.value().getFirstItemResult().getResource()).orElse(resource);
        }

        return resource;
    }

    private void readPreviewResource(ItemResource resource)
    {
        this.clientPreviewItem = resource.toStack();
    }
}