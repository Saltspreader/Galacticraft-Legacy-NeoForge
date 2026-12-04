/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.util;

import com.mojang.blaze3d.platform.InputConstants;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.io.WritingMode;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import net.minecraft.world.level.block.Block;


import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.energy.EnergyConfigHandler;
import micdoodle8.mods.galacticraft.core.recipe.RecipeManagerGC;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerClient;

import com.google.common.primitives.Ints;


public class ConfigManagerCore
{


    // GAME CONTROL
    public static boolean                    forceOverworldRespawn;
    public static boolean                    hardMode;
    public static boolean                    quickMode;
    public static boolean                    challengeMode;
    private static int                       challengeFlags;
    public static boolean                    challengeRecipes;
    public static boolean                    challengeMobDropsAndSpawning;
    public static boolean                    challengeSpawnHandling;
    public static boolean                    challengeAsteroidPopulation;
    public static boolean                    disableRocketsToOverworld;
    public static boolean                    disableSpaceStationCreation;
    public static boolean                    spaceStationsRequirePermission;
    public static boolean                    disableUpdateCheck;
    public static boolean                    enableSpaceRaceManagerPopup;
    public static boolean                    enableDebug;
    public static boolean                    enableSealerEdgeChecks;
    public static boolean                    disableLander;
    public static boolean                    recipesRequireGCAdvancedMetals = true;
    public static boolean                    canUseVanillaCopper;
    public static boolean                    allowLiquidGratings = true;

    // DIMENSIONS
    public static int                        idDimensionOverworld;
    public static int                        idDimensionOverworldOrbit;
    public static int                        idDimensionOverworldOrbitStatic;
    public static int                        idDimensionMoon = -28;
    public static int                        biomeIDbase                    = 102;
    public static boolean                    disableBiomeTypeRegistrations;
    public static int[]                      staticLoadDimensions           = {};
    public static int[]                      disableRocketLaunchDimensions  = {-1, 1};
    public static boolean                    disableRocketLaunchAllNonGC;
    public static int                        otherPlanetWorldBorders        = 0;
    public static boolean                    keepLoadedNewSpaceStations;

    // SCHEMATICS
    public static int                        idSchematicRocketT1;
    public static int                        idSchematicMoonBuggy = 1;
    public static int                        idSchematicAddSchematic = Integer.MAX_VALUE;

    // ACHIEVEMENTS
    public static int                        idAchievBase;

    // CLIENT / VISUAL FX
    public static boolean                    moreStars;
    public static boolean                    disableSpaceshipParticles;
    public static boolean                    disableVehicleCameraChanges;
    public static boolean                    oxygenIndicatorLeft;
    public static boolean                    oxygenIndicatorBottom;
    public static boolean                    overrideCapes;
    public static boolean                    disableRocketIconRotation;

    // DIFFICULTY
    public static double                     dungeonBossHealthMod;
    public static int                        suffocationCooldown;
    public static int                        suffocationDamage;
    public static int                        rocketFuelFactor;
    public static double                     meteorSpawnMod;
    public static boolean                    meteorBlockDamageEnabled;
    public static boolean                    disableSpaceshipGrief;
    public static double                     spaceStationEnergyScalar;

    // WORLDGEN
    public static boolean                    enableCopperOreGen;
    public static boolean                    enableTinOreGen;
    public static boolean                    enableAluminumOreGen;
    public static boolean                    enableSiliconOreGen;
    public static boolean                    disableCheeseMoon;
    public static boolean                    disableTinMoon;
    public static boolean                    disableCopperMoon;
    public static boolean                    disableMoonVillageGen;
    public static boolean                    disableSapphireMoon;
    public static int[]                      externalOilGen;
    public static double                     oilGenFactor;
    public static boolean                    retrogenOil;
    public static String[]                   oregenIDs                      = {};
    public static boolean                    enableOtherModsFeatures;
    public static boolean                    whitelistCoFHCoreGen;
    public static boolean                    enableThaumCraftNodes;

