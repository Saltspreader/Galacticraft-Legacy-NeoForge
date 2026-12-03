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
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraftforge.api.distmarker.Dist;
import micdoodle8.mods.galacticraft.api.item.IItemOxygenSupply;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.items.ISortableItem;
import micdoodle8.mods.galacticraft.core.items.ItemCanisterGeneric;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemCanisterLiquidOxygen extends ItemCanisterGeneric implements IItemOxygenSupply, ISortableItem
{

    // protected IIcon[] icons = new IIcon[7];

    public ItemCanisterLiquidOxygen(String assetName)
    {
        super(Constants.MOD_ID_PLANETS, assetName);
        this.setAllowedFluid("liquidoxygen");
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
        if (ItemCanisterGeneric.EMPTY - GCItemData.variant(itemStack) == 0)
        {
            return Component.translatable(("item.empty_gas_canister") + ".name");
        }

        if (GCItemData.variant(itemStack) == 1)
        {
            return Component.translatable(("item.canister.lox.full") + ".name");
        }

        return Component.translatable(("item.canister.lox.partial") + ".name");
    }

    /*
     * @Override public IIcon getIconFromDamage(int par1) { final int damage = 6
     * * par1 / ItemCanisterGeneric.EMPTY; if (this.icons.length > damage) {
     * return this.icons[this.icons.length - damage - 1]; } return
     * super.getIconFromDamage(damage); }
     */

    @Override
    public void appendHoverText(ItemStack par1ItemStack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn)
    {
        if (ItemCanisterGeneric.EMPTY - GCItemData.variant(par1ItemStack) > 0)
        {
            tooltip.accept(Component.literal(GCCoreUtil.translate("item.canister.lox.name") + ": " + (ItemCanisterGeneric.EMPTY - GCItemData.variant(par1ItemStack))));
        }
    }

    @Override
    public int discharge(ItemStack itemStack, int amount)
    {
        int damage = GCItemData.variant(itemStack);
        int used = Math.min((int) (amount * Constants.LOX_GAS_RATIO), ItemCanisterGeneric.EMPTY - damage);
        this.setNewDamage(itemStack, damage + used);
        return (int) Math.floor(used / Constants.LOX_GAS_RATIO);
    }

    @Override
    public int getOxygenStored(ItemStack par1ItemStack)
    {
        return ItemCanisterGeneric.EMPTY - GCItemData.variant(par1ItemStack);
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.CANISTER;
    }
}
