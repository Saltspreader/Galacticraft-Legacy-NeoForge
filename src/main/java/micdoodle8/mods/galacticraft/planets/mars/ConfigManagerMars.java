/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.planets.PlanetConfigMigration;
import net.minecraftforge.common.ForgeConfigSpec;

public final class ConfigManagerMars
{
    public static int dimensionIDMars = -29;
    public static int idSchematicRocketT2 = 2;
    public static int idSchematicCargoRocket = 3;
    public static boolean launchControllerChunkLoad = true;
    public static boolean launchControllerAllDims = false;
    public static boolean disableIronGen = false;
    public static boolean disableCopperGen = false;
    public static boolean disableTinGen = false;
    public static boolean disableDeshGen = false;

    private static ForgeConfigSpec.IntValue dimensionIDMarsValue;
    private static ForgeConfigSpec.IntValue idSchematicRocketT2Value;
    private static ForgeConfigSpec.IntValue idSchematicCargoRocketValue;
    private static ForgeConfigSpec.BooleanValue launchControllerChunkLoadValue;
    private static ForgeConfigSpec.BooleanValue launchControllerAllDimsValue;
    private static ForgeConfigSpec.BooleanValue disableIronGenValue;
    private static ForgeConfigSpec.BooleanValue disableCopperGenValue;
    private static ForgeConfigSpec.BooleanValue disableTinGenValue;
    private static ForgeConfigSpec.BooleanValue disableDeshGenValue;

    private ConfigManagerMars()
    {
    }

    public static void define(ForgeConfigSpec.Builder builder, PlanetConfigMigration migration)
    {
        dimensionIDMars = migration.readInt(Constants.CONFIG_CATEGORY_DIMENSIONS, "dimensionIDMars", null, -29);
        dimensionIDMarsValue = builder.comment("Dimension ID for Mars")
            .translation("gc.configgui.dimension_id_mars")
            .worldRestart()
            .defineInRange("dimensionIDMars", dimensionIDMars, Integer.MIN_VALUE, Integer.MAX_VALUE);
        idSchematicRocketT2 = migration.readInt(Constants.CONFIG_CATEGORY_SCHEMATIC, "idSchematicRocketT2", null, 2);
        idSchematicRocketT2Value = builder.comment("Schematic ID for Tier 2 Rocket, must be unique.")
            .translation("gc.configgui.id_schematic_rocket_t2")
            .worldRestart()
            .defineInRange("idSchematicRocketT2", idSchematicRocketT2, Integer.MIN_VALUE, Integer.MAX_VALUE);
        idSchematicCargoRocket = migration.readInt(Constants.CONFIG_CATEGORY_SCHEMATIC, "idSchematicCargoRocket", null, 3);
        idSchematicCargoRocketValue = builder.comment("Schematic ID for Cargo Rocket, must be unique.")
            .translation("gc.configgui.id_schematic_cargo_rocket")
            .worldRestart()
            .defineInRange("idSchematicCargoRocket", idSchematicCargoRocket, Integer.MIN_VALUE, Integer.MAX_VALUE);
        launchControllerChunkLoad = migration.readBoolean(Constants.CONFIG_CATEGORY_GENERAL, "launchControllerChunkLoad", null, true);
        launchControllerChunkLoadValue = builder.comment("Whether or not the launch controller acts as a chunk loader. Will cause issues if disabled!")
            .translation("gc.configgui.launch_controller_chunk_load")
            .define("launchControllerChunkLoad", launchControllerChunkLoad);
        launchControllerAllDims = migration.readBoolean(Constants.CONFIG_CATEGORY_GENERAL, "launchControllerAllDims", null, false);
        launchControllerAllDimsValue = builder.comment("May rarely cause issues if enabled, depends on how the other mod's dimensions are.")
            .translation("gc.configgui.launch_controller_all_dims")
            .define("launchControllerAllDims", launchControllerAllDims);
        disableIronGen = migration.readBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Disable Iron Ore Gen on Mars", Constants.CONFIG_CATEGORY_GENERAL, false);
        disableIronGenValue = builder.comment("Disable Iron Ore Gen on Mars.")
            .translation("gc.configgui.disable_iron_gen_mars")
            .define("disableIronGen", disableIronGen);
        disableCopperGen = migration.readBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Disable Copper Ore Gen on Mars", Constants.CONFIG_CATEGORY_GENERAL, false);
        disableCopperGenValue = builder.comment("Disable Copper Ore Gen on Mars.")
            .translation("gc.configgui.disable_copper_gen_mars")
            .define("disableCopperGen", disableCopperGen);
        disableTinGen = migration.readBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Disable Tin Ore Gen on Mars", Constants.CONFIG_CATEGORY_GENERAL, false);
        disableTinGenValue = builder.comment("Disable Tin Ore Gen on Mars.")
            .translation("gc.configgui.disable_tin_gen_mars")
            .define("disableTinGen", disableTinGen);
        disableDeshGen = migration.readBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Disable Desh Ore Gen on Mars", Constants.CONFIG_CATEGORY_GENERAL, false);
        disableDeshGenValue = builder.comment("Disable Desh Ore Gen on Mars.")
            .translation("gc.configgui.disable_desh_gen_mars")
            .define("disableDeshGen", disableDeshGen);
    }

    public static void load()
    {
        dimensionIDMars = dimensionIDMarsValue.get();
        idSchematicRocketT2 = idSchematicRocketT2Value.get();
        idSchematicCargoRocket = idSchematicCargoRocketValue.get();
        launchControllerChunkLoad = launchControllerChunkLoadValue.get();
        launchControllerAllDims = launchControllerAllDimsValue.get();
        disableIronGen = disableIronGenValue.get();
        disableCopperGen = disableCopperGenValue.get();
        disableTinGen = disableTinGenValue.get();
        disableDeshGen = disableDeshGenValue.get();
    }
}
