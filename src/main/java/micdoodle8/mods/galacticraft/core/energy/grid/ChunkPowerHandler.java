/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.energy.grid;

import net.neoforged.neoforge.common.NeoForge;

import java.util.ArrayList;
import micdoodle8.mods.galacticraft.api.transmission.tile.INetworkConnection;
import micdoodle8.mods.galacticraft.core.blocks.BlockTransmitter;
import micdoodle8.mods.galacticraft.core.event.EventHandlerGC;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import net.minecraft.core.Direction;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.event.level.ChunkEvent;

public class ChunkPowerHandler
{
    private static boolean initiated;

    public static void initiate()
    {
        if (!initiated)
        {
            initiated = true;
            NeoForge.EVENT_BUS.addListener(ChunkEvent.Load.class, ChunkPowerHandler::onChunkLoad);
        }
    }

    private static void onChunkLoad(ChunkEvent.Load event)
    {
        if (!(event.getChunk() instanceof LevelChunk chunk) || !(chunk.getLevel() instanceof ServerLevel level))
        {
            return;
        }

        var server = level.getServer();
        server.schedule(new TickTask(server.getTickCount(), () -> refreshChunk(level, chunk)));
    }

    private static void refreshChunk(ServerLevel level, LevelChunk chunk)
    {
        var pos = chunk.getPos();
        if (level.getChunkSource().getChunkNow(pos.x(), pos.z()) != chunk)
        {
            return;
        }

        for (var tile : new ArrayList<>(chunk.getBlockEntities().values()))
        {
            if (!tile.isRemoved() && tile instanceof INetworkConnection connection)
            {
                connection.refresh();
                var blockPos = tile.getBlockPos();
                BlockTransmitter.updateConnections(level, blockPos);
                for (Direction direction : Direction.Plane.HORIZONTAL)
                {
                    var neighbor = blockPos.relative(direction);
                    if (!pos.contains(neighbor))
                    {
                        BlockTransmitter.updateConnections(level, neighbor);
                    }
                }
            }
        }

        if (ConfigManagerCore.retrogenOil && level.dimension().equals(Level.OVERWORLD))
        {
            EventHandlerGC.retrogenOil(level, chunk);
        }
    }
}
