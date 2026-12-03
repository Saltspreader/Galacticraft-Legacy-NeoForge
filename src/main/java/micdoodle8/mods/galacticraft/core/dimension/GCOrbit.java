/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.dimension;

import micdoodle8.mods.galacticraft.planets.GCPlanetDimensions;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.dimension.DimensionType;

public final class GCOrbit
{
    public static final ResourceKey<DimensionType> TYPE = ResourceKey.create(
        Registries.DIMENSION_TYPE, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "orbit"));

    public static final ResourceKey<Biome> BIOME = ResourceKey.create(
        Registries.BIOME, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "orbit"));

    private GCOrbit()
    {
    }

    public static final String STATION_PREFIX = "spacestation_";

    public static ResourceKey<Level> stationKey(int id)
    {
        return ResourceKey.create(Registries.DIMENSION,
            Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, STATION_PREFIX + id));
    }

    public static java.util.OptionalInt stationId(Identifier name)
    {
        if (name.getNamespace().equals(Constants.MOD_ID_CORE) && name.getPath().startsWith(STATION_PREFIX))
        {
            String suffix = name.getPath().substring(STATION_PREFIX.length());
            try
            {
                int id = Integer.parseInt(suffix);
                if (suffix.equals(Integer.toString(id)))
                {
                    return java.util.OptionalInt.of(id);
                }
            }
            catch (NumberFormatException ignored)
            {
            }
        }
        return java.util.OptionalInt.empty();
    }

    public static boolean isOrbit(Level level)
    {
        return level != null && level.dimensionTypeRegistration().is(TYPE);
    }

    public static boolean isZeroGravity(Level level)
    {
        return level != null && (isOrbit(level) || level.dimension().equals(GCPlanetDimensions.ASTEROIDS));
    }
}
