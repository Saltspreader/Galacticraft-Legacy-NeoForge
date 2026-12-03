/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.world.gen;

import com.mojang.serialization.MapCodec;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.ChunkTerrain;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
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
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;

public final class MarsChunkGenerator extends ChunkGenerator
{
    private static final MapCodec<MarsChunkGenerator> CODEC = FixedBiomeSource.CODEC.codec()
        .fieldOf("biome_source").xmap(MarsChunkGenerator::new, generator -> (FixedBiomeSource) generator.biomeSource);
    private static final DeferredRegister<MapCodec<? extends ChunkGenerator>> TYPES =
        DeferredRegister.create(Registries.CHUNK_GENERATOR, Constants.MOD_ID_PLANETS);

    static
    {
        TYPES.register("mars", () -> CODEC);
    }

    private MarsChunkGenerator(FixedBiomeSource biomeSource)
    {
        super(biomeSource);
    }

    public static void register(FMLJavaModLoadingContext context)
    {
        TYPES.register(context.getModBusGroup());
    }

    @Override
    protected MapCodec<MarsChunkGenerator> codec()
    {
        return CODEC;
    }

    @Override
    public CompletableFuture<ChunkAccess> buildTerrain(ChunkAccess chunk, Blender blender, RandomState randomState,
        StructureManager structures, BiomeManager biomeManager, WorldGenRegion region, Set<Holder<Biome>> biomes)
    {
        ChunkPos pos = chunk.getPos();
        ChunkTerrain terrain = new ChunkTerrain(chunk);
        fillTerrain(randomState.seed(), pos.x(), pos.z(), terrain);
        new MapGenCavernMars().generate(region.getLevel(), pos.x(), pos.z(), terrain);
        new MapGenCaveMars().generate(region.getLevel(), pos.x(), pos.z(), terrain);
        Heightmap.primeHeightmaps(chunk, EnumSet.of(Heightmap.Types.WORLD_SURFACE_WG, Heightmap.Types.OCEAN_FLOOR_WG));
        return CompletableFuture.completedFuture(chunk);
    }

    static void fillTerrain(long seed, int chunkX, int chunkZ, ChunkTerrain terrain)
    {
        MarsTerrain source = new MarsTerrain(seed, chunkX, chunkZ);
        for (int x = 0; x < 16; x++)
        {
            for (int z = 0; z < 16; z++)
            {
                for (int y = 0; y < MarsTerrain.HEIGHT; y++)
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

    public static int highestSurface(long seed, BoundingBox bounds)
    {
        int highest = 0;
        for (int chunkX = bounds.minX() >> 4; chunkX <= bounds.maxX() >> 4; chunkX++)
        {
            for (int chunkZ = bounds.minZ() >> 4; chunkZ <= bounds.maxZ() >> 4; chunkZ++)
            {
                MarsTerrain terrain = new MarsTerrain(seed, chunkX, chunkZ);
                for (int x = Math.max(bounds.minX(), chunkX << 4); x <= Math.min(bounds.maxX(), (chunkX << 4) + 15); x++)
                {
                    for (int z = Math.max(bounds.minZ(), chunkZ << 4); z <= Math.min(bounds.maxZ(), (chunkZ << 4) + 15); z++)
                    {
                        highest = Math.max(highest, terrain.surfaceHeight(x & 15, z & 15));
                    }
                }
            }
        }
        return highest;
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
            MarsTerrain terrain = new MarsTerrain(randomState.seed(), x >> 4, z >> 4);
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
        return MarsTerrain.HEIGHT;
    }

    @Override
    public int getMinY()
    {
        return 0;
    }

    @Override
    public int getSeaLevel()
    {
        return 93;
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
