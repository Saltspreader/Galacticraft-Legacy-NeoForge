/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.util;

import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public final class DamageSourceGC
{
    public static final ResourceKey<DamageType> SPACESHIP_CRASH = type("spaceship_crash");
    public static final ResourceKey<DamageType> OXYGEN_SUFFOCATION = type("oxygen_suffocation");
    public static final ResourceKey<DamageType> THERMAL = type("thermal");
    public static final ResourceKey<DamageType> ACID = type("sulphuric_acid");
    public static final ResourceKey<DamageType> LASER_TURRET = type("laser_turret");
    public static final ResourceKey<DamageType> METEOR = type("meteor");
    public static final ResourceKey<DamageType> METEOR_CHUNK = type("meteor_chunk");
    public static final ResourceKey<DamageType> SLIMELING = type("slimeling");

    private DamageSourceGC()
    {
    }

    public static DamageSource source(Level level, ResourceKey<DamageType> type)
    {
        return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(type));
    }

    public static DamageSource source(Level level, ResourceKey<DamageType> type, Entity direct, Entity attacker)
    {
        return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(type), direct, attacker);
    }

    private static ResourceKey<DamageType> type(String path)
    {
        return ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, path));
    }
}
