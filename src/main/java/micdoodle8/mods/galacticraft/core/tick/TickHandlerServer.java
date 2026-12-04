/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tick;

import micdoodle8.mods.galacticraft.core.dimension.StationLevels;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import net.neoforged.neoforge.common.NeoForge;

import net.neoforged.neoforge.event.tick.ServerTickEvent;

import net.neoforged.neoforge.event.tick.LevelTickEvent;

import micdoodle8.mods.galacticraft.core.network.GalacticraftChannelHandler.TargetPoint;
import java.awt.image.BufferedImage;
import java.io.File;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.server.level.ServerLevel;


import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3Dim;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.blocks.BlockUnlitTorch;
import micdoodle8.mods.galacticraft.core.command.CommandGCHouston;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRace;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRaceManager;
import micdoodle8.mods.galacticraft.core.dimension.WorldDataSpaceRaces;
import micdoodle8.mods.galacticraft.core.energy.grid.EnergyNetwork;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseConductor;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.fluid.FluidNetwork;
import micdoodle8.mods.galacticraft.core.fluid.ThreadFindSeal;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFluidTransmitter;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenSealer;
import micdoodle8.mods.galacticraft.core.tile.TileEntityPainter;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.MapUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import micdoodle8.mods.galacticraft.core.wrappers.Footprint;
import micdoodle8.mods.galacticraft.core.wrappers.ScheduledBlockChange;
import micdoodle8.mods.galacticraft.core.wrappers.ScheduledDimensionChange;

import com.google.common.collect.Lists;

public class TickHandlerServer
{

    private static Map<Integer, CopyOnWriteArrayList<ScheduledBlockChange>> scheduledBlockChanges = new ConcurrentHashMap<Integer, CopyOnWriteArrayList<ScheduledBlockChange>>();
    private static Map<Integer, CopyOnWriteArrayList<BlockVec3>> scheduledTorchUpdates = new ConcurrentHashMap<Integer, CopyOnWriteArrayList<BlockVec3>>();
    private static Map<Integer, Set<BlockPos>> edgeChecks = new TreeMap<Integer, Set<BlockPos>>();
    private static LinkedList<EnergyNetwork> networkTicks = new LinkedList<EnergyNetwork>();
    public static Map<Integer, Map<Long, List<Footprint>>> serverFootprintMap = new TreeMap<Integer, Map<Long, List<Footprint>>>();
    public static List<BlockVec3Dim> footprintBlockChanges = Lists.newArrayList();
    private static WorldDataSpaceRaces spaceRaceData;
    public static ArrayList<ServerPlayer> playersRequestingMapData = Lists.newArrayList();
    private static long tickCount;
    public static LinkedList<TileEntityFluidTransmitter> oxygenTransmitterUpdates = new LinkedList<TileEntityFluidTransmitter>();
    public static LinkedList<TileBaseConductor> energyTransmitterUpdates = new LinkedList<TileBaseConductor>();
    private static CopyOnWriteArrayList<ScheduledDimensionChange> scheduledDimensionChanges = new CopyOnWriteArrayList<ScheduledDimensionChange>();
    private final int MAX_BLOCKS_PER_TICK = 50000;
    private static List<FluidNetwork> fluidNetworks = Lists.newArrayList();
    public static int timerHoustonCommand;

    public static void addFluidNetwork(FluidNetwork network)
    {
        fluidNetworks.add(network);
    }

    public static void removeFluidNetwork(FluidNetwork network)
    {
        fluidNetworks.remove(network);
    }

