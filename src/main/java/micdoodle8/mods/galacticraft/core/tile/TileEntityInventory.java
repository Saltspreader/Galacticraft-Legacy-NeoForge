/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import net.minecraft.world.level.block.entity.BlockEntityType;
import micdoodle8.mods.galacticraft.api.tile.ILockable;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.network.chat.Component;
import java.util.HashMap;

import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.SidedInvWrapper;
import net.minecraftforge.items.wrapper.InvWrapper;

import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public abstract class TileEntityInventory extends BlockEntity implements WorldlyContainer
{

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state)
    {
        if (this instanceof ILockable lockable)
        {
            lockable.clearLockedInventory();
        }
        super.preRemoveSideEffects(pos, state);
    }


    public NonNullList<ItemStack>             inventory;
    private final HashMap<Direction, LazyOptional<IItemHandler>> itemHandlers = new HashMap<>();
    private final String tileName;

    protected TileEntityInventory(BlockEntityType<?> type, BlockPos pos, BlockState state, String tileName)
    {
        super(type, pos, state);
        this.tileName = tileName;
    }

    public NonNullList<ItemStack> getInventory()
    {
        return inventory;
    }

    protected boolean handleInventory()
    {
        return true;
    }

    @Override
    public boolean isEmpty()
    {
        NonNullList<ItemStack> stacks = getInventory();
        return stacks == null || stacks.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public void loadAdditional(ValueInput tags)
    {
        super.loadAdditional(tags);

        if (handleInventory())
        {
            NonNullList<ItemStack> stacks = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
            ContainerHelper.loadAllItems(tags, stacks);
            inventory = stacks;
        }
    }

    @Override
    public void saveAdditional(ValueOutput tags)
    {
        super.saveAdditional(tags);

        if (handleInventory())
        {
            ContainerHelper.saveAllItems(tags, getInventory());
        }

    }

    @Override
    public int getContainerSize()
    {
        return getInventory() == null ? 0 : getInventory().size();
    }

    @Override
    public ItemStack getItem(int slot)
    {
        return getInventory() == null ? ItemStack.EMPTY : getInventory().get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount)
    {
        if (getInventory() == null)
        {
            return ItemStack.EMPTY;
        }

        ItemStack removed = ContainerHelper.removeItem(getInventory(), slot, amount);
        if (!removed.isEmpty())
        {
            this.setChanged();
        }
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot)
    {
        if (getInventory() == null)
        {
            return ItemStack.EMPTY;
        }

        return ContainerHelper.takeItem(getInventory(), slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack)
    {
        getInventory().set(slot, stack);
        if (!stack.isEmpty() && stack.getCount() > getMaxStackSize())
        {
            stack.setCount(getMaxStackSize());
        }
        setChanged();
    }

    @Override
    public boolean stillValid(Player player)
    {
        return !this.isRemoved() && this.getLevel() != null && this.getLevel().hasChunkAt(this.getBlockPos());
    }

    @Override
    public int getMaxStackSize()
    {
        return 64;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack)
    {
        return true;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side)
    {
        return canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side)
    {
        return true;
    }

    public boolean hasCapability(Capability<?> capability, Direction side)
    {
        return this.getCapability(capability, side).isPresent();
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side)
    {
        if (capability == ForgeCapabilities.ITEM_HANDLER && !this.isRemoved())
        {
            return this.itemHandlers.computeIfAbsent(side, key -> LazyOptional.of(() -> key == null ? new InvWrapper(this) : new SidedInvWrapper(this, key))).cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps()
    {
        super.invalidateCaps();
        var handlers = java.util.List.copyOf(this.itemHandlers.values());
        this.itemHandlers.clear();
        handlers.forEach(LazyOptional::invalidate);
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
        NonNullList<ItemStack> stacks = this.getInventory();
        if (stacks != null)
        {
            stacks.clear();
            this.setChanged();
        }
    }

    /**
     * Override this and return true IF the inventory .getName() is ALREADY a
     * localized name e.g. by GCCoreUtil.translate()
     *
     **/
    public boolean hasCustomName()
    {
        return true;
    }

    public Component getDisplayName()
    {
        return this.hasCustomName() ? Component.literal(this.getName()) : Component.translatable(this.getName(), new Object[0]);
    }

    public String getName()
    {
        return GCCoreUtil.translate(tileName);
    }

    @Override
    public synchronized void handleUpdateTag(ValueInput input, HolderLookup.Provider registries)
    {
        this.loadWithComponents(input);
    }
}
