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
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;

public class OrbitSpinSaveData extends SavedData
{
    private static final SavedDataType<OrbitSpinSaveData> TYPE = new SavedDataType<>(
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "orbit_spin"),
        () -> new OrbitSpinSaveData(new CompoundTag()), CompoundTag.CODEC.xmap(OrbitSpinSaveData::new, data -> data.datacompound), null);
    public final CompoundTag datacompound;

    private OrbitSpinSaveData(CompoundTag data)
    {
        this.datacompound = data;
    }

    public static OrbitSpinSaveData initWorldData(Level world)
    {
        if (!(world instanceof ServerLevel level))
        {
            return new OrbitSpinSaveData(new CompoundTag());
        }
        var storage = level.getDataStorage();
        OrbitSpinSaveData data = storage.get(TYPE);
        if (data != null)
        {
            return data;
        }

        int legacyId = GCCoreUtil.getDimensionID(level);
        Path root = level.getServer().getWorldPath(LevelResource.ROOT);
        for (Path path : new Path[] {root.resolve("galacticraft/GCSpinData.dat"),
            root.resolve("data/GCSpinData.dat"), root.resolve("DIM" + legacyId).resolve("data/GCSpinData.dat")})
        {
            if (Files.isRegularFile(path))
            {
                try
                {
                    CompoundTag old = NbtIo.readCompressed(path, NbtAccounter.defaultQuota()).getCompoundOrEmpty("data");
                    String key = Integer.toString(legacyId);
                    if (old.contains(key))
                    {
                        data = new OrbitSpinSaveData(old.getCompoundOrEmpty(key));
                        storage.set(TYPE, data);
                        data.setDirty();
                        return data;
                    }
                }
                catch (IOException | RuntimeException error)
                {
                    GalacticraftCore.logger.warn("Could not import orbit spin data from " + path + ": " + error);
                }
            }
        }
        return storage.computeIfAbsent(TYPE);
    }
}
