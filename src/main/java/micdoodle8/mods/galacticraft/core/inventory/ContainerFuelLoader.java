/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import micdoodle8.mods.galacticraft.api.item.IItemElectric;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFuelLoader;
import micdoodle8.mods.galacticraft.core.util.FluidUtil;

public class ContainerFuelLoader extends AbstractContainerMenu
{

    private final TileEntityFuelLoader tileEntity;

    public ContainerFuelLoader(int id, Inventory par1InventoryPlayer, TileEntityFuelLoader fuelLoader)
    {
        super(GCMachineMenus.FUEL_LOADER.get(), id);
        this.tileEntity = fuelLoader;
        this.addSlot(new SlotSpecific(fuelLoader, 0, 51, 55, IItemElectric.class));
        this.addSlot(new Slot(fuelLoader, 1, 7, 12));

        int var6;
        int var7;

        // Player inv:

        for (var6 = 0; var6 < 3; ++var6)
        {
            for (var7 = 0; var7 < 9; ++var7)
            {
                this.addSlot(new Slot(par1InventoryPlayer, var7 + var6 * 9 + 9, 8 + var7 * 18, 31 + 58 + var6 * 18));
            }
        }

        for (var6 = 0; var6 < 9; ++var6)
        {
            this.addSlot(new Slot(par1InventoryPlayer, var6, 8 + var6 * 18, 31 + 116));
        }
    }

    public TileEntityFuelLoader getTile()
    {
        return this.tileEntity;
    }

    @Override
    public boolean clickMenuButton(Player player, int button)
    {
        if (button != 0 || !this.stillValid(player) || this.tileEntity.disableCooldown > 0 || this.tileEntity.fuelTank.isEmpty())
        {
            return false;
        }
        this.tileEntity.setDisabled(0, !this.tileEntity.getDisabled(0));
        this.tileEntity.setChanged();
        return true;
    }

    @Override
    public boolean stillValid(Player var1)
    {
        return this.tileEntity.stillValid(var1);
    }

    @Override
    public ItemStack quickMoveStack(Player entityPlayer, int par2)
    {
        ItemStack var3 = ItemStack.EMPTY;
        final Slot slot = this.slots.get(par2);

        if (slot != null && slot.hasItem())
        {
            final ItemStack var5 = slot.getItem();
            var3 = var5.copy();
            boolean movedToMachineSlot = false;

            if (par2 < 2)
            {
                if (!this.moveItemStackTo(var5, 2, 38, true))
                {
                    return ItemStack.EMPTY;
                }
            } else
            {
                if (EnergyUtil.isElectricItem(var5))
                {
                    if (!this.moveItemStackTo(var5, 0, 1, false))
                    {
                        return ItemStack.EMPTY;
                    }
                    movedToMachineSlot = true;
                } else
                {
                    if (FluidUtil.isFuelContainerAny(var5))
                    {
                        if (!this.moveItemStackTo(var5, 1, 2, false))
                        {
                            return ItemStack.EMPTY;
                        }
                        movedToMachineSlot = true;
                    } else if (par2 < 29)
                    {
                        if (!this.moveItemStackTo(var5, 29, 38, false))
                        {
                            return ItemStack.EMPTY;
                        }
                    } else if (!this.moveItemStackTo(var5, 2, 29, false))
                    {
                        return ItemStack.EMPTY;
                    }
                }
            }

            if (var5.getCount() == 0)
            {
                // Needed where tile has inventoryStackLimit of 1
                if (movedToMachineSlot && var3.getCount() > 1)
                {
                    ItemStack remainder = var3.copy();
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

            if (var5.getCount() == var3.getCount())
            {
                return ItemStack.EMPTY;
            }

            slot.onTake(entityPlayer, var5);
        }

        return var3;
    }
}
