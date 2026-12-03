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
import micdoodle8.mods.galacticraft.api.item.IItemOxygenSupply;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenDistributor;

public class ContainerOxygenDistributor extends AbstractContainerMenu
{

    private final TileEntityOxygenDistributor tileEntity;

    public ContainerOxygenDistributor(int id, Inventory par1InventoryPlayer, TileEntityOxygenDistributor distributor)
    {
        super(GCMachineMenus.OXYGEN_DISTRIBUTOR.get(), id);
        this.tileEntity = distributor;
        this.addSlot(new SlotSpecific(distributor, 0, 47, 27, IItemElectric.class));
        this.addSlot(new SlotSpecific(distributor, 1, 17, 27, IItemOxygenSupply.class));

        int var6;
        int var7;

        // Player inv:

        for (var6 = 0; var6 < 3; ++var6)
        {
            for (var7 = 0; var7 < 9; ++var7)
            {
                this.addSlot(new Slot(par1InventoryPlayer, var7 + var6 * 9 + 9, 8 + var7 * 18, 46 + 58 + var6 * 18));
            }
        }

        for (var6 = 0; var6 < 9; ++var6)
        {
            this.addSlot(new Slot(par1InventoryPlayer, var6, 8 + var6 * 18, 46 + 116));
        }
    }

    public TileEntityOxygenDistributor getTile()
    {
        return this.tileEntity;
    }

    @Override
    public boolean clickMenuButton(Player player, int button)
    {
        if ((button != 0 && button != 1) || !this.stillValid(player))
        {
            return false;
        }
        this.tileEntity.setBubbleVisible(button == 1);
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
        final Slot slot = (Slot) this.slots.get(par1);
        final int b = this.slots.size();

        if (slot != null && slot.hasItem())
        {
            final ItemStack stack = slot.getItem();
            var2 = stack.copy();

            if (par1 < 2)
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
                } else if (stack.getItem() instanceof IItemOxygenSupply)
                {
                    if (!this.moveItemStackTo(stack, 1, 2, false))
                    {
                        return ItemStack.EMPTY;
                    }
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
                slot.set(ItemStack.EMPTY);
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
