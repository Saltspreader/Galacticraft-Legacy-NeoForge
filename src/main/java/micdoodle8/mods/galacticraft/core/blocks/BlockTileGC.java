/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public abstract class BlockTileGC extends BlockAdvanced implements EntityBlock
{
    public BlockTileGC(Properties properties)
    {
        super(properties);
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int parameter)
    {
        super.triggerEvent(state, level, pos, id, parameter);
        BlockEntity tile = level.getBlockEntity(pos);
        return tile != null && tile.triggerEvent(id, parameter);
    }
}
