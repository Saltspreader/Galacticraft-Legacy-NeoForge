/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core;

import micdoodle8.mods.galacticraft.planets.venus.items.ItemBasicVenus;
import micdoodle8.mods.galacticraft.planets.venus.items.ItemThermalPaddingTier2;
import micdoodle8.mods.galacticraft.planets.venus.VenusItems;
import micdoodle8.mods.galacticraft.planets.asteroids.items.ItemThermalPadding;
import micdoodle8.mods.galacticraft.planets.asteroids.items.ItemOrionDrive;
import micdoodle8.mods.galacticraft.planets.asteroids.items.ItemHeavyNoseCone;
import micdoodle8.mods.galacticraft.planets.asteroids.items.ItemAstroMiner;
import micdoodle8.mods.galacticraft.planets.asteroids.items.ItemTier3Rocket;
import micdoodle8.mods.galacticraft.planets.asteroids.items.ItemBasicAsteroids;
import micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems;
import micdoodle8.mods.galacticraft.planets.mars.items.ItemTier2Rocket;
import micdoodle8.mods.galacticraft.planets.mars.items.ItemBasicMars;
import micdoodle8.mods.galacticraft.planets.mars.items.ItemSchematicTier2;
import micdoodle8.mods.galacticraft.planets.mars.items.MarsItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import micdoodle8.mods.galacticraft.core.items.CanisterFluidHandler;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.world.item.equipment.ArmorType;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.resources.Identifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import micdoodle8.mods.galacticraft.core.recipe.RecipeItemTags;
import net.neoforged.neoforge.registries.RegisterEvent.RegisterHelper;

import micdoodle8.mods.galacticraft.core.items.ItemArmorGC;
import micdoodle8.mods.galacticraft.core.items.ItemAxeGC;
import micdoodle8.mods.galacticraft.core.items.ItemBase;
import micdoodle8.mods.galacticraft.core.items.ItemBasic;
import micdoodle8.mods.galacticraft.core.items.ItemBattery;
import micdoodle8.mods.galacticraft.core.items.ItemBatteryInfinite;
import micdoodle8.mods.galacticraft.core.items.ItemBuggy;
import micdoodle8.mods.galacticraft.core.items.ItemBuggyMaterial;
import micdoodle8.mods.galacticraft.core.items.ItemCanister;
import micdoodle8.mods.galacticraft.core.items.ItemCanisterGeneric;
import micdoodle8.mods.galacticraft.core.items.ItemCanisterOxygenInfinite;
import micdoodle8.mods.galacticraft.core.items.ItemCheese;
import micdoodle8.mods.galacticraft.core.items.ItemEmergencyKit;
import micdoodle8.mods.galacticraft.core.items.ItemFlag;
import micdoodle8.mods.galacticraft.core.items.ItemFood;
import micdoodle8.mods.galacticraft.core.items.ItemFuelCanister;
import micdoodle8.mods.galacticraft.core.items.ItemHoeGC;
import micdoodle8.mods.galacticraft.core.items.ItemIC2Compat;
import micdoodle8.mods.galacticraft.core.items.ItemKey;
import micdoodle8.mods.galacticraft.core.items.ItemMeteorChunk;
import micdoodle8.mods.galacticraft.core.items.ItemMeteoricIron;
import micdoodle8.mods.galacticraft.core.items.ItemMoon;
import micdoodle8.mods.galacticraft.core.items.ItemOilCanister;
import micdoodle8.mods.galacticraft.core.items.ItemOxygenGear;
import micdoodle8.mods.galacticraft.core.items.ItemOxygenMask;
import micdoodle8.mods.galacticraft.core.items.ItemOxygenTank;
import micdoodle8.mods.galacticraft.core.items.ItemParaChute;
import micdoodle8.mods.galacticraft.core.items.ItemPickaxeGC;
import micdoodle8.mods.galacticraft.core.items.ItemPreLaunchChecklist;
import micdoodle8.mods.galacticraft.core.items.ItemRocketEngineGC;
import micdoodle8.mods.galacticraft.core.items.ItemSchematic;
import micdoodle8.mods.galacticraft.core.items.ItemSensorGlasses;
import micdoodle8.mods.galacticraft.core.items.ItemSpadeGC;
import micdoodle8.mods.galacticraft.core.items.ItemSwordGC;
import micdoodle8.mods.galacticraft.core.items.ItemTier1Rocket;
import micdoodle8.mods.galacticraft.core.items.ItemUniversalWrench;
import micdoodle8.mods.galacticraft.core.util.CompatibilityManager;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.core.wrappers.PartialCanister;


