/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.world.gen;

import java.util.Random;
import micdoodle8.mods.galacticraft.planets.venus.VenusAcid;
import micdoodle8.mods.galacticraft.planets.venus.VenusBlocks;
import micdoodle8.mods.galacticraft.planets.venus.blocks.BlockBasicVenus;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.WorldGenerator;

public class WorldGenVaporPool extends WorldGenerator
{

    public WorldGenVaporPool()
    {
    }

    @Override
    public boolean generate(Level worldIn, Random rand, BlockPos position)
    {
        return this.generate((LevelAccessor) worldIn, rand, position);
    }

    public boolean generate(LevelAccessor worldIn, Random rand, BlockPos position)
    {
        if (position.getY() <= 4)
        {
            return false;
        }

        BlockState venusSoft = VenusBlocks.venusBlock.defaultBlockState().setValue(BlockBasicVenus.BASIC_TYPE_VENUS, BlockBasicVenus.EnumBlockBasicVenus.ROCK_SOFT);

        int radius = 5 + rand.nextInt(4);
        int radiusSq = radius * radius;
        for (int poolX = -radius; poolX <= radius; poolX++)
        {
            for (int poolY = -radius; poolY <= radius; poolY++)
            {
                for (int poolZ = -radius; poolZ <= radius; poolZ++)
                {
                    int distance = poolX * poolX + poolY * poolY + poolZ * poolZ;

                    if (distance <= radiusSq)
                    {
                        BlockPos pos = new BlockPos(poolX + position.getX(), poolY + position.getY(), poolZ + position.getZ());
                        worldIn.setBlock(pos, distance >= radiusSq - 16 ? venusSoft : (poolY <= 0 ? VenusAcid.BLOCK.get().defaultBlockState() : Blocks.AIR.defaultBlockState()),
                            distance == radiusSq ? 3 : 2);
                    }
                }
            }
        }

        boolean firstSet = false;
        for (int i = worldIn.getMaxY(); i >= position.getY() + 1; --i)
        {
            BlockPos pos = new BlockPos(position.getX(), i, position.getZ());
            if (!worldIn.getBlockState(pos).isAir())
            {
                if (!firstSet)
                {
                    worldIn.setBlock(pos, VenusBlocks.spout.defaultBlockState(), 3);
                    firstSet = true;
                } else
                {
                    worldIn.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }

        return true;
    }
}
