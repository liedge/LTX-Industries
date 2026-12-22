package liedge.ltxindustries.menu;

import liedge.limacore.menu.slot.LimaFluidSlot;
import liedge.ltxindustries.blockentity.SpecialInfiniteTankBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.resource.ResourceStack;
import org.jspecify.annotations.Nullable;

public final class SpecialInfiniteTankMenu extends MachineBaseMenu<SpecialInfiniteTankBlockEntity>
{
    public SpecialInfiniteTankMenu(MenuType<?> type, int containerId, Inventory inventory, SpecialInfiniteTankBlockEntity menuContext)
    {
        super(type, containerId, inventory, menuContext);
        addDefaultPlayerSlots(DEFAULT_SCREEN_WIDTH, DEFAULT_SCREEN_HEIGHT);
        addFluidSlot(menuIndex -> new FluidSlot(80, 36, menuIndex, menuContext.getInfiniteFluids()));
    }

    private static class FluidSlot extends LimaFluidSlot
    {
        private final FluidResource resource;

        FluidSlot(int x, int y, int menuIndex, ResourceHandler<FluidResource> handler)
        {
            super(x, y, 0, menuIndex);
            this.resource = handler.getResource(getSlotIndex());
        }

        @Override
        public FluidStack getFluid()
        {
            return resource.toStack(Integer.MAX_VALUE);
        }

        @Override
        public FluidResource getFluidResource()
        {
            return resource;
        }

        @Override
        public int getAmount()
        {
            return Integer.MAX_VALUE;
        }

        @Override
        public int getCapacity(FluidResource resource)
        {
            return getCapacity();
        }

        @Override
        public int getCapacity()
        {
            return Integer.MAX_VALUE;
        }

        @Override
        public boolean mayPlace(FluidResource resource)
        {
            return false;
        }

        @Override
        public @Nullable ResourceStack<FluidResource> fillSlotFromItem(ResourceHandler<FluidResource> carriedFluids)
        {
            return null;
        }

        @Override
        public @Nullable ResourceStack<FluidResource> drainSlotIntoItem(ResourceHandler<FluidResource> carriedFluids)
        {
            int inserted = ResourceHandlerUtil.insertStacking(carriedFluids, resource, Integer.MAX_VALUE, null);
            return inserted > 0 ? new ResourceStack<>(resource, inserted) : null;
        }
    }
}