import java.util.function.Consumer;

public class GCItems
{
    //@noformat
	public static Item oxTankLight;
	public static Item oxTankMedium;
	public static Item oxTankHeavy;
	public static Item oxMask;
	public static Item rocketTier1;
	public static Item sensorGlasses;
	public static Item sensorLens;
	public static Item steelPickaxe;
	public static Item steelAxe;
	public static Item steelHoe;
	public static Item steelSpade;
	public static Item steelSword;
	public static Item steelHelmet;
	public static Item steelChestplate;
	public static Item steelLeggings;
	public static Item steelBoots;
	public static Item canister;
	public static Item oxygenVent;
	public static Item oxygenFan;
	public static Item oxygenConcentrator;
	public static Item rocketEngine;
	public static Item heavyPlatingTier1;
	public static Item partNoseCone;
	public static Item partFins;
	public static Item buggy;
	public static Item flag;
	public static Item oxygenGear;
	public static Item parachute;
	public static Item canvas;
	public static Item flagPole;
	public static Item oilCanister;
	public static Item fuelCanister;
	public static Item oxygenCanisterInfinite;
	public static Item schematic;
	public static Item key;
	public static Item partBuggy;
	public static Item basicItem;
	public static Item foodItem;
	public static Item battery;
	public static Item infiniteBatery;
	public static Item meteorChunk;
	public static Item wrench;
	public static Item cheeseCurd;
	public static Item meteoricIronRaw;
	public static Item itemBasicMoon;


	public static Item prelaunchChecklist;
	public static Item dungeonFinder;
	public static Item ic2compat;
	public static Item emergencyKit;
	//@format


    public static ArrayList<Item>                              hiddenItems          = new ArrayList<>();
    public static LinkedList<ItemCanisterGeneric>              canisterTypes        = new LinkedList<>();
    public static HashMap<ItemStack, ItemStack>                itemChanges          = new HashMap<>(4, 1.0F);

    private static final DeferredRegister<Item> CORE_ITEMS =
        DeferredRegister.create(Registries.ITEM, Constants.MOD_ID_CORE);

    private static final DeferredRegister<Item> PLANET_ITEMS =
        DeferredRegister.create(Registries.ITEM, Constants.MOD_ID_PLANETS);

    public static final DeferredHolder<Item, ItemSchematic> SCHEMATIC =
        CORE_ITEMS.register("schematic", () -> {
            ItemSchematic item = new ItemSchematic("schematic");
            schematic = item;
            return item;
        });

    public static final DeferredHolder<Item, ItemSchematicTier2> PLANET_SCHEMATIC =
        PLANET_ITEMS.register("schematic", () -> {
            ItemSchematicTier2 item = new ItemSchematicTier2();
            MarsItems.schematic = item;
            return item;
        });

    public static final DeferredHolder<Item, ItemFlag> FLAG =
        CORE_ITEMS.register("flag", () -> {
            ItemFlag item = new ItemFlag("flag");
            flag = item;
            return item;
        });

    public static final DeferredHolder<Item, ItemMeteorChunk> METEOR_CHUNK =
        CORE_ITEMS.register("meteor_chunk", () -> {
            ItemMeteorChunk item = new ItemMeteorChunk("meteor_chunk");
            meteorChunk = item;
            return item;
        });

