/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen;

import java.util.Random;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockBasicMoon;
import micdoodle8.mods.galacticraft.core.perlin.generator.GradientNoise;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

final class MoonTerrain
{
    static final BlockState BLOCK_TOP = GCBlocks.blockMoon.defaultBlockState().setValue(BlockBasicMoon.BASIC_TYPE_MOON, BlockBasicMoon.EnumBlockBasicMoon.MOON_TURF);
    static final BlockState BLOCK_FILL = GCBlocks.blockMoon.defaultBlockState().setValue(BlockBasicMoon.BASIC_TYPE_MOON, BlockBasicMoon.EnumBlockBasicMoon.MOON_DIRT);
    static final BlockState BLOCK_LOWER = GCBlocks.blockMoon.defaultBlockState().setValue(BlockBasicMoon.BASIC_TYPE_MOON, BlockBasicMoon.EnumBlockBasicMoon.MOON_STONE);

    private final Random rand;

    private final GradientNoise noiseGen1;
    private final GradientNoise noiseGen2;
    private final GradientNoise noiseGen3;
    private final GradientNoise noiseGen4;

    private static final int CRATER_PROB = 300;

    // DO NOT CHANGE
    private static final int MID_HEIGHT = 63;
    private static final int CHUNK_SIZE_X = 16;
    static final int CHUNK_SIZE_Y = 128;
    private static final int CHUNK_SIZE_Z = 16;

    private final BlockState[] states = new BlockState[CHUNK_SIZE_X * CHUNK_SIZE_Z * CHUNK_SIZE_Y];

    MoonTerrain(long seed, int chunkX, int chunkZ)
    {
        this.rand = new Random(seed);
        this.noiseGen1 = new GradientNoise(this.rand.nextLong(), 4, 0.25D);
        this.noiseGen2 = new GradientNoise(this.rand.nextLong(), 4, 0.25D);
        this.noiseGen3 = new GradientNoise(this.rand.nextLong(), 1, 0.25D);
        this.noiseGen4 = new GradientNoise(this.rand.nextLong(), 1, 0.25D);
        this.rand.setSeed(chunkX * 341873128712L + chunkZ * 132897987541L);
        this.setBlocksInChunk(chunkX, chunkZ);
        this.createCraters(chunkX, chunkZ);
        this.replaceSurface(chunkX, chunkZ);
    }

    BlockState getBlockState(int x, int y, int z)
    {
        BlockState state = this.states[index(x, y, z)];
        return state == null ? Blocks.AIR.defaultBlockState() : state;
    }

    int surfaceHeight(int x, int z)
    {
        for (int y = CHUNK_SIZE_Y - 1; y >= 0; y--)
        {
            if (!this.getBlockState(x, y, z).isAir())
            {
                return y + 1;
            }
        }
        return 0;
    }

    private void setBlockState(int x, int y, int z, BlockState state)
    {
        this.states[index(x, y, z)] = state;
    }

    private static int index(int x, int y, int z)
    {
        return (x * CHUNK_SIZE_Z + z) * CHUNK_SIZE_Y + y;
    }

    private void setBlocksInChunk(int chunkX, int chunkZ)
    {
        this.noiseGen1.setFrequencyAll(0.012500000186264515D);
        this.noiseGen2.setFrequencyAll(0.014999999664723873D);
        this.noiseGen3.setFrequencyAll(0.0D);
        this.noiseGen4.setFrequencyAll(0.019999999552965164D);

        for (int x = 0; x < CHUNK_SIZE_X; x++)
        {
            for (int z = 0; z < CHUNK_SIZE_Z; z++)
            {
                final double d = this.noiseGen1.evalNoise(x + chunkX * 16, z + chunkZ * 16) * 8;
                final double d2 = this.noiseGen2.evalNoise(x + chunkX * 16, z + chunkZ * 16) * 24;
                double d3 = this.noiseGen3.evalNoise(x + chunkX * 16, z + chunkZ * 16) - 0.1;
                d3 *= 4;

                double yDev;

                if (d3 < 0.0D)
                {
                    yDev = d;
                } else if (d3 > 1.0D)
                {
                    yDev = d2;
                } else
                {
                    yDev = d + (d2 - d) * d3;
                }

                for (int y = 0; y < CHUNK_SIZE_Y; y++)
                {
                    if (y < MID_HEIGHT + yDev)
                    {
                        this.setBlockState(x, y, z, BLOCK_LOWER);
                    }
                }
            }
        }
    }

