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

public class ItemBasicAsteroids extends ItemGC implements ISortableItem, GCRarity, CreativeVariants
{

    public static String[] names =
    {"ingot_titanium", "engine_t2", "rocket_fins_t2", "shard_iron", "shard_titanium", "reinforced_plate_t3", "compressed_titanium", "thermal_cloth", "beam_core", "dust_titanium"};

    public ItemBasicAsteroids(String name)
    {
        super(GCItemData.properties(Constants.MOD_ID_PLANETS, name));
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        for (int i = 0; i < ItemBasicAsteroids.names.length; i++)
        {
            list.add(GCItemData.fromLegacyMetadata(this, 1, i));
        }
    }

    @Override
    public Component getName(ItemStack par1ItemStack)
    {
        if (ItemBasicAsteroids.names.length > GCItemData.variant(par1ItemStack))
        {
            return Component.translatable(("item." + ItemBasicAsteroids.names[GCItemData.variant(par1ItemStack)]) + ".name");
        }

        return Component.translatable(("unnamed") + ".name");
    }

    @Override
    public void appendHoverText(ItemStack par1ItemStack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn)
    {
        if (par1ItemStack != null && GCItemData.variant(par1ItemStack) == 5)
        {
            tooltip.accept(Component.translatable("item.tier3.desc"));
        }
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        switch (meta)
        {
            case 0:
                return EnumSortCategoryItem.INGOT;
            case 5:
            case 6:
                return EnumSortCategoryItem.PLATE;
        }
        return EnumSortCategoryItem.GENERAL;
    }

}