    public static final DeferredHolder<Item, ItemMeteoricIron> METEORIC_IRON_RAW =
        CORE_ITEMS.register("meteoric_iron_raw", () -> {
            ItemMeteoricIron item = new ItemMeteoricIron("meteoric_iron_raw");
            meteoricIronRaw = item;
            return item;
        });

    static
    {
        CORE_ITEMS.register("rocket_t1", () -> {
            ItemTier1Rocket item = new ItemTier1Rocket("rocket_t1");
            rocketTier1 = item;
            return item;
        });
        CORE_ITEMS.register("heavy_plating", () -> {
            ItemBase item = new ItemBase("heavy_plating");
            heavyPlatingTier1 = item;
            return item;
        });
        CORE_ITEMS.register("engine", () -> {
            ItemRocketEngineGC item = new ItemRocketEngineGC("engine");
            rocketEngine = item;
            return item;
        });
        CORE_ITEMS.register("rocket_fins", () -> {
            ItemBase item = new ItemBase("rocket_fins");
            partFins = item;
            return item;
        });
        CORE_ITEMS.register("nose_cone", () -> {
            ItemBase item = new ItemBase("nose_cone");
            partNoseCone = item;
            return item;
        });
        CORE_ITEMS.register("buggy", () -> {
            ItemBuggy item = new ItemBuggy("buggy");
            buggy = item;
            return item;
        });
        CORE_ITEMS.register("buggymat", () -> {
            ItemBuggyMaterial item = new ItemBuggyMaterial("buggymat");
            partBuggy = item;
            return item;
        });
        CORE_ITEMS.register("basic_item", () -> {
            ItemBasic item = new ItemBasic("basic_item");
            GCItems.basicItem = item;
            return item;
        });
        CORE_ITEMS.register("steel_pole", () -> {
            ItemBase item = new ItemBase("steel_pole");
            GCItems.flagPole = item;
            return item;
        });
        PLANET_ITEMS.register("item_basic_mars", () -> {
            ItemBasicMars item = new ItemBasicMars("item_basic_mars");
            MarsItems.marsItemBasic = item;
            return item;
        });
        PLANET_ITEMS.register("rocket_t2", () -> {
            ItemTier2Rocket item = new ItemTier2Rocket();
            MarsItems.rocketMars = item;
            return item;
        });
        PLANET_ITEMS.register("item_basic_asteroids", () -> {
            ItemBasicAsteroids item = new ItemBasicAsteroids("item_basic_asteroids");
            AsteroidsItems.basicItem = item;
            return item;
        });
        PLANET_ITEMS.register("rocket_t3", () -> {
            ItemTier3Rocket item = new ItemTier3Rocket("rocket_t3");
            AsteroidsItems.tier3Rocket = item;
            return item;
        });
        PLANET_ITEMS.register("astro_miner", () -> {
            ItemAstroMiner item = new ItemAstroMiner("astro_miner");
            AsteroidsItems.astroMiner = item;
            return item;
        });
        PLANET_ITEMS.register("heavy_nose_cone", () -> {
            ItemHeavyNoseCone item = new ItemHeavyNoseCone("heavy_nose_cone");
            AsteroidsItems.heavyNoseCone = item;
            return item;
        });
        PLANET_ITEMS.register("orion_drive", () -> {
            ItemOrionDrive item = new ItemOrionDrive("orion_drive");
            AsteroidsItems.orionDrive = item;
            return item;
        });
    }

