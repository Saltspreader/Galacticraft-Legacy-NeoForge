/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
  * Repackaged and adapted for Galacticraft on 2026-12-03.
 * Source: https://github.com/neoforged/NeoForge/tree/22e6541d5709e8dd26d283f16a000624847b68df
 */

package micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

@Deprecated(since = "1.21.9", forRemoval = true)
public class FluidResourceHandlerItemAdapter extends FluidResourceHandlerAdapter implements IFluidHandlerItem {
    private final ItemAccess itemAccess;

    public FluidResourceHandlerItemAdapter(ResourceHandler<FluidResource> handler, ItemAccess itemAccess) {
        super(handler);
        this.itemAccess = itemAccess;
    }

    @Override
    public ItemStack getContainer() {
        return itemAccess.getResource().toStack(itemAccess.getAmount());
    }
}
