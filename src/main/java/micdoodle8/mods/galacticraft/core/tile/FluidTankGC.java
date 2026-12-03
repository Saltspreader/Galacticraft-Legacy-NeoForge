/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;

import net.neoforged.neoforge.fluids.FluidStack;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.templates.FluidTank;

public class FluidTankGC extends FluidTank
{
    private final BlockEntity tile;

    public FluidTankGC(int capacity, BlockEntity tile)
    {
        super(capacity);
        this.tile = tile;
    }

    public FluidTankGC(FluidStack stack, int capacity, BlockEntity tile)
    {
        super(capacity);
        this.setFluid(stack == null ? FluidStack.EMPTY : stack);
        this.tile = tile;
    }

    public BlockPos getTilePosition()
    {
        return this.tile.getBlockPos();
    }

    public BlockEntity getTile()
    {
        return this.tile;
    }
}
