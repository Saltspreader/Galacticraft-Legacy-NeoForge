/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.tile;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.planets.venus.client.fx.VenusParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class TileEntitySpout extends BlockEntity
{
    public TileEntitySpout(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.VENUS_SPOUT.get(), pos, state);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, TileEntitySpout spout)
    {
        RandomSource random = level.getRandom();
        if (random.nextInt(400) != 0 || !level.isEmptyBlock(pos.above()))
        {
            return;
        }
        double x = pos.getX() + 0.45 + random.nextDouble() * 0.1;
        double y = pos.getY() + 1.0;
        double z = pos.getZ() + 0.45 + random.nextDouble() * 0.1;
        int count = 4 + random.nextInt(4);
        for (int i = 0; i < count; i++)
        {
            VenusParticles.vapor(x, y, z, random.nextDouble() * 0.5 - 0.25,
                random.nextDouble() * 0.5 + 0.5, random.nextDouble() * 0.5 - 0.25);
        }
    }
}
