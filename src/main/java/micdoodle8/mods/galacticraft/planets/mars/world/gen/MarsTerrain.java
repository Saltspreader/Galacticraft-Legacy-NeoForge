/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.world.gen;

import java.util.Random;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.perlin.generator.GradientNoise;
import micdoodle8.mods.galacticraft.core.world.gen.EnumCraterSize;
import micdoodle8.mods.galacticraft.planets.mars.blocks.MarsBlocks;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

final class MarsTerrain
{
    static final int HEIGHT = 256;
    private static final int CHUNK_SIZE = 16;
    private static final double MAIN_FEATURE_FILTER_MOD = 4;
    private static final double LARGE_FEATURE_FILTER_MOD = 8;
    private static final double SMALL_FEATURE_FILTER_MOD = 8;
    private final Random rand;
    private final BlockState stone = LegacyBlockMetadata.stateFor(MarsBlocks.marsBlock, 9);
    private final BlockState dirt = LegacyBlockMetadata.stateFor(MarsBlocks.marsBlock, 6);
    private final BlockState surface = LegacyBlockMetadata.stateFor(MarsBlocks.marsBlock, 5);
    private final BlockState[] states = new BlockState[CHUNK_SIZE * CHUNK_SIZE * HEIGHT];
    private final GradientNoise noiseGen1;
    private final GradientNoise noiseGen2;
    private final GradientNoise noiseGen3;
    private final GradientNoise noiseGen4;
    private final GradientNoise noiseGen5;
    private final GradientNoise noiseGen6;
    private final GradientNoise noiseGen7;

    MarsTerrain(long seed, int chunkX, int chunkZ)
    {
        this.rand = new Random(seed);
        this.noiseGen1 = new GradientNoise(this.rand.nextLong(), 4, 0.25D);
        this.noiseGen2 = new GradientNoise(this.rand.nextLong(), 4, 0.25D);
        this.noiseGen3 = new GradientNoise(this.rand.nextLong(), 4, 0.25D);
        this.noiseGen4 = new GradientNoise(this.rand.nextLong(), 2, 0.25D);
        this.noiseGen5 = new GradientNoise(this.rand.nextLong(), 1, 0.25D);
        this.noiseGen6 = new GradientNoise(this.rand.nextLong(), 1, 0.25D);
        this.noiseGen7 = new GradientNoise(this.rand.nextLong(), 1, 0.25D);
        this.rand.setSeed(chunkX * 341873128712L + chunkZ * 132897987541L);
        this.generateTerrain(chunkX, chunkZ);
        this.createCraters(chunkX, chunkZ);
        this.replaceSurface(chunkX, chunkZ);
    }

    BlockState getBlockState(int x, int y, int z)
    {
        BlockState state = this.states[(x * CHUNK_SIZE + z) * HEIGHT + y];
        return state == null ? Blocks.AIR.defaultBlockState() : state;
    }

    int surfaceHeight(int x, int z)
    {
        for (int y = HEIGHT - 1; y >= 0; y--)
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
        this.states[(x * CHUNK_SIZE + z) * HEIGHT + y] = state;
    }

    private void replaceSurface(int chunkX, int chunkZ)
    {
        this.noiseGen4.setFrequencyAll(0.0625D);
        for (int x = 0; x < CHUNK_SIZE; x++)
        {
            for (int z = 0; z < CHUNK_SIZE; z++)
            {
                int surfaceDepth = (int) (this.noiseGen4.evalNoise(chunkX * 16 + x, chunkZ * 16 + z) / 3.0D + 3.0D + this.rand.nextDouble() * 0.25D);
                int remaining = -1;
                for (int y = HEIGHT - 2; y >= 0; y--)
                {
                    if (y <= this.rand.nextInt(5))
                    {
                        this.setBlockState(x, y, z, Blocks.BEDROCK.defaultBlockState());
                        continue;
                    }
                    BlockState state = this.getBlockState(x, y, z);
                    if (state.isAir())
                    {
                        remaining = -1;
                    }
                    else if (state == this.stone && remaining == -1)
                    {
                        remaining = surfaceDepth;
                        this.setBlockState(x, y, z, surfaceDepth <= 0
                            ? (y >= 19 ? Blocks.AIR.defaultBlockState() : this.stone)
                            : (y >= 19 ? this.surface : this.dirt));
                    }
                    else if (state == this.stone && remaining > 0)
                    {
                        remaining--;
                        this.setBlockState(x, y, z, this.dirt);
                    }
                }
            }
        }
    }

