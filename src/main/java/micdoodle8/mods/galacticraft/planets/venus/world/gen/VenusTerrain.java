/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.world.gen;

import java.util.Random;
import micdoodle8.mods.galacticraft.core.perlin.generator.GradientNoise;
import micdoodle8.mods.galacticraft.planets.venus.VenusBlocks;
import micdoodle8.mods.galacticraft.planets.venus.blocks.BlockBasicVenus;
import micdoodle8.mods.galacticraft.planets.venus.blocks.BlockBasicVenus.EnumBlockBasicVenus;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;

final class VenusTerrain
{
    static final int HEIGHT = 256;
    static final int SEA_LEVEL = 63;
    private final BlockState[] states = new BlockState[16 * 16 * HEIGHT];
    private final BlockState rock = state(EnumBlockBasicVenus.ROCK_HARD);
    private final BlockState softRock = state(EnumBlockBasicVenus.ROCK_SOFT);
    private final BlockState volcanicDeposit = state(EnumBlockBasicVenus.ROCK_VOLCANIC_DEPOSIT);
    private final Random rand;
    private final GradientNoise regions;
    private final GradientNoise noiseGenSmooth1;
    private final PerlinNoise[] terrainNoise = new PerlinNoise[16];
    private final PerlinNoise[] depthNoise = new PerlinNoise[16];
    private final double[] terrainCalcs = new double[825];
    private final float[] parabolicField = new float[25];

    VenusTerrain(long seed, int chunkX, int chunkZ)
    {
        this.regions = VenusBiomeSource.regions(seed);
        this.noiseGenSmooth1 = new GradientNoise(seed, 4, 0.25D);
        this.rand = new Random(chunkX * 341873128712L + chunkZ * 132897987541L);
        var noiseRandom = new LegacyRandomSource(seed);
        for (int i = 0; i < this.terrainNoise.length; i++)
        {
            this.terrainNoise[i] = new PerlinNoise(noiseRandom);
            this.depthNoise[i] = new PerlinNoise(noiseRandom);
        }
        for (int z = -2; z <= 2; z++)
        {
            for (int x = -2; x <= 2; x++)
            {
                this.parabolicField[x + 2 + (z + 2) * 5] = (float) (10D / Math.sqrt(x * x + z * z + 0.2D));
            }
        }
        this.setBlocksInChunk(chunkX, chunkZ);
        this.replaceSurface(chunkX, chunkZ);
    }

    private static BlockState state(EnumBlockBasicVenus variant)
    {
        return VenusBlocks.venusBlock.defaultBlockState().setValue(BlockBasicVenus.BASIC_TYPE_VENUS, variant);
    }

    private static double sample(PerlinNoise[] octaves, int x, int y, int z, double scale, double yScale)
    {
        double amplitude = 1D;
        double value = 0D;
        for (PerlinNoise octave : octaves)
        {
            value += octave.get(x * scale * amplitude, y * yScale * amplitude, z * scale * amplitude) / amplitude;
            amplitude *= 0.5D;
        }
        return value;
    }

    BlockState getBlockState(int x, int y, int z)
    {
        BlockState state = this.states[(x * 16 + z) * HEIGHT + y];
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
        this.states[(x * 16 + z) * HEIGHT + y] = state;
    }

    private void replaceSurface(int chunkX, int chunkZ)
    {
        for (int x = 0; x < 16; x++)
        {
            for (int z = 0; z < 16; z++)
            {
                int blockX = (chunkX << 4) + x;
                int blockZ = (chunkZ << 4) + z;
                boolean valley = VenusBiomeSource.landform(this.regions, blockX >> 2, blockZ >> 2) == VenusBiomeSource.Landform.VALLEY;
                int depth = 2 + this.rand.nextInt(3);
                int remaining = -1;
                for (int y = HEIGHT - 1; y >= 0; y--)
                {
                    if (y <= this.rand.nextInt(5))
                    {
                        this.setBlockState(x, y, z, Blocks.BEDROCK.defaultBlockState());
                    }
                    else if (this.getBlockState(x, y, z).isAir())
                    {
                        remaining = -1;
                    }
                    else if (remaining == -1)
                    {
                        remaining = depth;
                        if (valley)
                        {
                            this.setBlockState(x, y, z, y < SEA_LEVEL - 7 - depth ? this.volcanicDeposit : this.softRock);
                        }
                        else if (y < SEA_LEVEL - 1 && y >= SEA_LEVEL - 7 - depth)
                        {
                            this.setBlockState(x, y, z, this.softRock);
                        }
                    }
                    else if (remaining > 0)
                    {
                        remaining--;
                        this.setBlockState(x, y, z, this.softRock);
                    }
                }
            }
        }
    }