    static
    {
        CORE_ITEMS.register("oxygen_mask", () -> {
            ItemOxygenMask item = new ItemOxygenMask("oxygen_mask");
            GCItems.oxMask = item;
            return item;
        });
        CORE_ITEMS.register("oxygen_gear", () -> {
            ItemOxygenGear item = new ItemOxygenGear("oxygen_gear");
            GCItems.oxygenGear = item;
            return item;
        });
        CORE_ITEMS.register("oxygen_tank_light_full", () -> {
            ItemOxygenTank item = new ItemOxygenTank(1, "oxygen_tank_light_full");
            GCItems.oxTankLight = item;
            return item;
        });
        CORE_ITEMS.register("oxygen_tank_med_full", () -> {
            ItemOxygenTank item = new ItemOxygenTank(2, "oxygen_tank_med_full");
            GCItems.oxTankMedium = item;
            return item;
        });
        CORE_ITEMS.register("oxygen_tank_heavy_full", () -> {
            ItemOxygenTank item = new ItemOxygenTank(3, "oxygen_tank_heavy_full");
            GCItems.oxTankHeavy = item;
            return item;
        });
        CORE_ITEMS.register("infinite_oxygen", () -> {
            ItemCanisterOxygenInfinite item = new ItemCanisterOxygenInfinite("infinite_oxygen");
            GCItems.oxygenCanisterInfinite = item;
            return item;
        });
        CORE_ITEMS.register("parachute", () -> {
            ItemParaChute item = new ItemParaChute("parachute");
            GCItems.parachute = item;
            return item;
        });
        PLANET_ITEMS.register("thermal_padding", () -> {
            ItemThermalPadding item = new ItemThermalPadding("thermal_padding");
            AsteroidsItems.thermalPadding = item;
            return item;
        });
        PLANET_ITEMS.register("thermal_padding_t2", () -> {
            ItemThermalPaddingTier2 item = new ItemThermalPaddingTier2("thermal_padding_t2");
            VenusItems.thermalPaddingTier2 = item;
            return item;
        });
        PLANET_ITEMS.register("basic_item_venus", () -> {
            ItemBasicVenus item = new ItemBasicVenus("basic_item_venus");
            VenusItems.basicItem = item;
            return item;
        });
    }

    static
    {
        CORE_ITEMS.register("emergency_kit", () -> {
            ItemEmergencyKit item = new ItemEmergencyKit("emergency_kit");
            emergencyKit = item;
            return item;
        });
        CORE_ITEMS.register("steel_pickaxe", () -> {
            ItemPickaxeGC item = new ItemPickaxeGC("steel_pickaxe");
            steelPickaxe = item;
            return item;
        });
        CORE_ITEMS.register("food", () -> {
            ItemFood food = new ItemFood("food");
            foodItem = food;
            return food;
        });
        CORE_ITEMS.register("cheese_curd", () -> {
            ItemCheese curd = new ItemCheese(1, 0.1F, false);
            cheeseCurd = curd;
            return curd;
        });
        CORE_ITEMS.register("canister", () -> {
            ItemCanister emptyCanister = new ItemCanister("canister");
            canister = emptyCanister;
            return emptyCanister;
        });
    }

    public static void registerDeferredItems(IEventBus modBus)
    {
        modBus.addListener(RegisterCapabilitiesEvent.class, event -> {
            for (Item item : BuiltInRegistries.ITEM)
            {
                if (item instanceof ItemCanisterGeneric)
                {
                    event.registerItem(Capabilities.Fluid.ITEM, (stack, access) -> new CanisterFluidHandler(access), item);
                }
                if (item instanceof ItemElectricBase electric)
                {
                    event.registerItem(Capabilities.Energy.ITEM, (stack, access) -> electric.getEnergyHandler(access), item);
                }
            }
        });
        var bus = modBus;
        CORE_ITEMS.register(bus);
        PLANET_ITEMS.register(bus);
    }

    static void initSchematicItems()
    {
        ItemSchematic.registerSchematicItems();
        ItemSchematicTier2.registerSchematicItems();
    }

