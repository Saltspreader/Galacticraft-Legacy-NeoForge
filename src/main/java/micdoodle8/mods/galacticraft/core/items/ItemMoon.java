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
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class ItemMoon extends ItemDesc implements ISortableItem, GCRarity, CreativeVariants
{

    public static String[] names =
    {"meteoric_iron_ingot", "compressed_meteoric_iron", "lunar_sapphire"};

    public ItemMoon(String str)
    {
        super(GCItemData.properties(Constants.MOD_ID_CORE, str));
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        for (int i = 0; i < ItemMoon.names.length; i++)
        {
            list.add(GCItemData.fromLegacyMetadata(this, 1, i));
        }
    }

    @Override
    public Component getName(ItemStack par1ItemStack)
    {
        if (names.length > GCItemData.variant(par1ItemStack))
        {
            return Component.translatable(("item." + ItemMoon.names[GCItemData.variant(par1ItemStack)]) + ".name");
        }

        return Component.translatable(("unnamed") + ".name");
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        switch (meta)
        {
            case 0:
                return EnumSortCategoryItem.INGOT;
            case 2:
                return EnumSortCategoryItem.GENERAL;
            default:
                return EnumSortCategoryItem.PLATE;
        }
    }

    @Override
    public String getShiftDescription(int meta)
    {
        if (meta == 2)
        {
            return GCCoreUtil.translate("item.lunar_sapphire.description");
        }

        return "";
    }

    @Override
    public boolean showDescription(int meta)
    {
        return meta == 2;
    }

}
