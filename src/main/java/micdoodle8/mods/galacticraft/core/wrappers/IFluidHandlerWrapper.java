/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.wrappers;

import java.util.List;
import net.minecraft.core.Direction;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.templates.FluidTank;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;


public interface IFluidHandlerWrapper
{

    int fill(Direction from, FluidStack resource, boolean doFill);

    FluidStack drain(Direction from, FluidStack resource, boolean doDrain);

    FluidStack drain(Direction from, int maxDrain, boolean doDrain);

    boolean canFill(Direction from, Fluid fluid);

    boolean canDrain(Direction from, Fluid fluid);

    FluidTankSnapshot[] getTankInfo(Direction from);

    /** The local tanks mutated by fill and drain. Network pipes have separate buffer state. */
    default List<FluidTank> getTransferTanks()
    {
        return List.of();
    }
}
