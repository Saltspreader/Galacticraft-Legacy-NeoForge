/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.util;

import micdoodle8.mods.galacticraft.core.dimension.GCWorldProperties;
import net.minecraft.util.Mth;
import net.minecraft.resources.Identifier;
import micdoodle8.mods.galacticraft.planets.asteroids.ConfigManagerAsteroids;
import micdoodle8.mods.galacticraft.core.dimension.SpinManager;
import net.minecraft.server.players.NameAndId;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.portal.TeleportTransition;
import java.io.IOException;
import java.util.Set;
import java.nio.file.Files;
import java.nio.file.Path;
import micdoodle8.mods.galacticraft.core.dimension.GCOrbit;
import micdoodle8.mods.galacticraft.core.dimension.StationLevels;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;
import java.util.TreeMap;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;

import net.neoforged.api.distmarker.OnlyIn;
import micdoodle8.mods.galacticraft.core.GCPermissions;

import micdoodle8.mods.galacticraft.annotations.ForRemoval;
import micdoodle8.mods.galacticraft.annotations.ReplaceWith;
import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.entity.IWorldTransferCallback;
import micdoodle8.mods.galacticraft.api.galaxies.CelestialBody;
import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.galaxies.Moon;
import micdoodle8.mods.galacticraft.api.galaxies.Planet;
import micdoodle8.mods.galacticraft.api.galaxies.Satellite;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntityAutoRocket;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase;
import micdoodle8.mods.galacticraft.api.recipe.SpaceStationRecipe;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.api.world.ITeleportType;
import micdoodle8.mods.galacticraft.api.world.SpaceStationType;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.dimension.SpaceStationWorldData;
import micdoodle8.mods.galacticraft.core.entities.EntityCelestialFake;
import micdoodle8.mods.galacticraft.core.entities.EntityLanderBase;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerHandler;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.items.ItemParaChute;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.tile.TileEntityTelemetry;

import com.google.common.collect.Lists;
import com.google.common.collect.MapMaker;
import com.google.common.collect.Maps;


/**
 * This class will be removed and all methods
 * moved to a dedicated utility class. At this time all planned utility classes
 * will be internal and non-accessible.
 * <P>
 * Certain methods commonly used will be moved into the API package for use by addon developers.
 * When more information is available each method will be annotated accordingly with {@link ReplaceWith}
 * <p>
 *
 */
@ForRemoval(deadline = "4.1.0")
public class WorldUtil
{

    /**
     * Dimension IDs and providers (providers are -26 or -27 by default)
     */
    public static HashMap<Integer, Integer> registeredSpaceStations;

    /**
     * Dimension IDs and provider names
     */
    public static Map<Integer, String> dimNames = new TreeMap<>();
    public static Map<ServerPlayer, HashMap<String, Integer>> celestialMapCache = new MapMaker().weakKeys().makeMap();
    public static List<Integer> registeredPlanets;

    public static float getGravityFactor(Entity entity)
    {
        float gravity = GCWorldProperties.gravityReduction(entity.level());
        return Mth.clamp(GCMath.sqrt(0.08F / (0.08F - gravity)), 0.75F, 2.5F);
    }

    public static Vector3 getWorldColor(Level world)
    {
        return new Vector3(1, 1, 1);
    }

    public static void initialiseDimensionNames()
    {
        WorldUtil.dimNames.put(ConfigManagerCore.idDimensionOverworld, Level.OVERWORLD.identifier().getPath());
    }