    public static void initItems()
    {
        GCItems.sensorGlasses = new ItemSensorGlasses("sensor_glasses");
        GCItems.steelAxe = new ItemAxeGC("steel_axe");
        GCItems.steelHoe = new ItemHoeGC("steel_hoe");
        GCItems.steelSpade = new ItemSpadeGC("steel_shovel");
        GCItems.steelSword = new ItemSwordGC("steel_sword");
        GCItems.steelHelmet = new ItemArmorGC(ArmorType.HELMET, "helmet");
        GCItems.steelChestplate = new ItemArmorGC(ArmorType.CHESTPLATE, "chestplate");
        GCItems.steelLeggings = new ItemArmorGC(ArmorType.LEGGINGS, "leggings");
        GCItems.steelBoots = new ItemArmorGC(ArmorType.BOOTS, "boots");
        GCItems.oxygenVent = new ItemBase("air_vent");
        GCItems.oxygenFan = new ItemBase("air_fan");
        GCItems.oxygenConcentrator = new ItemBase("oxygen_concentrator");
        GCItems.sensorLens = new ItemBase("sensor_lens");
        GCItems.canvas = new ItemBase("canvas");
        GCItems.oilCanister = new ItemOilCanister("oil_canister_partial");
        GCItems.fuelCanister = new ItemFuelCanister("fuel_canister_partial");
        GCItems.key = new ItemKey("key");
        GCItems.battery = new ItemBattery("battery");
        GCItems.infiniteBatery = new ItemBatteryInfinite("infinite_battery");
        GCItems.wrench = new ItemUniversalWrench("standard_wrench");
        GCItems.itemBasicMoon = new ItemMoon("item_basic_moon");
        GCItems.prelaunchChecklist = new ItemPreLaunchChecklist("prelaunch_checklist");
        GCItems.dungeonFinder = new ItemBase("dungeonfinder");
        GCItems.ic2compat = new ItemIC2Compat("ic2compat");


        GCItems.registerItems();
    }

