/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
  * Repackaged and adapted for Galacticraft on 2026-12-03.
 * Source: https://github.com/neoforged/NeoForge/tree/22e6541d5709e8dd26d283f16a000624847b68df
 */

package micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.templates;

import net.neoforged.neoforge.fluids.FluidStack;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.transfer.VoidingResourceHandler;

/**
 * VoidFluidHandler is a template fluid handler that can be filled indefinitely without ever getting full.
 * It does not store fluid that gets filled into it, but "destroys" it upon receiving it.
 *
 * @deprecated Use {@link VoidingResourceHandler} instead.
 */
@Deprecated(since = "1.21.9", forRemoval = true)
public class VoidFluidHandler implements IFluidHandler {
    public static final VoidFluidHandler INSTANCE = new VoidFluidHandler();

    public VoidFluidHandler() {}

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return FluidStack.EMPTY;
    }

    @Override
    public int getTankCapacity(int tank) {
        return Integer.MAX_VALUE;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return true;
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        return resource.getAmount();
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        return FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        return FluidStack.EMPTY;
    }
}
