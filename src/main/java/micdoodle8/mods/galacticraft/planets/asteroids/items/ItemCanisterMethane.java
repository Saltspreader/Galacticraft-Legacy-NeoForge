/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.items;

import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraftforge.api.distmarker.Dist;
import micdoodle8.mods.galacticraft.core.items.ISortableItem;
import micdoodle8.mods.galacticraft.core.items.ItemCanisterGeneric;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemCanisterMethane extends ItemCanisterGeneric implements ISortableItem
{
//    protected IIcon[] icons = new IIcon[7];

    public ItemCanisterMethane(String assetName)
    {
        super(Constants.MOD_ID_PLANETS, assetName);
        this.setAllowedFluid("methane");
        // this.setTextureName(GalacticraftPlanets.TEXTURE_PREFIX + assetName);
    }

    /*
     * @Override
     * @OnlyIn(Dist.CLIENT) public void registerIcons(IIconRegister
     * iconRegister) { for (int i = 0; i < this.icons.length; i++) {
     * this.icons[i] = iconRegister.registerIcon(this.getIconString() + "_" +
     * i); } }
     */

    @Override
    public Component getName(ItemStack itemStack)
    {
        if (itemStack.getMaxDamage() - GCItemData.variant(itemStack) == 0)
        {
            return Component.translatable(("item.empty_gas_canister") + ".name");
        }

        if (GCItemData.variant(itemStack) == 1)
        {
            return Component.translatable(("item.methane_canister") + ".name");
        }

        return Component.translatable(("item.methane_canister_partial") + ".name");
    }

    /*
     * @Override public IIcon getIconFromDamage(int par1) { final int damage = 6
     * * par1 / this.getMaxDamage(); if (this.icons.length > damage) { return
     * this.icons[this.icons.length - damage - 1]; } return
     * super.getIconFromDamage(damage); }
     */

    @Override
    public void appendHoverText(ItemStack par1ItemStack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn)
    {
        if (par1ItemStack.getMaxDamage() - GCItemData.variant(par1ItemStack) > 0)
        {
            tooltip.accept(Component.literal(GCCoreUtil.translate("item.canister.gas.name") + ": " + (par1ItemStack.getMaxDamage() - GCItemData.variant(par1ItemStack))));
        }
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.CANISTER;
    }
}
