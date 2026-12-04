/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.dimension;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;
import java.util.ArrayList;

import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.Level;


import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class SpaceStationWorldData extends SavedData
{

    private String spaceStationName = "NoName";
    private String owner = "NoOwner";
    private ArrayList<String> allowedPlayers;
    private boolean allowAllPlayers;
    private int homePlanet;
    private int dimensionIdDynamic;
    private int dimensionIdStatic;
    private CompoundTag dataCompound = new CompoundTag();
    private static final Map<Level, Map<Integer, SpaceStationWorldData>> CLIENT_STATIONS = new WeakHashMap<>();

    public SpaceStationWorldData(String par1Str)
    {
        this.allowedPlayers = new ArrayList<String>()
        {

            // Override contains so it ignores case.
            @Override
            public boolean contains(Object o)
            {
                if (o instanceof String)
                {
                    String paramStr = (String) o;

                    for (String s : this)
                    {
                        if (paramStr.equalsIgnoreCase(s))
                        {
                            return true;
                        }
                    }
                }

                return false;
            }
        };
    }

    public ArrayList<String> getAllowedPlayers()
    {
        return this.allowedPlayers;
    }

    public boolean getAllowedAll()
    {
        return this.allowAllPlayers;
    }

    public void setAllowedAll(boolean b)
    {
        this.allowAllPlayers = b;
        this.setDirty();
    }

    public String getOwner()
    {
        return this.owner;
    }

    public void setOwner(String name)
    {
        this.owner = name.replace(".", "");
        this.setDirty();
    }

    public String getSpaceStationName()
    {
        return this.spaceStationName;
    }

    public int getHomePlanet()
    {
        return homePlanet;
    }

    public void setSpaceStationName(String string)
    {
        this.spaceStationName = string;
        this.setDirty();
    }

    public int getDimensionIdStatic()
    {
        return dimensionIdStatic;
    }

    public void setDimensionIdStatic(int dimensionIdStatic)
    {
        this.dimensionIdStatic = dimensionIdStatic;
        this.setDirty();
    }

    public int getDimensionIdDynamic()
    {
        return dimensionIdDynamic;
    }

    public void setDimensionIdDynamic(int dimensionIdDynamic)
    {
        this.dimensionIdDynamic = dimensionIdDynamic;
        this.setDirty();
    }

    public void readFromNBT(CompoundTag nbttagcompound)
    {
        this.owner = nbttagcompound.getStringOr("owner", "").replace(".", "");
        this.spaceStationName = nbttagcompound.getStringOr("spaceStationName", "");
        if (this.spaceStationName.isBlank())
        {
            this.spaceStationName = "Station: " + this.owner;
        }

        if (nbttagcompound.contains("dataCompound"))
        {
            this.dataCompound = nbttagcompound.getCompoundOrEmpty("dataCompound");
        } else
        {
            this.dataCompound = new CompoundTag();
        }

        if (nbttagcompound.contains("homePlanet"))
        {
            this.homePlanet = nbttagcompound.getIntOr("homePlanet", 0);
        } else
        {
            GalacticraftCore.logger.info("Home planet data not found in space station save file for \"" + this.spaceStationName + "\". Using default overworld.");
            this.homePlanet = 0; // Overworld dimension ID
        }

        if (nbttagcompound.contains("dimensionIdStatic"))
        {
            this.dimensionIdStatic = nbttagcompound.getIntOr("dimensionIdStatic", 0);
        } else
        {
            GalacticraftCore.logger.info("Static dimension ID not found in space station save file for \"" + this.spaceStationName + "\". Using default overworld.");
            this.dimensionIdStatic = ConfigManagerCore.idDimensionOverworldOrbitStatic;
        }

        if (nbttagcompound.contains("dimensionIdDynamic"))
        {
            this.dimensionIdDynamic = nbttagcompound.getIntOr("dimensionIdDynamic", 0);
        } else
        {
            GalacticraftCore.logger.info("Dynamic dimension ID not found in space station save file for \"" + this.spaceStationName + "\". Using default overworld.");
            this.dimensionIdDynamic = ConfigManagerCore.idDimensionOverworldOrbit;
        }

        this.allowAllPlayers = nbttagcompound.getBooleanOr("allowedAll", false);

        final ListTag var2 = nbttagcompound.getListOrEmpty("allowedPlayers");
        this.allowedPlayers.clear();

        for (int var3 = 0; var3 < var2.size(); ++var3)
        {
            final CompoundTag var4 = var2.getCompoundOrEmpty(var3);
            final String var5 = var4.getStringOr("allowedPlayer", "");

            if (!this.allowedPlayers.contains(var5))
            {
                this.allowedPlayers.add(var5);
            }
        }
    }

    public CompoundTag writeToNBT(CompoundTag nbttagcompound)
    {
        nbttagcompound.putString("owner", this.owner);
        nbttagcompound.putString("spaceStationName", this.spaceStationName);
        nbttagcompound.putInt("homePlanet", this.homePlanet);
        nbttagcompound.putInt("dimensionIdDynamic", this.dimensionIdDynamic);
        nbttagcompound.putInt("dimensionIdStatic", this.dimensionIdStatic);
        nbttagcompound.put("dataCompound", this.dataCompound);
        nbttagcompound.putBoolean("allowedAll", this.allowAllPlayers);

        final ListTag var2 = new ListTag();

        for (int var3 = 0; var3 < this.allowedPlayers.size(); ++var3)
        {
            final String player = this.allowedPlayers.get(var3);

            if (player != null)
            {
                final CompoundTag var4 = new CompoundTag();
                var4.putString("allowedPlayer", player);
                var2.add(var4);
            }
        }

        nbttagcompound.put("allowedPlayers", var2);
        return nbttagcompound;
    }

    /**
     * Retrieve an already created space station date entry
     */
    public static SpaceStationWorldData getStationData(Level world, int stationID, Player player)
    {
        return getStationData(world, stationID, -1, -1, -1, player);
    }

    /**
     * Retrieve a space station data entry, creating if necessary (with provided
     * data)
     */
    public static SpaceStationWorldData getStationData(Level world, int stationID, int homeID, int providerIdDynamic, int providerIdStatic, Player owner)
    {
        if (!(world instanceof ServerLevel level))
        {
            return null;
        }
        MinecraftServer server = level.getServer();
        SpaceStationWorldData entry = load(server, stationID);
        if (entry != null)
        {
            return entry;
        }
        if (homeID == -1 || providerIdDynamic == -1 || providerIdStatic == -1)
        {
            return null;
        }
        boolean knownProvider = GalaxyRegistry.getRegisteredSatellites().values().stream()
            .anyMatch(satellite -> satellite.getDimensionID() == providerIdDynamic
                || satellite.getDimensionIdStatic() == providerIdStatic);
        if (!knownProvider)
        {
            return null;
        }

        entry = create(stationID, owner);
        entry.homePlanet = homeID;
        entry.dimensionIdDynamic = providerIdDynamic;
        entry.dimensionIdStatic = providerIdStatic;
        server.overworld().getDataStorage().set(type(stationID), entry);
        entry.setDirty();
        return entry;
    }

    public static SpaceStationWorldData getMPSpaceStationData(Level level, int stationID, Player player)
    {
        if (level != null && level.isClientSide())
        {
            return CLIENT_STATIONS.computeIfAbsent(level, ignored -> new HashMap<>())
                .computeIfAbsent(stationID, id -> create(id, player));
        }
        MinecraftServer server = level instanceof ServerLevel serverLevel ? serverLevel.getServer() : GCCoreUtil.getServer();
        if (server == null)
        {
            return create(stationID, player);
        }
        return load(server, stationID);
    }

    private static SpaceStationWorldData create(int stationID, Player player)
    {
        SpaceStationWorldData entry = new SpaceStationWorldData(getSpaceStationID(stationID));
        if (player != null)
        {
            String name = PlayerUtil.getName(player);
            entry.setOwner(name);
            entry.allowedPlayers.add(name);
        }
        entry.setSpaceStationName("Station: " + entry.owner);
        return entry;
    }

    private static SavedDataType<SpaceStationWorldData> type(int stationID)
    {
        String name = getSpaceStationID(stationID);
        return new SavedDataType<>(Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, name),
            () -> new SpaceStationWorldData(name), CompoundTag.CODEC.xmap(tag -> {
                SpaceStationWorldData entry = new SpaceStationWorldData(name);
                entry.readFromNBT(tag);
                return entry;
            }, entry -> entry.writeToNBT(new CompoundTag())), null);
    }

    private static SpaceStationWorldData load(MinecraftServer server, int stationID)
    {
        var storage = server.overworld().getDataStorage();
        var type = type(stationID);
        SpaceStationWorldData entry = storage.get(type);
        if (entry != null)
        {
            return entry;
        }

        String fileName = getSpaceStationID(stationID) + ".dat";
        Path root = server.getWorldPath(LevelResource.ROOT);
        Path path = root.resolve("galacticraft").resolve(fileName);
        if (!Files.isRegularFile(path))
        {
            path = root.resolve("data").resolve(fileName);
        }
        if (Files.isRegularFile(path))
        {
            try
            {
                CompoundTag file = NbtIo.readCompressed(path, NbtAccounter.defaultQuota());
                entry = new SpaceStationWorldData(getSpaceStationID(stationID));
                entry.readFromNBT(file.getCompoundOrEmpty("data"));
                storage.set(type, entry);
                entry.setDirty();
                return entry;
            }
            catch (IOException | RuntimeException error)
            {
                GalacticraftCore.logger.warn("Could not import station data from " + path + ": " + error);
            }
        }
        return null;
    }

    public static String getSpaceStationID(int dimID)
    {
        return "spacestation_" + dimID;
    }

    public static void updateSSOwnership(ServerPlayer player, String playerName, GCPlayerStats stats, int stationID, SpaceStationWorldData stationData)
    {
        if (stationData == null)
        {
            stationData = SpaceStationWorldData.getStationData(player.level(), stationID, null);
        }

        if (stationData != null && stats != null && stationData.owner.equalsIgnoreCase(playerName))
        {
            // This player is the owner of the station - ensure stats data
            // matches
            if (!(stats.getSpaceStationDimensionData().values().contains(stationID)))
            {
                GalacticraftCore.logger.debug("Player owns station: " + stationData.getSpaceStationName() + " with home planet " + stationData.getHomePlanet());
                stats.getSpaceStationDimensionData().put(stationData.getHomePlanet(), stationID);
            }
        } else if (stationData != null && stats != null)
        {
            // Remove the station from this player's ownership records.
            Integer savedOwned = stats.getSpaceStationDimensionData().get(stationData.getHomePlanet());
            if (savedOwned != null && savedOwned == stationID)
            {
                GalacticraftCore.logger.debug("Player does not own station: " + stationData.getSpaceStationName() + " with home planet " + stationData.getHomePlanet());
                stats.getSpaceStationDimensionData().remove(stationData.getHomePlanet());
            }
        }
    }

    public static void checkAllStations(ServerPlayer thePlayer, GCPlayerStats stats)
    {
        String name = PlayerUtil.getName(thePlayer).replace(".", "");
        if (WorldUtil.registeredSpaceStations == null)
        {
            return;
        }
        if (stats == null)
        {
            return;
        }
        stats.getSpaceStationDimensionData().entrySet().removeIf(entry -> {
            SpaceStationWorldData station = getStationData(thePlayer.level(), entry.getValue(), null);
            return station == null || station.getHomePlanet() != entry.getKey() || !station.getOwner().equalsIgnoreCase(name);
        });
        for (int id : WorldUtil.registeredSpaceStations.keySet())
        {
            SpaceStationWorldData.updateSSOwnership(thePlayer, name, stats, id, null);
        }
    }
}