    public static void register()
    {
        TickHandlerServer handler = new TickHandlerServer();
        NeoForge.EVENT_BUS.addListener(ServerAboutToStartEvent.class, event -> restart());
        NeoForge.EVENT_BUS.addListener(ServerStartedEvent.class, event -> {
            if (spaceRaceData == null)
            {
                spaceRaceData = WorldDataSpaceRaces.load(event.getServer());
            }
        });
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Pre.class, event -> handler.onServerTickStart(event.getServer()));
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> {
            handler.onServerTickEnd();
            StationLevels.finishTick(event.getServer());
        });
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> StationLevels.clearPendingCreations(event.getServer()));
        NeoForge.EVENT_BUS.addListener(LevelTickEvent.Pre.class, event -> {
            if (event.getLevel() instanceof ServerLevel level)
            {
                handler.onWorldTickStart(level);
            }
        });
        NeoForge.EVENT_BUS.addListener(LevelTickEvent.Post.class, event -> {
            if (event.getLevel() instanceof ServerLevel level)
            {
                handler.onWorldTickEnd(level);
            }
        });
    }

    private static void tickFluidNetworks()
    {
        for (FluidNetwork network : new ArrayList<>(fluidNetworks))
        {
            if (!network.pipes.isEmpty())
            {
                network.tickEnd();
            } else
            {
                fluidNetworks.remove(network);
            }
        }

        int maxPasses = 10;
        while (!TickHandlerServer.oxygenTransmitterUpdates.isEmpty())
        {
            LinkedList<TileEntityFluidTransmitter> pass = new LinkedList<>();
            pass.addAll(TickHandlerServer.oxygenTransmitterUpdates);
            TickHandlerServer.oxygenTransmitterUpdates.clear();
            for (TileEntityFluidTransmitter newTile : pass)
            {
                if (!newTile.isRemoved())
                {
                    newTile.refresh();
                }
            }

            if (--maxPasses <= 0)
            {
                break;
            }
        }
    }

    public static void restart()
    {
        TickHandlerServer.scheduledBlockChanges.clear();
        TickHandlerServer.scheduledDimensionChanges.clear();
        TickHandlerServer.footprintBlockChanges.clear();
        TickHandlerServer.scheduledTorchUpdates.clear();
        TickHandlerServer.edgeChecks.clear();
        TickHandlerServer.networkTicks.clear();
        TickHandlerServer.serverFootprintMap.clear();
        TickHandlerServer.oxygenTransmitterUpdates.clear();
//        TickHandlerServer.hydrogenTransmitterUpdates.clear();
        TickHandlerServer.energyTransmitterUpdates.clear();
        TickHandlerServer.playersRequestingMapData.clear();
        TickHandlerServer.networkTicks.clear();

        for (SpaceRace race : SpaceRaceManager.getSpaceRaces())
        {
            SpaceRaceManager.removeSpaceRace(race);
        }

        TickHandlerServer.spaceRaceData = null;
        TickHandlerServer.tickCount = 0L;
        TickHandlerServer.fluidNetworks.clear();
        MapUtil.reset();
        TileEntityPainter.loadedTilesForDim.clear();
    }

    public static void addFootprint(long chunkKey, Footprint print, int dimID)
    {
        Map<Long, List<Footprint>> footprintMap = TickHandlerServer.serverFootprintMap.get(dimID);
        List<Footprint> footprints;

        if (footprintMap == null)
        {
            footprintMap = new HashMap<Long, List<Footprint>>();
            TickHandlerServer.serverFootprintMap.put(dimID, footprintMap);
            footprints = new ArrayList<Footprint>();
            footprintMap.put(chunkKey, footprints);
        } else
        {
            footprints = footprintMap.get(chunkKey);

            if (footprints == null)
            {
                footprints = new ArrayList<Footprint>();
                footprintMap.put(chunkKey, footprints);
            }
        }

        footprints.add(print);
    }

    public static void scheduleNewBlockChange(int dimID, ScheduledBlockChange change)
    {
        CopyOnWriteArrayList<ScheduledBlockChange> changeList = TickHandlerServer.scheduledBlockChanges.get(dimID);

        if (changeList == null)
        {
            changeList = new CopyOnWriteArrayList<ScheduledBlockChange>();
        }

        changeList.add(change);
        TickHandlerServer.scheduledBlockChanges.put(dimID, changeList);
    }

    /**
     * Only use this for AIR blocks (any type of AirBlock)
     *
     * @param dimID
     * @param changeAdd List of <ScheduledBlockChange>
     */
    public static void scheduleNewBlockChange(int dimID, List<ScheduledBlockChange> changeAdd)
    {
        CopyOnWriteArrayList<ScheduledBlockChange> changeList = TickHandlerServer.scheduledBlockChanges.get(dimID);

        if (changeList == null)
        {
            changeList = new CopyOnWriteArrayList<ScheduledBlockChange>();
        }

        changeList.addAll(changeAdd);
        TickHandlerServer.scheduledBlockChanges.put(dimID, changeList);
    }

    public static void scheduleNewDimensionChange(ScheduledDimensionChange change)
    {
        scheduledDimensionChanges.add(change);
    }

    public static void scheduleNewTorchUpdate(int dimID, List<BlockVec3> torches)
    {
        CopyOnWriteArrayList<BlockVec3> updateList = TickHandlerServer.scheduledTorchUpdates.get(dimID);

        if (updateList == null)
        {
            updateList = new CopyOnWriteArrayList<BlockVec3>();
        }

        updateList.addAll(torches);
        TickHandlerServer.scheduledTorchUpdates.put(dimID, updateList);
    }

    public static void scheduleNewEdgeCheck(int dimID, BlockPos edgeBlock)
    {
        Set<BlockPos> updateList = TickHandlerServer.edgeChecks.get(dimID);

        if (updateList == null)
        {
            updateList = new HashSet<BlockPos>();
        }

        updateList.add(edgeBlock);
        TickHandlerServer.edgeChecks.put(dimID, updateList);
    }

    public static boolean scheduledForChange(int dimID, BlockPos test)
    {
        CopyOnWriteArrayList<ScheduledBlockChange> changeList = TickHandlerServer.scheduledBlockChanges.get(dimID);

        if (changeList != null)
        {
            for (ScheduledBlockChange change : changeList)
            {
                if (test.equals(change.getChangePosition()))
                {
                    return true;
                }
            }
        }
        return false;
    }

    public static void scheduleNetworkTick(EnergyNetwork grid)
    {
        TickHandlerServer.networkTicks.add(grid);
    }

    public static void removeNetworkTick(EnergyNetwork grid)
    {
        TickHandlerServer.networkTicks.remove(grid);
    }

    private void onServerTickStart(MinecraftServer server)
    {
        if (timerHoustonCommand > 0)
        {
            if (--timerHoustonCommand == 0)
            {
                CommandGCHouston.reset();
            }
        }

        for (ScheduledDimensionChange change : TickHandlerServer.scheduledDimensionChanges)
        {
            try
            {
                GCPlayerStats stats = GCPlayerStats.get(change.getPlayer());
                ServerLevel target = WorldUtil.getWorldForDimensionServer(server, change.getDimensionId());
                if (target != null)
                {
                    WorldUtil.transferEntityToDimension(change.getPlayer(), change.getDimensionId(), change.getPlayer().level());
                }
                else
                {
                    GalacticraftCore.logger.error("World not found when attempting to transfer entity to dimension: " + change.getDimensionId());
                }

                stats.setTeleportCooldown(10);
                GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_CLOSE_GUI, GCCoreUtil.getDimensionID(change.getPlayer().level()), new Object[]
                {}), change.getPlayer());
            } catch (Exception e)
            {
                GalacticraftCore.logger.error("Error occurred when attempting to transfer entity to dimension: " + change.getDimensionId());
                e.printStackTrace();
            }
        }

        TickHandlerServer.scheduledDimensionChanges.clear();

        if (MapUtil.calculatingMap.get())
        {
            MapUtil.BiomeMapNextTick_MultiThreaded();
        } else if (!MapUtil.doneOverworldTexture)
        {
            MapUtil.makeOverworldTexture();
        }

        if (TickHandlerServer.spaceRaceData == null)
        {
            TickHandlerServer.spaceRaceData = WorldDataSpaceRaces.load(server);
        }
        SpaceRaceManager.tick();
        TickHandlerServer.spaceRaceData.setDirty();
        TileEntityOxygenSealer.onServerTick();

        if (TickHandlerServer.tickCount % 33 == 0)
        {
            for (ServerLevel level : server.getAllLevels())
            {
                TileEntityPainter.onServerTick(level);
            }
        }
        if (TickHandlerServer.tickCount % 100 == 0)
        {
            for (ServerLevel level : server.getAllLevels())
            {
                ageFootprints(level);
            }
        }

        if (!footprintBlockChanges.isEmpty())
        {
            for (BlockVec3Dim targetPoint : footprintBlockChanges)
            {
                for (ServerLevel world : server.getAllLevels())
                {

                    if (GCCoreUtil.getDimensionID(world) == targetPoint.dim)
                    {
                        long chunkKey = ChunkPos.pack((int) targetPoint.x >> 4, (int) targetPoint.z >> 4);
                        GalacticraftCore.packetPipeline.sendToAllAround(new PacketSimple(EnumSimplePacket.C_FOOTPRINTS_REMOVED, GCCoreUtil.getDimensionID(world), new Object[]
                        {chunkKey, new BlockVec3(targetPoint.x, targetPoint.y, targetPoint.z)}), new TargetPoint(targetPoint.dim, targetPoint.x, targetPoint.y, targetPoint.z, 50));

//
//                            {
//                            }
                    }
                }
            }

            footprintBlockChanges.clear();
        }

        if (tickCount % 20 == 0)
        {
            if (!playersRequestingMapData.isEmpty())
            {
                File baseFolder = server.getWorldPath(LevelResource.ROOT).resolve("galacticraft/overworldMap").toFile();
                if (!baseFolder.exists() && !baseFolder.mkdirs())
                {

                    GalacticraftCore.logger.error("Base folder(s) could not be created: " + baseFolder.getAbsolutePath());
                } else
                {
                    ArrayList<ServerPlayer> copy = new ArrayList<ServerPlayer>(playersRequestingMapData);
                    BufferedImage reusable = new BufferedImage(400, 400, BufferedImage.TYPE_INT_RGB);
                    for (ServerPlayer playerMP : copy)
                    {
                        GCPlayerStats stats = GCPlayerStats.get(playerMP);
                        MapUtil.makeVanillaMap(GCCoreUtil.getDimensionID(playerMP.level()), (int) Math.floor(stats.getCoordsTeleportedFromX()) >> 4, (int) Math.floor(stats.getCoordsTeleportedFromZ()) >> 4, baseFolder,
                            reusable);
                    }
                    playersRequestingMapData.removeAll(copy);
                }
            }
        }

        TickHandlerServer.tickCount++;

        EnergyNetwork.tickCount++;
    }

    private void onServerTickEnd()
    {
        tickFluidNetworks();
        int maxPasses = 10;
        while (!TickHandlerServer.networkTicks.isEmpty())
        {
            LinkedList<EnergyNetwork> pass = new LinkedList<>();
            pass.addAll(TickHandlerServer.networkTicks);
            TickHandlerServer.networkTicks.clear();
            for (EnergyNetwork grid : pass)
            {
                grid.tickEnd();
            }

            if (--maxPasses <= 0)
            {
                break;
            }
        }

        maxPasses = 10;
        while (!TickHandlerServer.energyTransmitterUpdates.isEmpty())
        {
            LinkedList<TileBaseConductor> pass = new LinkedList<>();
            pass.addAll(TickHandlerServer.energyTransmitterUpdates);
            TickHandlerServer.energyTransmitterUpdates.clear();
            for (TileBaseConductor newTile : pass)
            {
                // I'm not sure why this would be null, but apparently it
                // can be
                // See
                // https://github.com/micdoodle8/Galacticraft/issues/3700
                if (newTile != null && !newTile.isRemoved())
                {
                    newTile.refresh();
                }
            }

            if (--maxPasses <= 0)
            {
                break;
            }
        }
    }

    private void onWorldTickStart(ServerLevel world)
    {
        CopyOnWriteArrayList<ScheduledBlockChange> changeList = TickHandlerServer.scheduledBlockChanges.get(GCCoreUtil.getDimensionID(world));

        if (changeList != null && !changeList.isEmpty())
        {
            int blockCount = 0;
            int blockCountMax = Math.max(this.MAX_BLOCKS_PER_TICK, changeList.size() / 4);
            List<ScheduledBlockChange> newList = new ArrayList<ScheduledBlockChange>(Math.max(0, changeList.size() - blockCountMax));

            for (ScheduledBlockChange change : changeList)
            {
                if (++blockCount > blockCountMax)
                {
                    newList.add(change);
                } else
                {
                    if (change != null)
                    {
                        BlockPos changePosition = change.getChangePosition();
                        if (changePosition == null || !world.hasChunkAt(changePosition))
                    {
                        continue;
                    }
                    Block block = world.getBlockState(changePosition).getBlock();
                        // Only replace blocks of type AirBlock or fire -
                        // this is to prevent accidents where other mods
                        // have moved blocks
                        if (block instanceof AirBlock || block == Blocks.FIRE)
                        {
                            world.setBlock(changePosition, change.getChangeState(), change.getChangeUpdateFlag());
                        }
                    }
                }
            }

            changeList.clear();
            TickHandlerServer.scheduledBlockChanges.remove(GCCoreUtil.getDimensionID(world));
            if (newList.size() > 0)
            {
                TickHandlerServer.scheduledBlockChanges.put(GCCoreUtil.getDimensionID(world), new CopyOnWriteArrayList<ScheduledBlockChange>(newList));
            }
        }

        CopyOnWriteArrayList<BlockVec3> torchList = TickHandlerServer.scheduledTorchUpdates.get(GCCoreUtil.getDimensionID(world));

        if (torchList != null && !torchList.isEmpty())
        {
            for (BlockVec3 torch : torchList)
            {
                if (torch != null)
                {
                    BlockPos pos = new BlockPos(torch.x, torch.y, torch.z);
                    Block b = world.getBlockState(pos).getBlock();
                    if (b instanceof BlockUnlitTorch)
                    {
                        world.scheduleTick(pos, b, 2 + world.getRandom().nextInt(30));
                    }
                }
            }

            torchList.clear();
            TickHandlerServer.scheduledTorchUpdates.remove(GCCoreUtil.getDimensionID(world));
        }

        int dimensionId = GCCoreUtil.getDimensionID(world);
        if (WorldUtil.registeredSpaceStations != null && WorldUtil.registeredSpaceStations.containsKey(dimensionId))
        {
            List<Entity> fallingEntities = new ArrayList<>();
            for (Entity entity : world.getAllEntities())
            {
                if (entity.getY() <= 30)
                {
                    fallingEntities.add(entity);
                }
            }
            for (Entity entity : fallingEntities)
            {
                if (!entity.isRemoved() && entity.level() == world)
                {
                    WorldUtil.transferEntityToDimension(entity, ConfigManagerCore.idDimensionOverworld, world, false, null);
                }
            }
        }
    }

    private static void ageFootprints(ServerLevel level)
    {
        int dimensionId = GCCoreUtil.getDimensionID(level);
        Map<Long, List<Footprint>> footprints = serverFootprintMap.get(dimensionId);
        if (footprints == null)
        {
            return;
        }

        for (var entry : footprints.entrySet())
        {
            ChunkPos chunk = ChunkPos.unpack(entry.getKey());
            if (level.getChunkSource().getChunkNow(chunk.x(), chunk.z()) == null)
            {
                continue;
            }

            List<Footprint> chunkFootprints = entry.getValue();
            for (Footprint footprint : chunkFootprints)
            {
                footprint.age += 100;
            }
            chunkFootprints.removeIf(footprint -> footprint.age >= Footprint.MAX_AGE);
            GalacticraftCore.packetPipeline.sendToDimension(new PacketSimple(EnumSimplePacket.C_UPDATE_FOOTPRINT_LIST,
                    dimensionId, new Object[] {entry.getKey(), chunkFootprints.toArray(Footprint[]::new)}), dimensionId);
        }
    }

    private void onWorldTickEnd(ServerLevel world)
    {
        int dimID = GCCoreUtil.getDimensionID(world);
        Set<BlockPos> edgesList = TickHandlerServer.edgeChecks.get(dimID);
        final HashSet<BlockPos> checkedThisTick = new HashSet<>();

        if (edgesList != null && !edgesList.isEmpty())
        {
            List<BlockPos> edgesListCopy = new ArrayList<>();
            edgesListCopy.addAll(edgesList);
            for (BlockPos edgeBlock : edgesListCopy)
            {
                if (edgeBlock != null && !checkedThisTick.contains(edgeBlock))
                {
                    if (TickHandlerServer.scheduledForChange(dimID, edgeBlock))
                    {
                        continue;
                    }

                    ThreadFindSeal done = new ThreadFindSeal(world, edgeBlock, 0, new ArrayList<TileEntityOxygenSealer>());
                    checkedThisTick.addAll(done.checkedAll());
                }
            }

            TickHandlerServer.edgeChecks.remove(GCCoreUtil.getDimensionID(world));
        }
    }
}
