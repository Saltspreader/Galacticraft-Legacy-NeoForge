/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.items;

import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.items.ISortableItem;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;

public class ItemBatteryAtomic extends ItemElectricBase implements ISortableItem, GCRarity
{

    public ItemBatteryAtomic(String assetName)
    {
        super(GCItemData.properties(Constants.MOD_ID_PLANETS, assetName).stacksTo(1));
    }

    @Override
    protected void setMaxTransfer()
    {
        this.transferMax = 7;
    }

    @Override
    public int getTierGC(ItemStack itemStack)
    {
        return 2;
    }

    @Override
    public void appendHoverText(ItemStack par1ItemStack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn)
    {
        tooltip.accept(Component.literal(EnumColor.DARK_GREEN + GCCoreUtil.translate("gui.infinite_item.desc")));
        tooltip.accept(Component.literal(EnumColor.ORANGE + GCCoreUtil.translate("gui.message.low_energy_output.name")));
    }

    @Override
    public float getElectricityStored(ItemStack itemStack)
    {
        return this.getMaxElectricityStored(itemStack);
    }

    @Override
    public void setElectricity(ItemStack itemStack, float joules)
    {
    }

    @Override
    public float getMaxElectricityStored(ItemStack itemStack)
    {
        return Float.POSITIVE_INFINITY;
    }

    @Override
    public float getTransfer(ItemStack itemStack)
    {
        return 0.0F;
    }

    @Override
    public float recharge(ItemStack theItem, float energy, boolean doReceive)
    {
        return 0F;
    }

    @Override
    public float discharge(ItemStack theItem, float energy, boolean doTransfer)
    {
        return super.discharge(theItem, energy, doTransfer);
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> par3List)
    {
        par3List.add(new ItemStack(this, 1));
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.GENERAL;
    }
}
