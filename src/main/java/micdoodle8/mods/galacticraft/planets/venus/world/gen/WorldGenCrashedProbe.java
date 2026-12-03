/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.world.gen;

import java.util.Random;
import micdoodle8.mods.galacticraft.core.event.LootHandlerGC;
import micdoodle8.mods.galacticraft.planets.venus.VenusBlocks;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityCrashedProbe;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.WorldGenerator;

public class WorldGenCrashedProbe extends WorldGenerator
{

    public WorldGenCrashedProbe()
    {
    }

    @Override
    public boolean generate(Level worldIn, Random rand, BlockPos position)
    {
        return this.generate((LevelAccessor) worldIn, rand, position);
    }

    public boolean generate(LevelAccessor worldIn, Random rand, BlockPos position)
    {
        for (; position.getY() > worldIn.getMinY() + 8 && worldIn.isEmptyBlock(position); position = position.below())
        {
            ;
        }

        if (worldIn.isEmptyBlock(position) || position.getY() <= worldIn.getMinY() + 8)
        {
            return false;
        }

        int radius = 5 + rand.nextInt(4);
        int radiusSq = radius * radius;

        // Check this crater doesn't cut into a mountain
        for (int poolX = -radius; poolX <= radius; poolX++)
        {
            for (int poolY = -radius; poolY <= Math.min(worldIn.getMaxY() - position.getY(), 50); poolY++)
            {
                for (int poolZ = -radius; poolZ <= radius; poolZ++)
                {
                    BlockPos pos = new BlockPos(poolX + position.getX(), poolY + position.getY(), poolZ + position.getZ());
                    if (poolY > 15 && !worldIn.getBlockState(pos).isAir())
                    {
                        return false;
                    }
                }
            }
        }

        for (int poolX = -radius - 1; poolX <= radius + 1; poolX++)
        {
            for (int poolY = -radius - 1; poolY <= worldIn.getMaxY() - position.getY(); poolY++)
            {
                for (int poolZ = -radius - 1; poolZ <= radius + 1; poolZ++)
                {
                    int distance = poolX * poolX + Math.min(0, poolY) * Math.min(0, poolY) + poolZ * poolZ;

                    BlockPos pos = new BlockPos(poolX + position.getX(), poolY + position.getY(), poolZ + position.getZ());
                    if (distance <= radiusSq)
                    {
                        worldIn.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                    } else if (worldIn.getBlockState(pos).getBlock() == VenusBlocks.venusBlock && poolY < 0 && rand.nextInt(5) == 0)
                    {
                        worldIn.setBlock(pos, VenusBlocks.scorchedRock.defaultBlockState(), 2);
                    }
                }
            }
        }

        BlockPos blockpos = position.offset(0, -radius + 1, 0);
        worldIn.setBlock(blockpos, VenusBlocks.crashedProbe.defaultBlockState(), 3);
        if (worldIn.getBlockEntity(blockpos) instanceof TileEntityCrashedProbe probe)
        {
            for (int i = 0; i < probe.getContainerSize(); ++i)
            {
                // Clear contents
                probe.setItem(i, ItemStack.EMPTY);
            }

            probe.setLootTable(LootHandlerGC.TABLE_CRASHED_PROBE, rand.nextLong());
            probe.setDropCore();
        }

        return true;
    }
}
