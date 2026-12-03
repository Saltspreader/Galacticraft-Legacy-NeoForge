/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.dimension;

import net.neoforged.neoforge.common.NeoForge;

import net.neoforged.neoforge.event.tick.EntityTickEvent;

import micdoodle8.mods.galacticraft.api.entity.IAntiGrav;
import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.world.AtmosphereInfo;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.api.item.IArmorGravity;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.OxygenUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.planets.GCPlanetDimensions;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class GCWorldProperties
{
    private static final double STANDARD_GRAVITY = 0.08D;
    private static final Identifier GRAVITY_MODIFIER = Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "local_gravity");
    private static final Profile STANDARD = new Profile(0F, 0.05F, 24000, 1F);
    private static final Profile MOON = new Profile(0.062F, 0.005F, 192000, 0.18F);
    private static final Profile MARS = new Profile(0.058F, 0.015F, 24660, 0.38F);
    private static final Profile VENUS = new Profile(0.0375F, 0.0275F, 720000, 0.38F);
    private static final Profile ASTEROIDS = new Profile(0.072F, 0.002F, 0, 0.1F);
    private static final Profile ORBIT = new Profile(0.075F, 0.005F, 24000, 0.4F);

    private GCWorldProperties()
    {
    }

    public static void register()
    {
        NeoForge.EVENT_BUS.addListener(EntityTickEvent.Post.class, event -> {
            if (!(event.getEntity() instanceof LivingEntity entity) || entity.level().isClientSide())
            {
                return;
            }
            var gravity = entity.getAttribute(Attributes.GRAVITY);
            if (gravity == null)
            {
                return;
            }

            double change = entityGravity(entity) - STANDARD_GRAVITY;
            var modifier = gravity.getModifier(GRAVITY_MODIFIER);
            if (modifier != null && modifier.amount() == change)
            {
                return;
            }
            if (modifier != null)
            {
                gravity.removeModifier(GRAVITY_MODIFIER);
            }
            if (change != 0D)
            {
                gravity.addTransientModifier(new AttributeModifier(GRAVITY_MODIFIER, change, AttributeModifier.Operation.ADD_VALUE));
            }
        });
    }

    private static AtmosphereInfo atmosphere(Level level)
    {
        var body = GCOrbit.isOrbit(level) ? GalacticraftCore.satelliteSpaceStation
            : GalaxyRegistry.getCelestialBodyForDimension(level.dimension());
        return body == null ? null : body.atmosphere;
    }

    public static boolean requiresOxygen(Level level, double altitude, double overworldLimit)
    {
        if (level.dimension().equals(Level.OVERWORLD))
        {
            return altitude > overworldLimit;
        }
        if (!isSpace(level))
        {
            return false;
        }
        AtmosphereInfo atmosphere = atmosphere(level);
        return atmosphere == null || !atmosphere.isBreathable() || altitude > overworldLimit;
    }

    public static float thermalLevel(Level level)
    {
        AtmosphereInfo atmosphere = atmosphere(level);
        return atmosphere == null ? 0F : atmosphere.thermalLevel();
    }

    public static boolean corrodesArmor(Level level)
    {
        AtmosphereInfo atmosphere = atmosphere(level);
        return atmosphere != null && atmosphere.isCorrosive();
    }

    public static float soundReduction(Level level)
    {
        AtmosphereInfo atmosphere = atmosphere(level);
        if (atmosphere == null)
        {
            return 1F;
        }
        float density = atmosphere.relativeDensity();
        return density <= 0F ? 20F : density > 5F ? 0.2F : 1F / density;
    }

    public static double meteorFrequency(Level level)
    {
        if (!isSpace(level) || GCOrbit.isOrbit(level))
        {
            return 0D;
        }
        if (level.dimension().equals(GCPlanetDimensions.ASTEROIDS))
        {
            return 10D;
        }
        AtmosphereInfo atmosphere = atmosphere(level);
        float density = atmosphere == null ? 0F : atmosphere.relativeDensity();
        return density <= 0F ? 5D : density * 100D;
    }

    public static boolean isSpace(Level level)
    {
        return profile(level) != STANDARD;
    }

    public static boolean isVacuum(Level level)
    {
        Profile local = profile(level);
        return local == MOON || local == ASTEROIDS || local == ORBIT;
    }

    public static float fallDamageModifier(Level level)
    {
        return profile(level).fallDamageModifier();
    }

    public static float gravityReduction(Level level)
    {
        return profile(level).gravityReduction();
    }

    public static float arrowGravity(Level level)
    {
        return profile(level).arrowGravity();
    }

    public static long dayLength(Level level)
    {
        return profile(level).dayLength();
    }

    public static double itemGravity(Level level)
    {
        float reduction = GCOrbit.isOrbit(level) ? 0.06F : gravityReduction(level);
        return Math.max(0.002D, 0.04D - reduction / 1.75D);
    }

    public static double entityGravity(Entity entity)
    {
        float reduction = gravityReduction(entity.level());
        if (reduction == 0F)
        {
            return entity instanceof IAntiGrav ? 0D : STANDARD_GRAVITY;
        }
        if (entity instanceof Chicken && !OxygenUtil.isAABBInBreathableAirBlock(entity.level(), entity.getBoundingBox()))
        {
            return STANDARD_GRAVITY;
        }
        if (entity instanceof Player player)
        {
            int modifier = 100;
            for (ItemStack stack : PlayerUtil.getEquippedArmor(player))
            {
                if (stack.getItem() instanceof IArmorGravity armor)
                {
                    modifier -= armor.gravityOverrideIfLow(player);
                }
            }
            reduction *= Mth.clamp(modifier, 0, 100) / 100F;
        }
        return STANDARD_GRAVITY - reduction;
    }

    private static Profile profile(Level level)
    {
        if (GCOrbit.isOrbit(level))
        {
            return ORBIT;
        }
        var dimension = level.dimension();
        if (dimension.equals(GCDimensions.MOON))
        {
            return MOON;
        }
        if (dimension.equals(GCPlanetDimensions.MARS))
        {
            return MARS;
        }
        if (dimension.equals(GCPlanetDimensions.VENUS))
        {
            return VENUS;
        }
        return dimension.equals(GCPlanetDimensions.ASTEROIDS) ? ASTEROIDS : STANDARD;
    }

    private record Profile(float gravityReduction, float arrowGravity, long dayLength, float fallDamageModifier)
    {
    }
}
