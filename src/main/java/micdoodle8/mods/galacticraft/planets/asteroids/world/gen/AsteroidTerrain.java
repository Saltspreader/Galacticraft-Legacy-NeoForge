/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.world.gen;

import java.util.LinkedList;
import java.util.Random;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.perlin.NoiseModule;
import micdoodle8.mods.galacticraft.core.perlin.generator.Billowed;
import micdoodle8.mods.galacticraft.core.perlin.generator.Gradient;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.planets.asteroids.ConfigManagerAsteroids;
import micdoodle8.mods.galacticraft.planets.asteroids.blocks.AsteroidBlocks;
import micdoodle8.mods.galacticraft.planets.asteroids.dimension.AsteroidSaveData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.MiscOverworldFeatures;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.LakeFeature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

final class AsteroidTerrain
{
    final Block ASTEROID_STONE = AsteroidBlocks.blockBasic;
    final byte ASTEROID_STONE_META_0 = 0;
    final byte ASTEROID_STONE_META_1 = 1;
    final byte ASTEROID_STONE_META_2 = 2;

    final Block DIRT = Blocks.DIRT;
    final byte DIRT_META = 0;
    final Block GRASS = Blocks.GRASS_BLOCK;
    final byte GRASS_META = 0;
    final Block LIGHT = Blocks.GLOWSTONE;
    final byte LIGHT_META = 0;
    private static final Block[] FLOWERS = {Blocks.ALLIUM, Blocks.RED_TULIP, Blocks.ORANGE_TULIP, Blocks.PINK_TULIP};

    private final Random rand;


    private final NoiseModule asteroidDensity;

    private final NoiseModule asteroidTurbulance;

    private final NoiseModule asteroidSkewX;
    private final NoiseModule asteroidSkewY;
    private final NoiseModule asteroidSkewZ;

    private final SpecialAsteroidBlockHandler coreHandler;
    private final SpecialAsteroidBlockHandler shellHandler;

    // DO NOT CHANGE
    private static final int CHUNK_SIZE_X = 16;
    static final int CHUNK_SIZE_Y = 256;
    private static final int CHUNK_SIZE_Z = 16;

    private static final int MAX_ASTEROID_RADIUS = 25;
    private static final int MIN_ASTEROID_RADIUS = 5;

    private static final int MAX_ASTEROID_SKEW = 8;

    private static final int MIN_ASTEROID_Y = 48;
    private static final int MAX_ASTEROID_Y = AsteroidTerrain.CHUNK_SIZE_Y - 48;

    private static final int ASTEROID_CHANCE = 800; // About 1 / n chance per XZ
                                                    // pair

    private static final int ASTEROID_SHELL_CHANCE = 2;

    private static final int MIN_BLOCKS_PER_CHUNK = 50;
    private static final int MAX_BLOCKS_PER_CHUNK = 200;

    private static final int ILMENITE_CHANCE = 400;
    private static final int IRON_CHANCE = 300;
    private static final int ALUMINUM_CHANCE = 250;


    private static final int NOISE_OFFSET_SIZE = 256;

    private static final float MIN_HOLLOW_SIZE = .6F;
    private static final float MAX_HOLLOW_SIZE = .8F;
    private static final int HOLLOW_CHANCE = 10; // 1 / n chance per asteroid
    private static final int MIN_RADIUS_FOR_HOLLOW = 15;

    // Per chunk per asteroid
    private static final int TREE_CHANCE = 2;
    private static final int TALL_GRASS_CHANCE = 2;
    private static final int FLOWER_CHANCE = 2;
    private static final int WATER_CHANCE = 2;
    private static final int LAVA_CHANCE = 2;
    private static final int GLOWSTONE_CHANCE = 20;

    private final LinkedList<AsteroidData> largeAsteroids = new LinkedList<>();

    private final long seed;
    private final BlockState[] states;

