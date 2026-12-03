/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.fluid.FluidRegistryLookup;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;

public class ItemCanisterGenericHandler implements IFluidHandlerItem, ICapabilityProvider
{
    private final LazyOptional<IFluidHandlerItem> capability = LazyOptional.of(() -> this);
    private ItemStack container;

    public ItemCanisterGenericHandler(@Nonnull ItemStack container)
    {
        this.container = container;
    }

    @Override
    public ItemStack getContainer()
    {
        return this.container;
    }

    @Override
    public int getTanks()
    {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank)
    {
        if (tank == 0 && this.container.getCount() == 1 && this.container.getItem() instanceof ItemCanisterGeneric canister)
        {
            FluidStack fluid = canister.getFluid(this.container);
            if (fluid != null)
            {
                return fluid;
            }
        }
        return FluidStack.EMPTY;
    }

    @Override
    public int getTankCapacity(int tank)
    {
        return tank == 0 ? ItemCanisterGeneric.EMPTY - 1 : 0;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack fluid)
    {
        if (tank != 0 || fluid.isEmpty())
        {
            return false;
        }
        String name = FluidRegistryLookup.name(fluid.getFluid());
        return GCItems.canisterTypes.stream().anyMatch(canister -> name.equalsIgnoreCase(canister.getAllowedFluid()));
    }

    @Override
    public int fill(FluidStack resource, FluidAction action)
    {
        if (resource.isEmpty() || this.container.getCount() != 1
                || !(this.container.getItem() instanceof ItemCanisterGeneric current))
        {
            return 0;
        }

        int remaining = GCItemData.variant(this.container) - 1;
        String name = FluidRegistryLookup.name(resource.getFluid());
        ItemCanisterGeneric target = current;
        if (remaining >= this.getTankCapacity(0))
        {
            target = GCItems.canisterTypes.stream()
                .filter(canister -> name.equalsIgnoreCase(canister.getAllowedFluid()))
                .findFirst().orElse(null);
        }
        if (target == null || remaining <= 0 || !name.equalsIgnoreCase(target.getAllowedFluid()))
        {
            return 0;
        }

        remaining = Math.min(remaining, this.getTankCapacity(0));
        int filled = Math.min(remaining, resource.getAmount());
        if (action.execute())
        {
            if (target != current)
            {
                this.container = this.container.transmuteCopy(target);
            }
            GCItemData.setLegacyMetadata(this.container, remaining + 1 - filled);
        }
        return filled;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action)
    {
        FluidStack stored = this.getFluidInTank(0);
        if (resource.isEmpty() || !stored.isFluidEqual(resource))
        {
            return FluidStack.EMPTY;
        }
        return this.drain(resource.getAmount(), action);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action)
    {
        FluidStack stored = this.getFluidInTank(0);
        if (maxDrain <= 0 || stored.isEmpty())
        {
            return FluidStack.EMPTY;
        }

        int drained = Math.min(stored.getAmount(), maxDrain);
        if (action.execute())
        {
            int remaining = stored.getAmount() - drained;
            if (remaining == 0 && GCItems.oilCanister != null && !this.container.is(GCItems.oilCanister))
            {
                this.container = this.container.transmuteCopy(GCItems.oilCanister);
            }
            GCItemData.setLegacyMetadata(this.container, ItemCanisterGeneric.EMPTY - remaining);
        }
        return new FluidStack(stored, drained);
    }

    @Override
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> capability, @Nullable Direction facing)
    {
        return ForgeCapabilities.FLUID_HANDLER_ITEM.orEmpty(capability, this.capability);
    }
}
