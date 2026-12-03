/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

/** A block whose supported faces differ from the support provided by its collision shape. */
public interface IBlockFaceSupport
{
    boolean supportsBlockFace(BlockState state, BlockGetter world, BlockPos pos, Direction face);

    static boolean isSturdy(BlockState state, BlockGetter world, BlockPos pos, Direction face)
    {
        if (state.getBlock() instanceof IBlockFaceSupport customSupport)
        {
            return customSupport.supportsBlockFace(state, world, pos, face);
        }
        return state.isFaceSturdy(world, pos, face);
    }

    static boolean isSturdy(BlockGetter world, BlockPos pos, Direction face, boolean unloadedFallback)
    {
        if (world.isOutsideBuildHeight(pos) || (world instanceof LevelReader level && !level.hasChunkAt(pos)))
        {
            return unloadedFallback;
        }
        return isSturdy(world.getBlockState(pos), world, pos, face);
    }
}