    AsteroidTerrain(long seed, boolean dataOnly)
    {
        this.seed = seed;
        this.states = dataOnly ? null : new BlockState[CHUNK_SIZE_X * CHUNK_SIZE_Y * CHUNK_SIZE_Z];
        this.rand = new Random(seed);

        this.asteroidDensity = new Billowed(this.rand.nextLong(), 2, .25F);
        this.asteroidDensity.setFrequency(.009F);
        this.asteroidDensity.amplitude = .6F;

        this.asteroidTurbulance = new Gradient(this.rand.nextLong(), 1, .2F);
        this.asteroidTurbulance.setFrequency(.08F);
        this.asteroidTurbulance.amplitude = .5F;

        this.asteroidSkewX = new Gradient(this.rand.nextLong(), 1, 1);
        this.asteroidSkewX.amplitude = AsteroidTerrain.MAX_ASTEROID_SKEW;
        this.asteroidSkewX.frequencyX = 0.005F;

        this.asteroidSkewY = new Gradient(this.rand.nextLong(), 1, 1);
        this.asteroidSkewY.amplitude = AsteroidTerrain.MAX_ASTEROID_SKEW;
        this.asteroidSkewY.frequencyY = 0.005F;

        this.asteroidSkewZ = new Gradient(this.rand.nextLong(), 1, 1);
        this.asteroidSkewZ.amplitude = AsteroidTerrain.MAX_ASTEROID_SKEW;
        this.asteroidSkewZ.frequencyZ = 0.005F;

        this.coreHandler = new SpecialAsteroidBlockHandler();
        this.coreHandler.addBlock(new SpecialAsteroidBlock(this.ASTEROID_STONE, this.ASTEROID_STONE_META_2, 5, .3));
        this.coreHandler.addBlock(new SpecialAsteroidBlock(this.ASTEROID_STONE, this.ASTEROID_STONE_META_1, 7, .3));
        this.coreHandler.addBlock(new SpecialAsteroidBlock(this.ASTEROID_STONE, this.ASTEROID_STONE_META_0, 11, .25));

        if (!ConfigManagerAsteroids.disableAluminumGen)
            this.coreHandler.addBlock(new SpecialAsteroidBlock(this.ASTEROID_STONE, (byte) 3, 5, .2));
        if (!ConfigManagerAsteroids.disableIlmeniteGen)
            this.coreHandler.addBlock(new SpecialAsteroidBlock(this.ASTEROID_STONE, (byte) 4, 4, .15));
        if (!ConfigManagerAsteroids.disableIronGen)
            this.coreHandler.addBlock(new SpecialAsteroidBlock(this.ASTEROID_STONE, (byte) 5, 3, .2));
        if (ConfigManagerCore.enableSiliconOreGen)
            this.coreHandler.addBlock(new SpecialAsteroidBlock(GCBlocks.basicBlock, (byte) 8, 2, .15)); // TODO:
                                                                                                        // Asteroids
                                                                                                        // version
                                                                                                        // of
                                                                                                        // silicon
                                                                                                        // ore
        // Solid Meteoric Iron - has no config to disable
        this.coreHandler.addBlock(new SpecialAsteroidBlock(GCBlocks.basicBlock, (byte) 12, 2, .13));
        // Diamond ore - has no config to disable
        this.coreHandler.addBlock(new SpecialAsteroidBlock(Blocks.DIAMOND_ORE, (byte) 0, 1, .1)); // TODO:
                                                                                                  // Asteroids
                                                                                                  // version
                                                                                                  // of
                                                                                                  // diamond
                                                                                                  // ore

        this.shellHandler = new SpecialAsteroidBlockHandler();
        this.shellHandler.addBlock(new SpecialAsteroidBlock(this.ASTEROID_STONE, this.ASTEROID_STONE_META_0, 1, .15));
        this.shellHandler.addBlock(new SpecialAsteroidBlock(this.ASTEROID_STONE, this.ASTEROID_STONE_META_1, 3, .15));
        this.shellHandler.addBlock(new SpecialAsteroidBlock(this.ASTEROID_STONE, this.ASTEROID_STONE_META_2, 1, .15));
        this.shellHandler.addBlock(new SpecialAsteroidBlock(AsteroidBlocks.blockDenseIce, (byte) 0, 1, .15));
    }

    BlockState getBlockState(int x, int y, int z)
    {
        BlockState state = this.states[(x * CHUNK_SIZE_Z + z) * CHUNK_SIZE_Y + y];
        return state == null ? Blocks.AIR.defaultBlockState() : state;
    }

    private void setBlockState(int x, int y, int z, BlockState state)
    {
        this.states[(x * CHUNK_SIZE_Z + z) * CHUNK_SIZE_Y + y] = state;
    }

