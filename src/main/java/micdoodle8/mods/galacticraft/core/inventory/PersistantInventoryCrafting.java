/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import java.util.List;

import net.minecraft.core.NonNullList;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;

public class PersistantInventoryCrafting implements CraftingContainer
{
    private static final int GRID_SIZE = 3;
    private final NonNullList<ItemStack> stacks = NonNullList.withSize(GRID_SIZE * GRID_SIZE, ItemStack.EMPTY);
    public AbstractContainerMenu eventHandler;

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
        ItemStack removed = ContainerHelper.removeItem(this.stacks, index, count);
        if (!removed.isEmpty())
        {
            this.setChanged();
        }
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int index)
    {
        return ContainerHelper.takeItem(this.stacks, index);
    }

    @Override
    public void setItem(int index, ItemStack stack)
    {
        this.setInventorySlotContentsNoUpdate(index, stack);
        this.setChanged();
    }

    public void setInventorySlotContentsNoUpdate(int index, ItemStack stack)
    {
        stack.limitSize(this.getMaxStackSize(stack));
        this.stacks.set(index, stack);
    }

    @Override
    public boolean isEmpty()
    {
        for (ItemStack stack : this.stacks)
        {
            if (!stack.isEmpty())
            {
                return false;
            }
        }
        return true;
    }

    @Override
    public void setChanged()
    {
        if (this.eventHandler != null)
        {
            this.eventHandler.slotsChanged(this);
        }
    }

    @Override
    public boolean stillValid(Player player)
    {
        return true;
    }

    @Override
    public void clearContent()
    {
        this.stacks.clear();
    }

    @Override
    public int getWidth()
    {
        return GRID_SIZE;
    }

    @Override
    public int getHeight()
    {
        return GRID_SIZE;
    }

    @Override
    public List<ItemStack> getItems()
    {
        return List.copyOf(this.stacks);
    }

    @Override
    public void fillStackedContents(StackedItemContents contents)
    {
        for (ItemStack stack : this.stacks)
        {
            contents.accountSimpleStack(stack);
        }
    }
}
