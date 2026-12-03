/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import micdoodle8.mods.galacticraft.core.recipe.MachineCooking;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.item.ItemStack;

import micdoodle8.mods.galacticraft.api.item.IItemElectric;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import micdoodle8.mods.galacticraft.core.tile.TileEntityElectricFurnace;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;

public class ContainerElectricFurnace extends AbstractContainerMenu
{

    private final TileEntityElectricFurnace tileEntity;

    public ContainerElectricFurnace(int id, Inventory par1InventoryPlayer, TileEntityElectricFurnace tileEntity)
    {
        super(GCMachineMenus.ELECTRIC_FURNACE.get(), id);
        this.tileEntity = tileEntity;

        // Electric Input Slot
        this.addSlot(new SlotSpecific(tileEntity, 0, 8, 49, IItemElectric.class));

        // To be smelted
        this.addSlot(new Slot(tileEntity, 1, 56, 25));

        // Smelting result
        this.addSlot(new FurnaceResultSlot(par1InventoryPlayer.player, tileEntity, 2, 109, 25));
        if (tileEntity.tierGC == 2)
        {
            this.addSlot(new FurnaceResultSlot(par1InventoryPlayer.player, tileEntity, 3, 127, 25));
        }
        int var3;

        for (var3 = 0; var3 < 3; ++var3)
        {
            for (int var4 = 0; var4 < 9; ++var4)
            {
                this.addSlot(new Slot(par1InventoryPlayer, var4 + var3 * 9 + 9, 8 + var4 * 18, 84 + var3 * 18));
            }
        }

        for (var3 = 0; var3 < 9; ++var3)
        {
            this.addSlot(new Slot(par1InventoryPlayer, var3, 8 + var3 * 18, 142));
        }

        tileEntity.playersUsing.add(par1InventoryPlayer.player);
    }

    @Override
    public void removed(Player entityplayer)
    {
        super.removed(entityplayer);
        this.tileEntity.playersUsing.remove(entityplayer);
    }

    public TileEntityElectricFurnace getTile()
    {
        return this.tileEntity;
    }

    @Override
    public boolean stillValid(Player entityPlayer)
    {
        return this.tileEntity.stillValid(entityPlayer);
    }

    /**
     * Called to transfer a stack from one inventory to the other eg. when shift
     * clicking.
     */
    @Override
    public ItemStack quickMoveStack(Player entityPlayer, int par1)
    {
        ItemStack var2 = ItemStack.EMPTY;
        Slot var3 = this.slots.get(par1);
        int off = this.tileEntity.tierGC == 2 ? 1 : 0;

        if (var3 != null && var3.hasItem())
        {
            ItemStack var4 = var3.getItem();
            var2 = var4.copy();

            if (par1 >= 2 && par1 <= 2 + off)
            {
                if (!this.moveItemStackTo(var4, 3 + off, 39 + off, true))
                {
                    return ItemStack.EMPTY;
                }

                var3.onQuickCraft(var4, var2);
            } else if (par1 != 1 && par1 != 0)
            {
                if (EnergyUtil.isElectricItem(var4))
                {
                    if (!this.moveItemStackTo(var4, 0, 1, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if (MachineCooking.canSmelt(this.tileEntity.getLevel(), var4))
                {
                    if (!this.moveItemStackTo(var4, 1, 2, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if (par1 >= 3 + off && par1 < 30 + off)
                {
                    if (!this.moveItemStackTo(var4, 30 + off, 39 + off, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if (par1 >= 30 + off && par1 < 39 + off && !this.moveItemStackTo(var4, 3 + off, 30 + off, false))
                {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(var4, 3 + off, 39 + off, false))
            {
                return ItemStack.EMPTY;
            }

            if (var4.getCount() == 0)
            {
                var3.set(ItemStack.EMPTY);
            } else
            {
                var3.setChanged();
            }

            if (var4.getCount() == var2.getCount())
            {
                return ItemStack.EMPTY;
            }

            var3.onTake(entityPlayer, var4);
        }

        return var2;
    }
}