    void generateTerrain(int chunkX, int chunkZ, AsteroidSaveData index, boolean dataOnly)
    {
        this.largeAsteroids.clear();
        this.rand.setSeed(chunkX * 341873128712L + chunkZ * 132897987541L);
        final Random random = new Random();
        final int asteroidChance = AsteroidTerrain.ASTEROID_CHANCE;
        final int rangeY = AsteroidTerrain.MAX_ASTEROID_Y - AsteroidTerrain.MIN_ASTEROID_Y;
        final int rangeSize = AsteroidTerrain.MAX_ASTEROID_RADIUS - AsteroidTerrain.MIN_ASTEROID_RADIUS;

        for (int i = chunkX - 3; i < chunkX + 3; i++)
        {
            int minX = i * 16;
            int maxX = minX + AsteroidTerrain.CHUNK_SIZE_X;
            for (int k = chunkZ - 3; k < chunkZ + 3; k++)
            {
                int minZ = k * 16;
                int maxZ = minZ + AsteroidTerrain.CHUNK_SIZE_Z;

                for (int x = minX; x < maxX; x += 2)
                {
                    for (int z = minZ; z < maxZ; z += 2)
                    {
                        if (this.randFromPointPos(x, z) < (this.asteroidDensity.getNoise(x, z) + .4) / asteroidChance)
                        {
                            random.setSeed(x + z * 3067);
                            int y = random.nextInt(rangeY) + AsteroidTerrain.MIN_ASTEROID_Y;
                            int size = random.nextInt(rangeSize) + AsteroidTerrain.MIN_ASTEROID_RADIUS;

                            this.generateAsteroid(random, x, y, z, chunkX << 4, chunkZ << 4, size, index, dataOnly);
                        }
                    }
                }
            }
        }
    }

