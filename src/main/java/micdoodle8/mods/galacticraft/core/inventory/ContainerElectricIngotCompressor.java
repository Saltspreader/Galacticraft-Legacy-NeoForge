/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.FurnaceResultSlot;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import net.minecraft.world.item.ItemStack;

import micdoodle8.mods.galacticraft.api.item.IItemElectric;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import micdoodle8.mods.galacticraft.core.tile.TileEntityElectricIngotCompressor;

public class ContainerElectricIngotCompressor extends AbstractContainerMenu
{

    private final TileEntityElectricIngotCompressor tileEntity;

    public ContainerElectricIngotCompressor(int id, Inventory par1InventoryPlayer, TileEntityElectricIngotCompressor tileEntity)
    {
        super(GCMachineMenus.ELECTRIC_COMPRESSOR.get(), id);
        this.tileEntity = tileEntity;

        for (int x = 0; x < 3; x++)
        {
            for (int y = 0; y < 3; y++)
            {
                this.addSlot(new Slot(tileEntity.compressingCraftMatrix, y + x * 3, 19 + y * 18, 18 + x * 18));
            }
        }

        // Battery Slot
        this.addSlot(new SlotSpecific(tileEntity, 0, 55, 75, IItemElectric.class));

        // Smelting result
        this.addSlot(new FurnaceResultSlot(par1InventoryPlayer.player, tileEntity, 1, 138, 30));
        this.addSlot(new FurnaceResultSlot(par1InventoryPlayer.player, tileEntity, 2, 138, 48));

        int var3;

        for (var3 = 0; var3 < 3; ++var3)
        {
            for (int var4 = 0; var4 < 9; ++var4)
            {
                this.addSlot(new Slot(par1InventoryPlayer, var4 + var3 * 9 + 9, 8 + var4 * 18, 117 + var3 * 18));
            }
        }

        for (var3 = 0; var3 < 9; ++var3)
        {
            this.addSlot(new Slot(par1InventoryPlayer, var3, 8 + var3 * 18, 175));
        }
    }

    public TileEntityElectricIngotCompressor getTile()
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

        if (var3 != null && var3.hasItem())
        {
            ItemStack var4 = var3.getItem();
            var2 = var4.copy();

            if (par1 <= 11)
            {
                if (!this.moveItemStackTo(var4, 12, 48, true))
                {
                    return ItemStack.EMPTY;
                }

                if (par1 == 10 || par1 == 11)
                {
                    var3.onQuickCraft(var4, var2);
                }
            } else
            {
                if (EnergyUtil.isElectricItem(var4))
                {
                    if (!this.moveItemStackTo(var4, 9, 10, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if (par1 < 39)
                {
                    if (!this.moveItemStackTo(var4, 0, 9, false) && !this.moveItemStackTo(var4, 39, 48, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(var4, 0, 9, false) && !this.moveItemStackTo(var4, 12, 39, false))
                {
                    return ItemStack.EMPTY;
                }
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
