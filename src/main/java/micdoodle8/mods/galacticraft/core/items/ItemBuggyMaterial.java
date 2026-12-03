/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import net.minecraft.network.chat.Component;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;

import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;

public class ItemBuggyMaterial extends ItemGC implements ISortableItem, GCRarity, CreativeVariants
{

    public static final String[] names =
    {"wheel", // 0
            "seat", // 1
            "storage"}; // 2

    public ItemBuggyMaterial(String assetName)
    {
        super(GCItemData.properties(Constants.MOD_ID_CORE, assetName).stacksTo(1));
    }

    @Override
    public Component getName(ItemStack itemStack)
    {
        return Component.translatable((GCItemData.legacyItemKey(this) + "." + ItemBuggyMaterial.names[GCItemData.variant(itemStack)]) + ".name");
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        for (int i = 0; i < ItemBuggyMaterial.names.length; i++)
        {
            list.add(GCItemData.fromLegacyMetadata(this, 1, i));
        }
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.GENERAL;
    }
}
