/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;

/**
 * Implement into tile entities that can attack to landing pads. It is
 * recommended that you check if the landing pad at the provided coordinates is
 * valid for connection.
 */
public interface ILandingPadAttachable
{

    /**
     * Determines if this tile can connect to the landing pad at the provided
     * coordinates.
     *
     * @param world World the tiles are located in
     * @param pos Coordinate the landing pad is located at
     * @return True if the block can attach to the landing pad, false if not
     */
    boolean canAttachToLandingPad(BlockGetter world, BlockPos pos);
}
