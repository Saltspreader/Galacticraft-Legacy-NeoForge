/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.util;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class RedstoneUtil
{

    /**
     * Returns true if the block is being directly powered with a redstone wire,
     * lever, etc (generally only used by actual redstone components for onward
     * transmission of redstone signal)
     */
    public static boolean isBlockReceivingDirectRedstone(Level w, BlockPos pos)
    {
        if (w == null)
        {
            return false;
        }

        // Check up/down without chunk load test first
        if (getStrongPower(w, pos.below(), Direction.DOWN) > 0)
        {
            return true;
        }
        if (getStrongPower(w, pos.above(), Direction.UP) > 0)
        {
            return true;
        }

        for (Direction facing : java.util.List.of(Direction.SOUTH, Direction.WEST, Direction.NORTH, Direction.EAST))
        {
            if (getStrongPower_NoChunkLoad(w, pos.relative(facing), facing) > 0)
            {
                return true;
            }
        }

        return false;
    }

    /**
     * Is this block powering in the specified direction Args: x, y, z,
     * direction
     */
    public static int getStrongPower(Level w, BlockPos pos, Direction side)
    {
        BlockState bs = w.getBlockState(pos);
        return bs.getDirectSignal(w, pos, side);
    }

    public static int getStrongPower_NoChunkLoad(Level w, BlockPos pos, Direction side)
    {
        if (!w.hasChunkAt(pos))
        {
            return 0;
        }
        BlockState bs = w.getBlockState(pos);
        return bs.getDirectSignal(w, pos, side);
    }

    /**
     * Returns true if the block is being INDIRECTLY powered e.g by redstone
     * passing through another block (similar to how a vanilla piston or
     * redstone lamp responds)
     * 
     * INEFFICIENT: (almost as bad as Vanilla!) examines redstone status of 30
     * nearby blocks if there is no redstone power
     * 
     * Note: if the calling block is itself a redstone emitter (!!) its redstone
     * output to neighbours will be ignored
     */
    public static boolean isBlockReceivingRedstone(Level w, BlockPos pos)
    {
        if (w == null)
        {
            return false;
        }

        // Check up/down without chunk load test first
        if (getRedstonePowerIndirect(w, pos.above(1), Direction.UP) > 0)
        {
            return true;
        }
        if (getRedstonePowerIndirect(w, pos.below(1), Direction.DOWN) > 0)
        {
            return true;
        }

        for (Direction facing : java.util.List.of(Direction.SOUTH, Direction.WEST, Direction.NORTH, Direction.EAST))
        {
            if (getRedstonePowerIndirect_NoChunkLoad(w, pos.relative(facing), facing) > 0)
            {
                return true;
            }
        }
        return false;
    }

    public static int getRedstonePowerIndirect_NoChunkLoad(Level w, BlockPos pos, Direction side)
    {
        if (!w.hasChunkAt(pos))
        {
            return 0;
        }
        return getRedstonePowerIndirect(w, pos, side);
    }

    public static int getRedstonePowerIndirect(Level w, BlockPos pos, Direction facing)
    {
        BlockState bs = w.getBlockState(pos);
        if (bs.isAir())
        {
            return 0;
        }
        return bs.shouldCheckWeakPower(w, pos, facing) ? getNeighbourPower_NoChunkLoad(w, pos, facing.getOpposite()) : bs.getSignal(w, pos, facing);
    }

    /**
     * Similar to the vanilla method getStrongPower(BlockPos pos) but more
     * efficient - doesn't backtrack, so 15% faster (also the low level code
     * here is faster...)
     */
    public static int getNeighbourPower_NoChunkLoad(Level w, BlockPos pos, Direction skip)
    {
        int i = 0;
        int p;
        BlockState bs;
        BlockPos sidePos;

        if (skip != Direction.DOWN)
        {
            sidePos = pos.offset(0, -1, 0);
            bs = w.getBlockState(sidePos);
            i = bs.getDirectSignal(w, sidePos, Direction.DOWN);
            if (i >= 15)
            {
                return i;
            }
        }

        if (skip != Direction.UP)
        {
            sidePos = pos.offset(0, 1, 0);
            bs = w.getBlockState(sidePos);
            p = bs.getDirectSignal(w, sidePos, Direction.UP);
            if (p >= 15)
            {
                return p;
            }
            if (p > i)
                i = p;
        }

        for (Direction side : java.util.List.of(Direction.SOUTH, Direction.WEST, Direction.NORTH, Direction.EAST))
        {
            if (side == skip)
            {
                continue;
            }
            sidePos = pos.relative(side);
            if (!w.hasChunkAt(sidePos))
            {
                continue;
            }

            bs = w.getBlockState(sidePos);
            p = bs.getDirectSignal(w, sidePos, side);
            if (p >= 15)
            {
                return p;
            }
            if (p > i)
                i = p;
        }

        return i;
    }
}
