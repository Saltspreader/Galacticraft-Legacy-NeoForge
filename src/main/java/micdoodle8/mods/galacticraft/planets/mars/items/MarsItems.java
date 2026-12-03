/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.items;

import net.minecraft.world.item.equipment.ArmorType;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.resources.Identifier;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import net.minecraft.world.item.Item;

public class MarsItems
{

    public static Item marsItemBasic;
    public static Item deshPickaxe;
    public static Item deshPickSlime;
    public static Item deshAxe;
    public static Item deshHoe;
    public static Item deshSpade;
    public static Item deshSword;
    public static Item deshHelmet;
    public static Item deshChestplate;
    public static Item deshLeggings;
    public static Item deshBoots;
    public static Item rocketMars;
    public static Item key;
    public static Item schematic;
    public static Item carbonFragments;


    public static void initItems()
    {
        MarsItems.deshPickaxe = new ItemPickaxeMars("desh_pick");
        MarsItems.deshPickSlime = new ItemPickaxeStickyMars("desh_pick_slime");
        MarsItems.deshAxe = new ItemAxeMars("desh_axe");
        MarsItems.deshHoe = new ItemHoeMars("desh_hoe");
        MarsItems.deshSpade = new ItemSpadeMars("desh_spade");
        MarsItems.deshSword = new ItemSwordMars("desh_sword");
        MarsItems.deshHelmet = new ItemArmorMars(ArmorType.HELMET, "helmet");
        MarsItems.deshChestplate = new ItemArmorMars(ArmorType.CHESTPLATE, "chestplate");
        MarsItems.deshLeggings = new ItemArmorMars(ArmorType.LEGGINGS, "leggings");
        MarsItems.deshBoots = new ItemArmorMars(ArmorType.BOOTS, "boots");
        MarsItems.key = new ItemKeyMars();
        MarsItems.carbonFragments = new ItemCarbonFragments();

        MarsItems.registerItems();
    }

    private static void registerItems()
    {
        MarsItems.registerItem(MarsItems.carbonFragments);
        MarsItems.registerItem(MarsItems.deshPickaxe);
        MarsItems.registerItem(MarsItems.deshPickSlime);
        MarsItems.registerItem(MarsItems.deshAxe);
        MarsItems.registerItem(MarsItems.deshHoe);
        MarsItems.registerItem(MarsItems.deshSpade);
        MarsItems.registerItem(MarsItems.deshSword);
        MarsItems.registerItem(MarsItems.deshHelmet);
        MarsItems.registerItem(MarsItems.deshChestplate);
        MarsItems.registerItem(MarsItems.deshLeggings);
        MarsItems.registerItem(MarsItems.deshBoots);
        MarsItems.registerItem(MarsItems.key);
    }

    public static void registerItem(Item item)
    {
        String name = GCItemData.legacyItemKey(item).substring("item.".length());
        GCCoreUtil.registerGalacticraftItem(Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, name), item);
        GalacticraftCore.itemListTrue.add(item);
        GalacticraftPlanets.proxy.postRegisterItem(item);
    }
}
