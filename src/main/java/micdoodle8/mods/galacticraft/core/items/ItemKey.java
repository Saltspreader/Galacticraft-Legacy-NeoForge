/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;

import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.api.item.IKeyItem;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;

public class ItemKey extends ItemGC implements IKeyItem, ISortableItem, GCRarity, CreativeVariants
{

    public ItemKey(String assetName)
    {
        super(GCItemData.properties(Constants.MOD_ID_CORE, assetName).stacksTo(1));
    }

    @Override
    public Component getName(ItemStack itemStack)
    {
        return Component.translatable((GCItemData.legacyItemKey(this) + ".t1") + ".name");
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        list.add(new ItemStack(this, 1));
    }

    @Override
    public int getTier(ItemStack keyStack)
    {
        return 1;
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.KEYS;
    }
}