    private void replaceSurface(int x, int z)
    {
        final int var5 = 20;
        for (int i = 0; i < 16; ++i)
        {
            for (int j = 0; j < 16; ++j)
            {
                final int var12 = (int) (this.noiseGen4.evalNoise(i + x * 16, j * z * 16) / 3.0D + 3.0D + this.rand.nextDouble() * 0.25D);
                int var13 = -1;
                BlockState state0 = BLOCK_TOP;
                BlockState state1 = BLOCK_FILL;

                for (int var16 = 127; var16 >= 0; --var16)
                {
                    if (var16 <= this.rand.nextInt(5))
                    {
                        this.setBlockState(i, var16, j, Blocks.BEDROCK.defaultBlockState());
                    } else
                    {
                        BlockState var18 = this.getBlockState(i, var16, j);
                        if (Blocks.AIR == var18.getBlock())
                        {
                            var13 = -1;
                        } else if (var18 == BLOCK_LOWER)
                        {
                            if (var13 == -1)
                            {
                                if (var12 <= 0)
                                {
                                    state0 = Blocks.AIR.defaultBlockState();
                                    state1 = BLOCK_LOWER;
                                } else if (var16 >= var5 - -16 && var16 <= var5 + 1)
                                {
                                    state0 = BLOCK_FILL;
                                }

                                var13 = var12;

                                if (var16 >= var5 - 1)
                                {
                                    this.setBlockState(i, var16, j, state0);
                                } else if (var16 < var5 - 1 && var16 >= var5 - 2)
                                {
                                    this.setBlockState(i, var16, j, state1);
                                }
                            } else if (var13 > 0)
                            {
                                --var13;
                                this.setBlockState(i, var16, j, state1);
                            }
                        }
                    }
                }
            }
        }
    }

    private void createCraters(int chunkX, int chunkZ)
    {
        for (int cx = chunkX - 2; cx <= chunkX + 2; cx++)
        {
            for (int cz = chunkZ - 2; cz <= chunkZ + 2; cz++)
            {
                for (int x = 0; x < CHUNK_SIZE_X; x++)
                {
                    for (int z = 0; z < CHUNK_SIZE_Z; z++)
                    {
                        if (Math.abs(this.randFromPoint(cx * 16 + x, (cz * 16 + z) * 1000)) < this.noiseGen4.evalNoise(x * CHUNK_SIZE_X + x, cz * CHUNK_SIZE_Z + z)
                            / CRATER_PROB)
                        {
                            final Random random = new Random(cx * 16 + x + (cz * 16 + z) * 5000);
                            final EnumCraterSize cSize = EnumCraterSize.sizeArray[random.nextInt(EnumCraterSize.sizeArray.length)];
                            final int size = random.nextInt(cSize.MAX_SIZE - cSize.MIN_SIZE) + cSize.MIN_SIZE;
                            this.makeCrater(cx * 16 + x, cz * 16 + z, chunkX * 16, chunkZ * 16, size);
                        }
                    }
                }
            }
        }
    }

    private void makeCrater(int craterX, int craterZ, int chunkX, int chunkZ, int size)
    {
        for (int x = 0; x < CHUNK_SIZE_X; x++)
        {
            for (int z = 0; z < CHUNK_SIZE_Z; z++)
            {
                double xDev = craterX - (chunkX + x);
                double zDev = craterZ - (chunkZ + z);
                if (xDev * xDev + zDev * zDev < size * size)
                {
                    xDev /= size;
                    zDev /= size;
                    final double sqrtY = xDev * xDev + zDev * zDev;
                    double yDev = sqrtY * sqrtY * 6;
                    yDev = 5 - yDev;
                    int helper = 0;
                    for (int y = 127; y > 0; y--)
                    {
                        if (Blocks.AIR != this.getBlockState(x, y, z).getBlock() && helper <= yDev)
                        {
                            this.setBlockState(x, y, z, Blocks.AIR.defaultBlockState());
                            helper++;
                        }
                        if (helper > yDev)
                        {
                            break;
                        }
                    }
                }
            }
        }
    }

    private double randFromPoint(int x, int z)
    {
        int n;
        n = x + z * 57;
        n = n << 13 ^ n;
        return 1.0 - (n * (n * n * 15731 + 789221) + 1376312589 & 0x7fffffff) / 1073741824.0;
    }

}
