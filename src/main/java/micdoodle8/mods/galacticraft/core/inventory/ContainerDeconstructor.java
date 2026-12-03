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
import net.minecraft.world.item.ItemStack;

import micdoodle8.mods.galacticraft.api.item.IItemElectric;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import micdoodle8.mods.galacticraft.core.tile.TileEntityDeconstructor;

public class ContainerDeconstructor extends AbstractContainerMenu
{

    private final TileEntityDeconstructor tileEntity;

    public ContainerDeconstructor(int id, Inventory par1InventoryPlayer, TileEntityDeconstructor tileEntity)
    {
        super(GCMachineMenus.DECONSTRUCTOR.get(), id);
        this.tileEntity = tileEntity;

        // Battery Slot
        this.addSlot(new SlotSpecific(tileEntity, 0, 55, 75, IItemElectric.class));

        // Input slot
        this.addSlot(new Slot(tileEntity, 1, 26, 36));

        int count = 2;
        for (int x = 0; x < 3; x++)
        {
            for (int y = 0; y < 3; y++)
            {
                this.addSlot(new SlotSpecific(tileEntity, count++, 112 + y * 18, 18 + x * 18, new ItemStack[0]));
            }
        }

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

    public TileEntityDeconstructor getTile()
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
        Slot var3 = (Slot) this.slots.get(par1);

        if (var3 != null && var3.hasItem())
        {
            ItemStack var4 = var3.getItem();
            var2 = var4.copy();

            if (par1 <= 10)
            {
                if (!this.moveItemStackTo(var4, 11, 47, true))
                {
                    return ItemStack.EMPTY;
                }
            } else
            {
                if (EnergyUtil.isElectricItem(var4))
                {
                    if (!this.moveItemStackTo(var4, 0, 1, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if (par1 < 38)
                {
                    if (!this.moveItemStackTo(var4, 1, 2, false) && !this.moveItemStackTo(var4, 38, 47, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(var4, 1, 2, false) && !this.moveItemStackTo(var4, 11, 38, false))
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
