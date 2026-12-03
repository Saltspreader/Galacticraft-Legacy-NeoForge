/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.dimension;

import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public final class GCDimensions
{
    public static final ResourceKey<Level> MOON = ResourceKey.create(Registries.DIMENSION,
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "moon"));

    private GCDimensions()
    {
    }
}
