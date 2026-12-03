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
import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import micdoodle8.mods.galacticraft.core.tile.TileEntitySolar;

public class ContainerSolar extends AbstractContainerMenu
{

    private final TileEntitySolar tileEntity;

    public ContainerSolar(int id, Inventory par1InventoryPlayer, TileEntitySolar solarGen)
    {
        super(GCMachineMenus.SOLAR.get(), id);
        this.tileEntity = solarGen;
        this.addSlot(new SlotSpecific(solarGen, 0, 152, 83, IItemElectric.class));

        int var6;
        int var7;

        // Player inv:

        for (var6 = 0; var6 < 3; ++var6)
        {
            for (var7 = 0; var7 < 9; ++var7)
            {
                this.addSlot(new Slot(par1InventoryPlayer, var7 + var6 * 9 + 9, 8 + var7 * 18, 51 + 68 + var6 * 18));
            }
        }

        for (var6 = 0; var6 < 9; ++var6)
        {
            this.addSlot(new Slot(par1InventoryPlayer, var6, 8 + var6 * 18, 61 + 116));
        }
    }

    public TileEntitySolar getTile()
    {
        return this.tileEntity;
    }

    @Override
    public boolean clickMenuButton(Player player, int button)
    {
        if (button != 0 || player.level().isClientSide() || !this.stillValid(player) || this.tileEntity.disableCooldown != 0)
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
    public ItemStack quickMoveStack(Player entityPlayer, int par1)
    {
        ItemStack var2 = ItemStack.EMPTY;
        final Slot slot = this.slots.get(par1);
        final int b = this.slots.size();

        if (slot != null && slot.hasItem())
        {
            final ItemStack stack = slot.getItem();
            var2 = stack.copy();
            boolean movedToMachineSlot = false;

            if (par1 == 0)
            {
                if (!this.moveItemStackTo(stack, b - 36, b, true))
                {
                    return ItemStack.EMPTY;
                }
            } else
            {
                if (EnergyUtil.isElectricItem(stack))
                {
                    if (!this.moveItemStackTo(stack, 0, 1, false))
                    {
                        return ItemStack.EMPTY;
                    }
                    movedToMachineSlot = true;
                } else
                {
                    if (par1 < b - 9)
                    {
                        if (!this.moveItemStackTo(stack, b - 9, b, false))
                        {
                            return ItemStack.EMPTY;
                        }
                    } else if (!this.moveItemStackTo(stack, b - 36, b - 9, false))
                    {
                        return ItemStack.EMPTY;
                    }
                }
            }

            if (stack.getCount() == 0)
            {
                // Needed where tile has inventoryStackLimit of 1
                if (movedToMachineSlot && var2.getCount() > 1)
                {
                    ItemStack remainder = var2.copy();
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

            if (stack.getCount() == var2.getCount())
            {
                return ItemStack.EMPTY;
            }

            slot.onTake(entityPlayer, stack);
        }

        return var2;
    }
}