    // COMPATIBILITY
    public static String[]                   sealableIDs                    = {};
    public static String[]                   detectableIDs                  = {};
    public static boolean                    alternateCanisterRecipe;
    public static String                     otherModsSilicon;
    public static boolean                    useOldOilFluidID;
    public static boolean                    useOldFuelFluidID;

    // KEYBOARD AND MOUSE
    public static String                     keyOverrideMap;
    public static String                     keyOverrideFuelLevel;
    public static String                     keyOverrideToggleAdvGoggles;
    public static int                        keyOverrideMapI;
    public static int                        keyOverrideFuelLevelI;
    public static int                        keyOverrideToggleAdvGogglesI;
    public static float                      mapMouseScrollSensitivity;
    public static boolean                    invertMapMouseScroll;

    // CHUNKLOADING
    public static boolean                    loadOnLogin;

    public static ArrayList<Object>          clientSave                     = null;
    private static final List<String> STATIC_DIMENSIONS_PATH = List.of(Constants.CONFIG_CATEGORY_DIMENSIONS, "Static Loaded Dimensions");
    private static CommentedFileConfig config;

    public static void initialize(Path file, Path... legacyFiles)
    {
        try
        {
            Files.createDirectories(file.toAbsolutePath().getParent());
            CommentedFileConfig opened = CommentedFileConfig.builder(file).sync().writingMode(WritingMode.REPLACE_ATOMIC).build();
            opened.load();
            config = opened;
        }
        catch (IOException | RuntimeException failure)
        {
            GalacticraftCore.logger.error(failure, "Could not open core config " + file);
            config = null;
        }

        CoreConfigValues values = new CoreConfigValues(config, legacyFiles);
        enableDebug = values.getBoolean(Constants.CONFIG_CATEGORY_GENERAL, "Enable Debug Messages", false,
            "If this is enabled, debug messages will appear in the console. This is useful for finding bugs in the mod.");

        idDimensionOverworld = values.getInt(Constants.CONFIG_CATEGORY_DIMENSIONS, "idDimensionOverworld", 0,
            "Dimension ID for the Overworld (as seen in the Celestial Map)");

        idDimensionMoon = values.getInt(Constants.CONFIG_CATEGORY_DIMENSIONS, "idDimensionMoon", -28,
            "Dimension ID for the Moon");

        idDimensionOverworldOrbit = values.getInt(Constants.CONFIG_CATEGORY_DIMENSIONS, "idDimensionOverworldOrbit", -27,
            "WorldProvider ID for Overworld Space Stations (advanced: do not change unless you have conflicts)");

        idDimensionOverworldOrbitStatic = values.getInt(Constants.CONFIG_CATEGORY_DIMENSIONS, "idDimensionOverworldOrbitStatic", -26,
            "WorldProvider ID for Static Space Stations (advanced: do not change unless you have conflicts)");

        biomeIDbase = values.getInt(Constants.CONFIG_CATEGORY_DIMENSIONS, "biomeIDBase", 102,
            "Biome ID base. GC will use biome IDs from this to this + 3, or more with addons. Allowed 40-250. Default 102.");
        if (biomeIDbase < 40 || biomeIDbase > 250)
        {
            biomeIDbase = 102;
        }

        staticLoadDimensions = values.getIntList(Constants.CONFIG_CATEGORY_DIMENSIONS, "Static Loaded Dimensions", ConfigManagerCore.staticLoadDimensions,
            "IDs to load at startup, and keep loaded until server stops. Can be added via /gckeeploaded");

        keepLoadedNewSpaceStations = values.getBoolean(Constants.CONFIG_CATEGORY_DIMENSIONS, "Set new Space Stations to be static loaded", true,
            "Set this to true to have an automatic /gckeeploaded for any new Space Station created.");

        String[] launchRestrictions = values.getStringList(Constants.CONFIG_CATEGORY_DIMENSIONS, "Dimensions where rockets cannot launch", new String[] {"1", "-1"},
            "IDs of dimensions where rockets should not launch - this should always include the Nether.");
        disableRocketLaunchDimensions = CoreConfigValues.parseInts(List.of(launchRestrictions));
        disableRocketLaunchAllNonGC = searchAsterisk(launchRestrictions);

        disableRocketsToOverworld = values.getBoolean(Constants.CONFIG_CATEGORY_DIMENSIONS, "Disable rockets from returning to Overworld", false,
            "If true, rockets will be unable to reach the Overworld (only use this in special modpacks!)");

        otherPlanetWorldBorders = values.getInt(Constants.CONFIG_CATEGORY_SERVER, "World border for landing location on other planets (Moon, Mars, etc)", 0,
            "Set this to 0 for no borders (default).  If set to e.g. 2000, players will land on the Moon inside the x,z range -2000 to 2000.)");

        forceOverworldRespawn = values.getBoolean(Constants.CONFIG_CATEGORY_GENERAL, "Force Overworld Spawn", false,
            "By default, you will respawn on Galacticraft dimensions if you die. If you are dying over and over on a planet, set this to true, and you will respawn back on the Overworld.");

        //

        idSchematicRocketT1 = values.getInt(Constants.CONFIG_CATEGORY_SCHEMATIC, "idSchematicRocketT1", 0,
            "Schematic ID for Tier 1 Rocket, must be unique.");

        idSchematicMoonBuggy = values.getInt(Constants.CONFIG_CATEGORY_SCHEMATIC, "idSchematicMoonBuggy", 1,
            "Schematic ID for Moon Buggy, must be unique.");

        idSchematicAddSchematic = values.getInt(Constants.CONFIG_CATEGORY_SCHEMATIC, "idSchematicAddSchematic", Integer.MAX_VALUE,
            "Schematic ID for \"Add Schematic\" Page, must be unique");

        //

        idAchievBase = values.getInt(Constants.CONFIG_CATEGORY_ACHIEVEMENTS, "idAchievBase", 1784,
            "Base Achievement ID. All achievement IDs will start at this number.");

        //Client side

        moreStars = values.getBoolean(Constants.CONFIG_CATEGORY_CLIENT, "More Stars", true,
            "Setting this to false will revert night skies back to default minecraft star count");

        disableSpaceshipParticles = values.getBoolean(Constants.CONFIG_CATEGORY_CLIENT, "Disable Spaceship Particles", false,
            "If you have FPS problems, setting this to true will help if rocket particles are in your sights");

        disableVehicleCameraChanges = values.getBoolean(Constants.CONFIG_CATEGORY_CLIENT, "Disable Vehicle Third-Person and Zoom", false,
            "If you're using this mod in virtual reality, or if you don't want the camera changes when entering a Galacticraft vehicle, set this to true.");

        oxygenIndicatorLeft = values.getBoolean(Constants.CONFIG_CATEGORY_CLIENT, "Minimap Left", false,
            "If true, this will move the Oxygen Indicator to the left side. You can combine this with \"Minimap Bottom\"");

        oxygenIndicatorBottom = values.getBoolean(Constants.CONFIG_CATEGORY_CLIENT, "Minimap Bottom", false,
            "If true, this will move the Oxygen Indicator to the bottom. You can combine this with \"Minimap Left\"");

        disableRocketIconRotation = values.getBoolean(Constants.CONFIG_CATEGORY_CLIENT, "Disable Rocket Icon Rotation", false,
            "If you have FPS problems, setting this to true will disable GC Rocket icons from rotating in GUI's");

        //World gen

        oilGenFactor = values.getDouble(Constants.CONFIG_CATEGORY_WORLDGEN, "Oil Generation Factor", 1.8,
            "Increasing this will increase amount of oil that will generate in each chunk.");

        externalOilGen = values.getIntList(Constants.CONFIG_CATEGORY_WORLDGEN, "Oil gen in external dimensions", new int[] {0},
            "List of non-galacticraft dimension IDs to generate oil in.");

        retrogenOil = values.getBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Retro Gen of GC Oil in existing map chunks", false,
            "If this is enabled, GC oil will be added to existing Overworld maps where possible.");

