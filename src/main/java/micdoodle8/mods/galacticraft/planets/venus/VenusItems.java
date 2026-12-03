/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus;

import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.resources.Identifier;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.venus.items.ItemBasicVenus;
import micdoodle8.mods.galacticraft.planets.venus.items.ItemBatteryAtomic;
import micdoodle8.mods.galacticraft.planets.venus.items.ItemKeyVenus;
import micdoodle8.mods.galacticraft.planets.venus.items.ItemThermalPaddingTier2;
import micdoodle8.mods.galacticraft.planets.venus.items.ItemVolcanicPickaxe;
import net.minecraft.world.item.Item;

public class VenusItems
{

    public static Item thermalPaddingTier2;
    public static Item basicItem;
    public static Item volcanicPickaxe;
    public static Item key;
    public static Item atomicBattery;


    public static void initItems()
    {
        VenusItems.volcanicPickaxe = new ItemVolcanicPickaxe("volcanic_pickaxe");
        VenusItems.key = new ItemKeyVenus("key_t3");
        VenusItems.atomicBattery = new ItemBatteryAtomic("atomic_battery");

        VenusItems.registerItems();
    }

    private static void registerItems()
    {
        VenusItems.registerItem(VenusItems.volcanicPickaxe);
        VenusItems.registerItem(VenusItems.key);
        VenusItems.registerItem(VenusItems.atomicBattery);
    }

    public static void registerItem(Item item)
    {
        String name = GCItemData.legacyItemKey(item).substring("item.".length());
        GCCoreUtil.registerGalacticraftItem(Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, name), item);
        GalacticraftCore.itemListTrue.add(item);
        GalacticraftPlanets.proxy.postRegisterItem(item);
    }
}
