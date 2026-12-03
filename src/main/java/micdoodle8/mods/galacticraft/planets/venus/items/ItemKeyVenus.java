/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.items;

import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.items.ItemGC;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import net.minecraft.network.chat.Component;
import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.api.item.IKeyItem;
import micdoodle8.mods.galacticraft.core.items.ISortableItem;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;

public class ItemKeyVenus extends ItemGC implements IKeyItem, ISortableItem, GCRarity, CreativeVariants
{

    public ItemKeyVenus(String name)
    {
        super(GCItemData.properties(Constants.MOD_ID_PLANETS, name).stacksTo(1));
    }

    @Override
    public Component getName(ItemStack itemStack)
    {
        return Component.translatable(("item.key.t3") + ".name");
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        list.add(new ItemStack(this, 1));
    }

    @Override
    public int getTier(ItemStack keyStack)
    {
        return 3;
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.KEYS;
    }
}
