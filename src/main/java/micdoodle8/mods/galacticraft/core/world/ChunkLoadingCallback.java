/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.WeakHashMap;

import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.server.level.ChunkLevel;
import net.minecraft.server.level.FullChunkStatus;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import micdoodle8.mods.galacticraft.planets.mars.ConfigManagerMars;

import net.minecraft.world.level.storage.LevelResource;

import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.GCLog;
import micdoodle8.mods.galacticraft.core.util.LegacyConfigReader;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;

public class ChunkLoadingCallback
{
    private static HashMap<String, HashMap<Integer, HashSet<BlockPos>>> chunkLoaderList = new HashMap<>();


    private static Path          loadedSave;
    private static boolean       loadOnLogin = true;
    private static boolean       dirtyData;

    private static final int TICKING_RADIUS = ChunkLevel.byStatus(FullChunkStatus.FULL) - ChunkLevel.byStatus(FullChunkStatus.ENTITY_TICKING);
    private static final int TICKET_FLAGS = TicketType.FLAG_LOADING | TicketType.FLAG_SIMULATION | TicketType.FLAG_KEEP_DIMENSION_ACTIVE;
    private static final TicketType CONTROLLER_TICKET = new TicketType(TicketType.NO_TIMEOUT, TICKET_FLAGS);
    private static final TicketType RESTORE_TICKET = new TicketType(200, TICKET_FLAGS);
    private static final Map<ServerLevel, Map<ChunkPos, Integer>> CONTROLLER_CHUNKS = new WeakHashMap<>();

    public static void retainChunk(ServerLevel level, ChunkPos chunk)
    {
        Map<ChunkPos, Integer> references = CONTROLLER_CHUNKS.computeIfAbsent(level, key -> new HashMap<>());
        if (references.merge(chunk, 1, Integer::sum) == 1)
        {
            level.getChunkSource().addTicketWithRadius(CONTROLLER_TICKET, chunk, TICKING_RADIUS);
        }
    }

    public static void releaseChunk(ServerLevel level, ChunkPos chunk)
    {
        Map<ChunkPos, Integer> references = CONTROLLER_CHUNKS.get(level);
        if (references == null || !references.containsKey(chunk))
        {
            return;
        }
        if (references.computeIfPresent(chunk, (key, count) -> count > 1 ? count - 1 : null) == null)
        {
            level.getChunkSource().removeTicketWithRadius(CONTROLLER_TICKET, chunk, TICKING_RADIUS);
            if (references.isEmpty())
            {
                CONTROLLER_CHUNKS.remove(level);
            }
        }
    }

    public static void loadConfig(Path config, Path legacyConfig)
    {
        try
        {
            if (Files.notExists(config))
            {
                boolean legacyValue = LegacyConfigReader.readBoolean(legacyConfig, "CHUNKLOADING", "LoadOnLogin").orElse(true);
                Files.createDirectories(config.toAbsolutePath().getParent());
                Files.writeString(config, "# Restore each player's chunk loaders when they log in.\n"
                    + "chunkloading {\n    B:LoadOnLogin=" + legacyValue + "\n}\n", StandardOpenOption.CREATE_NEW);
            }

            loadOnLogin = LegacyConfigReader.readBoolean(config, "CHUNKLOADING", "LoadOnLogin").orElse(true);
        }
        catch (IOException exception)
        {
            GCLog.severe("Could not read chunk loader config at " + config + ": " + exception.getMessage());
        }
    }

    public static void addToList(Level world, int x, int y, int z, String playerName)
    {
        HashMap<Integer, HashSet<BlockPos>> dimensions = chunkLoaderList.computeIfAbsent(playerName, name -> new HashMap<>());
        HashSet<BlockPos> positions = dimensions.computeIfAbsent(GCCoreUtil.getDimensionID(world), id -> new HashSet<>());
        dirtyData |= positions.add(new BlockPos(x, y, z));
    }

    public static void removeController(ServerLevel level, BlockPos pos)
    {
        int dimension = GCCoreUtil.getDimensionID(level);
        chunkLoaderList.values().removeIf(dimensions ->
        {
            HashSet<BlockPos> positions = dimensions.get(dimension);
            if (positions != null && positions.remove(pos))
            {
                dirtyData = true;
                if (positions.isEmpty())
                {
                    dimensions.remove(dimension);
                }
            }
            return dimensions.isEmpty();
        });
    }

