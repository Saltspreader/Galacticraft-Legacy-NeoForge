/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.block;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * If block requires updates when oxygen is added and removed, implement this
 * into your block class.
 * 
 * It is recommended that blocks implementing this should be set to tick
 * randomly, and should override @updateTick() also to carry out oxygen checks.
 */
public interface IOxygenReliantBlock
{

    void onOxygenRemoved(Level world, BlockPos pos, BlockState currentState);

    void onOxygenAdded(Level world, BlockPos pos, BlockState currentState);
}
