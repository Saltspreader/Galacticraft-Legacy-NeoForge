/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.items;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.items.ItemGC;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.items.ISortableItem;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;

public class ItemStrangeSeed extends ItemGC implements ISortableItem, GCRarity, CreativeVariants
{

    public ItemStrangeSeed(String assetName)
    {
        super(GCItemData.properties(Constants.MOD_ID_PLANETS, assetName));
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.GENERAL;
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        list.add(new ItemStack(this, 1));
        list.add(GCItemData.fromLegacyMetadata(this, 1, 1));
    }

}