    /**
     * This will *load* all the GC dimensions which the player has access to
     * (taking account of space station permissions). Loading the dimensions
     * through Forge activates any chunk loaders or forced chunks in that
     * dimension, if the dimension was not previously loaded. This may place
     * load on the server.
     *
     * @param tier - the rocket tier to test
     * @param playerBase - the player who will be riding the rocket (needed for
     *        space station permissions)
     * @return a List of integers which are the dimension IDs
     */
    public static List<Integer> getPossibleDimensionsForSpaceshipTier(int tier, ServerPlayer playerBase)
    {
        List<Integer> temp = new ArrayList<>();

        if (!ConfigManagerCore.disableRocketsToOverworld)
        {
            temp.add(ConfigManagerCore.idDimensionOverworld);
        }

        for (int id : WorldUtil.registeredPlanets == null ? List.<Integer>of() : WorldUtil.registeredPlanets)
        {
            if (id != ConfigManagerCore.idDimensionOverworld && canReachPlanet(id, tier))
            {
                temp.add(id);
            }
        }

        if (playerBase == null || WorldUtil.registeredSpaceStations == null)
        {
            return temp;
        }

        int currentId = GCCoreUtil.getDimensionID(playerBase.level());
        var currentStation = GCOrbit.isOrbit(playerBase.level())
            ? SpaceStationWorldData.getStationData(playerBase.level(), currentId, null) : null;
        boolean isOperator = playerBase.level().getServer().getPlayerList().isOp(new NameAndId(playerBase.getGameProfile()));
        for (int id : WorldUtil.registeredSpaceStations.keySet())
        {
            var station = SpaceStationWorldData.getStationData(playerBase.level(), id, null);
            if (station == null || getWorldForDimensionServer(id) == null)
            {
                continue;
            }
            if (ConfigManagerCore.spaceStationsRequirePermission && !station.getAllowedAll() && !isOperator
                && !station.getAllowedPlayers().contains(PlayerUtil.getName(playerBase)))
            {
                continue;
            }

            int home = station.getHomePlanet();
            if (currentId == home || (currentStation != null && currentStation.getHomePlanet() == home)
                || canReachPlanet(home, tier))
            {
                temp.add(id);
            }
        }

        return temp;
    }

    private static boolean canReachPlanet(int id, int tier)
    {
        if (getWorldForDimensionServer(id) == null)
        {
            return false;
        }
        CelestialBody body = getReachableCelestialBodiesForDimensionID(id);
        return body == null || tier >= body.getTierRequirement();
    }

    public static CelestialBody getReachableCelestialBodiesForDimensionID(int id)
    {
        List<CelestialBody> celestialBodyList = Lists.newArrayList();
        celestialBodyList.addAll(GalaxyRegistry.getRegisteredMoons().values());
        celestialBodyList.addAll(GalaxyRegistry.getRegisteredPlanets().values());
        celestialBodyList.addAll(GalaxyRegistry.getRegisteredSatellites().values());

        for (CelestialBody cBody : celestialBodyList)
        {
            if (cBody.isReachable())
            {
                if (cBody.getDimensionID() == id)
                {
                    return cBody;
                }
            }
        }

        return null;
    }

    public static CelestialBody getReachableCelestialBodiesForName(String name)
    {
        List<CelestialBody> celestialBodyList = Lists.newArrayList();
        celestialBodyList.addAll(GalaxyRegistry.getRegisteredMoons().values());
        celestialBodyList.addAll(GalaxyRegistry.getRegisteredPlanets().values());
        celestialBodyList.addAll(GalaxyRegistry.getRegisteredSatellites().values());

        for (CelestialBody cBody : celestialBodyList)
        {
            if (cBody.isReachable())
            {
                if (cBody.getName().equals(name))
                {
                    return cBody;
                }
            }
        }

        return null;
    }

    /**
     * Finds a loaded server level for a legacy dimension ID.
     */
    public static ServerLevel getWorldForDimensionServer(int id)
    {
        MinecraftServer theServer = GCCoreUtil.getServer();
        if (theServer == null)
        {
            GalacticraftCore.logger.debug("Called WorldUtil server side method but FML returned no server - is this a bug?");
            return null;
        }
        return getWorldForDimensionServer(theServer, id);
    }

    public static ServerLevel getWorldForDimensionServer(MinecraftServer server, int id)
    {
        ServerLevel result = null;
        for (ServerLevel level : server.getAllLevels())
        {
            if (GCCoreUtil.getDimensionID(level) == id)
            {
                if (result != null)
                {
                    GalacticraftCore.logger.error("Multiple loaded dimensions use legacy ID " + id);
                    return null;
                }
                result = level;
            }
        }
        return result;
    }

