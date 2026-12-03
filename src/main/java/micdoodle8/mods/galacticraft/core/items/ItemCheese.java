/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.GCItemData;

import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;

public class ItemCheese extends Item implements ISortableItem, GCRarity
{

    public ItemCheese(int par1, float par2, boolean par3)
    {
        super(GCItemData.properties(Constants.MOD_ID_CORE, "cheese_curd")
            .food(new FoodProperties(par1, par1 * par2 * 2F, false)));
    }

    public ItemCheese(int par1, boolean par2)
    {
        this(par1, 0.6F, par2);
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.GENERAL;
    }
}