    public static void save(ServerLevel world)
    {
        Path saveFile = getSaveFile(world);
        if (!dirtyData || !saveFile.equals(loadedSave))
        {
            return;
        }

        Path temporary = null;
        try
        {
            Files.createDirectories(saveFile.getParent());
            temporary = Files.createTempFile(saveFile.getParent(), "chunkloaders", ".tmp");
            try (DataOutputStream output = new DataOutputStream(Files.newOutputStream(temporary)))
            {
                output.writeInt(chunkLoaderList.size());
                for (Entry<String, HashMap<Integer, HashSet<BlockPos>>> player : chunkLoaderList.entrySet())
                {
                    output.writeUTF(player.getKey());
                    output.writeInt(player.getValue().size());
                    for (Entry<Integer, HashSet<BlockPos>> dimension : player.getValue().entrySet())
                    {
                        output.writeInt(dimension.getKey());
                        output.writeInt(dimension.getValue().size());
                        for (BlockPos pos : dimension.getValue())
                        {
                            output.writeInt(pos.getX());
                            output.writeInt(pos.getY());
                            output.writeInt(pos.getZ());
                        }
                    }
                }
            }
            try
            {
                Files.move(temporary, saveFile, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            }
            catch (AtomicMoveNotSupportedException unavailable)
            {
                Files.move(temporary, saveFile, StandardCopyOption.REPLACE_EXISTING);
            }
            dirtyData = false;
        }
        catch (IOException exception)
        {
            GCLog.severe("Could not save chunk loader data to " + saveFile + ": " + exception.getMessage());
        }
        finally
        {
            if (temporary != null)
            {
                try
                {
                    Files.deleteIfExists(temporary);
                }
                catch (IOException exception)
                {
                    GCLog.severe("Could not remove temporary chunk loader data at " + temporary + ": " + exception.getMessage());
                }
            }
        }
    }

    private static Path getSaveFile(ServerLevel world)
    {
        return world.getServer().getWorldPath(LevelResource.ROOT).resolve("galacticraft/chunkloaders.dat");
    }

    public static void load(ServerLevel world)
    {
        Path saveFile = getSaveFile(world);
        if (saveFile.equals(loadedSave))
        {
            return;
        }

        chunkLoaderList.clear();
        loadedSave = null;
        dirtyData = false;
        try
        {
            if (!Files.notExists(saveFile))
            {
                try (DataInputStream input = new DataInputStream(Files.newInputStream(saveFile)))
                {
                    int playerCount = input.readInt();
                    for (int i = 0; i < playerCount; i++)
                    {
                        String owner = input.readUTF();
                        int dimensionCount = input.readInt();
                        HashMap<Integer, HashSet<BlockPos>> dimensions = new HashMap<>();
                        for (int j = 0; j < dimensionCount; j++)
                        {
                            int dimension = input.readInt();
                            int positionCount = input.readInt();
                            HashSet<BlockPos> positions = new HashSet<>();
                            for (int k = 0; k < positionCount; k++)
                            {
                                positions.add(new BlockPos(input.readInt(), input.readInt(), input.readInt()));
                            }
                            dimensions.put(dimension, positions);
                        }
                        chunkLoaderList.put(owner, dimensions);
                    }
                }
            }
            loadedSave = saveFile;
        }
        catch (IOException exception)
        {
            chunkLoaderList.clear();
            GCLog.severe("Could not read chunk loader data at " + saveFile + ": " + exception.getMessage());
        }
    }

    public static void restoreControllers(ServerStartedEvent event)
    {
        if (ConfigManagerMars.launchControllerChunkLoad)
        {
            for (Map<Integer, HashSet<BlockPos>> dimensions : chunkLoaderList.values())
            {
                restoreChunks(event.getServer(), dimensions);
            }
        }
    }

    public static void onPlayerLogin(Player player)
    {
        if (!loadOnLogin || !ConfigManagerMars.launchControllerChunkLoad || !(player.level() instanceof ServerLevel playerLevel))
        {
            return;
        }
        Map<Integer, HashSet<BlockPos>> dimensions = chunkLoaderList.get(PlayerUtil.getName(player));
        if (dimensions != null)
        {
            restoreChunks(playerLevel.getServer(), dimensions);
        }
    }

    private static void restoreChunks(MinecraftServer server, Map<Integer, HashSet<BlockPos>> dimensions)
    {
        for (Entry<Integer, HashSet<BlockPos>> entry : dimensions.entrySet())
        {
            ServerLevel level = WorldUtil.getWorldForDimensionServer(server, entry.getKey());
            if (level != null)
            {
                for (BlockPos pos : entry.getValue())
                {
                    ChunkPos chunk = new ChunkPos(pos.getX() >> 4, pos.getZ() >> 4);
                    level.getChunkSource().addTicketWithRadius(RESTORE_TICKET, chunk, TICKING_RADIUS);
                }
            }
        }
    }
}
