/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import micdoodle8.mods.galacticraft.core.tile.TileEntityCoalGenerator;

public class ContainerCoalGenerator extends AbstractContainerMenu
{

    private final TileEntityCoalGenerator tileEntity;
    private final DataSlot heat = DataSlot.standalone();

    public ContainerCoalGenerator(int id, Inventory inventoryPlayer, TileEntityCoalGenerator tileEntity)
    {
        super(GCMachineMenus.COAL_GENERATOR.get(), id);
        this.tileEntity = tileEntity;
        this.addDataSlot(this.heat);
        this.addSlot(new SlotCoalGenerator(tileEntity, 0, 33, 34));
        int i;

        for (i = 0; i < 3; ++i)
        {
            for (int k = 0; k < 9; ++k)
            {
                this.addSlot(new Slot(inventoryPlayer, k + i * 9 + 9, 8 + k * 18, 84 + i * 18));
            }
        }

        for (i = 0; i < 9; ++i)
        {
            this.addSlot(new Slot(inventoryPlayer, i, 8 + i * 18, 142));
        }
    }

    @Override
    public void broadcastChanges()
    {
        this.heat.set(Math.round(this.tileEntity.heatGJperTick * 100));
        super.broadcastChanges();
    }

    public float getHeat()
    {
        return this.heat.get() / 100F;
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
    public ItemStack quickMoveStack(Player entityPlayer, int index)
    {
        ItemStack stack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);

        if (slot != null && slot.hasItem())
        {
            ItemStack var4 = slot.getItem();
            stack = var4.copy();

            if (index != 0)
            {
                if (TileEntityCoalGenerator.fuelTicks(var4) > 0)
                {
                    if (!this.moveItemStackTo(var4, 0, 1, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if (index >= 28)
                {
                    if (!this.moveItemStackTo(var4, 1, 28, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(var4, 28, 37, false))
                {
                    return ItemStack.EMPTY;
                }

            } else if (!this.moveItemStackTo(var4, 1, 37, false))
            {
                return ItemStack.EMPTY;
            }

            if (var4.getCount() == 0)
            {
                slot.set(ItemStack.EMPTY);
            } else
            {
                slot.setChanged();
            }

            if (var4.getCount() == stack.getCount())
            {
                return ItemStack.EMPTY;
            }

            slot.onTake(entityPlayer, var4);
        }

        return stack;
    }
}
