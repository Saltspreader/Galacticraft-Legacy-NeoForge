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
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.FurnaceResultSlot;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import net.minecraft.world.item.ItemStack;

import micdoodle8.mods.galacticraft.core.tile.TileEntityIngotCompressor;

public class ContainerIngotCompressor extends AbstractContainerMenu
{

    private final TileEntityIngotCompressor tileEntity;
    private final DataSlot processTicks = DataSlot.standalone();
    private final DataSlot flameHeight = DataSlot.standalone();

    public ContainerIngotCompressor(int id, Inventory par1InventoryPlayer, TileEntityIngotCompressor tileEntity)
    {
        super(GCMachineMenus.INGOT_COMPRESSOR.get(), id);
        this.tileEntity = tileEntity;
        this.addDataSlot(this.processTicks);
        this.addDataSlot(this.flameHeight);

        for (int x = 0; x < 3; x++)
        {
            for (int y = 0; y < 3; y++)
            {
                this.addSlot(new Slot(tileEntity.compressingCraftMatrix, y + x * 3, 19 + y * 18, 18 + x * 18));
            }
        }

        // Coal slot
        this.addSlot(new Slot(tileEntity, 0, 55, 75)
        {
            @Override
            public boolean mayPlace(ItemStack stack)
            {
                return MachineCooking.isFuel(tileEntity, stack);
            }
        });

        // Smelting result
        this.addSlot(new FurnaceResultSlot(par1InventoryPlayer.player, tileEntity, 1, 138, 38));
        int var3;

        for (var3 = 0; var3 < 3; ++var3)
        {
            for (int var4 = 0; var4 < 9; ++var4)
            {
                this.addSlot(new Slot(par1InventoryPlayer, var4 + var3 * 9 + 9, 8 + var4 * 18, 110 + var3 * 18));
            }
        }

        for (var3 = 0; var3 < 9; ++var3)
        {
            this.addSlot(new Slot(par1InventoryPlayer, var3, 8 + var3 * 18, 168));
        }

        tileEntity.playersUsing.add(par1InventoryPlayer.player);
    }

    @Override
    public void removed(Player entityplayer)
    {
        super.removed(entityplayer);
        this.tileEntity.playersUsing.remove(entityplayer);
    }

    @Override
    public boolean stillValid(Player entityPlayer)
    {
        return this.tileEntity.stillValid(entityPlayer);
    }

    @Override
    public void broadcastChanges()
    {
        this.processTicks.set(Mth.clamp(this.tileEntity.processTicks, 0, TileEntityIngotCompressor.PROCESS_TIME_REQUIRED));
        int burnTime = Math.max(1, this.tileEntity.currentItemBurnTime);
        int remainingBurnTime = Mth.clamp(this.tileEntity.furnaceBurnTime, 0, burnTime);
        this.flameHeight.set((int) (remainingBurnTime * 14L / burnTime));
        super.broadcastChanges();
    }

    public int getProcessTicks()
    {
        return this.processTicks.get();
    }

    public int getFlameHeight()
    {
        return this.flameHeight.get();
    }

    /**
     * Called to transfer a stack from one inventory to the other eg. when shift
     * clicking.
     */
    @Override
    public ItemStack quickMoveStack(Player entityPlayer, int par1)
    {
        ItemStack var2 = ItemStack.EMPTY;
        Slot slot = this.slots.get(par1);

        if (slot != null && slot.hasItem())
        {
            ItemStack var4 = slot.getItem();
            var2 = var4.copy();

            if (par1 <= 10)
            {
                if (!this.moveItemStackTo(var4, 11, 47, true))
                {
                    return ItemStack.EMPTY;
                }

                if (par1 == 10)
                {
                    slot.onQuickCraft(var4, var2);
                }
            } else
            {
                if (MachineCooking.isFuel(this.tileEntity, var4))
                {
                    if (!this.moveItemStackTo(var4, 9, 10, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if (par1 < 38)
                {
                    if (!this.moveItemStackTo(var4, 0, 9, false) && !this.moveItemStackTo(var4, 38, 47, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(var4, 0, 9, false) && !this.moveItemStackTo(var4, 11, 38, false))
                {
                    return ItemStack.EMPTY;
                }
            }

            if (var4.getCount() == 0)
            {
                slot.set(ItemStack.EMPTY);
            } else
            {
                slot.setChanged();
            }

            if (var4.getCount() == var2.getCount())
            {
                return ItemStack.EMPTY;
            }

            slot.onTake(entityPlayer, var4);
        }

        return var2;
    }

    // Can only split-drag into the crafting table slots
    @Override
    public boolean canDragTo(Slot par1Slot)
    {
        return par1Slot.index < 9;
    }

}
