/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import micdoodle8.mods.galacticraft.core.util.GCItemData;


import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.world.level.Level;


import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class ItemOilCanister extends ItemCanisterGeneric implements ISortableItem
{

    public ItemOilCanister(String assetName)
    {
        super(assetName);
        this.setAllowedFluid(ConfigManagerCore.useOldOilFluidID ? "oilgc" : "oil");
    }

    @Override
    public Component getName(ItemStack itemStack)
    {
        if (itemStack.getMaxDamage() - GCItemData.variant(itemStack) == 0)
        {
            return Component.translatable(("item.empty_liquid_canister") + ".name");
        }

        if (GCItemData.variant(itemStack) == 1)
        {
            return Component.translatable(("item.oil_canister") + ".name");
        }

        return Component.translatable(("item.oil_canister_partial") + ".name");
    }

    @Override
    public void appendHoverText(ItemStack par1ItemStack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn)
    {
        if (par1ItemStack.getMaxDamage() - GCItemData.variant(par1ItemStack) > 0)
        {
            tooltip.accept(Component.literal(GCCoreUtil.translate("gui.message.oil.name") + ": " + (par1ItemStack.getMaxDamage() - GCItemData.variant(par1ItemStack))));
        }
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        list.add(GCItemData.fromLegacyMetadata(this, 1, ItemCanisterGeneric.EMPTY));
        list.add(GCItemData.fromLegacyMetadata(this, 1, 1));
    }

    @Override
    public void onUpdate(ItemStack par1ItemStack, Level par2World, Entity par3Entity, int par4, boolean par5)
    {
        if (ItemCanisterGeneric.EMPTY == GCItemData.variant(par1ItemStack))
        {
            GCItemData.setData(par1ItemStack, null);
        } else if (GCItemData.variant(par1ItemStack) <= 0)
        {
            GCItemData.setLegacyMetadata(par1ItemStack, 1);
        }
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.CANISTER;
    }
}