        enableCopperOreGen = values.getBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Enable Copper Ore Gen", true,
            "If this is enabled, copper ore will generate on the overworld.");

        enableTinOreGen = values.getBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Enable Tin Ore Gen", true,
            "If this is enabled, tin ore will generate on the overworld.");

        enableAluminumOreGen = values.getBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Enable Aluminum Ore Gen", true,
            "If this is enabled, aluminum ore will generate on the overworld.");

        enableSiliconOreGen = values.getBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Enable Silicon Ore Gen", true,
            "If this is enabled, silicon ore will generate on the overworld.");

        disableCheeseMoon = values.getBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Disable Cheese Ore Gen on Moon", false,
            "Disable Cheese Ore Gen on Moon.");

        disableTinMoon = values.getBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Disable Tin Ore Gen on Moon", false,
            "Disable Tin Ore Gen on Moon.");

        disableCopperMoon = values.getBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Disable Copper Ore Gen on Moon", false,
            "Disable Copper Ore Gen on Moon.");

        disableSapphireMoon = values.getBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Disable Sapphire Ore Gen on Moon", false,
            "Disable Sapphire Ore Gen on Moon.");

        disableMoonVillageGen = values.getBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Disable Moon Village Gen", false,
            "If true, moon villages will not generate.");

        enableOtherModsFeatures = values.getBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Generate all other mods features on planets", false,
            "If this is enabled, other mods' standard ores and all other features (eg. plants) can generate on the Moon and planets. Apart from looking wrong, this make cause 'Already Decorating!' type crashes.  NOT RECOMMENDED!  See Wiki.");

        whitelistCoFHCoreGen = values.getBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Whitelist CoFHCore worldgen to generate its ores and lakes on planets", false,
            "If generate other mods features is disabled as recommended, this setting can whitelist CoFHCore custom worldgen on planets.");

        enableThaumCraftNodes = values.getBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Generate ThaumCraft wild nodes on planetary surfaces", true,
            "If ThaumCraft is installed, ThaumCraft wild nodes can generate on the Moon and planets.");

        oregenIDs = values.getStringList(Constants.CONFIG_CATEGORY_WORLDGEN, "Other mods ores for GC to generate on the Moon and planets", new String[] {},
            "Enter IDs of other mods' ores here for Galacticraft to generate them on the Moon and other planets. Format is BlockName or BlockName:metadata. Use optional parameters at end of each line: /RARE /UNCOMMON or /COMMON for rarity in a chunk; /DEEP /SHALLOW or /BOTH for height; /SINGLE /STANDARD or /LARGE for clump size; /XTRARANDOM for ores sometimes there sometimes not at all.  /ONLYMOON or /ONLYMARS if wanted on one planet only.  If nothing specified, defaults are /COMMON, /BOTH and /STANDARD.  Repeat lines to generate a huge quantity of ores.");

        useOldOilFluidID = values.getBoolean(Constants.CONFIG_CATEGORY_COMPATIBILITY, "Use legacy oilgc fluid registration", false,
            "Set to true to make Galacticraft oil register as oilgc, for backwards compatibility with previously generated worlds.");

        useOldFuelFluidID = values.getBoolean(Constants.CONFIG_CATEGORY_COMPATIBILITY, "Use legacy fuelgc fluid registration", false,
            "Set to true to make Galacticraft fuel register as fuelgc, for backwards compatibility with previously generated worlds.");

        disableLander = values.getBoolean(Constants.CONFIG_CATEGORY_GENERAL, "Disable lander on Moon and other planets", false,
            "If this is true, the player will parachute onto the Moon instead - use only in debug situations.");

        //Server side

        disableSpaceshipGrief = values.getBoolean(Constants.CONFIG_CATEGORY_DIFFICULTY, "Disable Spaceship Explosion", false,
            "Spaceships will not explode on contact if set to true.");

        spaceStationsRequirePermission = values.getBoolean(Constants.CONFIG_CATEGORY_SERVER, "Space Stations Require Permission", true,
            "While true, space stations require you to invite other players using /ssinvite <playername>");

        disableSpaceStationCreation = values.getBoolean(Constants.CONFIG_CATEGORY_SERVER, "Disable Space Station creation", false,
            "If set to true on a server, players will be completely unable to create space stations.");

        overrideCapes = values.getBoolean(Constants.CONFIG_CATEGORY_CLIENT, "Override Capes", true,
            "By default, Galacticraft will override capes with the mod's donor cape. Set to false to disable.");

        spaceStationEnergyScalar = values.getDouble(Constants.CONFIG_CATEGORY_DIFFICULTY, "Space Station Solar Energy Multiplier", 2.0,
            "Solar panels will work (default 2x) more effective on space stations.");

        sealableIDs = values.getStringList(Constants.CONFIG_CATEGORY_COMPATIBILITY, "External Sealable IDs", new String[] {"glass_pane"},
            "List non-opaque blocks from other mods (for example, special types of glass) that the Oxygen Sealer should recognize as solid seals. Format is 'modid:blockname:meta'\n'modid' is optional but will default to 'minecraft'\n'meta' can be '*' and will be all variants of that block if any");

        detectableIDs = values.getStringList(Constants.CONFIG_CATEGORY_COMPATIBILITY, "External Detectable IDs", new String[] {"coal_ore", "diamond_ore", "gold_ore", "iron_ore", "lapis_ore", "redstone_ore"},
            "List blocks from other mods that the Sensor Glasses should recognize as solid blocks. Format is 'modid:blockname:meta'\n'modid' is optional but will default to 'minecraft'\n'meta' can be '*' and will be all variants of that block if any");

        quickMode = values.getBoolean(Constants.CONFIG_CATEGORY_DIFFICULTY, "Quick Game Mode", false,
            "Set this to true for less metal use in Galacticraft recipes (makes the game easier).");

        hardMode = values.getBoolean(Constants.CONFIG_CATEGORY_DIFFICULTY, "Harder Difficulty", false,
            "Set this to true for increased difficulty in modpacks (see forum for more info).");

        challengeMode = values.getBoolean(Constants.CONFIG_CATEGORY_DIFFICULTY, "Adventure Game Mode", false,
            "Set this to true for a challenging adventure where the player starts the game stranded in the Asteroids dimension with low resources (only effective if Galacticraft Planets installed).");

        challengeFlags = values.getInt(Constants.CONFIG_CATEGORY_DIFFICULTY, "Adventure Game Mode Flags", 15,
            "Add together flags 8, 4, 2, 1 to enable the four elements of adventure game mode. Default 15.  1 = extended compressor recipes.  2 = mob drops and spawning.  4 = more trees in hollow asteroids.  8 = start stranded in Asteroids.");

        suffocationCooldown = Math.min(Math.max(50, values.getInt(Constants.CONFIG_CATEGORY_DIFFICULTY, "Suffocation Cooldown", 100,
            "Lower/Raise this value to change time between suffocation damage ticks (allowed range 50-250)")), 250);

        suffocationDamage = values.getInt(Constants.CONFIG_CATEGORY_DIFFICULTY, "Suffocation Damage", 2,
            "Change this value to modify the damage taken per suffocation tick");

        dungeonBossHealthMod = values.getDouble(Constants.CONFIG_CATEGORY_DIFFICULTY, "Dungeon Boss Health Modifier", 1.0,
            "Change this if you wish to balance the mod (if you have more powerful weapon mods).");

        enableSealerEdgeChecks = values.getBoolean(Constants.CONFIG_CATEGORY_SERVER, "Enable Sealed edge checks", true,
            "If this is enabled, areas sealed by Oxygen Sealers will run a seal check when the player breaks or places a block (or on block updates).  This should be enabled for a 100% accurate sealed status, but can be disabled on servers for performance reasons.");

        alternateCanisterRecipe = values.getBoolean(Constants.CONFIG_CATEGORY_COMPATIBILITY, "Alternate recipe for canisters", false,
            "Enable this if the standard canister recipe causes a conflict.");

        otherModsSilicon = values.getString(Constants.CONFIG_CATEGORY_COMPATIBILITY, "OreDict name of other mod's silicon", "itemSilicon",
            "Use an item tag such as c:gems/silicon, or keep the legacy ore name. Use an unused tag name to disable.");

        canUseVanillaCopper = values.getBoolean(Constants.CONFIG_CATEGORY_COMPATIBILITY, "Can Use Vanilla Copper", false,
            "Allow vanilla copper ingots in Galacticraft copper recipes. Copper ingots from other mods are unaffected.");

        recipesRequireGCAdvancedMetals = values.getBoolean(Constants.CONFIG_CATEGORY_COMPATIBILITY, "Must use GC's own space metals in recipes", true,
            "Should normally be true. If you set this to false, in a modpack with other mods with the same metals, players may be able to craft advanced GC items without travelling to Moon, Mars, Asteroids etc.");

        keyOverrideMap = values.getString(Constants.CONFIG_CATEGORY_KEYS, "Open Galaxy Map", "KEY_M",
            "Default Map key on first Galacticraft run only. After first run, change keys by Minecraft in-game Controls menu.  Valid settings: KEY_ followed by 0-9 or A-Z.");
        keyOverrideMapI = parseKeyValue(keyOverrideMap);

        keyOverrideFuelLevel = values.getString(Constants.CONFIG_CATEGORY_KEYS, "Open Rocket GUI", "KEY_F",
            "Default Rocket/Fuel key on first Galacticraft run only. After first run, change keys by Minecraft in-game Controls menu.  Valid settings: KEY_ followed by 0-9 or A-Z.");
        keyOverrideFuelLevelI = parseKeyValue(keyOverrideFuelLevel);

        keyOverrideToggleAdvGoggles = values.getString(Constants.CONFIG_CATEGORY_KEYS, "Toggle Advanced Goggles", "KEY_K",
            "Default Goggles key on first Galacticraft run only. After first run, change keys by Minecraft in-game Controls menu.  Valid settings: KEY_ followed by 0-9 or A-Z.");
        keyOverrideToggleAdvGogglesI = parseKeyValue(keyOverrideToggleAdvGoggles);

        rocketFuelFactor = values.getInt(Constants.CONFIG_CATEGORY_COMPATIBILITY, "Rocket fuel factor", 1,
            "The normal factor is 1.  Increase this to 2 - 5 if other mods with a lot of oil (e.g. BuildCraft) are installed to increase GC rocket fuel requirement.");

        mapMouseScrollSensitivity = (float) values.getDouble(Constants.CONFIG_CATEGORY_CONTROLS, "Map Scroll Mouse Sensitivity", 1.0,
            "Increase to make the mouse drag scroll more sensitive, decrease to lower sensitivity.");

        invertMapMouseScroll = values.getBoolean(Constants.CONFIG_CATEGORY_CONTROLS, "Map Scroll Mouse Invert", false,
            "Set to true to invert the mouse scroll feature on the galaxy map.");

        meteorSpawnMod = values.getDouble(Constants.CONFIG_CATEGORY_DIFFICULTY, "Meteor Spawn Modifier", 1.0,
            "Set to a value between 0.0 and 1.0 to decrease meteor spawn chance (all dimensions).");

        meteorBlockDamageEnabled = values.getBoolean(Constants.CONFIG_CATEGORY_DIFFICULTY, "Meteor Block Damage Enabled", true,
            "Set to false to stop meteors from breaking blocks on contact.");

        disableUpdateCheck = values.getBoolean(Constants.CONFIG_CATEGORY_GENERAL, "Disable Update Check", false,
            "Update check will not run if this is set to true.");

        allowLiquidGratings = values.getBoolean(Constants.CONFIG_CATEGORY_GENERAL, "Allow liquids into Gratings", true,
            "Liquids will not flow into Grating block if this is set to false.");

        disableBiomeTypeRegistrations = values.getBoolean(Constants.CONFIG_CATEGORY_WORLDGEN, "Disable Biome Type Registrations", false,
            "Biome Types will not be registered in the BiomeDictionary if this is set to true.");

        enableSpaceRaceManagerPopup = values.getBoolean(Constants.CONFIG_CATEGORY_GENERAL, "Enable Space Race Manager Popup", false,
            "Space Race Manager will show on-screen after login, if enabled.");

        loadOnLogin = values.getBoolean("chunkloading", "LoadOnLogin", true,
            "If you don't want each player's chunks to load when they log in, set to false");

        challengeModeUpdate();
        forceSave();
    }

    public static void forceSave()
    {
        if (config != null)
        {
            try
            {
                config.save();
            }
            catch (RuntimeException failure)
            {
                GalacticraftCore.logger.error(failure, "Could not save core config");
            }
        }
    }

    public static boolean setLoaded(int newID)
    {
        boolean found = false;

        for (int staticLoadDimension : ConfigManagerCore.staticLoadDimensions)
        {
            if (staticLoadDimension == newID)
            {
                found = true;
                break;
            }
        }

        if (!found)
        {
            int[] oldIDs = ConfigManagerCore.staticLoadDimensions;
            ConfigManagerCore.staticLoadDimensions = new int[ConfigManagerCore.staticLoadDimensions.length + 1];
            System.arraycopy(oldIDs, 0, staticLoadDimensions, 0, oldIDs.length);

            ConfigManagerCore.staticLoadDimensions[ConfigManagerCore.staticLoadDimensions.length - 1] = newID;
            Arrays.sort(staticLoadDimensions);
            if (config != null)
            {
                config.set(STATIC_DIMENSIONS_PATH, List.copyOf(Ints.asList(staticLoadDimensions)));
                forceSave();
            }
        }

        return !found;
    }

    public static boolean setUnloaded(int idToRemove)
    {
        int foundCount = 0;

        for (int staticLoadDimension : ConfigManagerCore.staticLoadDimensions)
        {
            if (staticLoadDimension == idToRemove)
            {
                foundCount++;
            }
        }

        if (foundCount > 0)
        {
            List<Integer> idArray = new ArrayList<>(Ints.asList(ConfigManagerCore.staticLoadDimensions));
            idArray.removeAll(Collections.singleton(idToRemove));

            ConfigManagerCore.staticLoadDimensions = new int[idArray.size()];

            for (int i = 0; i < idArray.size(); i++)
            {
                ConfigManagerCore.staticLoadDimensions[i] = idArray.get(i);
            }

            Arrays.sort(staticLoadDimensions);
            if (config != null)
            {
                config.set(STATIC_DIMENSIONS_PATH, List.copyOf(Ints.asList(staticLoadDimensions)));
                forceSave();
            }
        }

        return foundCount > 0;
    }

    public static void challengeModeUpdate()
    {
        if (challengeMode)
        {
            challengeRecipes = (challengeFlags & 1) > 0;
            challengeMobDropsAndSpawning = (challengeFlags & 2) > 0;
            challengeAsteroidPopulation = (challengeFlags & 4) > 0;
            challengeSpawnHandling = (challengeFlags & 8) > 0;
        }
        else
        {
            challengeRecipes = false;
            challengeMobDropsAndSpawning = false;
            challengeAsteroidPopulation = false;
            challengeSpawnHandling = false;
        }
    }

    private static boolean searchAsterisk(String[] strings)
    {
        for (String s : strings)
        {
            if (s != null && "*".equals(s.trim()))
            {
                return true;
            }
        }
        return false;
    }

    public static List<Object> getServerConfigOverride()
    {
        ArrayList<Object> returnList = new ArrayList<>();
        int modeFlags = ConfigManagerCore.hardMode ? 1 : 0;
        modeFlags += ConfigManagerCore.quickMode ? 2 : 0;
        modeFlags += ConfigManagerCore.challengeMode ? 4 : 0;
        modeFlags += ConfigManagerCore.disableSpaceStationCreation ? 8 : 0;
        modeFlags += ConfigManagerCore.recipesRequireGCAdvancedMetals ? 16 : 0;
        modeFlags += ConfigManagerCore.challengeRecipes ? 32 : 0;
        modeFlags += ConfigManagerCore.allowLiquidGratings ? 64 : 0;
        modeFlags += ConfigManagerCore.canUseVanillaCopper ? 128 : 0;
        returnList.add(modeFlags);
        returnList.add(ConfigManagerCore.dungeonBossHealthMod);
        returnList.add(ConfigManagerCore.suffocationDamage);
        returnList.add(ConfigManagerCore.suffocationCooldown);
        returnList.add(ConfigManagerCore.rocketFuelFactor);
        returnList.add(ConfigManagerCore.otherModsSilicon);
        // If changing this, update definition of
        // EnumSimplePacket.C_UPDATE_CONFIGS - see comment in
        // setConfigOverride() below
        EnergyConfigHandler.serverConfigOverride(returnList);

        returnList.add(ConfigManagerCore.detectableIDs.clone());
        // TODO Should this include any other client-side configurables too?
        return returnList;
    }

    public static void setConfigOverride(List<Object> configs)
    {
        int dataCount = 0;
        int modeFlag = (Integer) configs.get(dataCount++);
        ConfigManagerCore.hardMode = (modeFlag & 1) != 0;
        ConfigManagerCore.quickMode = (modeFlag & 2) != 0;
        ConfigManagerCore.challengeMode = (modeFlag & 4) != 0;
        ConfigManagerCore.disableSpaceStationCreation = (modeFlag & 8) != 0;
        ConfigManagerCore.recipesRequireGCAdvancedMetals = (modeFlag & 16) != 0;
        ConfigManagerCore.challengeRecipes = (modeFlag & 32) != 0;
        ConfigManagerCore.allowLiquidGratings = (modeFlag & 64) != 0;
        ConfigManagerCore.canUseVanillaCopper = (modeFlag & 128) != 0;
        ConfigManagerCore.dungeonBossHealthMod = (Double) configs.get(dataCount++);
        ConfigManagerCore.suffocationDamage = (Integer) configs.get(dataCount++);
        ConfigManagerCore.suffocationCooldown = (Integer) configs.get(dataCount++);
        ConfigManagerCore.rocketFuelFactor = (Integer) configs.get(dataCount++);
        ConfigManagerCore.otherModsSilicon = (String) configs.get(dataCount++);
        // If adding any additional data objects here, also remember to update
        // the packet definition of EnumSimplePacket.C_UPDATE_CONFIGS in
        // PacketSimple
        // Current working packet definition: Integer.class, Double.class,
        // Integer.class, Integer.class, Integer.class, String.class,
        // Float.class, Float.class, Float.class, Float.class, Integer.class,
        // String[].class

        EnergyConfigHandler.setConfigOverride((Float) configs.get(dataCount++), (Float) configs.get(dataCount++), (Float) configs.get(dataCount++), (Float) configs.get(dataCount++), (Integer) configs.get(dataCount++));

        int sizeIDs = configs.size() - dataCount;
        if (sizeIDs > 0)
        {
            Object dataLast = configs.get(dataCount);
            if (dataLast instanceof String)
            {
                ConfigManagerCore.detectableIDs = new String[sizeIDs];
                for (int j = 0; j < sizeIDs; j++)
                    ConfigManagerCore.detectableIDs[j] = new String((String) configs.get(dataCount++));
            }
            else if (dataLast instanceof String[])
            {
                ConfigManagerCore.detectableIDs = ((String[]) dataLast);
            }
            TickHandlerClient.registerDetectableBlocks(false);
        }

        challengeModeUpdate();
        RecipeManagerGC.setConfigurableRecipes();
    }

    public static void saveClientConfigOverrideable()
    {
        if (ConfigManagerCore.clientSave == null)
        {
            ConfigManagerCore.clientSave = (ArrayList<Object>) ConfigManagerCore.getServerConfigOverride();
        }
    }

    public static void restoreClientConfigOverrideable()
    {
        if (ConfigManagerCore.clientSave != null)
        {
            ConfigManagerCore.setConfigOverride(clientSave);
        }
    }

    private static int parseKeyValue(String key)
    {
        if (key.length() == 5 && key.startsWith("KEY_"))
        {
            char code = key.charAt(4);
            if (code >= 'A' && code <= 'Z')
            {
                return InputConstants.KEY_A + code - 'A';
            }
            if (code >= '1' && code <= '9')
            {
                return InputConstants.KEY_1 + code - '1';
            }
            if (code == '0')
            {
                return InputConstants.KEY_0;
            }
        }

        GalacticraftCore.logger.error("Failed to parse keyboard key: " + key + "... Use values A-Z or 0-9");
        return 0;
    }
}
