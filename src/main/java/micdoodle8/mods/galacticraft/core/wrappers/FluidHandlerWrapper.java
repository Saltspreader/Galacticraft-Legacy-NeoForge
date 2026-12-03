/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.wrappers;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

public final class FluidHandlerWrapper implements IFluidHandler
{
    private final IFluidHandlerWrapper wrapper;
    private final Direction side;

    public FluidHandlerWrapper(IFluidHandlerWrapper wrapper, Direction side)
    {
        this.wrapper = wrapper;
        this.side = side;
    }

    @Override
    public int getTanks()
    {
        FluidTankSnapshot[] tanks = this.wrapper.getTankInfo(this.side);
        return tanks == null ? 0 : tanks.length;
    }

    private FluidTankSnapshot tank(int index)
    {
        FluidTankSnapshot[] tanks = this.wrapper.getTankInfo(this.side);
        return tanks != null && index >= 0 && index < tanks.length ? tanks[index] : null;
    }

    @Override
    public FluidStack getFluidInTank(int index)
    {
        FluidTankSnapshot tank = this.tank(index);
        return tank == null || tank.fluid() == null ? FluidStack.EMPTY : tank.fluid().copy();
    }

    @Override
    public int getTankCapacity(int index)
    {
        FluidTankSnapshot tank = this.tank(index);
        return tank == null ? 0 : tank.capacity();
    }

    @Override
    public boolean isFluidValid(int index, FluidStack resource)
    {
        FluidTankSnapshot tank = this.tank(index);
        return tank != null && !resource.isEmpty() && this.wrapper.canFill(this.side, resource.getFluid())
            && (tank.fluid() == null || tank.fluid().isEmpty() || tank.fluid().isFluidEqual(resource));
    }

    @Override
    public int fill(FluidStack resource, FluidAction action)
    {
        return resource.isEmpty() || !this.wrapper.canFill(this.side, resource.getFluid())
            ? 0 : this.wrapper.fill(this.side, resource, action.execute());
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action)
    {
        if (resource.isEmpty() || !this.wrapper.canDrain(this.side, resource.getFluid()))
        {
            return FluidStack.EMPTY;
        }
        FluidStack drained = this.wrapper.drain(this.side, resource, action.execute());
        return drained == null ? FluidStack.EMPTY : drained;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action)
    {
        if (maxDrain <= 0 || !this.wrapper.canDrain(this.side, null))
        {
            return FluidStack.EMPTY;
        }
        FluidStack drained = this.wrapper.drain(this.side, maxDrain, action.execute());
        return drained == null ? FluidStack.EMPTY : drained;
    }

    public static final class Sided
    {
        private final Map<Direction, LazyOptional<IFluidHandler>> handlers = new HashMap<>();

        public LazyOptional<IFluidHandler> get(IFluidHandlerWrapper wrapper, Direction side)
        {
            return this.handlers.computeIfAbsent(side, key -> LazyOptional.of(() -> new FluidHandlerWrapper(wrapper, key)));
        }

        public void invalidate()
        {
            var invalidated = java.util.List.copyOf(this.handlers.values());
            this.handlers.clear();
            invalidated.forEach(LazyOptional::invalidate);
        }
    }
}
