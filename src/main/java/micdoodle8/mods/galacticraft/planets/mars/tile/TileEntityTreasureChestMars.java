/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.tile;

import micdoodle8.mods.galacticraft.core.tile.TileEntityTreasureChest;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityTreasureChestMars extends TileEntityTreasureChest
{

    public TileEntityTreasureChestMars(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.TREASURE_CHEST_TIER_2.get(), pos, state, 2);
    }
}
