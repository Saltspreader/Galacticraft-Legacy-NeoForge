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
import micdoodle8.mods.galacticraft.core.util.CompatibilityManager;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;

public class ItemIC2Compat extends ItemGC implements ISortableItem, GCRarity, CreativeVariants
{

    public static final String[] types =
    {"dust", "ore_purified", "ore_crushed", "dust_small"};
    public static final String[] names =
    {"alu", "titanium"};

    public ItemIC2Compat(String assetName)
    {
        super(GCItemData.properties(Constants.MOD_ID_CORE, assetName));
    }

    @Override
    public Component getName(ItemStack itemStack)
    {
        int meta = GCItemData.variant(itemStack);
        if (!CompatibilityManager.isIc2Loaded())
            meta = 0;
        return Component.translatable((GCItemData.legacyItemKey(this) + "." + ItemIC2Compat.types[meta % 4] + "_" + ItemIC2Compat.names[meta / 4]) + ".name");
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> par3List)
    {
        par3List.add(new ItemStack(this, 1));
        if (CompatibilityManager.isIc2Loaded())
        {
            par3List.add(GCItemData.fromLegacyMetadata(this, 1, 1));
            par3List.add(GCItemData.fromLegacyMetadata(this, 1, 2));
            par3List.add(GCItemData.fromLegacyMetadata(this, 1, 7));
        }
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.GENERAL;
    }
}
