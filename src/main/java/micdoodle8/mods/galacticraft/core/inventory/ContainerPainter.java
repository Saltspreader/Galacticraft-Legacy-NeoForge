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
import net.minecraft.world.inventory.DataSlot;
import net.minecraftforge.fml.LogicalSide;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

import micdoodle8.mods.galacticraft.api.item.IPaintable;
import micdoodle8.mods.galacticraft.core.tile.TileEntityPainter;

public class ContainerPainter extends AbstractContainerMenu
{

    private final TileEntityPainter tileEntity;
    private final DataSlot colorLow = DataSlot.standalone();
    private final DataSlot colorHigh = DataSlot.standalone();

    public ContainerPainter(int id, Inventory par1InventoryPlayer, TileEntityPainter tileEntity2)
    {
        super(GCMachineMenus.PAINTER.get(), id);
        this.tileEntity = tileEntity2;
        this.addDataSlot(this.colorLow);
        this.addDataSlot(this.colorHigh);

        // To be painted
        this.addSlot(new Slot(tileEntity2, 0, 40, 25));
        // TODO: slots which can only accept one item

        // For dyes and other colour giving items
        this.addSlot(new Slot(tileEntity2, 1, 122, 25));

        int i;
        for (i = 0; i < 3; ++i)
        {
            for (int j = 0; j < 9; ++j)
            {
                this.addSlot(new Slot(par1InventoryPlayer, j + i * 9 + 9, 8 + j * 18, 104 + i * 18));
            }
        }
        for (i = 0; i < 9; ++i)
        {
            this.addSlot(new Slot(par1InventoryPlayer, i, 8 + i * 18, 162));
        }

        tileEntity2.playersUsing.add(par1InventoryPlayer.player);
    }

    @Override
    public void removed(Player entityplayer)
    {
        super.removed(entityplayer);
        this.tileEntity.playersUsing.remove(entityplayer);
    }

    @Override
    public void broadcastChanges()
    {
        this.colorLow.set(this.tileEntity.guiColor & 0xFFFF);
        this.colorHigh.set((this.tileEntity.guiColor >>> 16) & 0xFF);
        super.broadcastChanges();
    }

    public int getPaintColor()
    {
        return (this.colorHigh.get() << 16) | (this.colorLow.get() & 0xFFFF);
    }

    @Override
    public boolean clickMenuButton(Player player, int button)
    {
        if (player.level().isClientSide() || button < 0 || button > 2 || !this.stillValid(player))
        {
            return false;
        }
        this.tileEntity.buttonPressed(button, player, LogicalSide.SERVER);
        return true;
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
        ItemStack stackOrig = ItemStack.EMPTY;
        Slot slot = (Slot) this.slots.get(index);
        final int b = this.slots.size();

        if (slot != null && slot.hasItem())
        {
            ItemStack stack = slot.getItem();
            stackOrig = stack.copy();

            if (index < 2)
            {
                if (!this.moveItemStackTo(stack, b - 36, b, true))
                {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(stack, stackOrig);
            } else if (index != 1 && index != 0)
            {
                Item item = stack.getItem();
                if (item instanceof IPaintable || (item instanceof BlockItem && ((BlockItem) item).getBlock() instanceof IPaintable))
                {
                    if (!this.mergeOneItem(stack, 1, 2, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if (index < b - 9)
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

            if (stack.getCount() == 0)
            {
                slot.set(ItemStack.EMPTY);
            } else
            {
                slot.setChanged();
            }

            if (stack.getCount() == stackOrig.getCount())
            {
                return ItemStack.EMPTY;
            }

            slot.onTake(entityPlayer, stack);
        }

        return stackOrig;
    }

    protected boolean mergeOneItem(ItemStack par1ItemStack, int par2, int par3, boolean par4)
    {
        boolean flag1 = false;
        if (par1ItemStack.getCount() > 0)
        {
            Slot slot;
            ItemStack slotStack;

            for (int k = par2; k < par3; k++)
            {
                slot = (Slot) this.slots.get(k);
                slotStack = slot.getItem();

                if (slotStack.isEmpty())
                {
                    ItemStack stackOneItem = par1ItemStack.copy();
                    stackOneItem.setCount(1);
                    par1ItemStack.shrink(1);
                    slot.set(stackOneItem);
                    slot.setChanged();
                    flag1 = true;
                    break;
                }
            }
        }

        return flag1;
    }
}