    /**
     * This will *load* all the GC dimensions which the player has access to
     * (taking account of space station permissions). Loading the dimensions
     * through Forge activates any chunk loaders or forced chunks in that
     * dimension, if the dimension was not previously loaded. This may place
     * load on the server.
     *
     * @param tier - the rocket tier to test
     * @param playerBase - the player who will be riding the rocket (needed for
     *        checking space station permissions)
     * @return a Map of the names of the dimension vs. the dimension IDs
     */
    public static HashMap<String, Integer> getArrayOfPossibleDimensions(int tier, ServerPlayer playerBase)
    {
        List<Integer> ids = WorldUtil.getPossibleDimensionsForSpaceshipTier(tier, playerBase);
        final HashMap<String, Integer> map = new HashMap<>(ids.size(), 1F);

        for (Integer id : ids)
        {
            CelestialBody celestialBody = getReachableCelestialBodiesForDimensionID(id);

            if (registeredSpaceStations != null && registeredSpaceStations.containsKey(id) && playerBase != null)
            {
                var station = SpaceStationWorldData.getStationData(playerBase.level(), id, null);
                if (station != null)
                {
                    map.put(GalacticraftCore.satelliteSpaceStation.getName() + "$" + station.getOwner()
                        + "$" + station.getSpaceStationName() + "$" + id + "$" + station.getHomePlanet(), id);
                }
            }
            else if (celestialBody != null)
            {
                map.put(celestialBody.getName(), id);
            }
        }

        ArrayList<CelestialBody> cBodyList = new ArrayList<>();
        cBodyList.addAll(GalaxyRegistry.getRegisteredPlanets().values());
        cBodyList.addAll(GalaxyRegistry.getRegisteredMoons().values());

        for (CelestialBody body : cBodyList)
        {
            if (!body.isReachable())
            {
                map.put(body.getTranslatedName() + "*", body.getDimensionID());
            }
        }

        WorldUtil.celestialMapCache.put(playerBase, map);
        return map;
    }

    /**
     * Get the cached version of getArrayOfPossibleDimensions() to reduce server
     * load + unwanted dimension loading The cache will be updated every time
     * the 'proper' version of getArrayOfPossibleDimensions is called.
     *
     * @param tier - the rocket tier to test
     * @param playerBase - the player who will be riding the rocket (needed for
     *        checking space station permissions)
     * @return a Map of the names of the dimension vs. the dimension IDs
     */
    public static HashMap<String, Integer> getArrayOfPossibleDimensionsAgain(int tier, ServerPlayer playerBase)
    {
        HashMap<String, Integer> map = WorldUtil.celestialMapCache.get(playerBase);
        if (map != null)
        {
            return map;
        }
        return getArrayOfPossibleDimensions(tier, playerBase);
    }

    public static void unregisterSpaceStations()
    {
        WorldUtil.registeredSpaceStations = null;
    }

    public static void registerSpaceStations(MinecraftServer server, File legacyFolder)
    {
        WorldUtil.registeredSpaceStations = Maps.newHashMap();
        Path root = server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT);
        Set<Integer> stationIds = new java.util.TreeSet<>();
        Path dimensionData = server.storageSource.getDimensionPath(Level.OVERWORLD).resolve("data");
        for (Path directory : List.of(dimensionData.resolve(Constants.MOD_ID_CORE),
            root.resolve("data").resolve(Constants.MOD_ID_CORE), legacyFolder.toPath(), root.resolve("data")))
        {
            if (!Files.isDirectory(directory))
            {
                continue;
            }
            try (var files = Files.list(directory))
            {
                files.filter(Files::isRegularFile).forEach(path -> {
                    String name = path.getFileName().toString();
                    if (name.startsWith(GCOrbit.STATION_PREFIX) && name.endsWith(".dat"))
                    {
                        Identifier key = Identifier.tryParse(Constants.MOD_ID_CORE + ":" + name.substring(0, name.length() - 4));
                        if (key != null)
                        {
                            GCOrbit.stationId(key).ifPresent(stationIds::add);
                        }
                    }
                });
            }
            catch (IOException error)
            {
                GalacticraftCore.logger.warn("Could not read station list from " + directory + ": " + error);
            }
        }

