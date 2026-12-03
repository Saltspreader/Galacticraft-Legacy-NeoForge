/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.world.gen;

import com.mojang.serialization.MapCodec;
import java.util.EnumSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.ChunkTerrain;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import micdoodle8.mods.galacticraft.planets.asteroids.dimension.AsteroidSaveData;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;

public final class ChunkProviderAsteroids extends ChunkGenerator
{
    private static final MapCodec<ChunkProviderAsteroids> CODEC = FixedBiomeSource.CODEC.codec()
        .fieldOf("biome_source").xmap(ChunkProviderAsteroids::new, generator -> (FixedBiomeSource) generator.biomeSource);
    private static final DeferredRegister<MapCodec<? extends ChunkGenerator>> TYPES =
        DeferredRegister.create(Registries.CHUNK_GENERATOR, Constants.MOD_ID_PLANETS);

    static
    {
        TYPES.register("asteroids", () -> CODEC);
    }

    private ChunkProviderAsteroids(FixedBiomeSource biomeSource)
    {
        super(biomeSource);
    }

    public static void register(FMLJavaModLoadingContext context)
    {
        TYPES.register(context.getModBusGroup());
    }

    @Override
    protected MapCodec<ChunkProviderAsteroids> codec()
    {
        return CODEC;
    }

    @Override
    public CompletableFuture<ChunkAccess> buildTerrain(ChunkAccess chunk, Blender blender, RandomState randomState,
        StructureManager structures, BiomeManager biomeManager, WorldGenRegion region, Set<Holder<Biome>> biomes)
    {
        ChunkPos pos = chunk.getPos();
        ChunkTerrain terrain = new ChunkTerrain(chunk);
        fillTerrain(randomState.seed(), pos.x(), pos.z(), terrain, AsteroidSaveData.get(region.getLevel()));
        Heightmap.primeHeightmaps(chunk, EnumSet.of(Heightmap.Types.WORLD_SURFACE_WG, Heightmap.Types.OCEAN_FLOOR_WG));
        return CompletableFuture.completedFuture(chunk);
    }

    private static void fillTerrain(long seed, int chunkX, int chunkZ, ChunkTerrain terrain, AsteroidSaveData index)
    {
        AsteroidTerrain source = new AsteroidTerrain(seed, false);
        source.generateTerrain(chunkX, chunkZ, index, false);
        for (int x = 0; x < 16; x++)
        {
            for (int z = 0; z < 16; z++)
            {
                for (int y = 0; y < AsteroidTerrain.CHUNK_SIZE_Y; y++)
                {
                    BlockState state = source.getBlockState(x, y, z);
                    if (!state.isAir())
                    {
                        terrain.setBlockState(x, y, z, state);
                    }
                }
            }
        }
    }

    public static AsteroidAnchor nearestAsteroid(long seed, ChunkPos chunk)
    {
        AsteroidTerrain terrain = new AsteroidTerrain(seed, true);
        terrain.generateTerrain(chunk.x(), chunk.z(), null, true);
        return terrain.nearestAsteroid(chunk.getMiddleBlockX(), chunk.getMiddleBlockZ());
    }

    public record AsteroidAnchor(BlockPos center, int radius)
    {
    }

    @Override
    public void applyBiomeDecoration(WorldGenLevel world, ChunkAccess chunk, StructureManager structures)
    {
        super.applyBiomeDecoration(world, chunk, structures);
        ChunkPos pos = chunk.getPos();
        new AsteroidTerrain(world.getSeed(), true).decorate(world, this, pos.x(), pos.z());
    }

    @Override
    public WeightedList<SpawnerData> getMobsAt(Level level, StructureManager structures, MobCategory category, BlockPos pos)
    {
        WeightedList<SpawnerData> spawns = super.getMobsAt(level, structures, category, pos);
        if (category != MobCategory.MONSTER || !ConfigManagerCore.challengeMobDropsAndSpawning)
        {
            return spawns;
        }

        var challengeSpawns = new ArrayList<>(spawns.unwrap());
        challengeSpawns.add(new Weighted<>(new SpawnerData(GCEntityTypes.EVOLVED_ENDERMAN.get(), ConstantInt.of(1)), 250));
        return WeightedList.of(challengeSpawns);
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types heightmap, LevelHeightAccessor height, RandomState randomState)
    {
        NoiseColumn column = this.getBaseColumn(x, z, height, randomState);
        for (int y = Math.min(height.getMaxY(), this.getGenDepth() - 1); y >= Math.max(height.getMinY(), this.getMinY()); y--)
        {
            if (heightmap.isOpaque().test(column.getBlock(y)))
            {
                return y + 1;
            }
        }
        return height.getMinY();
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor height, RandomState randomState)
    {
        int minY = Math.max(height.getMinY(), this.getMinY());
        int maxY = Math.min(height.getMaxY(), this.getGenDepth() - 1);
        BlockState[] column = new BlockState[Math.max(0, maxY - minY + 1)];
        if (column.length > 0)
        {
            AsteroidTerrain terrain = new AsteroidTerrain(randomState.seed(), false);
            terrain.generateTerrain(x >> 4, z >> 4, null, false);
            for (int index = 0; index < column.length; index++)
            {
                column[index] = terrain.getBlockState(x & 15, minY + index, z & 15);
            }
        }
        return new NoiseColumn(minY, column);
    }

    @Override
    public int getGenDepth()
    {
        return AsteroidTerrain.CHUNK_SIZE_Y;
    }

    @Override
    public int getMinY()
    {
        return 0;
    }

    @Override
    public int getSeaLevel()
    {
        return 0;
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion region)
    {
    }

    @Override
    public void addDebugScreenInfo(List<String> lines, RandomState randomState, BlockPos pos, SamplerContext context)
    {
    }
}
