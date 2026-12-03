/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.items;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.items.ItemGC;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.items.ISortableItem;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;

public class ItemBasicMars extends ItemGC implements ISortableItem, GCRarity, CreativeVariants
{

    public static String[] names =
    {"raw_desh", "desh_stick", "ingot_desh", "reinforced_plate_t2", "slimeling_cargo", "compressed_desh", "fluid_manip"};

    public ItemBasicMars(String name)
    {
        super(GCItemData.properties(Constants.MOD_ID_PLANETS, name));
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        for (int i = 0; i < ItemBasicMars.names.length; i++)
        {
            list.add(GCItemData.fromLegacyMetadata(this, 1, i));
        }
    }

    @Override
    public Component getName(ItemStack par1ItemStack)
    {
        if (names.length > GCItemData.variant(par1ItemStack))
        {
            return Component.translatable(("item." + ItemBasicMars.names[GCItemData.variant(par1ItemStack)]) + ".name");
        }

        return Component.translatable(("unnamed") + ".name");
    }

    @Override
    public void appendHoverText(ItemStack par1ItemStack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn)
    {
        if (par1ItemStack != null && GCItemData.variant(par1ItemStack) == 3)
        {
            tooltip.accept(Component.translatable("item.tier2.desc"));
        }
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        switch (meta)
        {
            case 2:
                return EnumSortCategoryItem.INGOT;
            case 3:
            case 5:
                return EnumSortCategoryItem.PLATE;
        }
        return EnumSortCategoryItem.GENERAL;
    }

}