        for (int id : stationIds)
        {
            SpaceStationWorldData data = SpaceStationWorldData.getStationData(server.overworld(), id, null);
            if (data != null && StationLevels.open(server, id) != null)
            {
                boolean keepLoaded = Arrays.binarySearch(ConfigManagerCore.staticLoadDimensions, id) >= 0;
                WorldUtil.registeredSpaceStations.put(id, keepLoaded ? data.getDimensionIdStatic() : data.getDimensionIdDynamic());
                WorldUtil.dimNames.put(id, "Space Station " + id);
            }
        }
    }

    public static boolean registerPlanet(CelestialBody body, int defaultID)
    {
        if (WorldUtil.registeredPlanets == null)
        {
            WorldUtil.registeredPlanets = new ArrayList<>();
        }

        int id = body.getDimensionID();
        ServerLevel level = getWorldForDimensionServer(id);
        if (body.isReachable() && (level == null || !level.dimension().equals(body.getDimensionKey())))
        {
            GalacticraftCore.logger.warn("No loaded level corresponds to Galacticraft planet " + body.getDimensionKey() + " with ID " + id);
            WorldUtil.registeredPlanets.add(defaultID);
            return false;
        }

        WorldUtil.registeredPlanets.add(id);
        if (level != null)
        {
            WorldUtil.dimNames.put(id, body.getTranslationKey());
        }
        return true;
    }

    public static void unregisterPlanets()
    {
        WorldUtil.registeredPlanets = null;
        WorldUtil.dimNames.clear();
    }

    public static SpaceStationWorldData bindSpaceStationToNewDimension(Level world, ServerPlayer player, int homePlanetID)
    {
        int dynamicProviderID = -1;
        int staticProviderID = -1;
        for (Satellite satellite : GalaxyRegistry.getRegisteredSatellites().values())
        {
            if (satellite.getParentPlanet().getDimensionID() == homePlanetID)
            {
                dynamicProviderID = satellite.getDimensionID();
                staticProviderID = satellite.getDimensionIdStatic();
            }
        }
        if (!(world instanceof ServerLevel level) || dynamicProviderID == -1 || staticProviderID == -1)
        {
            return null;
        }
        int newID = 2;
        while (level.getServer().getLevel(GCOrbit.stationKey(newID)) != null
            || getWorldForDimensionServer(level.getServer(), newID) != null
            || registeredSpaceStations.containsKey(newID)
            || SpaceStationWorldData.getStationData(level, newID, null) != null)
        {
            newID++;
        }
        SpaceStationWorldData data = WorldUtil.createSpaceStation(world, newID, homePlanetID, dynamicProviderID, staticProviderID, player);
        if (data == null)
        {
            return null;
        }
        dimNames.put(newID, "Space Station " + newID);
        GCPlayerStats stats = GCPlayerStats.get(player);
        stats.getSpaceStationDimensionData().put(homePlanetID, newID);
        GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_UPDATE_SPACESTATION_CLIENT_ID, GCCoreUtil.getDimensionID(player.level()), new Object[]
            {WorldUtil.spaceStationDataToString(stats.getSpaceStationDimensionData())}), player);
        return data;
    }

    public static SpaceStationWorldData createSpaceStation(Level world, int dimID, int homePlanetID, int dynamicProviderID, int staticProviderID, ServerPlayer player)
    {
        if (!(world instanceof ServerLevel source) || registeredSpaceStations.containsKey(dimID))
        {
            return null;
        }

        try
        {
            ServerLevel orbit = StationLevels.open(source.getServer(), dimID);
            if (orbit == null)
            {
                return null;
            }
            StationLevels.placeStarterStation(orbit);
        }
        catch (RuntimeException error)
        {
            GalacticraftCore.logger.error(error, "Could not generate space station " + dimID);
            return null;
        }

        SpaceStationWorldData data = SpaceStationWorldData.getStationData(world, dimID, homePlanetID, dynamicProviderID, staticProviderID, player);
        if (data == null)
        {
            return null;
        }

        if (ConfigManagerCore.keepLoadedNewSpaceStations)
        {
            ConfigManagerCore.setLoaded(dimID);
        }

        boolean keepLoaded = Arrays.binarySearch(ConfigManagerCore.staticLoadDimensions, dimID) >= 0;
        registeredSpaceStations.put(dimID, keepLoaded ? staticProviderID : dynamicProviderID);
        List<Object> stations = WorldUtil.getSpaceStationList();
        for (ServerLevel level : source.getServer().getAllLevels())
        {
            int receiverDimension = GCCoreUtil.getDimensionID(level);
            GalacticraftCore.packetPipeline.sendToDimension(
                new PacketSimple(EnumSimplePacket.C_UPDATE_SPACESTATION_LIST, receiverDimension, stations), receiverDimension);
        }
        return data;
    }

    public static Entity transferEntityToDimension(Entity entity, int dimensionID, ServerLevel world)
    {
        return WorldUtil.transferEntityToDimension(entity, dimensionID, world, true, null);
    }

    public static Entity transferEntityToDimension(Entity entity, int dimensionID, ServerLevel world,
        boolean transferInv, EntityAutoRocket ridingRocket)
    {
        ServerLevel destination = getWorldForDimensionServer(world.getServer(), dimensionID);
        if (destination == null)
        {
            return null;
        }
        ITeleportType type = GalacticraftRegistry.getTeleportTypeForDimension(destination);
        if (type == null)
        {
            return null;
        }

        if (ridingRocket != null)
        {
            if (entity.getVehicle() != ridingRocket)
            {
                return null;
            }
            Entity moved = moveEntity(ridingRocket, destination, new Vector3(ridingRocket), false);
            if (!(moved instanceof EntityAutoRocket rocket))
            {
                return null;
            }
            rocket.setWaitForPlayer(true);
            for (Entity passenger : rocket.getPassengers())
            {
                if (passenger instanceof ServerPlayer player)
                {
                    finishPlayerTransfer(player, destination, type, transferInv, true);
                }
            }
            return entity.level() == destination ? entity : null;
        }

        Entity previousVehicle = entity.getVehicle();
        Vector3 spawn = entity instanceof ServerPlayer player ? type.getPlayerSpawnLocation(destination, player) : new Vector3(entity);
        Entity moved = moveEntity(entity, destination, spawn, false);
        if (moved instanceof ServerPlayer player)
        {
            if (previousVehicle instanceof EntityCelestialFake)
            {
                previousVehicle.discard();
            }
            else if (previousVehicle != null && !(previousVehicle instanceof EntitySpaceshipBase))
            {
                moveEntity(previousVehicle, destination, new Vector3(spawn.x, spawn.y - 10D, spawn.z), false);
            }
            finishPlayerTransfer(player, destination, type, transferInv, false);
        }
        return moved;
    }

    private static Entity moveEntity(Entity entity, ServerLevel destination, Vector3 position, boolean asPassenger)
    {
        boolean changedDimension = entity.level() != destination;
        List<TileEntityTelemetry> telemetry = changedDimension && entity instanceof EntitySpaceshipBase ship
            ? ship.getTelemetry() : List.of();
        TeleportTransition transition = new TeleportTransition(destination, new Vec3(position.x, position.y, position.z),
            entity.getDeltaMovement(), entity.getYRot(), entity.getXRot(), false, asPassenger,
            Set.of(), TeleportTransition.PLACE_PORTAL_TICKET);
        Entity moved = entity.teleport(transition);
        if (moved != null && changedDimension)
        {
            if (moved instanceof IWorldTransferCallback callback)
            {
                callback.onWorldTransferred(destination);
            }
            for (TileEntityTelemetry tile : telemetry)
            {
                tile.addTrackedEntity(moved);
            }
        }
        return moved;
    }

    private static void finishPlayerTransfer(ServerPlayer player, ServerLevel destination, ITeleportType type,
        boolean transferInv, boolean ridingRocket)
    {
        resetPlayerAfterTransfer(player, destination);
        GCPlayerStats stats = GCPlayerStats.get(player);
        if (stats != null)
        {
            boolean parachute = !ridingRocket && type.useParachute()
                && stats.getExtendedInventory().getItem(4).getItem() instanceof ItemParaChute;
            GCPlayerHandler.setUsingParachute(player, stats, parachute);

            if (transferInv && !ridingRocket && stats.getRocketStacks() != null && !stats.getRocketStacks().isEmpty())
            {
                for (int stack = 0; stack < stats.getRocketStacks().size(); stack++)
                {
                    if (stats.getRocketStacks().get(stack).isEmpty())
                    {
                        if (stack == stats.getRocketStacks().size() - 1)
                        {
                            if (stats.getRocketItem() != null)
                            {
                                ItemStack rocket = GCItemData.variantStack(stats.getRocketItem(), 1, stats.getRocketType());
                                GCItemData.setInt(rocket, "RocketFuel", 0);
                                stats.getRocketStacks().set(stack, rocket);
                            }
                        } else if (stack == stats.getRocketStacks().size() - 2)
                        {
                            ItemStack launchpad = stats.getLaunchpadStack();
                            stats.getRocketStacks().set(stack, launchpad == null ? ItemStack.EMPTY : launchpad);
                            stats.setLaunchpadStack(null);
                        }
                    }
                }
            } else if (!transferInv && stats.getRocketStacks() != null)
            {
                Collections.fill(stats.getRocketStacks(), ItemStack.EMPTY);
            }

            if (transferInv && !ridingRocket && stats.getChestSpawnCooldown() == 0)
            {
                stats.setChestSpawnVector(type.getParaChestSpawnLocation(player.level(), player, new Random()));
                stats.setChestSpawnCooldown(200);
            }
        }
        type.onSpaceDimensionChanged(destination, player, ridingRocket);
        if (stats != null && !ridingRocket && player.getVehicle() instanceof EntityLanderBase)
        {
            stats.setFuelLevel(0);
        }
    }

    private static void resetPlayerAfterTransfer(ServerPlayer player, ServerLevel destination)
    {
        player.getAbilities().flying = false;
        player.onUpdateAbilities();
        GCPlayerStats stats = GCPlayerStats.get(player);
        if (stats != null)
        {
            stats.setUsingPlanetSelectionGui(false);
        }
        if (GCOrbit.isOrbit(destination))
        {
            int id = GCCoreUtil.getDimensionID(destination);
            var station = SpaceStationWorldData.getStationData(destination, id, null);
            if (station != null)
            {
                GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_UPDATE_SPACESTATION_DATA, id,
                    new Object[] {id, station.writeToNBT(new CompoundTag())}), player);
            }
            GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_RESET_THIRD_PERSON,
                id, new Object[] {}), player);
            var spin = SpinManager.get(destination);
            if (spin != null)
            {
                spin.sendPackets(player);
            }
        }
    }

    public static Entity teleportEntitySimple(Level worldNew, int dimID, ServerPlayer player, Vector3 spawnPos)
    {
        if (!(worldNew instanceof ServerLevel destination))
        {
            return null;
        }
        Entity vehicle = player.getVehicle();
        Entity moved = moveEntity(player, destination, spawnPos, false);
        if (moved != null)
        {
            if (vehicle instanceof EntityCelestialFake)
            {
                vehicle.discard();
            }
            resetPlayerAfterTransfer(player, destination);
            GCPlayerStats stats = GCPlayerStats.get(player);
            if (stats != null)
            {
                GCPlayerHandler.setUsingParachute(player, stats, false);
            }
        }
        return moved;
    }

    public static void forceMoveEntityToPos(Entity entity, ServerLevel worldNew, Vector3 spawnPos, boolean spawnRequired)
    {
        moveEntity(entity, worldNew, spawnPos, !spawnRequired && entity.isPassenger());
    }

    public static ServerLevel getStartWorld(ServerLevel unchanged)
    {
        if (ConfigManagerCore.challengeSpawnHandling)
        {
            ServerLevel asteroids = getWorldForDimensionServer(unchanged.getServer(), ConfigManagerAsteroids.dimensionIDAsteroids);
            if (asteroids != null)
            {
                return asteroids;
            }
        }
        return unchanged;
    }

    public static SpaceStationRecipe getSpaceStationRecipe(int planetID)
    {
        for (SpaceStationType type : GalacticraftRegistry.getSpaceStationData())
        {
            if (type.getWorldToOrbitID() == planetID)
            {
                return type.getRecipeForSpaceStation();
            }
        }

        return null;
    }

    /**
     * This must return planets in the same order their provider IDs were
     * registered in GalacticraftRegistry by GalacticraftCore.
     */
    public static List<Object> getPlanetList()
    {
        List<Object> objList = new ArrayList<>();
        objList.add(getPlanetListInts());
        return objList;
    }

    public static Integer[] getPlanetListInts()
    {
        Integer[] iArray = new Integer[WorldUtil.registeredPlanets.size()];

        for (int i = 0; i < iArray.length; i++)
        {
            iArray[i] = WorldUtil.registeredPlanets.get(i);
        }

        return iArray;
    }

    public static void decodePlanetsListClient(List<Object> data)
    {
        if (GCCoreUtil.getServer() != null)
        {
            return;
        }

        List<?> entries = !data.isEmpty() && data.getFirst() instanceof Integer[] array ? Arrays.asList(array) : data;
        List<Integer> planets = new ArrayList<>();
        for (Object entry : entries)
        {
            if (entry instanceof Integer id)
            {
                planets.add(id);
            }
        }
        WorldUtil.registeredPlanets = planets;
    }

    public static List<Object> getSpaceStationList()
    {
        List<Object> objList = new ArrayList<>();
        objList.add(getSpaceStationListInts());
        return objList;
    }

    public static Integer[] getSpaceStationListInts()
    {
        Integer[] iArray = new Integer[WorldUtil.registeredSpaceStations.size() * 2];

        int i = 0;
        for (Map.Entry<Integer, Integer> e : WorldUtil.registeredSpaceStations.entrySet())
        {
            iArray[i] = e.getKey();
            iArray[i + 1] = e.getValue();
            i += 2;
        }

        //        for (int i = 0; i < iArray.length; i++)
        //        {
        //            iArray[i] = WorldUtil.registeredSpaceStations.get(i);
        //        }

        return iArray;
    }

    public static void decodeSpaceStationListClient(List<Object> data)
    {
        // An integrated server shares these static fields with its local client.
        if (GCCoreUtil.getServer() != null)
        {
            return;
        }

        List<?> entries = !data.isEmpty() && data.getFirst() instanceof Integer[] array ? Arrays.asList(array) : data;
        HashMap<Integer, Integer> stations = Maps.newHashMap();
        for (int i = 0; i + 1 < entries.size(); i += 2)
        {
            if (entries.get(i) instanceof Integer id && entries.get(i + 1) instanceof Integer provider)
            {
                stations.put(id, provider);
            }
        }
        WorldUtil.registeredSpaceStations = stations;
    }

    public static boolean toCelestialSelection(ServerPlayer player, GCPlayerStats stats, int tier)
    {
        if (stats == null || player.isRemoved() || player.hasDisconnected())
        {
            return false;
        }

        if (!(player.getVehicle() instanceof EntityCelestialFake))
        {
            Entity fakeEntity = new EntityCelestialFake(player.level(), player.getX(), player.getY(), player.getZ());
            if (!player.level().addFreshEntity(fakeEntity) || !player.startRiding(fakeEntity, true, true))
            {
                fakeEntity.discard();
                return false;
            }
        }
        stats.setSpaceshipTier(tier);
        if (player.containerMenu != player.inventoryMenu)
        {
            player.closeContainer();
        }

        HashMap<String, Integer> map = WorldUtil.getArrayOfPossibleDimensions(tier, player);
        String dimensionList = "";
        int count = 0;
        for (Entry<String, Integer> entry : map.entrySet())
        {
            dimensionList = dimensionList.concat(entry.getKey() + (count < map.entrySet().size() - 1 ? "?" : ""));
            count++;
        }

        boolean canCreateStations = GCPermissions.canCreateStation(player);
        GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_UPDATE_DIMENSION_LIST, GCCoreUtil.getDimensionID(player.level()), new Object[]
            {PlayerUtil.getName(player), dimensionList, canCreateStations}), player);
        stats.setUsingPlanetSelectionGui(true);
        stats.setSavedPlanetList(dimensionList);
        return true;
    }

    public static Vector3 getFootprintPosition(Level world, float rotation, Vector3 startPosition, BlockVec3 playerCenter)
    {
        Vector3 position = startPosition.clone();
        float footprintScale = 0.375F;

        int mainPosX = position.intX();
        int mainPosY = position.intY();
        int mainPosZ = position.intZ();
        BlockPos posMain = new BlockPos(mainPosX, mainPosY, mainPosZ);

        // If the footprint is hovering over air...
        if (world.getBlockState(posMain).isAir())
        {
            position.x += (playerCenter.x - mainPosX);
            position.z += (playerCenter.z - mainPosZ);

            BlockPos pos1 = new BlockPos(position.intX(), position.intY(), position.intZ());
            // If the footprint is still over air....
            Block b2 = world.getBlockState(pos1).getBlock();
            if (b2 != null && world.getBlockState(pos1).isAir())
            {
                for (Direction direction : Direction.values())
                {
                    BlockPos offsetPos = posMain.relative(direction);
                    if (direction != Direction.DOWN && direction != Direction.UP)
                    {
                        if (!world.getBlockState(offsetPos).isAir())
                        {
                            position.x += direction.getStepX();
                            position.z += direction.getStepZ();
                            break;
                        }
                    }
                }
            }
        }

        mainPosX = position.intX();
        mainPosZ = position.intZ();

        double x0 = (Math.sin((45 - rotation) / Constants.RADIANS_TO_DEGREES_D) * footprintScale) + position.x;
        double x1 = (Math.sin((135 - rotation) / Constants.RADIANS_TO_DEGREES_D) * footprintScale) + position.x;
        double x2 = (Math.sin((225 - rotation) / Constants.RADIANS_TO_DEGREES_D) * footprintScale) + position.x;
        double x3 = (Math.sin((315 - rotation) / Constants.RADIANS_TO_DEGREES_D) * footprintScale) + position.x;
        double z0 = (Math.cos((45 - rotation) / Constants.RADIANS_TO_DEGREES_D) * footprintScale) + position.z;
        double z1 = (Math.cos((135 - rotation) / Constants.RADIANS_TO_DEGREES_D) * footprintScale) + position.z;
        double z2 = (Math.cos((225 - rotation) / Constants.RADIANS_TO_DEGREES_D) * footprintScale) + position.z;
        double z3 = (Math.cos((315 - rotation) / Constants.RADIANS_TO_DEGREES_D) * footprintScale) + position.z;

        double xMin = Math.min(Math.min(x0, x1), Math.min(x2, x3));
        double xMax = Math.max(Math.max(x0, x1), Math.max(x2, x3));
        double zMin = Math.min(Math.min(z0, z1), Math.min(z2, z3));
        double zMax = Math.max(Math.max(z0, z1), Math.max(z2, z3));

        if (xMin < mainPosX)
        {
            position.x += mainPosX - xMin;
        }

        if (xMax > mainPosX + 1)
        {
            position.x -= xMax - (mainPosX + 1);
        }

        if (zMin < mainPosZ)
        {
            position.z += mainPosZ - zMin;
        }

        if (zMax > mainPosZ + 1)
        {
            position.z -= zMax - (mainPosZ + 1);
        }

        return position;
    }

    public static String spaceStationDataToString(HashMap<Integer, Integer> data)
    {
        StringBuilder builder = new StringBuilder();
        Iterator<Map.Entry<Integer, Integer>> it = data.entrySet().iterator();
        while (it.hasNext())
        {
            Map.Entry<Integer, Integer> e = it.next();
            builder.append(e.getKey());
            builder.append("$");
            builder.append(e.getValue());
            if (it.hasNext())
            {
                builder.append("?");
            }
        }
        return builder.toString();
    }

    public static HashMap<Integer, Integer> stringToSpaceStationData(String input)
    {
        HashMap<Integer, Integer> data = Maps.newHashMap();
        if (!input.isEmpty())
        {
            String[] str0 = input.split("\\?");
            for (String element : str0)
            {
                String[] str1 = element.split("\\$");
                data.put(Integer.parseInt(str1[0]), Integer.parseInt(str1[1]));
            }
        }
        return data;
    }

    private static void insertChecklistEntries(CelestialBody body, List<CelestialBody> bodiesDone, List<List<String>> checklistValues)
    {
        if (body.isReachable())
        {
            int insertPos = 0;
            for (CelestialBody prevBody : bodiesDone)
            {
                if (body.getTierRequirement() >= prevBody.getTierRequirement())
                {
                    insertPos++;
                }
            }
            List<String> checklist = Lists.newArrayList();
            checklist.add(body.getTranslationKey());
            checklist.addAll(body.getChecklistKeys());
            checklistValues.add(insertPos, checklist);
            bodiesDone.add(body);
        }
    }

    public static List<List<String>> getAllChecklistKeys()
    {
        List<List<String>> checklistValues = Lists.newArrayList();
        List<CelestialBody> bodiesDone = Lists.newArrayList();

        for (Planet planet : GalaxyRegistry.getRegisteredPlanets().values())
        {
            insertChecklistEntries(planet, bodiesDone, checklistValues);
        }

        for (Moon moon : GalaxyRegistry.getRegisteredMoons().values())
        {
            insertChecklistEntries(moon, bodiesDone, checklistValues);
        }

        for (Satellite satellite : GalaxyRegistry.getRegisteredSatellites().values())
        {
            insertChecklistEntries(satellite, bodiesDone, checklistValues);
        }

        return checklistValues;
    }

    public static void markAdjacentPadForUpdate(Level worldIn, BlockPos pos)
    {
        BlockPos offsetPos;
        for (int dX = -2; dX <= 2; dX++)
        {
            for (int dZ = -2; dZ <= 2; dZ++)
            {
                offsetPos = pos.offset(dX, 0, dZ);
                final BlockState blockState = worldIn.getBlockState(offsetPos);

                if (blockState.getBlock() == GCBlocks.landingPadFull)
                {
                    worldIn.sendBlockUpdated(offsetPos, blockState, blockState, 3);
                }
            }
        }
    }

    public static void setNextMorning(ServerLevel world)
    {
        long dayLength = GCWorldProperties.dayLength(world);
        if (dayLength > 0)
        {
            world.dimensionType().defaultClock().ifPresent(clock -> {
                long current = world.getDefaultClockTime();
                world.clockManager().setTotalTicks(clock, current - Math.floorMod(current, dayLength) + dayLength);
            });
        }
    }

    public static float sunAngle(Level level)
    {
        return normalizedSunAngle(level.environmentAttributes().getDimensionValue(EnvironmentAttributes.SUN_ANGLE));
    }

    static float normalizedSunAngle(float degrees)
    {
        float turns = degrees / 360.0F;
        return (float) (turns - Math.floor(turns));
    }
}
