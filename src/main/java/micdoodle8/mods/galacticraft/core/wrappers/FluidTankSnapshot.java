package micdoodle8.mods.galacticraft.core.wrappers;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;

public record FluidTankSnapshot(FluidStack fluid, int capacity)
{
    public FluidTankSnapshot(IFluidTank tank)
    {
        this(tank.getFluid().copy(), tank.getCapacity());
    }
}
