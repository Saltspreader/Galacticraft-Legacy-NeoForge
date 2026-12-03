/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.world.gen;

import java.util.Random;
import micdoodle8.mods.galacticraft.planets.venus.VenusBlocks;
import micdoodle8.mods.galacticraft.planets.venus.blocks.BlockBasicVenus;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.WorldGenerator;

public class WorldGenLakesVenus extends WorldGenerator
{

    public WorldGenLakesVenus()
    {
    }

    @Override
    public boolean generate(Level worldIn, Random rand, BlockPos position)
    {
        return this.generate((LevelAccessor) worldIn, rand, position);
    }

    public boolean generate(LevelAccessor worldIn, Random rand, BlockPos position)
    {
        for (position = position.offset(-8, 0, -8); position.getY() > 5 && worldIn.isEmptyBlock(position); position = position.below())
        {
            ;
        }

        if (position.getY() <= 4)
        {
            return false;
        } else
        {
            position = position.below(4);
            boolean[] aboolean = new boolean[2048];
            int i = rand.nextInt(4) + 4;

            for (int j = 0; j < i; ++j)
            {
                double d0 = rand.nextDouble() * 6.0D + 3.0D;
                double d1 = rand.nextDouble() * 4.0D + 2.0D;
                double d2 = rand.nextDouble() * 6.0D + 3.0D;
                double d3 = rand.nextDouble() * (16.0D - d0 - 2.0D) + 1.0D + d0 / 2.0D;
                double d4 = rand.nextDouble() * (8.0D - d1 - 4.0D) + 2.0D + d1 / 2.0D;
                double d5 = rand.nextDouble() * (16.0D - d2 - 2.0D) + 1.0D + d2 / 2.0D;

                for (int l = 1; l < 15; ++l)
                {
                    for (int i1 = 1; i1 < 15; ++i1)
                    {
                        for (int j1 = 1; j1 < 7; ++j1)
                        {
                            double d6 = ((double) l - d3) / (d0 / 2.0D);
                            double d7 = ((double) j1 - d4) / (d1 / 2.0D);
                            double d8 = ((double) i1 - d5) / (d2 / 2.0D);
                            double d9 = d6 * d6 + d7 * d7 + d8 * d8;

                            if (d9 < 1.0D)
                            {
                                aboolean[(l * 16 + i1) * 8 + j1] = true;
                            }
                        }
                    }
                }
            }

            for (int k1 = 0; k1 < 16; ++k1)
            {
                for (int l2 = 0; l2 < 16; ++l2)
                {
                    for (int k = 0; k < 8; ++k)
                    {
                        boolean flag = !aboolean[(k1 * 16 + l2) * 8 + k]
                            && (k1 < 15 && aboolean[((k1 + 1) * 16 + l2) * 8 + k] || k1 > 0 && aboolean[((k1 - 1) * 16 + l2) * 8 + k] || l2 < 15 && aboolean[(k1 * 16 + l2 + 1) * 8 + k]
                                || l2 > 0 && aboolean[(k1 * 16 + (l2 - 1)) * 8 + k] || k < 7 && aboolean[(k1 * 16 + l2) * 8 + k + 1] || k > 0 && aboolean[(k1 * 16 + l2) * 8 + (k - 1)]);

                        if (flag)
                        {
                            BlockState state = worldIn.getBlockState(position.offset(k1, k, l2));

                            if (k >= 4 && state.liquid())
                            {
                                return false;
                            }

                            if (k < 4 && !state.isSolid() && !state.is(Blocks.LAVA))
                            {
                                return false;
                            }
                        }
                    }
                }
            }

            for (int l1 = 0; l1 < 16; ++l1)
            {
                for (int i3 = 0; i3 < 16; ++i3)
                {
                    for (int i4 = 0; i4 < 8; ++i4)
                    {
                        if (aboolean[(l1 * 16 + i3) * 8 + i4])
                        {
                            worldIn.setBlock(position.offset(l1, i4, i3), i4 >= 4 ? Blocks.AIR.defaultBlockState() : Blocks.LAVA.defaultBlockState(), Block.UPDATE_CLIENTS);
                        }
                    }
                }
            }

            for (int i2 = 0; i2 < 16; ++i2)
            {
                for (int j3 = 0; j3 < 16; ++j3)
                {
                    for (int j4 = 4; j4 < 8; ++j4)
                    {
                        if (aboolean[(i2 * 16 + j3) * 8 + j4])
                        {
                            BlockPos blockpos = position.offset(i2, j4 - 1, j3);

                            if (worldIn.getBlockState(blockpos).getBlock() == Blocks.DIRT && worldIn.getBrightness(LightLayer.SKY, position.offset(i2, j4, j3)) > 0)
                            {
                                if (worldIn.getBiome(blockpos).is(Biomes.MUSHROOM_FIELDS))
                                {
                                    worldIn.setBlock(blockpos, Blocks.MYCELIUM.defaultBlockState(), Block.UPDATE_CLIENTS);
                                } else
                                {
                                    worldIn.setBlock(blockpos, Blocks.GRASS_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS);
                                }
                            }
                        }
                    }
                }
            }

            for (int j2 = 0; j2 < 16; ++j2)
            {
                for (int k3 = 0; k3 < 16; ++k3)
                {
                    for (int k4 = 0; k4 < 8; ++k4)
                    {
                        boolean flag1 = !aboolean[(j2 * 16 + k3) * 8 + k4]
                            && (j2 < 15 && aboolean[((j2 + 1) * 16 + k3) * 8 + k4] || j2 > 0 && aboolean[((j2 - 1) * 16 + k3) * 8 + k4] || k3 < 15 && aboolean[(j2 * 16 + k3 + 1) * 8 + k4]
                                || k3 > 0 && aboolean[(j2 * 16 + (k3 - 1)) * 8 + k4] || k4 < 7 && aboolean[(j2 * 16 + k3) * 8 + k4 + 1] || k4 > 0 && aboolean[(j2 * 16 + k3) * 8 + (k4 - 1)]);

                        BlockState state = worldIn.getBlockState(position.offset(j2, k4, k3));
                        if (flag1 && (k4 < 4 || rand.nextInt(2) != 0) && state.isSolid())
                        {
                            worldIn.setBlock(position.offset(j2, k4, k3),
                                VenusBlocks.venusBlock.defaultBlockState().setValue(BlockBasicVenus.BASIC_TYPE_VENUS, BlockBasicVenus.EnumBlockBasicVenus.ROCK_MAGMA), Block.UPDATE_CLIENTS);
                        }
                    }
                }
            }

            return true;
        }
    }
}
