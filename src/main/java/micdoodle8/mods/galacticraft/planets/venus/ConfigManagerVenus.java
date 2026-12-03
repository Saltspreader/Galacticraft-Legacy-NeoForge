/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.planets.PlanetConfigMigration;
import net.minecraftforge.common.ForgeConfigSpec;

public final class ConfigManagerVenus
{
    public static int dimensionIDVenus = -31;
    public static boolean disableAmbientLightning = false;
    public static boolean disableAluminumGen = false;
    public static boolean disableCopperGen = false;
    public static boolean disableGalenaGen = false;
    public static boolean disableQuartzGen = false;
    public static boolean disableSiliconGen = false;
    public static boolean disableTinGen = false;
    public static boolean disableSolarGen = false;

    private static ForgeConfigSpec.IntValue dimensionIDVenusValue;
    private static ForgeConfigSpec.BooleanValue disableAmbientLightningValue;
    private static ForgeConfigSpec.BooleanValue disableAluminumGenValue;
    private static ForgeConfigSpec.BooleanValue disableCopperGenValue;
    private static ForgeConfigSpec.BooleanValue disableGalenaGenValue;
    private static ForgeConfigSpec.BooleanValue disableQuartzGenValue;
    private static ForgeConfigSpec.BooleanValue disableSiliconGenValue;
    private static ForgeConfigSpec.BooleanValue disableTinGenValue;
    private static ForgeConfigSpec.BooleanValue disableSolarGenValue;

    private ConfigManagerVenus()
    {
    }

    public static void define(ForgeConfigSpec.Builder builder, PlanetConfigMigration migration)
    {
        dimensionIDVenus = migration.readInt(Constants.CONFIG_CATEGORY_DIMENSIONS, "dimensionIDVenus", null, -31);
        dimensionIDVenusValue = builder.comment("Dimension ID for Venus")
            .translation("gc.configgui.dimension_id_venus")
            .worldRestart()
            .defineInRange("dimensionIDVenus", dimensionIDVenus, Integer.MIN_VALUE, Integer.MAX_VALUE);
        disableAmbientLightning = migration.readBoolean(Constants.CONFIG_CATEGORY_GENERAL, "disableAmbientLightning", Constants.CONFIG_CATEGORY_SCHEMATIC, false);
        disableAmbientLightningValue = builder.comment("Disables background thunder and lightning.")
            .translation("gc.configgui.disable_ambient_lightning")
            .define("disableAmbientLightning", disableAmbientLightning);
        disableAluminumGen = migration.readBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Disable Aluminum Ore Gen on Venus", null, false);
        disableAluminumGenValue = builder.comment("Disable Aluminum Ore Gen on Venus.")
            .translation("gc.configgui.disable_venus_aluminum_gen")
            .define("disableAluminumGen", disableAluminumGen);
        disableCopperGen = migration.readBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Disable Copper Ore Gen on Venus", null, false);
        disableCopperGenValue = builder.comment("Disable Copper Ore Gen on Venus.")
            .translation("gc.configgui.disable_venus_copper_gen")
            .define("disableCopperGen", disableCopperGen);
        disableGalenaGen = migration.readBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Disable Galena Ore Gen on Venus", null, false);
        disableGalenaGenValue = builder.comment("Disable Galena Ore Gen on Venus.")
            .translation("gc.configgui.disable_venus_galena_gen")
            .define("disableGalenaGen", disableGalenaGen);
        disableQuartzGen = migration.readBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Disable Quartz Ore Gen on Venus", null, false);
        disableQuartzGenValue = builder.comment("Disable Quartz Ore Gen on Venus.")
            .translation("gc.configgui.disable_venus_quartz_gen")
            .define("disableQuartzGen", disableQuartzGen);
        disableSiliconGen = migration.readBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Disable Silicon Ore Gen on Venus", null, false);
        disableSiliconGenValue = builder.comment("Disable Silicon Ore Gen on Venus.")
            .translation("gc.configgui.disable_venus_silicon_gen")
            .define("disableSiliconGen", disableSiliconGen);
        disableTinGen = migration.readBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Disable Tin Ore Gen on Venus", null, false);
        disableTinGenValue = builder.comment("Disable Tin Ore Gen on Venus.")
            .translation("gc.configgui.disable_venus_tin_gen")
            .define("disableTinGen", disableTinGen);
        disableSolarGen = migration.readBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Disable Solar Ore Gen on Venus", null, false);
        disableSolarGenValue = builder.comment("Disable Solar Ore Gen on Venus.")
            .translation("gc.configgui.disable_venus_solar_gen")
            .define("disableSolarGen", disableSolarGen);
    }

    public static void load()
    {
        dimensionIDVenus = dimensionIDVenusValue.get();
        disableAmbientLightning = disableAmbientLightningValue.get();
        disableAluminumGen = disableAluminumGenValue.get();
        disableCopperGen = disableCopperGenValue.get();
        disableGalenaGen = disableGalenaGenValue.get();
        disableQuartzGen = disableQuartzGenValue.get();
        disableSiliconGen = disableSiliconGenValue.get();
        disableTinGen = disableTinGenValue.get();
        disableSolarGen = disableSolarGenValue.get();
    }
}