    private void generateAsteroid(Random rand, int asteroidX, int asteroidY, int asteroidZ, int chunkX, int chunkZ, int size, AsteroidSaveData index, boolean dataOnly)
    {
        SpecialAsteroidBlock core = this.coreHandler.getBlock(rand, size);

        SpecialAsteroidBlock shell = null;
        if (rand.nextInt(AsteroidTerrain.ASTEROID_SHELL_CHANCE) == 0)
        {
            shell = this.shellHandler.getBlock(rand, size);
        }

        boolean isHollow = false;
        final float hollowSize = rand.nextFloat() * (AsteroidTerrain.MAX_HOLLOW_SIZE - AsteroidTerrain.MIN_HOLLOW_SIZE) + AsteroidTerrain.MIN_HOLLOW_SIZE;
        if (rand.nextInt(AsteroidTerrain.HOLLOW_CHANCE) == 0 && size >= AsteroidTerrain.MIN_RADIUS_FOR_HOLLOW)
        {
            isHollow = true;
            shell = new SpecialAsteroidBlock(AsteroidBlocks.blockDenseIce, (byte) 0, 1, .15);
        }

        if (index != null)
        {
            index.add(new BlockPos(asteroidX, asteroidY, asteroidZ), size, isHollow ? -1 : core.meta);
        }

        final int xMin = this.clamp(Math.max(chunkX, asteroidX - size - AsteroidTerrain.MAX_ASTEROID_SKEW - 2) - chunkX, 0, 16);
        final int zMin = this.clamp(Math.max(chunkZ, asteroidZ - size - AsteroidTerrain.MAX_ASTEROID_SKEW - 2) - chunkZ, 0, 16);
        final int yMin = asteroidY - size - AsteroidTerrain.MAX_ASTEROID_SKEW - 2;
        final int yMax = asteroidY + size + AsteroidTerrain.MAX_ASTEROID_SKEW + 2;
        final int xMax = this.clamp(Math.min(chunkX + 16, asteroidX + size + AsteroidTerrain.MAX_ASTEROID_SKEW + 2) - chunkX, 0, 16);
        final int zMax = this.clamp(Math.min(chunkZ + 16, asteroidZ + size + AsteroidTerrain.MAX_ASTEROID_SKEW + 2) - chunkZ, 0, 16);
        final int xSize = xMax - xMin;
        final int ySize = yMax - yMin;
        final int zSize = zMax - zMin;

        if (xSize <= 0 || ySize <= 0 || zSize <= 0)
        {
            return;
        }

        final float noiseOffsetX = this.randFromPoint(asteroidX, asteroidY, asteroidZ) * AsteroidTerrain.NOISE_OFFSET_SIZE + chunkX;
        final float noiseOffsetY = this.randFromPoint(asteroidX * 7, asteroidY * 11, asteroidZ * 13) * AsteroidTerrain.NOISE_OFFSET_SIZE;
        final float noiseOffsetZ = this.randFromPoint(asteroidX * 17, asteroidY * 23, asteroidZ * 29) * AsteroidTerrain.NOISE_OFFSET_SIZE + chunkZ;
        this.setOtherAxisFrequency(1F / (size * 2F / 2F));

        float[] sizeXArray = new float[ySize * zSize];
        float[] sizeZArray = new float[xSize * ySize];
        float[] sizeYArray = new float[xSize * zSize];

        for (int x = 0; x < xSize; x++)
        {
            int xx = x * zSize;
            float xxx = x + noiseOffsetX;
            for (int z = 0; z < zSize; z++)
            {
                sizeYArray[xx + z] = this.asteroidSkewY.getNoise(xxx, z + noiseOffsetZ);
            }
        }

        AsteroidData asteroidData = new AsteroidData(isHollow, sizeYArray, xMin, zMin, xMax, zMax, zSize, size, asteroidX, asteroidY, asteroidZ);
        this.largeAsteroids.add(asteroidData);

        if (dataOnly)
        {
            return;
        }

        for (int y = 0; y < ySize; y++)
        {
            int yy = y * zSize;
            float yyy = y + noiseOffsetY;
            for (int z = 0; z < zSize; z++)
            {
                sizeXArray[yy + z] = this.asteroidSkewX.getNoise(yyy, z + noiseOffsetZ);
            }
        }

        for (int x = 0; x < xSize; x++)
        {
            int xx = x * ySize;
            float xxx = x + noiseOffsetX;
            for (int y = 0; y < ySize; y++)
            {
                sizeZArray[xx + y] = this.asteroidSkewZ.getNoise(xxx, y + noiseOffsetY);
            }
        }

        double shellThickness = 0;
        int terrainY = 0;
        int terrainYY = 0;

        BlockState asteroidShell = null;
        if (shell != null)
        {
            asteroidShell = LegacyBlockMetadata.stateFor(shell.block, shell.meta);
            shellThickness = 1.0 - shell.thickness;
        }

        BlockState asteroidCore = LegacyBlockMetadata.stateFor(core.block, core.meta);
        BlockState asteroidRock0 = LegacyBlockMetadata.stateFor(this.ASTEROID_STONE, this.ASTEROID_STONE_META_0);
        BlockState asteroidRock1 = LegacyBlockMetadata.stateFor(this.ASTEROID_STONE, this.ASTEROID_STONE_META_1);
        BlockState airBlock = Blocks.AIR.defaultBlockState();
        BlockState dirtBlock = LegacyBlockMetadata.stateFor(this.DIRT, this.DIRT_META);
        BlockState grassBlock = LegacyBlockMetadata.stateFor(this.GRASS, this.GRASS_META);

        for (int x = xMax - 1; x >= xMin; x--)
        {
            int indexXY = (x - xMin) * ySize - yMin;
            int indexXZ = (x - xMin) * zSize - zMin;
            int distanceX = asteroidX - (x + chunkX);
            float xx = x + chunkX;

            for (int z = zMin; z < zMax; z++)
            {
                if (isHollow)
                {
                    float sizeModY = sizeYArray[indexXZ + z];
                    terrainY = this.getTerrainHeightFor(sizeModY, asteroidY, size);
                    terrainYY = this.getTerrainHeightFor(sizeModY, asteroidY - 1, size);
                }

                float sizeY = size + sizeYArray[indexXZ + z];
                sizeY *= sizeY;
                int distanceZ = asteroidZ - (z + chunkZ);
                float zz = z + chunkZ;

                for (int y = yMin; y < yMax; y++)
                {
                    float dSizeX = distanceX / (size + sizeXArray[(y - yMin) * zSize + z - zMin]);
                    float dSizeZ = distanceZ / (size + sizeZArray[indexXY + y]);
                    dSizeX *= dSizeX;
                    dSizeZ *= dSizeZ;
                    int distanceY = asteroidY - y;
                    distanceY *= distanceY;
                    float distance = dSizeX + distanceY / sizeY + dSizeZ;
                    float distanceAbove = distance;
                    distance += this.asteroidTurbulance.getNoise(xx, y, zz);

                    if (isHollow && distance <= hollowSize)
                    {
                        distanceAbove += this.asteroidTurbulance.getNoise(xx, y + 1, zz);
                        if (distanceAbove <= 1)
                        {
                            if ((y - 1) == terrainYY)
                            {
                                this.setBlockState(x, y + 1, z, LegacyBlockMetadata.stateFor(this.LIGHT, this.LIGHT_META));
                            }
                        }
                    }

                    if (distance <= 1)
                    {
                        if (isHollow && distance <= hollowSize)
                        {
                            if (y == terrainY)
                            {
                                this.setBlockState(x, y, z, grassBlock);
                            } else if (y < terrainY)
                            {
                                this.setBlockState(x, y, z, dirtBlock);
                            } else
                            {
                                this.setBlockState(x, y, z, airBlock);
                            }
                        } else if (distance <= core.thickness)
                        {
                            if (rand.nextBoolean())
                            {
                                this.setBlockState(x, y, z, asteroidCore);
                            } else
                            {
                                this.setBlockState(x, y, z, asteroidRock0);
                            }
                        } else if (shell != null && distance >= shellThickness)
                        {
                            this.setBlockState(x, y, z, asteroidShell);
                        } else
                        {
                            this.setBlockState(x, y, z, asteroidRock1);
                        }
                    }
                }
            }
        }

        if (isHollow)
        {
            shellThickness = 0;
            if (shell != null)
            {
                shellThickness = 1.0 - shell.thickness;
            }
            for (int x = xMin; x < xMax; x++)
            {
                int indexXY = (x - xMin) * ySize - yMin;
                int indexXZ = (x - xMin) * zSize - zMin;
                int distanceX = asteroidX - (x + chunkX);
                distanceX *= distanceX;

                for (int z = zMin; z < zMax; z++)
                {
                    float sizeModY = sizeYArray[indexXZ + z];
                    float sizeY = size + sizeYArray[indexXZ + z];
                    sizeY *= sizeY;
                    int distanceZ = asteroidZ - (z + chunkZ);
                    distanceZ *= distanceZ;

                    for (int y = yMin; y < yMax; y++)
                    {
                        float sizeX = size + sizeXArray[(y - yMin) * zSize + z - zMin];
                        float sizeZ = size + sizeZArray[indexXY + y];
                        sizeX *= sizeX;
                        sizeZ *= sizeZ;
                        int distanceY = asteroidY - y;
                        distanceY *= distanceY;
                        float distance = distanceX / sizeX + distanceY / sizeY + distanceZ / sizeZ;
                        distance += this.asteroidTurbulance.getNoise(x + chunkX, y, z + chunkZ);

                        if (distance <= 1)
                        {
                            BlockState state = this.getBlockState(x, y, z);
                            BlockState stateAbove = this.getBlockState(x, y + 1, z);
                            if (Blocks.AIR == stateAbove.getBlock() && (state.getBlock() == ASTEROID_STONE || state.getBlock() == GRASS))
                            {
                                if (this.rand.nextInt(GLOWSTONE_CHANCE) == 0)
                                {
                                    this.setBlockState(x, y, z, LegacyBlockMetadata.stateFor(this.LIGHT, this.LIGHT_META));
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private final void setOtherAxisFrequency(float frequency)
    {
        this.asteroidSkewX.frequencyY = frequency;
        this.asteroidSkewX.frequencyZ = frequency;

        this.asteroidSkewY.frequencyX = frequency;
        this.asteroidSkewY.frequencyZ = frequency;

        this.asteroidSkewZ.frequencyX = frequency;
        this.asteroidSkewZ.frequencyY = frequency;
    }

    private final int clamp(int x, int min, int max)
    {
        if (x < min)
        {
            x = min;
        } else if (x > max)
        {
            x = max;
        }
        return x;
    }

    private final double clamp(double x, double min, double max)
    {
        if (x < min)
        {
            x = min;
        } else if (x > max)
        {
            x = max;
        }
        return x;
    }

    private final int getTerrainHeightFor(float yMod, int asteroidY, int asteroidSize)
    {
        return (int) (asteroidY - asteroidSize / 4 + yMod * 1.5F);
    }

    private float randFromPoint(int x, int y, int z)
    {
        int n = x + z * 57 + y * 571;
        n ^= n << 13;
        n = n * (n * n * 15731 + 789221) + 1376312589 & 0x7fffffff;
        return 1.0F - n / 1073741824.0F;
    }

    private float randFromPoint(int x, int z)
    {
        int n = x + z * 57;
        n ^= n << 13;
        n = n * (n * n * 15731 + 789221) + 1376312589 & 0x7fffffff;
        return 1.0F - n / 1073741824.0F;
    }

    private float randFromPointPos(int x, int z)
    {
        int n = x + z * 57;
        n ^= n << 13;
        n = n * (n * n * 15731 + 789221) + 1376312589 & 0x3fffffff;
        return 1.0F - n / 1073741824.0F;
    }

    void decorate(WorldGenLevel world, ChunkGenerator generator, int chunkX, int chunkZ)
    {
        int x = chunkX << 4;
        int z = chunkZ << 4;
        this.rand.setSeed(this.seed);
        long xSalt = this.rand.nextLong() / 2L * 2L + 1L;
        long zSalt = this.rand.nextLong() / 2L * 2L + 1L;
        long populationSeed = chunkX * xSalt + chunkZ * zSalt ^ this.seed;
        this.rand.setSeed(populationSeed);
        // 50:50 chance to include small blocks each chunk
        if (this.rand.nextBoolean())
        {
            double density = this.asteroidDensity.getNoise(chunkX * 16, chunkZ * 16) * 0.54;
            double numOfBlocks = this.clamp(this.randFromPoint(chunkX, chunkZ), .4, 1) * AsteroidTerrain.MAX_BLOCKS_PER_CHUNK * density + AsteroidTerrain.MIN_BLOCKS_PER_CHUNK;
            int y0 = this.rand.nextInt(2);
            Block block;
            int meta;
            int yRange = AsteroidTerrain.MAX_ASTEROID_Y - AsteroidTerrain.MIN_ASTEROID_Y;
            x += 4;
            z += 4;

            for (int i = 0; i < numOfBlocks; i++)
            {
                int y = this.rand.nextInt(yRange) + AsteroidTerrain.MIN_ASTEROID_Y;

                // 50:50 chance vertically as well
                if (y0 == (y / 16) % 2)
                {
                    int px = x + this.rand.nextInt(AsteroidTerrain.CHUNK_SIZE_X);
                    int pz = z + this.rand.nextInt(AsteroidTerrain.CHUNK_SIZE_Z);

                    block = this.ASTEROID_STONE;
                    meta = this.ASTEROID_STONE_META_1;

                    if (this.rand.nextInt(ILMENITE_CHANCE) == 0)
                    {
                        meta = 4;

                        if (ConfigManagerAsteroids.disableIlmeniteGen)
                        {
                            continue;
                        }
                    } else if (this.rand.nextInt(IRON_CHANCE) == 0)
                    {
                        meta = 5;

                        if (ConfigManagerAsteroids.disableIronGen)
                        {
                            continue;
                        }
                    } else if (this.rand.nextInt(ALUMINUM_CHANCE) == 0)
                    {
                        meta = 3;

                        if (ConfigManagerAsteroids.disableAluminumGen)
                        {
                            continue;
                        }
                    }

                    BlockPos pos = new BlockPos(px, y, pz);
                    if (world.isEmptyBlock(pos))
                    {
                        world.setBlock(pos, LegacyBlockMetadata.stateFor(block, meta), Block.UPDATE_CLIENTS);
                    }
                }
            }
        }


        this.generateTerrain(chunkX, chunkZ, null, true);
        this.rand.setSeed(populationSeed);
        if (this.largeAsteroids.stream().noneMatch(asteroid -> asteroid.isHollow))
        {
            return;
        }
        var features = world.registryAccess().lookupOrThrow(Registries.FEATURE);
        var oak = features.getOrThrow(TreeFeatures.OAK).value();
        var lava = (LakeFeature) features.getOrThrow(MiscOverworldFeatures.LAKE_LAVA).value();
        var water = new LakeFeature(BlockStateProvider.holderOf(Blocks.WATER),
            lava.barrier(), lava.canPlaceFeature(), lava.canReplaceWithAirOrFluid(), lava.canReplaceWithBarrier());
        for (AsteroidData asteroid : this.largeAsteroids)
        {
            if (!asteroid.isHollow)
            {
                continue;
            }
            boolean trees = ConfigManagerCore.challengeAsteroidPopulation || this.rand.nextInt(TREE_CHANCE) == 0;
            if (trees)
            {
                for (int tries = 0; tries < 5; tries++)
                {
                    BlockPos floor = this.randomFloor(asteroid, chunkX, chunkZ);
                    if (world.getBlockState(floor).is(Blocks.GRASS_BLOCK)
                        && oak.place(world, generator, RandomSource.create(this.rand.nextLong()), floor.above()))
                    {
                        break;
                    }
                }
            }
            if (!trees || this.rand.nextInt(TALL_GRASS_CHANCE) == 0)
            {
                this.scatterPlants(world, this.randomFloor(asteroid, chunkX, chunkZ), Blocks.SHORT_GRASS.defaultBlockState(), 128);
            }
            if (this.rand.nextInt(FLOWER_CHANCE) == 0)
            {
                BlockState flower = FLOWERS[this.rand.nextInt(FLOWERS.length)].defaultBlockState();
                this.scatterPlants(world, this.randomFloor(asteroid, chunkX, chunkZ), flower, 64);
            }
            if (this.rand.nextInt(LAVA_CHANCE) == 0)
            {
                lava.place(world, generator, RandomSource.create(this.rand.nextLong()), this.randomFloor(asteroid, chunkX, chunkZ));
            }
            if (this.rand.nextInt(WATER_CHANCE) == 0)
            {
                water.place(world, generator, RandomSource.create(this.rand.nextLong()), this.randomFloor(asteroid, chunkX, chunkZ));
            }
        }
    }

    private BlockPos randomFloor(AsteroidData asteroid, int chunkX, int chunkZ)
    {
        int x = asteroid.xMinArray + this.rand.nextInt(asteroid.xMax - asteroid.xMinArray);
        int z = asteroid.zMinArray + this.rand.nextInt(asteroid.zMax - asteroid.zMinArray);
        int index = (x - asteroid.xMinArray) * asteroid.zSizeArray + z - asteroid.zMinArray;
        int y = this.getTerrainHeightFor(asteroid.sizeYArray[index], asteroid.asteroidYArray, asteroid.asteroidSizeArray);
        return new BlockPos((chunkX << 4) + x, y, (chunkZ << 4) + z);
    }

    private void scatterPlants(WorldGenLevel world, BlockPos start, BlockState plant, int attempts)
    {
        for (int attempt = 0; attempt < attempts; attempt++)
        {
            BlockPos pos = start.above().offset(this.rand.nextInt(8) - this.rand.nextInt(8),
                this.rand.nextInt(4) - this.rand.nextInt(4), this.rand.nextInt(8) - this.rand.nextInt(8));
            if (world.isEmptyBlock(pos) && plant.canSurvive(world, pos))
            {
                world.setBlock(pos, plant, Block.UPDATE_CLIENTS);
            }
        }
    }

    ChunkProviderAsteroids.AsteroidAnchor nearestAsteroid(int x, int z)
    {
        AsteroidData nearest = null;
        long bestDistance = Long.MAX_VALUE;
        for (AsteroidData asteroid : this.largeAsteroids)
        {
            long dx = (long) asteroid.asteroidXArray - x;
            long dz = (long) asteroid.asteroidZArray - z;
            long distance = dx * dx + dz * dz;
            if (distance < bestDistance)
            {
                nearest = asteroid;
                bestDistance = distance;
            }
        }
        return nearest == null ? null : new ChunkProviderAsteroids.AsteroidAnchor(
            new BlockPos(nearest.asteroidXArray, nearest.asteroidYArray, nearest.asteroidZArray), nearest.asteroidSizeArray);
    }

    private static class AsteroidData
    {

        public boolean isHollow;
        public float[] sizeYArray;
        public int xMinArray;
        public int zMinArray;
        public int xMax;
        public int zMax;
        public int zSizeArray;
        public int asteroidSizeArray;
        public int asteroidXArray;
        public int asteroidYArray;
        public int asteroidZArray;

        public AsteroidData(boolean hollow, float[] sizeYArray2, int xMin, int zMin, int xmax, int zmax, int zSize, int size, int asteroidX, int asteroidY, int asteroidZ)
        {
            this.isHollow = hollow;
            this.sizeYArray = sizeYArray2.clone();
            this.xMinArray = xMin;
            this.zMinArray = zMin;
            this.xMax = xmax;
            this.zMax = zmax;
            this.zSizeArray = zSize;
            this.asteroidSizeArray = size;
            this.asteroidXArray = asteroidX;
            this.asteroidYArray = asteroidY;
            this.asteroidZArray = asteroidZ;
        }
    }
}
