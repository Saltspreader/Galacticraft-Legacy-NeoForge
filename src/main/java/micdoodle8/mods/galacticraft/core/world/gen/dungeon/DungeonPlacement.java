/*
 * Copyright (c) 2023 Team Galacticraft
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen.dungeon;

import java.util.Random;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.dimension.GCDimensions;
import micdoodle8.mods.galacticraft.planets.GCPlanetDimensions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

public final class DungeonPlacement
{
    private static final ResourceKey<StructureSet> MOON_DUNGEON = ResourceKey.create(Registries.STRUCTURE_SET,
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "moon_dungeon"));
    private static final ResourceKey<StructureSet> MARS_DUNGEON = ResourceKey.create(Registries.STRUCTURE_SET,
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "mars_dungeon"));
    private static final ResourceKey<StructureSet> VENUS_DUNGEON = ResourceKey.create(Registries.STRUCTURE_SET,
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "venus_dungeon"));
    private static final ResourceKey<StructureSet> ABANDONED_BASE = ResourceKey.create(Registries.STRUCTURE_SET,
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "abandoned_base"));
    private static final int PLANET_SPACING = 704 / 16;
    private static final int ASTEROID_SPACING = 576 / 16;

    private DungeonPlacement()
    {
    }

    public static boolean isStartChunk(Level level, int chunkX, int chunkZ)
    {
        int spacing = spacing(level.dimension().identifier());
        if (spacing == 0 || !(level instanceof ServerLevel serverLevel))
        {
            return false;
        }
        RandomSpreadStructurePlacement placement = nativePlacement(serverLevel);
        ChunkPos start = placement == null
            ? startChunk(serverLevel.getSeed(), GCCoreUtil.getDimensionID(level), chunkX, chunkZ, spacing)
            : placement.getPotentialStructureChunk(serverLevel.getSeed(), chunkX, chunkZ);
        return start.x() == chunkX && start.z() == chunkZ;
    }

    public static float directionToNearest(Level level, double x, double z)
    {
        int spacing = spacing(level.dimension().identifier());
        if (spacing == 0 || !(level instanceof ServerLevel serverLevel))
        {
            return 0F;
        }

        RandomSpreadStructurePlacement placement = nativePlacement(serverLevel);
        if (placement != null)
        {
            spacing = placement.spacing();
        }
        int regionX = Math.floorDiv(Mth.floor(x) >> 4, spacing);
        int regionZ = Math.floorDiv(Mth.floor(z) >> 4, spacing);
        int dimension = GCCoreUtil.getDimensionID(level);
        long seed = serverLevel.getSeed();
        double nearestX = 0;
        double nearestZ = 0;
        double bestDistance = Double.POSITIVE_INFINITY;
        for (int offsetX = -2; offsetX <= 2; offsetX++)
        {
            for (int offsetZ = -2; offsetZ <= 2; offsetZ++)
            {
                int chunkX = (regionX + offsetX) * spacing;
                int chunkZ = (regionZ + offsetZ) * spacing;
                ChunkPos start = placement == null ? startChunk(seed, dimension, chunkX, chunkZ, spacing)
                    : placement.getPotentialStructureChunk(seed, chunkX, chunkZ);
                double dx = (placement == null ? start.getMinBlockX() + 2 : placement.getLocatePos(start).getX()) - x;
                double dz = (placement == null ? start.getMinBlockZ() + 2 : placement.getLocatePos(start).getZ()) - z;
                double distance = dx * dx + dz * dz;
                if (distance < bestDistance)
                {
                    bestDistance = distance;
                    nearestX = dx;
                    nearestZ = dz;
                }
            }
        }

        return GCCoreUtil.getAngleForRelativePosition(nearestX, nearestZ);
    }

    private static RandomSpreadStructurePlacement nativePlacement(ServerLevel level)
    {
        ResourceKey<StructureSet> key;
        if (level.dimension().equals(GCDimensions.MOON))
        {
            key = MOON_DUNGEON;
        }
        else if (level.dimension().equals(GCPlanetDimensions.MARS))
        {
            key = MARS_DUNGEON;
        }
        else if (level.dimension().equals(GCPlanetDimensions.VENUS))
        {
            key = VENUS_DUNGEON;
        }
        else if (level.dimension().equals(GCPlanetDimensions.ASTEROIDS))
        {
            key = ABANDONED_BASE;
        }
        else
        {
            return null;
        }
        var set = level.registryAccess().lookupOrThrow(Registries.STRUCTURE_SET).get(key);
        return set.isPresent() && set.get().value().placement() instanceof RandomSpreadStructurePlacement placement
            ? placement : null;
    }

    static ChunkPos startChunk(long seed, int dimension, int chunkX, int chunkZ, int spacing)
    {
        int regionX = Math.floorDiv(chunkX, spacing);
        int regionZ = Math.floorDiv(chunkZ, spacing);
        Random random = new Random(regionX * 341873128712L + regionZ * 132897987541L + seed + 10387340 + dimension);
        return new ChunkPos(regionX * spacing + random.nextInt(spacing), regionZ * spacing + random.nextInt(spacing));
    }

    private static int spacing(Identifier dimension)
    {
        if (dimension.getNamespace().equals(Constants.MOD_ID_CORE) && dimension.getPath().equals("moon"))
        {
            return PLANET_SPACING;
        }
        if (dimension.getNamespace().equals(Constants.MOD_ID_PLANETS))
        {
            return switch (dimension.getPath())
            {
                case "mars", "venus" -> PLANET_SPACING;
                case "asteroids" -> ASTEROID_SPACING;
                default -> 0;
            };
        }
        return 0;
    }
}
