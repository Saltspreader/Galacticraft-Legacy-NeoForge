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
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;

public final class WorldDataSpaceRaces extends SavedData
{
    private static final SavedDataType<WorldDataSpaceRaces> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "space_races"),
            () -> new WorldDataSpaceRaces(new CompoundTag()),
            CompoundTag.CODEC.xmap(WorldDataSpaceRaces::new, WorldDataSpaceRaces::save),
            null);

    private final CompoundTag loadedData;
    private HolderLookup.Provider registries;

    private WorldDataSpaceRaces(CompoundTag loadedData)
    {
        this.loadedData = loadedData;
    }

    private CompoundTag save()
    {
        return this.registries == null ? this.loadedData
            : SpaceRaceManager.saveSpaceRaces(new CompoundTag(), this.registries);
    }

    public static WorldDataSpaceRaces load(MinecraftServer server)
    {
        var storage = server.overworld().getDataStorage();
        WorldDataSpaceRaces data = storage.get(TYPE);
        if (data == null)
        {
            Path root = server.getWorldPath(LevelResource.ROOT);
            Path legacy = root.resolve("galacticraft/GCSpaceRaceData.dat");
            if (!Files.isRegularFile(legacy))
            {
                legacy = root.resolve("data/GCSpaceRaceData.dat");
            }
            if (Files.isRegularFile(legacy))
            {
                try
                {
                    CompoundTag file = NbtIo.readCompressed(legacy, NbtAccounter.defaultQuota());
                    data = new WorldDataSpaceRaces(file.getCompoundOrEmpty("data"));
                    storage.set(TYPE, data);
                }
                catch (IOException | RuntimeException error)
                {
                    GalacticraftCore.logger.error("Could not read legacy Galacticraft space races from " + legacy + ": " + error);
                }
            }
            if (data == null)
            {
                data = storage.computeIfAbsent(TYPE);
            }
        }
        data.registries = server.registryAccess();
        SpaceRaceManager.loadSpaceRaces(data.loadedData, data.registries);
        return data;
    }
}