    private void setBlocksInChunk(int chunkX, int chunkZ)
    {
        this.noiseGenSmooth1.setFrequencyAll(0.014999999664723873D);
        this.createLandPerBiome(chunkX * 4, chunkZ * 4);

        for (int i = 0; i < 4; ++i)
        {
            int j = i * 5;
            int k = (i + 1) * 5;

            for (int l = 0; l < 4; ++l)
            {
                int i1 = (j + l) * 33;
                int j1 = (j + l + 1) * 33;
                int k1 = (k + l) * 33;
                int l1 = (k + l + 1) * 33;

                for (int i2 = 0; i2 < 32; ++i2)
                {
                    double d0 = 0.125D;
                    double d1 = this.terrainCalcs[i1 + i2];
                    double d2 = this.terrainCalcs[j1 + i2];
                    double d3 = this.terrainCalcs[k1 + i2];
                    double d4 = this.terrainCalcs[l1 + i2];
                    double d5 = (this.terrainCalcs[i1 + i2 + 1] - d1) * d0;
                    double d6 = (this.terrainCalcs[j1 + i2 + 1] - d2) * d0;
                    double d7 = (this.terrainCalcs[k1 + i2 + 1] - d3) * d0;
                    double d8 = (this.terrainCalcs[l1 + i2 + 1] - d4) * d0;

                    for (int j2 = 0; j2 < 8; ++j2)
                    {
                        double d9 = 0.25D;
                        double d10 = d1;
                        double d11 = d2;
                        double d12 = (d3 - d1) * d9;
                        double d13 = (d4 - d2) * d9;

                        for (int k2 = 0; k2 < 4; ++k2)
                        {
                            double d14 = 0.25D;
                            double d16 = (d11 - d10) * d14;
                            double lvt_45_1_ = d10 - d16;

                            for (int l2 = 0; l2 < 4; ++l2)
                            {
                                if ((lvt_45_1_ += d16) > this.noiseGenSmooth1.evalNoise(chunkX * 16 + (i * 4 + k2), chunkZ * 16 + (l * 4 + l2)) * 20.0)
                                {
                                    this.setBlockState(i * 4 + k2, i2 * 8 + j2, l * 4 + l2, this.rock);
                                }
                            }

                            d10 += d12;
                            d11 += d13;
                        }

                        d1 += d5;
                        d2 += d6;
                        d3 += d7;
                        d4 += d8;
                    }
                }
            }
        }
    }

    private void createLandPerBiome(int x, int z)
    {
        int i = 0;

        for (int k = 0; k < 5; ++k)
        {
            for (int l = 0; l < 5; ++l)
            {
                float f2 = 0.0F;
                float f3 = 0.0F;
                float f4 = 0.0F;
                int i1 = 2;
                var center = VenusBiomeSource.landform(this.regions, x + k, z + l);

                for (int j1 = -i1; j1 <= i1; ++j1)
                {
                    for (int k1 = -i1; k1 <= i1; ++k1)
                    {
                        var neighbor = VenusBiomeSource.landform(this.regions, x + k + j1, z + l + k1);
                        float f5 = neighbor.height;
                        float f6 = neighbor.variation;

                        float f7 = this.parabolicField[j1 + 2 + (k1 + 2) * 5] / (f5 + 2.0F);

                        if (neighbor.height > center.height)
                        {
                            f7 /= 2.0F;
                        }

                        f2 += f6 * f7;
                        f3 += f5 * f7;
                        f4 += f7;
                    }
                }

                f2 = f2 / f4;
                f3 = f3 / f4;
                f2 = f2 * 0.9F + 0.1F;
                f3 = (f3 * 4.0F - 1.0F) / 8.0F;
                double d7 = sample(this.depthNoise, x + k, 0, z + l, 2000D, 1D) / 4000D;

                if (d7 < 0.0D)
                {
                    d7 = -d7 * 0.3D;
                }

                d7 = d7 * 3.0D - 2.0D;

                if (d7 < 0.0D)
                {
                    d7 = d7 / 2.0D;

                    if (d7 < -1.0D)
                    {
                        d7 = -1.0D;
                    }

                    d7 = d7 / 1.4D;
                    d7 = d7 / 2.0D;
                } else
                {
                    if (d7 > 1.0D)
                    {
                        d7 = 1.0D;
                    }

                    d7 = d7 / 8.0D;
                }

                double d8 = f3;
                double d9 = f2;
                d8 = d8 + d7 * 0.2D;
                d8 = d8 * 8.5 / 8.0D;
                double d0 = 8.5 + d8 * 4.0D;

                for (int l1 = 0; l1 < 33; ++l1)
                {
                    double d1 = (l1 - d0) * 12.0 * 128.0D / 256.0D / d9;

                    if (d1 < 0.0D)
                    {
                        d1 *= 4.0D;
                    }

                    double d3 = sample(this.terrainNoise, x + k, l1, z + l, 684.412D, 684.412D) / 1024D;
                    double d5 = d3 - d1;

                    if (l1 > 29)
                    {
                        double d6 = (l1 - 29) / 3.0F;
                        d5 = d5 * (1.0D - d6) + -10.0D * d6;
                    }

                    this.terrainCalcs[i] = d5;
                    ++i;
                }
            }
        }
    }

}
