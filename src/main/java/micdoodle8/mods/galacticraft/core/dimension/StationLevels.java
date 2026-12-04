/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.dimension;

import java.nio.file.Files;
import java.util.List;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.tile.IMultiBlock;
import micdoodle8.mods.galacticraft.core.world.gen.WorldGenSpaceStation;
import net.minecraft.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.storage.DerivedLevelData;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class StationLevels
{
    private static final Map<MinecraftServer, List<Runnable>> PENDING_CREATIONS = new IdentityHashMap<>();

    public static void queueCreation(MinecraftServer server, Runnable creation)
    {
        PENDING_CREATIONS.computeIfAbsent(server, ignored -> new ArrayList<>()).add(creation);
    }

    public static void finishTick(MinecraftServer server)
    {
        List<Runnable> pending = PENDING_CREATIONS.remove(server);
        if (pending != null)
        {
            pending.forEach(Runnable::run);
        }
    }

    public static void clearPendingCreations(MinecraftServer server)
    {
        PENDING_CREATIONS.remove(server);
    }

    private StationLevels()
    {
    }

    public static ServerLevel open(MinecraftServer server, int id)
    {
        var key = GCOrbit.stationKey(id);
        var existing = server.getLevel(key);
        if (existing != null)
        {
            return GCOrbit.isOrbit(existing) ? existing : null;
        }

        var root = server.getWorldPath(LevelResource.ROOT);
        var legacy = root.resolve("DIM_SPACESTATION" + id);
        var modern = server.storageSource.getDimensionPath(key);
        if (Files.isDirectory(legacy.resolve("region")) && !Files.isDirectory(modern.resolve("region")))
        {
            GalacticraftCore.logger.warn("Station " + id + " still uses its legacy region directory at " + legacy);
            return null;
        }

        var registries = server.registryAccess();
        var orbitType = registries.get(GCOrbit.TYPE).orElse(null);
        if (orbitType == null)
        {
            GalacticraftCore.logger.error("Missing dimension type " + GCOrbit.TYPE.identifier());
            return null;
        }

        var biome = registries.lookupOrThrow(Registries.BIOME).getOrThrow(GCOrbit.BIOME);
        var settings = new FlatLevelGeneratorSettings(Optional.of(HolderSet.direct()), biome, List.of());
        var stem = new LevelStem(orbitType, new FlatLevelSource(settings));
        var worldData = server.getWorldData();
        var data = new DerivedLevelData(worldData, worldData.overworldData());
        var level = new ServerLevel(server, Util.backgroundExecutor(), server.storageSource, data, key, stem,
            false, BiomeManager.obfuscateSeed(server.overworld().getSeed()), List.of(), false);
        server.levels.put(key, level);
        level.getWorldBorder().setAbsoluteMaxSize(server.getAbsoluteMaxWorldSize());
        server.getPlayerList().addWorldborderListener(level);
        NeoForge.EVENT_BUS.post(new LevelEvent.Load(level));
        return level;
    }

    public static void placeStarterStation(ServerLevel level)
    {
        BlockPos base = new BlockPos(0, 64, 0);
        level.setBlock(base, GCBlocks.spaceStationBase.defaultBlockState(), Block.UPDATE_CLIENTS);
        if (level.getBlockEntity(base) instanceof IMultiBlock multiBlock)
        {
            multiBlock.onCreate(level, base);
        }
        new WorldGenSpaceStation().generate(level, new Random(level.getSeed()), new BlockPos(-10, 62, -3));
        var spin = SpinManager.get(level);
        if (spin != null)
        {
            spin.refresh(base, true);
        }
    }
}
