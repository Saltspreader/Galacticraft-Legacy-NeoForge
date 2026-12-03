/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets;

import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public final class GCPlanetDimensions
{
    public static final ResourceKey<Level> MARS = ResourceKey.create(Registries.DIMENSION,
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "mars"));
    public static final ResourceKey<Level> ASTEROIDS = ResourceKey.create(Registries.DIMENSION,
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "asteroids"));
    public static final ResourceKey<Level> VENUS = ResourceKey.create(Registries.DIMENSION,
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "venus"));

    private GCPlanetDimensions()
    {
    }
}