    private void generateTerrain(int chunkX, int chunkZ)
    {
        this.noiseGen1.setFrequencyAll(0.014999999664723873D);
        this.noiseGen2.setFrequencyAll(0.0030000000474999913D);
        this.noiseGen3.setFrequencyAll(0.01D);
        this.noiseGen4.setFrequencyAll(0.01D);
        this.noiseGen5.setFrequencyAll(0.01D);
        this.noiseGen6.setFrequencyAll(0.0010000000474974513D);
        this.noiseGen7.setFrequencyAll(0.004999999888241291D);

        for (int x = 0; x < CHUNK_SIZE; x++)
        {
            for (int z = 0; z < CHUNK_SIZE; z++)
            {
                final double baseHeight = this.noiseGen1.evalNoise(chunkX * 16 + x, chunkZ * 16 + z) * 12;
                final double smallHillHeight = this.noiseGen2.evalNoise(chunkX * 16 + x, chunkZ * 16 + z) * 26;
                double mountainHeight = Math.abs(this.noiseGen3.evalNoise(chunkX * 16 + x, chunkZ * 16 + z));
                double valleyHeight = Math.abs(this.noiseGen4.evalNoise(chunkX * 16 + x, chunkZ * 16 + z));
                final double featureFilter = this.noiseGen5.evalNoise(chunkX * 16 + x, chunkZ * 16 + z) * MAIN_FEATURE_FILTER_MOD;
                final double largeFilter = this.noiseGen6.evalNoise(chunkX * 16 + x, chunkZ * 16 + z) * LARGE_FEATURE_FILTER_MOD;
                final double smallFilter = this.noiseGen7.evalNoise(chunkX * 16 + x, chunkZ * 16 + z) * SMALL_FEATURE_FILTER_MOD - 0.5;
                mountainHeight = this.lerp(smallHillHeight, mountainHeight * 95, this.fade(this.clamp(mountainHeight * 2, 0, 1)));
                valleyHeight = this.lerp(smallHillHeight, valleyHeight * 50 - 50 + 9, this.fade(this.clamp((valleyHeight + 2) * 4, 0, 1)));

                double yDev = this.lerp(valleyHeight, mountainHeight, this.fade(largeFilter));
                yDev = this.lerp(smallHillHeight, yDev, smallFilter);
                yDev = this.lerp(baseHeight, yDev, featureFilter);

                for (int y = 0; y < HEIGHT - 1; y++)
                {
                    if (y < 93 + yDev)
                    {
                        this.setBlockState(x, y, z, this.stone);
                    }
                }
            }
        }
    }

    private double lerp(double d1, double d2, double t)
    {
        if (t < 0.0)
        {
            return d1;
        }
        if (t > 1.0)
        {
            return d2;
        } else
        {
            return d1 + (d2 - d1) * t;
        }
    }

    private double fade(double n)
    {
        return n * n * n * (n * (n * 6 - 15) + 10);
    }

    private double clamp(double x, double min, double max)
    {
        if (x < min)
        {
            return min;
        }
        if (x > max)
        {
            return max;
        }
        return x;
    }

    private void createCraters(int chunkX, int chunkZ)
    {
        this.noiseGen5.setFrequencyAll(0.014999999664723873D);
        for (int cx = chunkX - 2; cx <= chunkX + 2; cx++)
        {
            for (int cz = chunkZ - 2; cz <= chunkZ + 2; cz++)
            {
                for (int x = 0; x < CHUNK_SIZE; x++)
                {
                    for (int z = 0; z < CHUNK_SIZE; z++)
                    {
                        if (Math.abs(this.randFromPoint(cx * 16 + x, (cz * 16 + z) * 1000)) < this.noiseGen5.evalNoise(cx * 16 + x, cz * 16 + z) / 2000)
                        {
                            final Random random = new Random(cx * 16 + x + (cz * 16 + z) * 5000);
                            final EnumCraterSize cSize = EnumCraterSize.sizeArray[random.nextInt(EnumCraterSize.sizeArray.length)];
                            final int size = random.nextInt(cSize.MAX_SIZE - cSize.MIN_SIZE) + cSize.MIN_SIZE + 15;
                            this.makeCrater(cx * 16 + x, cz * 16 + z, chunkX * 16, chunkZ * 16, size);
                        }
                    }
                }
            }
        }
    }

    private void makeCrater(int craterX, int craterZ, int chunkX, int chunkZ, int size)
    {
        for (int x = 0; x < CHUNK_SIZE; x++)
        {
            for (int z = 0; z < CHUNK_SIZE; z++)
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
