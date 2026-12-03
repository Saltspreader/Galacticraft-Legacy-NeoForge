/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.planets.PlanetConfigMigration;
import net.minecraftforge.common.ForgeConfigSpec;

public final class ConfigManagerAsteroids
{
    public static int dimensionIDAsteroids = -30;
    public static int idSchematicRocketT3 = 4;
    public static boolean disableGalacticraftHelium = false;
    public static int astroMinerMax = 6;
    public static boolean disableSmallAsteroids = false;
    public static boolean disableIronGen = false;
    public static boolean disableAluminumGen = false;
    public static boolean disableIlmeniteGen = false;

    private static ForgeConfigSpec.IntValue dimensionIDAsteroidsValue;
    private static ForgeConfigSpec.IntValue idSchematicRocketT3Value;
    private static ForgeConfigSpec.BooleanValue disableGalacticraftHeliumValue;
    private static ForgeConfigSpec.IntValue astroMinerMaxValue;
    private static ForgeConfigSpec.BooleanValue disableSmallAsteroidsValue;
    private static ForgeConfigSpec.BooleanValue disableIronGenValue;
    private static ForgeConfigSpec.BooleanValue disableAluminumGenValue;
    private static ForgeConfigSpec.BooleanValue disableIlmeniteGenValue;

    private ConfigManagerAsteroids()
    {
    }

    public static void define(ForgeConfigSpec.Builder builder, PlanetConfigMigration migration)
    {
        dimensionIDAsteroids = migration.readInt(Constants.CONFIG_CATEGORY_DIMENSIONS, "dimensionIDAsteroids", null, -30);
        dimensionIDAsteroidsValue = builder.comment("Dimension ID for Asteroids")
            .translation("gc.configgui.dimension_id_asteroids")
            .worldRestart()
            .defineInRange("dimensionIDAsteroids", dimensionIDAsteroids, Integer.MIN_VALUE, Integer.MAX_VALUE);
        idSchematicRocketT3 = migration.readInt(Constants.CONFIG_CATEGORY_SCHEMATIC, "idSchematicRocketT3", null, 4);
        idSchematicRocketT3Value = builder.comment("Schematic ID for Tier 3 Rocket, must be unique.")
            .translation("gc.configgui.id_schematic_rocket_t3")
            .worldRestart()
            .defineInRange("idSchematicRocketT3", idSchematicRocketT3, Integer.MIN_VALUE, Integer.MAX_VALUE);
        disableGalacticraftHelium = migration.readBoolean(Constants.CONFIG_CATEGORY_GENERAL, "disableGalacticraftHelium", null, false);
        disableGalacticraftHeliumValue = builder.comment("Option to disable Helium gas in Galacticraft (because it will be registered by another mod eg GregTech).")
            .translation("gc.configgui.disable_galacticraft_helium")
            .define("disableGalacticraftHelium", disableGalacticraftHelium);
        astroMinerMax = migration.readInt(Constants.CONFIG_CATEGORY_GENERAL, "maximumAstroMiners", null, 6);
        astroMinerMaxValue = builder.comment("Maximum number of Astro Miners each player is allowed to have active (default 6).")
            .translation("gc.configgui.astro_miners_max")
            .defineInRange("astroMinerMax", astroMinerMax, Integer.MIN_VALUE, Integer.MAX_VALUE);
        disableSmallAsteroids = migration.readBoolean(Constants.CONFIG_CATEGORY_GENERAL, "disableSmallAsteroids", null, false);
        disableSmallAsteroidsValue = builder.comment("Option to disable small asteroids from spawning in the Asteroids Dimension.")
            .translation("gc.configgui.disable_small_asteroids")
            .define("disableSmallAsteroids", disableSmallAsteroids);
        disableIronGen = migration.readBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Disable Iron Ore Gen on Asteroids", Constants.CONFIG_CATEGORY_GENERAL, false);
        disableIronGenValue = builder.comment("Disable Iron Ore Gen on Asteroids.")
            .translation("gc.configgui.disable_iron_gen_asteroids")
            .define("disableIronGen", disableIronGen);
        disableAluminumGen = migration.readBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Disable Aluminum Ore Gen on Asteroids", Constants.CONFIG_CATEGORY_GENERAL, false);
        disableAluminumGenValue = builder.comment("Disable Aluminum Ore Gen on Asteroids.")
            .translation("gc.configgui.disable_aluminum_gen_asteroids")
            .define("disableAluminumGen", disableAluminumGen);
        disableIlmeniteGen = migration.readBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Disable Ilmenite Ore Gen on Asteroids", Constants.CONFIG_CATEGORY_GENERAL, false);
        disableIlmeniteGenValue = builder.comment("Disable Ilmenite Ore Gen on Asteroids.")
            .translation("gc.configgui.disable_ilmenite_gen_asteroids")
            .define("disableIlmeniteGen", disableIlmeniteGen);
    }

    public static void load()
    {
        dimensionIDAsteroids = dimensionIDAsteroidsValue.get();
        idSchematicRocketT3 = idSchematicRocketT3Value.get();
        disableGalacticraftHelium = disableGalacticraftHeliumValue.get();
        astroMinerMax = astroMinerMaxValue.get();
        disableSmallAsteroids = disableSmallAsteroidsValue.get();
        disableIronGen = disableIronGenValue.get();
        disableAluminumGen = disableAluminumGenValue.get();
        disableIlmeniteGen = disableIlmeniteGenValue.get();
    }
}
