/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import javax.annotation.Nonnull;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.ListTag;
import net.minecraft.core.NonNullList;
import net.minecraft.util.Prediction;

import micdoodle8.mods.galacticraft.api.inventory.IInventoryGC;

public class InventoryExtended implements IInventoryGC
{

    public NonNullList<ItemStack> stacks = NonNullList.withSize(11, ItemStack.EMPTY);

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

    @Override
    public int getContainerSize()
    {
        return this.stacks.size();
    }

    @Override
    @Nonnull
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
        }

        return itemstack;
    }

    @Override
    public ItemStack removeItemNoUpdate(int index)
    {
        return ContainerHelper.takeItem(this.stacks, index);
    }

    @Override
    public void setItem(int index, ItemStack stack)
    {
        this.stacks.set(index, stack);

        if (stack.getCount() > this.getMaxStackSize())
        {
            stack.setCount(this.getMaxStackSize());
        }

        this.setChanged();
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
    public boolean stillValid(Player entityplayer)
    {
        return true;
    }

    @Override
    public boolean canPlaceItem(int i, ItemStack itemstack)
    {
        return false;
    }

    @Override
    public void dropExtendedItems(Player player)
    {
        for (int i = 0; i < this.stacks.size(); i++)
        {
            ItemStack stack = this.stacks.get(i);

            if (!stack.isEmpty())
            {
                player.drop(stack, true, Prediction.SERVER_ONLY);
            }

            this.stacks.set(i, ItemStack.EMPTY);
        }
    }

    public void readFromNBTOld(HolderLookup.Provider registries, ListTag tags)
    {
        readSlots(registries, tags, 200, 10);
    }

    public void readFromNBT(HolderLookup.Provider registries, ListTag tags)
    {
        readSlots(registries, tags, 0, 11);
    }

    private void readSlots(HolderLookup.Provider registries, ListTag tags, int slotOffset, int slotCount)
    {
        var ops = registries.createSerializationContext(NbtOps.INSTANCE);
        this.stacks = NonNullList.withSize(11, ItemStack.EMPTY);
        for (int i = 0; i < tags.size(); i++)
        {
            CompoundTag entry = tags.getCompoundOrEmpty(i);
            int slot = (entry.getByteOr("Slot", (byte) -1) & 255) - slotOffset;
            if (slot >= 0 && slot < slotCount)
            {
                this.stacks.set(slot, entry.read(ItemStack.MAP_CODEC, ops).orElse(ItemStack.EMPTY));
            }
        }
    }

    public ListTag writeToNBT(HolderLookup.Provider registries)
    {
        var ops = registries.createSerializationContext(NbtOps.INSTANCE);
        ListTag tags = new ListTag();
        for (int slot = 0; slot < this.stacks.size(); slot++)
        {
            ItemStack stack = this.stacks.get(slot);
            if (!stack.isEmpty())
            {
                CompoundTag entry = new CompoundTag();
                entry.putByte("Slot", (byte) slot);
                entry.store(ItemStack.MAP_CODEC, ops, stack);
                tags.add(entry);
            }
        }
        return tags;
    }

    @Override
    public void copyInventory(IInventoryGC par1InventoryPlayer)
    {
        for (int i = 0; i < this.stacks.size(); ++i)
        {
            this.stacks.set(i, par1InventoryPlayer.getItem(i).copy());
        }
    }

    @Override
    public void clearContent()
    {
        this.stacks.clear();
        this.setChanged();
    }
}
