/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.items;

import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.resources.Identifier;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.items.ItemCanisterGeneric;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.wrappers.PartialCanister;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import micdoodle8.mods.galacticraft.core.recipe.RecipeItemTags;

public class AsteroidsItems
{

    public static Item grapple;
    public static Item tier3Rocket;
    public static Item astroMiner;
    public static Item thermalPadding;
    public static Item basicItem;
    public static Item methaneCanister;
    public static Item canisterLOX;
    public static Item canisterLN2;
    // public static Item canisterLAr;
    public static Item atmosphericValve;
    public static ItemHeavyNoseCone heavyNoseCone;
    public static Item orionDrive;
    public static Item titaniumHelmet;
    public static Item titaniumChestplate;
    public static Item titaniumLeggings;
    public static Item titaniumBoots;
    public static Item titaniumAxe;
    public static Item titaniumPickaxe;
    public static Item titaniumSpade;
    public static Item titaniumHoe;
    public static Item titaniumSword;
    public static Item strangeSeed;


    public static void initItems()
    {
        AsteroidsItems.grapple = new ItemGrappleHook("grapple");
        AsteroidsItems.methaneCanister = new ItemCanisterMethane("methane_canister_partial");
        AsteroidsItems.canisterLOX = new ItemCanisterLiquidOxygen("canister_partial_lox");
        AsteroidsItems.canisterLN2 = new ItemCanisterLiquidNitrogen("canister_partial_ln2");
        // AsteroidsItems.canisterLAr = new
        // ItemCanisterLiquidArgon("canisterPartialLAr");
        AsteroidsItems.atmosphericValve = new ItemAtmosphericValve("atmospheric_valve");
        AsteroidsItems.titaniumHelmet = new ItemArmorAsteroids(ArmorType.HELMET, "helmet");
        AsteroidsItems.titaniumChestplate = new ItemArmorAsteroids(ArmorType.CHESTPLATE, "chestplate");
        AsteroidsItems.titaniumLeggings = new ItemArmorAsteroids(ArmorType.LEGGINGS, "leggings");
        AsteroidsItems.titaniumBoots = new ItemArmorAsteroids(ArmorType.BOOTS, "boots");
        AsteroidsItems.titaniumAxe = new ItemAxeAsteroids("titanium_axe");
        AsteroidsItems.titaniumPickaxe = new ItemPickaxeAsteroids("titanium_pickaxe");
        AsteroidsItems.titaniumSpade = new ItemSpadeAsteroids("titanium_shovel");
        AsteroidsItems.titaniumHoe = new ItemHoeAsteroids("titanium_hoe");
        AsteroidsItems.titaniumSword = new ItemSwordAsteroids("titanium_sword");
        AsteroidsItems.strangeSeed = new ItemStrangeSeed("strange_seed");

        AsteroidsItems.registerItems();


        GalacticraftCore.proxy.registerCanister(new PartialCanister(AsteroidsItems.methaneCanister, Constants.MOD_ID_PLANETS, "methane_canister_partial", 7));
        GalacticraftCore.proxy.registerCanister(new PartialCanister(AsteroidsItems.canisterLOX, Constants.MOD_ID_PLANETS, "canister_partial_lox", 7));
        GalacticraftCore.proxy.registerCanister(new PartialCanister(AsteroidsItems.canisterLN2, Constants.MOD_ID_PLANETS, "canister_partial_ln2", 7));
    }

    public static void oreDictRegistrations()
    {
        RecipeItemTags.registerOre("compressedTitanium", GCItemData.fromLegacyMetadata(AsteroidsItems.basicItem, 1, 6));
        RecipeItemTags.registerOre("ingotTitanium", new ItemStack(AsteroidsItems.basicItem, 1));
        RecipeItemTags.registerOre("shardTitanium", GCItemData.fromLegacyMetadata(AsteroidsItems.basicItem, 1, 4));
        RecipeItemTags.registerOre("shardIron", GCItemData.fromLegacyMetadata(AsteroidsItems.basicItem, 1, 3));
        RecipeItemTags.registerOre("dustTitanium", GCItemData.fromLegacyMetadata(AsteroidsItems.basicItem, 1, 9));
    }

    private static void registerItems()
    {
        registerItem(AsteroidsItems.grapple);
        registerItem(AsteroidsItems.methaneCanister);
        registerItem(AsteroidsItems.canisterLOX);
        registerItem(AsteroidsItems.canisterLN2);
        // registerItem(AsteroidsItems.canisterLAr);
        registerItem(AsteroidsItems.atmosphericValve);
        registerItem(AsteroidsItems.titaniumHelmet);
        registerItem(AsteroidsItems.titaniumChestplate);
        registerItem(AsteroidsItems.titaniumLeggings);
        registerItem(AsteroidsItems.titaniumBoots);
        registerItem(AsteroidsItems.titaniumAxe);
        registerItem(AsteroidsItems.titaniumPickaxe);
        registerItem(AsteroidsItems.titaniumSpade);
        registerItem(AsteroidsItems.titaniumHoe);
        registerItem(AsteroidsItems.titaniumSword);
        registerItem(AsteroidsItems.strangeSeed);


        GCItems.canisterTypes.add((ItemCanisterGeneric) AsteroidsItems.canisterLOX);
        GCItems.canisterTypes.add((ItemCanisterGeneric) AsteroidsItems.methaneCanister);
        GCItems.canisterTypes.add((ItemCanisterGeneric) AsteroidsItems.canisterLN2);
    }

    public static void registerItem(Item item)
    {
        String name = GCItemData.legacyItemKey(item).substring("item.".length());
        GCCoreUtil.registerGalacticraftItem(Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, name), item);
        GalacticraftCore.itemListTrue.add(item);
        GalacticraftPlanets.proxy.postRegisterItem(item);
    }
}
