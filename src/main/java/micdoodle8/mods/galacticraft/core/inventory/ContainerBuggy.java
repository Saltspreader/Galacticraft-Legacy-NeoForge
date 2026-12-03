/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import micdoodle8.mods.galacticraft.core.entities.EntityBuggy;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ContainerBuggy extends AbstractContainerMenu
{

    private final Inventory playerInventory;
    private final EntityBuggy buggy;
    private final Container cargo;
    private final int cargoModules;
    private final DataSlot fuelPercent = DataSlot.standalone();

    public ContainerBuggy(int id, Inventory inventory, EntityBuggy buggy, int cargoModules)
    {
        super(GCMachineMenus.BUGGY.get(), id);
        this.playerInventory = inventory;
        this.buggy = buggy;
        this.cargoModules = cargoModules;
        this.cargo = inventory.player.level().isClientSide() ? new SimpleContainer(cargoModules * 18) : buggy;
        this.cargo.startOpen(inventory.player);
        this.addDataSlot(this.fuelPercent);

        for (int row = 0; row < cargoModules * 2; row++)
        {
            for (int column = 0; column < 9; column++)
            {
                this.addSlot(new Slot(this.cargo, column + row * 9, 8 + column * 18, 50 + row * 18));
            }
        }
        this.addStandardInventorySlots(inventory, 8, 63 + cargoModules * 36);
    }

    @Override
    public boolean stillValid(Player player)
    {
        return player.getVehicle() == this.buggy && this.buggy.stillValid(player);
    }

    @Override
    public void broadcastChanges()
    {
        this.fuelPercent.set(this.buggy.getScaledFuelLevel(100));
        super.broadcastChanges();
    }

    public int getFuelPercent()
    {
        return this.fuelPercent.get();
    }

    public int getCargoModules()
    {
        return this.cargoModules;
    }

    /**
     * Called when a player shift-clicks on a slot. You must override this or
     * you will crash when someone does that.
     */
    @Override
    public ItemStack quickMoveStack(Player entityPlayer, int par2)
    {
        ItemStack var3 = ItemStack.EMPTY;
        final Slot var4 = (Slot) this.slots.get(par2);
        final int b = this.slots.size() - 36;

        if (var4 != null && var4.hasItem())
        {
            final ItemStack var5 = var4.getItem();
            var3 = var5.copy();

            if (par2 < b)
            {
                if (!this.moveItemStackTo(var5, b, b + 36, true))
                {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(var5, 0, b, false))
            {
                return ItemStack.EMPTY;
            }

            if (var5.getCount() == 0)
            {
                var4.set(ItemStack.EMPTY);
            } else
            {
                var4.setChanged();
            }
        }

        return var3;
    }

    /**
     * Callback for when the crafting gui is closed.
     */
    @Override
    public void removed(Player entityPlayer)
    {
        super.removed(entityPlayer);
        this.cargo.stopOpen(entityPlayer);
    }

    /**
     * Return this chest container's lower chest inventory.
     */
    public Container getLowerChestInventory()
    {
        return this.playerInventory;
    }
}
