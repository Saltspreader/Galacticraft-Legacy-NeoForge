/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.prefab.world.gen;

import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Places Galacticraft terrain and structures into an existing level. */
public abstract class WorldGenerator
{
    private final int placementFlags;

    protected WorldGenerator()
    {
        this(false);
    }

    protected WorldGenerator(boolean notifyNeighbors)
    {
        this.placementFlags = notifyNeighbors ? Block.UPDATE_ALL : Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    }

    public abstract boolean generate(Level level, Random random, BlockPos origin);

    protected void setBlockAndNotifyAdequately(Level level, BlockPos pos, BlockState state)
    {
        level.setBlock(pos, state, this.placementFlags);
    }
}
