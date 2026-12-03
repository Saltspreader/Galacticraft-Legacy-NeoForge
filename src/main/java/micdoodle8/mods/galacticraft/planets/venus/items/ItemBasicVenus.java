/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.items;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import net.minecraft.network.chat.Component;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.items.ISortableItem;
import micdoodle8.mods.galacticraft.core.items.ItemDesc;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.NonNullList;
import net.minecraft.world.level.Level;

public class ItemBasicVenus extends ItemDesc implements ISortableItem, GCRarity, CreativeVariants
{

    public static String[] names =
    {"shield_controller", "ingot_lead", "radioisotope_core", "thermal_fabric", "solar_dust", "solar_module_2", "thin_solar_wafer"};

    public ItemBasicVenus(String name)
    {
        super(GCItemData.properties(Constants.MOD_ID_PLANETS, name));
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        for (int i = 0; i < ItemBasicVenus.names.length; i++)
        {
            list.add(GCItemData.fromLegacyMetadata(this, 1, i));
        }
    }

    @Override
    public Component getName(ItemStack par1ItemStack)
    {
        if (names.length > GCItemData.variant(par1ItemStack))
        {
            return Component.translatable(("item." + ItemBasicVenus.names[GCItemData.variant(par1ItemStack)]) + ".name");
        }

        return Component.translatable(("unnamed") + ".name");
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        switch (meta)
        {
            case 0:
                return EnumSortCategoryItem.GEAR;
            case 1:
                return EnumSortCategoryItem.INGOT;
            default:
                return EnumSortCategoryItem.GENERAL;
        }
    }

    @Override
    public InteractionResult use(Level worldIn, Player player, InteractionHand hand)
    {
        ItemStack itemStack = player.getItemInHand(hand);

        if (player instanceof ServerPlayer && GCItemData.variant(itemStack) == 0)
        {
            GCPlayerStats stats = GCPlayerStats.get(player);
            ItemStack gear = stats.getExtendedInventory().getItem(10);

            if (gear.isEmpty())
            {
                stats.getExtendedInventory().setItem(10, itemStack.copy());
                itemStack.setCount(0);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public String getShiftDescription(int meta)
    {
        if (meta == 0)
        {
            return GCCoreUtil.translate("item.shield_controller.description");
        }

        return "";
    }

    @Override
    public boolean showDescription(int meta)
    {
        return meta == 0;
    }
}
