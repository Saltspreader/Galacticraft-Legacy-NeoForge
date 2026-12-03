/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.tile;

import micdoodle8.mods.galacticraft.core.tile.TileEntityTreasureChest;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityTreasureChestVenus extends TileEntityTreasureChest
{

    public TileEntityTreasureChestVenus(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.TREASURE_CHEST_TIER_3.get(), pos, state, 3);
    }
}
