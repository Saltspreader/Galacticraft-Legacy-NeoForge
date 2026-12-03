/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;

public class InventoryRocketBench implements Container
{

    public NonNullList<ItemStack> stacks;
    private final int inventoryWidth;
    private final AbstractContainerMenu eventHandler;

    public InventoryRocketBench(AbstractContainerMenu par1Container)
    {
        final int size = 18;
        this.stacks = NonNullList.withSize(size, ItemStack.EMPTY);
        this.eventHandler = par1Container;
        this.inventoryWidth = 5;
    }

    public ItemStack getStackInRowAndColumn(int par1, int par2)
    {
        if (par1 >= 0 && par1 < this.inventoryWidth)
        {
            final int var3 = par1 + par2 * this.inventoryWidth;
            if (var3 >= 18)
            {
                return ItemStack.EMPTY;
            }
            return this.getItem(var3);
        } else
        {
            return ItemStack.EMPTY;
        }
    }

    @Override
    public int getContainerSize()
    {
        return this.stacks.size();
    }

    @Override
    public ItemStack getItem(int index)
    {
        return this.stacks.get(index);
    }

    @Override
    public ItemStack removeItem(int index, int count)
    {
        ItemStack itemstack = ContainerHelper.removeItem(this.stacks, index, count);

        if (!itemstack.isEmpty())
        {
            this.setChanged();
            this.eventHandler.slotsChanged(this);
        }

        return itemstack;
    }

    @Override
    public ItemStack removeItemNoUpdate(int index)
    {
        ItemStack oldstack = ContainerHelper.takeItem(this.stacks, index);
        if (!oldstack.isEmpty())
        {
            this.setChanged();
            this.eventHandler.slotsChanged(this);
        }
        return oldstack;
    }

    @Override
    public void setItem(int index, ItemStack stack)
    {
        if (stack.getCount() > this.getMaxStackSize())
        {
            stack.setCount(this.getMaxStackSize());
        }
        this.stacks.set(index, stack);
        this.setChanged();
        this.eventHandler.slotsChanged(this);
    }

    @Override
    public boolean isEmpty()
    {
        for (ItemStack itemstack : this.stacks)
        {
            if (!itemstack.isEmpty())
            {
                return false;
            }
        }

        return true;
    }

    public String getName()
    {
        return "container.crafting";
    }

    @Override
    public int getMaxStackSize()
    {
        return 64;
    }

    @Override
    public void setChanged()
    {
    }

    @Override
    public boolean stillValid(Player entityPlayer)
    {
        return true;
    }

    @Override
    public boolean canPlaceItem(int i, ItemStack itemstack)
    {
        return false;
    }

    // We don't use these because we use forge containers
    @Override
    public void startOpen(ContainerUser player)
    {
    }

    // We don't use these because we use forge containers
    @Override
    public void stopOpen(ContainerUser player)
    {
    }

    public int getField(int id)
    {
        return 0;
    }

    public void setField(int id, int value)
    {
    }

    public int getFieldCount()
    {
        return 0;
    }

    @Override
    public void clearContent()
    {

    }

    public boolean hasCustomName()
    {
        return false;
    }

    public Component getDisplayName()
    {
        return this.hasCustomName() ? Component.literal(this.getName()) : Component.translatable(this.getName(), new Object[0]);
    }
}