    static void initItemChanges()
    {
        GCItems.itemChanges.put(GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 15), new ItemStack(GCItems.foodItem, 1));
        GCItems.itemChanges.put(GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 16), GCItemData.fromLegacyMetadata(GCItems.foodItem, 1, 1));
        GCItems.itemChanges.put(GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 17), GCItemData.fromLegacyMetadata(GCItems.foodItem, 1, 2));
        GCItems.itemChanges.put(GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 18), GCItemData.fromLegacyMetadata(GCItems.foodItem, 1, 3));
    }

    public static void oreDictRegistrations()
    {
        for (int i = 0; i < ItemBasic.names.length; i++)
        {
            if (ItemBasic.names[i].contains("ingot") || ItemBasic.names[i].contains("compressed") || ItemBasic.names[i].contains("wafer"))
            {
                String name = ItemBasic.names[i];
                while (name.contains("_"))
                {
                    int loc = name.indexOf("_");
                    name = name.substring(0, loc) + name.substring(loc + 1, loc + 2).toUpperCase() + name.substring(loc + 2, name.length());
                }
                RecipeItemTags.registerOre(name, GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, i));
            }
        }

        RecipeItemTags.registerOre("foodCheese", new ItemStack(GCItems.cheeseCurd, 1));
        RecipeItemTags.registerOre("compressedMeteoricIron", GCItemData.fromLegacyMetadata(GCItems.itemBasicMoon, 1, 1));
        RecipeItemTags.registerOre("ingotMeteoricIron", new ItemStack(GCItems.itemBasicMoon, 1));
        if (CompatibilityManager.useAluDust())
        {
            RecipeItemTags.registerOre("dustAluminum", new ItemStack(GCItems.ic2compat, 1));
            RecipeItemTags.registerOre("dustAluminium", new ItemStack(GCItems.ic2compat, 1));
        }
        if (CompatibilityManager.isIc2Loaded())
        {
            RecipeItemTags.registerOre("crushedAluminum", GCItemData.fromLegacyMetadata(GCItems.ic2compat, 1, 2));
            RecipeItemTags.registerOre("crushedPurifiedAluminum", GCItemData.fromLegacyMetadata(GCItems.ic2compat, 1, 1));
            RecipeItemTags.registerOre("dustTinyTitanium", GCItemData.fromLegacyMetadata(GCItems.ic2compat, 1, 7));
        }

        GalacticraftCore.proxy.registerCanister(new PartialCanister(GCItems.oilCanister, Constants.MOD_ID_CORE, "oil_canister_partial", 7));
        GalacticraftCore.proxy.registerCanister(new PartialCanister(GCItems.fuelCanister, Constants.MOD_ID_CORE, "fuel_canister_partial", 7));
        RecipeItemTags.registerOre(ConfigManagerCore.otherModsSilicon, GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 2));
    }

    /**
     * Do not call this until after mod loading is complete because JEI doesn't
     * have an internal item blacklist until it services an
     * FMLLoadCompleteEvent. (Seriously?!)
     */
    public static void hideItemsJEI(Consumer<ItemStack> jeiHidden)
    {
        if (jeiHidden != null)
        {
            for (ItemStack item : GCItems.itemChanges.keySet())
            {
                jeiHidden.accept(item.copy());
            }

            for (Item item : GCItems.hiddenItems)
            {
                jeiHidden.accept(new ItemStack(item, 1));
            }

            for (Block block : GCBlocks.hiddenBlocks)
            {
                jeiHidden.accept(new ItemStack(block, 1));
                if (block == GCBlocks.slabGCDouble)
                {
                    for (int j = 1; j < 7; j++)
                        jeiHidden.accept(GCItemData.fromLegacyMetadata(block, 1, j));
                }
            }
        }
    }

    public static void registerItems()
    {
        GCItems.registerItem(GCItems.sensorLens);
        GCItems.registerItem(GCItems.sensorGlasses);
        GCItems.registerItem(GCItems.wrench);
        GCItems.registerItem(GCItems.steelAxe);
        GCItems.registerItem(GCItems.steelHoe);
        GCItems.registerItem(GCItems.steelSpade);
        GCItems.registerItem(GCItems.steelSword);
        GCItems.registerItem(GCItems.steelHelmet);
        GCItems.registerItem(GCItems.steelChestplate);
        GCItems.registerItem(GCItems.steelLeggings);
        GCItems.registerItem(GCItems.steelBoots);
        GCItems.registerItem(GCItems.oxygenVent);
        GCItems.registerItem(GCItems.oxygenFan);
        GCItems.registerItem(GCItems.oxygenConcentrator);
        GCItems.registerItem(GCItems.canvas);
        GCItems.registerItem(GCItems.oilCanister);
        GCItems.registerItem(GCItems.fuelCanister);
        GCItems.registerItem(GCItems.key);
        GCItems.registerItem(GCItems.battery);
        GCItems.registerItem(GCItems.infiniteBatery);
        GCItems.registerItem(GCItems.itemBasicMoon);
        //		GCItems.registerItem(GCItems.cheeseBlock);
        GCItems.registerItem(GCItems.prelaunchChecklist);
        GCItems.registerItem(GCItems.dungeonFinder);

        GCItems.canisterTypes.add((ItemCanisterGeneric) GCItems.fuelCanister);
        GCItems.canisterTypes.add((ItemCanisterGeneric) GCItems.oilCanister);

        GCItems.registerItem(GCItems.ic2compat);
    }

    public static void registerItem(Item item)
    {
        String name = GCItemData.legacyItemKey(item).substring("item.".length());
        GCCoreUtil.registerGalacticraftItem(Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, name), item);
        GalacticraftCore.itemListTrue.add(item);
        GalacticraftCore.proxy.postRegisterItem(item);
    }

    public static void registerItems(RegisterHelper<Item> registry)
    {
        GCCoreUtil.registerQueuedItems(registry);
    }
}
