/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.dimension;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.ListTag;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.SavedDataStorage;

public final class AsteroidSaveData extends SavedData
{
    private static final SavedDataType<AsteroidSaveData> TYPE = new SavedDataType<>(
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "asteroid_index"),
        () -> new AsteroidSaveData(new CompoundTag()),
        CompoundTag.CODEC.fieldOf("asteroids").codec().xmap(AsteroidSaveData::new, AsteroidSaveData::saveIndex),
        null);

    private static final int LANDING_USED = 128;
    private final Map<BlockPos, Asteroid> asteroids = new HashMap<>();

    private AsteroidSaveData(CompoundTag data)
    {
        ListTag entries = data.getListOrEmpty("coords");
        for (int i = 0; i < entries.size(); i++)
        {
            CompoundTag entry = entries.getCompound(i).orElse(null);
            if (entry != null)
            {
                BlockPos center = new BlockPos(entry.getIntOr("x", 0), entry.getIntOr("y", 0), entry.getIntOr("z", 0));
                this.asteroids.putIfAbsent(center, new Asteroid(entry.getIntOr("sizeAndFlag", 15), entry.getIntOr("coreAndFlag", -2)));
            }
        }
    }

    private synchronized CompoundTag saveIndex()
    {
        ListTag entries = new ListTag();
        this.asteroids.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(asteroid -> {
            BlockPos center = asteroid.getKey();
            Asteroid data = asteroid.getValue();
            CompoundTag entry = new CompoundTag();
            entry.putInt("x", center.getX());
            entry.putInt("y", center.getY());
            entry.putInt("z", center.getZ());
            entry.putInt("sizeAndFlag", data.sizeAndFlags);
            entry.putInt("coreAndFlag", data.coreAndFlags);
            entries.add(entry);
        });
        CompoundTag data = new CompoundTag();
        data.put("coords", entries);
        return data;
    }

    public synchronized void add(BlockPos center, int size, int core)
    {
        if (this.asteroids.putIfAbsent(center.immutable(), new Asteroid(size, core)) == null)
        {
            this.setDirty();
        }
    }

    public synchronized void remove(BlockPos center)
    {
        if (this.asteroids.remove(center) != null)
        {
            this.setDirty();
        }
    }

    public synchronized boolean hasAsteroids()
    {
        return !this.asteroids.isEmpty();
    }

    public synchronized BlockVec3 closest(int x, int z, boolean markLanding)
    {
        BlockPos center = this.asteroids.entrySet().stream()
            .filter(entry -> !markLanding || (entry.getValue().sizeAndFlags & LANDING_USED) == 0)
            .map(Map.Entry::getKey)
            .min(byDistance(x, z))
            .orElse(null);
        if (center == null)
        {
            return null;
        }
        Asteroid asteroid = this.asteroids.get(center);
        if (markLanding)
        {
            this.asteroids.put(center, new Asteroid(asteroid.sizeAndFlags | LANDING_USED, asteroid.coreAndFlags));
            this.setDirty();
        }
        BlockVec3 target = new BlockVec3(center.getX(), center.getY(), center.getZ());
        target.sideDoneBits = asteroid.sizeAndFlags & (LANDING_USED - 1);
        return target;
    }

    public synchronized List<BlockVec3> miningTargets(int x, int z, Direction facing, int count, int offset)
    {
        if (count <= 0)
        {
            return List.of();
        }
        return this.asteroids.keySet().stream()
            .filter(center -> distanceSquared(center, x, z) < 512D * 512D)
            .filter(center -> facing.getAxis().isVertical() || ((long) center.getX() - x) * facing.getStepX()
                + ((long) center.getZ() - z) * facing.getStepZ() >= 16)
            .sorted(byDistance(x, z))
            .limit(count)
            .map(center -> new BlockVec3(center.getX() - facing.getStepX() * offset, center.getY(),
                center.getZ() - facing.getStepZ() * offset))
            .toList();
    }

    private static Comparator<BlockPos> byDistance(int x, int z)
    {
        return Comparator.comparingDouble((BlockPos center) -> distanceSquared(center, x, z)).thenComparing(Comparator.naturalOrder());
    }

    private static double distanceSquared(BlockPos center, int x, int z)
    {
        double dx = (double) center.getX() - x;
        double dz = (double) center.getZ() - z;
        return dx * dx + dz * dz;
    }

    private record Asteroid(int sizeAndFlags, int coreAndFlags) {}

    public static AsteroidSaveData get(ServerLevel level)
    {
        var storage = level.getDataStorage();
        synchronized (storage)
        {
            return load(level, storage);
        }
    }

    private static AsteroidSaveData load(ServerLevel level, SavedDataStorage storage)
    {
        AsteroidSaveData data = storage.get(TYPE);
        if (data != null)
        {
            return data;
        }

        Path root = level.getServer().getWorldPath(LevelResource.ROOT);
        Path legacy = root.resolve("galacticraft/GCAsteroidData.dat");
        if (!Files.isRegularFile(legacy))
        {
            legacy = root.resolve("data/GCAsteroidData.dat");
        }
        if (!Files.isRegularFile(legacy))
        {
            return storage.computeIfAbsent(TYPE);
        }

        try
        {
            CompoundTag file = NbtIo.readCompressed(legacy, NbtAccounter.defaultQuota());
            data = new AsteroidSaveData(file.getCompoundOrEmpty("data").getCompoundOrEmpty("asteroids"));
            data.setDirty();
            storage.set(TYPE, data);
            return data;
        }
        catch (IOException error)
        {
            LogUtils.getLogger().error("Could not read Galacticraft asteroid index {}", legacy, error);
            return null;
        }
    }
}
