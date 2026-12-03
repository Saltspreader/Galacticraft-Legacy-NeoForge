package micdoodle8.mods.galacticraft.core.wrappers;

import net.neoforged.neoforge.fluids.FluidStack;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.IFluidTank;

public record FluidTankSnapshot(FluidStack fluid, int capacity)
{
    public FluidTankSnapshot(IFluidTank tank)
    {
        this(tank.getFluid().copy(), tank.getCapacity());
    }
}
