/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import micdoodle8.mods.galacticraft.core.entities.IScaleableFuelLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ContainerParaChest extends AbstractContainerMenu
{

    private final Container parachestInventory;
    private final DataSlot fuel = DataSlot.standalone();
    public final int numRows;

    public ContainerParaChest(int id, Inventory par1IInventory, Container par2IInventory)
    {
        super(GCMachineMenus.PARACHEST.get(), id);
        this.addDataSlot(this.fuel);
        this.parachestInventory = par2IInventory;
        this.numRows = (par2IInventory.getContainerSize() - 3) / 9;
        par2IInventory.startOpen(par1IInventory.player);
        int i = (this.numRows - 4) * 18 + 19;
        int j;
        int k;

        for (j = 0; j < this.numRows; ++j)
        {
            for (k = 0; k < 9; ++k)
            {
                this.addSlot(new Slot(par2IInventory, k + j * 9, 8 + k * 18, 18 + j * 18));
            }
        }

        this.addSlot(new Slot(par2IInventory, par2IInventory.getContainerSize() - 3, 125 + 0 * 18, (this.numRows == 0 ? 24 : 26) + this.numRows * 18));
        this.addSlot(new Slot(par2IInventory, par2IInventory.getContainerSize() - 2, 125 + 1 * 18, (this.numRows == 0 ? 24 : 26) + this.numRows * 18));
        this.addSlot(new Slot(par2IInventory, par2IInventory.getContainerSize() - 1, 75, (this.numRows == 0 ? 24 : 26) + this.numRows * 18));

        for (j = 0; j < 3; ++j)
        {
            for (k = 0; k < 9; ++k)
            {
                this.addSlot(new Slot(par1IInventory, k + j * 9 + 9, 8 + k * 18, (this.numRows == 0 ? 116 : 118) + j * 18 + i));
            }
        }

        for (j = 0; j < 9; ++j)
        {
            this.addSlot(new Slot(par1IInventory, j, 8 + j * 18, (this.numRows == 0 ? 174 : 176) + i));
        }
    }

    @Override
    public void broadcastChanges()
    {
        if (this.parachestInventory instanceof IScaleableFuelLevel fuelSource)
        {
            this.fuel.set(fuelSource.getScaledFuelLevel(28));
        }
        super.broadcastChanges();
    }

    public int getFuel()
    {
        return this.fuel.get();
    }

    @Override
    public boolean stillValid(Player entityPlayer)
    {
        return canAccess(this.parachestInventory, entityPlayer);
    }

    public static boolean canAccess(Container chest, Player player)
    {
        if (chest instanceof Entity entity && (entity.isRemoved() || entity.level() != player.level() || player.distanceToSqr(entity) > 64.0))
        {
            return false;
        }
        return chest.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player entityPlayer, int par2)
    {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(par2);
        final int b = this.slots.size();

        if (slot != null && slot.hasItem())
        {
            ItemStack itemstack1 = slot.getItem();
            itemstack = itemstack1.copy();

            if (par2 < this.parachestInventory.getContainerSize())
            {
                if (!this.moveItemStackTo(itemstack1, b - 36, b, true))
                {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(itemstack1, 0, this.parachestInventory.getContainerSize(), false))
            {
                return ItemStack.EMPTY;
            }

            if (itemstack1.getCount() == 0)
            {
                slot.set(ItemStack.EMPTY);
            } else
            {
                slot.setChanged();
            }
        }

        return itemstack;
    }

    /**
     * Callback for when the crafting gui is closed.
     */
    @Override
    public void removed(Player entityPlayer)
    {
        super.removed(entityPlayer);
        this.parachestInventory.stopOpen(entityPlayer);
    }

    /**
     * Return this chest container's lower chest inventory.
     */
    public Container getparachestInventory()
    {
        return this.parachestInventory;
    }
}
