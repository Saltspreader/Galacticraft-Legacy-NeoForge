/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.blocks.BlockConcealedDetector;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class TileEntityPlayerDetector extends BlockEntity
{
    private int ticks = 24;
    private boolean result;

    public TileEntityPlayerDetector(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.PLAYER_DETECTOR.get(), pos, state);
    }

    public void tick(ServerLevel level, BlockPos pos, BlockState state)
    {
        if (++this.ticks < 25)
        {
            return;
        }
        this.ticks = 0;
        if (!(state.getBlock() instanceof BlockConcealedDetector block))
        {
            return;
        }

        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        AABB bounds = switch (state.getValue(BlockConcealedDetector.FACING))
        {
            case 0 -> new AABB(x - 6.5, y - 6, z - 14, x + 7.5, y + 2, z);
            case 1 -> new AABB(x + 1, y - 6, z - 6.5, x + 15, y + 2, z + 7.5);
            case 2 -> new AABB(x - 6.5, y - 6, z + 1, x + 7.5, y + 2, z + 15);
            case 3 -> new AABB(x - 14, y - 6, z - 6.5, x, y + 2, z + 7.5);
            default -> throw new IllegalStateException("Invalid detector facing");
        };
        if (this.result)
        {
            bounds = bounds.inflate(3);
        }
        this.result = !level.getEntitiesOfClass(Player.class, bounds).isEmpty();
        block.updateState(level, pos, this.result);
    }

    public boolean detectingPlayer()
    {
        return this.result;
    }
}
