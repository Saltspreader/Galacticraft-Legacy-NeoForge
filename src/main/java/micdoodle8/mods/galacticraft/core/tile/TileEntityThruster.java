/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityThruster extends BlockEntity
{
    public TileEntityThruster(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.SPIN_THRUSTER.get(), pos, state);
    }
}
