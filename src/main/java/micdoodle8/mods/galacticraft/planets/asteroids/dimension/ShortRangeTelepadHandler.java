/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.dimension;

import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;
import java.util.Map;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityShortRangeTelepad;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

public class ShortRangeTelepadHandler extends SavedData
{

    private static final SavedDataType<ShortRangeTelepadHandler> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "short_range_telepads"),
            () -> new ShortRangeTelepadHandler(new CompoundTag()),
            CompoundTag.CODEC.xmap(ShortRangeTelepadHandler::new, data -> data.writeToNBT(new CompoundTag())),
            null);
    private final Map<Integer, TelepadEntry> tileMap = new HashMap<>();

    private ShortRangeTelepadHandler(CompoundTag tag)
    {
        this.readFromNBT(tag);
    }

    private static ShortRangeTelepadHandler get(ServerLevel level)
    {
        var server = level.getServer();
        var storage = server.overworld().getDataStorage();
        ShortRangeTelepadHandler data = storage.get(TYPE);
        if (data != null)
        {
            return data;
        }

        var legacy = server.getWorldPath(LevelResource.ROOT).resolve("data/ShortRangeTelepads.dat");
        if (Files.isRegularFile(legacy))
        {
            try
            {
                data = new ShortRangeTelepadHandler(NbtIo.readCompressed(legacy, NbtAccounter.defaultQuota()).getCompoundOrEmpty("data"));
                data.setDirty();
                storage.set(TYPE, data);
                return data;
            }
            catch (IOException | RuntimeException error)
            {
                GalacticraftPlanets.logger.error("Could not read legacy Galacticraft telepads from " + legacy + ": " + error);
            }
        }
        return storage.computeIfAbsent(TYPE);
    }

    public static class TelepadEntry
    {

        public int dimensionID;
        public BlockVec3 position;
        public boolean enabled;

        public TelepadEntry(int dimID, BlockVec3 position, boolean enabled)
        {
            this.dimensionID = dimID;
            this.position = position;
            this.enabled = enabled;
        }

        @Override
        public int hashCode()
        {
            return new HashCodeBuilder().append(dimensionID).append(position.hashCode()).append(enabled).toHashCode();
        }

        @Override
        public boolean equals(Object other)
        {
            if (other instanceof TelepadEntry)
            {
                return new EqualsBuilder().append(((TelepadEntry) other).dimensionID, this.dimensionID).append(((TelepadEntry) other).position, this.position)
                    .append(((TelepadEntry) other).enabled, this.enabled).isEquals();
            }

            return false;
        }
    }

    private void readFromNBT(CompoundTag nbt)
    {
        ListTag tagList = nbt.getListOrEmpty("TelepadList");
        tileMap.clear();

        for (int i = 0; i < tagList.size(); i++)
        {
            CompoundTag nbt2 = tagList.getCompoundOrEmpty(i);
            int address = nbt2.getIntOr("Address", 0);
            int dimID = nbt2.getIntOr("DimID", 0);
            int posX = nbt2.getIntOr("PosX", 0);
            int posY = nbt2.getIntOr("PosY", 0);
            int posZ = nbt2.getIntOr("PosZ", 0);
            boolean enabled = true;
            if (nbt2.contains("Enabled"))
            {
                enabled = nbt2.getBooleanOr("Enabled", false);
            }
            tileMap.put(address, new TelepadEntry(dimID, new BlockVec3(posX, posY, posZ), enabled));
        }
    }

    private CompoundTag writeToNBT(CompoundTag nbt)
    {
        ListTag tagList = new ListTag();

        for (Map.Entry<Integer, TelepadEntry> e : tileMap.entrySet())
        {
            CompoundTag nbt2 = new CompoundTag();
            nbt2.putInt("Address", e.getKey());
            nbt2.putInt("DimID", e.getValue().dimensionID);
            nbt2.putInt("PosX", e.getValue().position.x);
            nbt2.putInt("PosY", e.getValue().position.y);
            nbt2.putInt("PosZ", e.getValue().position.z);
            nbt2.putBoolean("Enabled", e.getValue().enabled);
            tagList.add(nbt2);
        }

        nbt.put("TelepadList", tagList);
        return nbt;
    }

    public static void addShortRangeTelepad(TileEntityShortRangeTelepad telepad)
    {
        if (telepad.addressValid && telepad.getLevel() instanceof ServerLevel level)
        {
            ShortRangeTelepadHandler data = get(level);
            TelepadEntry entry = new TelepadEntry(GCCoreUtil.getDimensionID(level), new BlockVec3(telepad), !telepad.getDisabled(0));
            if (!entry.equals(data.tileMap.put(telepad.address, entry)))
            {
                data.setDirty();
            }
        }
    }

    public static void removeShortRangeTeleporter(TileEntityShortRangeTelepad telepad)
    {
        if (telepad.addressValid && telepad.getLevel() instanceof ServerLevel level)
        {
            ShortRangeTelepadHandler data = get(level);
            TelepadEntry entry = data.tileMap.get(telepad.address);
            if (entry != null && entry.dimensionID == GCCoreUtil.getDimensionID(level) && entry.position.equals(new BlockVec3(telepad)))
            {
                data.tileMap.remove(telepad.address);
                data.setDirty();
            }
        }
    }

    public static TelepadEntry getLocationFromAddress(Level level, int address)
    {
        return level instanceof ServerLevel serverLevel ? get(serverLevel).tileMap.get(address) : null;
    }
}
