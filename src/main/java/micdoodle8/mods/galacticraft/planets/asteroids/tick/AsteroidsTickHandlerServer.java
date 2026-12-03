/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.tick;

import net.neoforged.neoforge.common.NeoForge;

import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntityAstroMiner;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityMinerBase;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.server.level.ChunkLevel;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.TicketType;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.server.level.ServerLevel;

public class AsteroidsTickHandlerServer
{

    private static final int TICKING_RADIUS = ChunkLevel.byStatus(FullChunkStatus.FULL) - ChunkLevel.byStatus(FullChunkStatus.ENTITY_TICKING);
    private static final TicketType MINER_TICKET = new TicketType(200,
            TicketType.FLAG_LOADING | TicketType.FLAG_SIMULATION | TicketType.FLAG_KEEP_DIMENSION_ACTIVE);
    public static List<EntityAstroMiner> activeMiners = new ArrayList<>();
    private static final AtomicBoolean loadingSavedChunks = new AtomicBoolean();

    public static void restart()
    {
        activeMiners.clear();
        loadingSavedChunks.set(false);
    }

    public static void register()
    {
        NeoForge.EVENT_BUS.addListener(ServerAboutToStartEvent.class, event -> restart());
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Pre.class, event -> tickMiners());
    }

    private static void tickMiners()
    {
        TileEntityMinerBase.checkNewMinerBases();

        for (int index = 0; index < activeMiners.size(); index++)
        {
            EntityAstroMiner miner = activeMiners.get(index);
            if (miner.isRemoved() || miner.playerMP == null || !(miner.level() instanceof ServerLevel level))
            {
                continue;
            }

            ChunkPos chunk = miner.chunkPosition();
            level.getChunkSource().addTicketWithRadius(MINER_TICKET, chunk, TICKING_RADIUS);
            GCPlayerStats stats = GCPlayerStats.get(miner.playerMP);
            if (stats == null)
            {
                continue;
            }

            List<BlockVec3> positions = stats.getActiveAstroMinerChunks();
            BlockVec3 savedPosition = null;
            for (BlockVec3 position : positions)
            {
                if (position.sideDoneBits == index)
                {
                    savedPosition = position;
                    break;
                }
            }
            int dimensionId = GCCoreUtil.getDimensionID(level);
            if (savedPosition == null)
            {
                savedPosition = new BlockVec3(chunk.x(), dimensionId, chunk.z());
                savedPosition.sideDoneBits = index;
                positions.add(savedPosition);
            }
            else
            {
                savedPosition.x = chunk.x();
                savedPosition.y = dimensionId;
                savedPosition.z = chunk.z();
            }
        }
    }

    public static void removeChunkData(GCPlayerStats stats, EntityAstroMiner entityToRemove)
    {
        int index = 0;
        for (EntityAstroMiner miner : activeMiners)
        {
            if (miner == entityToRemove) // Found it in the list here
            {
                List<BlockVec3> list = stats.getActiveAstroMinerChunks();
                Iterator<BlockVec3> it = list.iterator();
                while (it.hasNext())
                {
                    BlockVec3 data = it.next();
                    if (data.sideDoneBits == index) // Found it in the player's
                                                    // stats
                    {
                        it.remove();
                        return;
                    }
                }
                return;
            }
            index++;
        }
    }

    /**
     * How this works: every spawned or saved (in player stats) miner is added
     * to the activeMiners list here. Once per server tick its position will be
     * saved to player stats. When the player quits, the saved miner positions
     * will be saved with the player's stats NBT When the player next loads,
     * loadAstroChunkList will force load those chunks, therefore reactivating
     * AstroMiners if those chunks weren't already loaded.
     */
    public static void loadAstroChunkList(List<BlockVec3> activeChunks)
    {
        if (!loadingSavedChunks.compareAndSet(false, true))
        {
            return;
        }
        try
        {
            List<BlockVec3> savedChunks = new LinkedList<>(activeChunks);
            activeChunks.clear();
            for (BlockVec3 position : savedChunks)
            {
                ServerLevel level = WorldUtil.getWorldForDimensionServer(position.y);
                if (level != null)
                {
                    ChunkPos chunk = new ChunkPos(position.x, position.z);
                    level.getChunkSource().addTicketWithRadius(MINER_TICKET, chunk, TICKING_RADIUS);
                    level.getChunk(chunk.x(), chunk.z());
                }
                else
                {
                    activeChunks.add(position);
                }
            }
        }
        finally
        {
            loadingSavedChunks.set(false);
        }
    }

    public static int monitorMiner(EntityAstroMiner entityAstroMiner)
    {
        int result = activeMiners.size();
        activeMiners.add(entityAstroMiner);
        GalacticraftPlanets.logger.debug("Monitoring miner " + result);
        return result;
    }

}
