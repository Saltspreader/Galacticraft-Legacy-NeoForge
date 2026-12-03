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

public class ItemCanister extends ItemGC implements ISortableItem, GCRarity, CreativeVariants
{

    public static final String[] names =
    {"tin", // 0
            "copper"}; // 1

    public ItemCanister(String assetName)
    {
        super(GCItemData.properties(Constants.MOD_ID_CORE, assetName));
    }

    @Override
    public Component getName(ItemStack itemStack)
    {
        return Component.translatable((GCItemData.legacyItemKey(this) + "." + ItemCanister.names[GCItemData.variant(itemStack)]) + ".name");
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        for (int i = 0; i < 2; i++)
        {
            list.add(GCItemData.fromLegacyMetadata(this, 1, i));
        }
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.CANISTER;
    }
}
