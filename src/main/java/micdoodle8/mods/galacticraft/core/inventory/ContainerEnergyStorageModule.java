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
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import micdoodle8.mods.galacticraft.core.tile.TileEntityEnergyStorageModule;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;

public class ContainerEnergyStorageModule extends AbstractContainerMenu
{

    private final TileEntityEnergyStorageModule tileEntity;

    public ContainerEnergyStorageModule(int id, Inventory par1InventoryPlayer, TileEntityEnergyStorageModule batteryBox)
    {
        super(GCMachineMenus.ENERGY_STORAGE_MODULE.get(), id);
        this.tileEntity = batteryBox;
        // Top slot for battery output
        this.addSlot(new SlotSpecific(batteryBox, 0, 33, 24, IItemElectric.class));
        // Bottom slot for batter input
        this.addSlot(new SlotSpecific(batteryBox, 1, 33, 48, IItemElectric.class));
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

        this.tileEntity.playersUsing.add(par1InventoryPlayer.player);
    }

    @Override
    public void removed(Player entityplayer)
    {
        super.removed(entityplayer);
        this.tileEntity.playersUsing.remove(entityplayer);
    }

    public TileEntityEnergyStorageModule getTile()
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
    public ItemStack quickMoveStack(Player entityPlayer, int slotID)
    {
        ItemStack returnStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotID);
        final int b = this.slots.size();

        if (slot != null && slot.hasItem())
        {
            ItemStack itemStack = slot.getItem();
            returnStack = itemStack.copy();
            boolean movedToMachineSlot = false;

            if (slotID != 0 && slotID != 1)
            {
                if (EnergyUtil.isElectricItem(itemStack))
                {
                    if (EnergyUtil.isChargedElectricItem(itemStack))
                    {
                        if (!this.moveItemStackTo(itemStack, 1, 2, false))
                        {
                            if (EnergyUtil.isFillableElectricItem(itemStack) && !this.moveItemStackTo(itemStack, 0, 1, false))
                            {
                                return ItemStack.EMPTY;
                            }
                        }
                        movedToMachineSlot = true;
                    } else
                    {
                        if (!this.moveItemStackTo(itemStack, 0, 1, false))
                        {
                            return ItemStack.EMPTY;
                        }
                        movedToMachineSlot = true;
                    }
                } else
                {
                    if (slotID < b - 9)
                    {
                        if (!this.moveItemStackTo(itemStack, b - 9, b, false))
                        {
                            return ItemStack.EMPTY;
                        }
                    } else if (!this.moveItemStackTo(itemStack, b - 36, b - 9, false))
                    {
                        return ItemStack.EMPTY;
                    }
                }
            } else if (!this.moveItemStackTo(itemStack, 2, 38, false))
            {
                return ItemStack.EMPTY;
            }

            if (itemStack.getCount() == 0)
            {
                // Needed where tile has inventoryStackLimit of 1
                if (movedToMachineSlot && returnStack.getCount() > 1)
                {
                    ItemStack remainder = returnStack.copy();
                    remainder.shrink(1);
                    slot.set(remainder);
                } else
                {
                    slot.set(ItemStack.EMPTY);
                }
            } else
            {
                slot.setChanged();
            }

            if (itemStack.getCount() == returnStack.getCount())
            {
                return ItemStack.EMPTY;
            }

            slot.onTake(entityPlayer, itemStack);
        }

        return returnStack;
    }
}
