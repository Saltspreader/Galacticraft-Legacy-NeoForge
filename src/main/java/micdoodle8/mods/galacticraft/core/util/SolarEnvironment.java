/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.util;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.dimension.GCOrbit;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public final class SolarEnvironment
{
    private SolarEnvironment()
    {
    }

    public static float generationMultiplier(Level level, BlockPos position)
    {
        if (level == null)
        {
            return 1.0F;
        }
        if (isOrbitLevel(level))
        {
            return (float) ConfigManagerCore.spaceStationEnergyScalar;
        }
        return switch (level.dimension().identifier().toString())
        {
            case "galacticraftcore:moon" -> 1.4F;
            case "galacticraftplanets:mars" -> solarMultiplier(1.25F);
            case "galacticraftplanets:venus" -> solarMultiplier(0.75F) + Math.max(0, position.getY() - 90) / 1000F;
            case "galacticraftplanets:asteroids" -> solarMultiplier(1.375F) * (float) ConfigManagerCore.spaceStationEnergyScalar;
            default -> 1.0F;
        };
    }

    private static float solarMultiplier(float distance)
    {
        return 1.0F / (distance * distance * distance);
    }

    public static boolean isGalacticraftDimension(Level level)
    {
        String namespace = level.dimension().identifier().getNamespace();
        return namespace.equals(Constants.MOD_ID_CORE) || namespace.equals(Constants.MOD_ID_PLANETS);
    }

    public static boolean isVenus(Level level)
    {
        return level.dimension().identifier().toString().equals("galacticraftplanets:venus");
    }

    public static boolean isOrbitLevel(Level level)
    {
        return GCOrbit.isOrbit(level);
    }

}
