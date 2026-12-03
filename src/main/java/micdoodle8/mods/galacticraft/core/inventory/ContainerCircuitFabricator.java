/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import micdoodle8.mods.galacticraft.core.util.GCItemData;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.FurnaceResultSlot;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import micdoodle8.mods.galacticraft.api.item.IItemElectric;
import micdoodle8.mods.galacticraft.api.recipe.CircuitFabricatorRecipes;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import micdoodle8.mods.galacticraft.core.tile.TileEntityCircuitFabricator;

public class ContainerCircuitFabricator extends AbstractContainerMenu
{

    private final TileEntityCircuitFabricator tileEntity;

    public ContainerCircuitFabricator(int id, Inventory playerInv, TileEntityCircuitFabricator tileEntity)
    {
        super(GCMachineMenus.CIRCUIT_FABRICATOR.get(), id);
        this.tileEntity = tileEntity;

        // Energy slot
        this.addSlot(new SlotSpecific(tileEntity, 0, 6, 69, IItemElectric.class));

        this.addSlot(new SlotSpecific(tileEntity, 1, 15, 17, CircuitFabricatorRecipes.getValidItems(0).toArray(ItemStack[]::new)));
        this.addSlot(new SlotSpecific(tileEntity, 2, 74, 46, CircuitFabricatorRecipes.getValidItems(1).toArray(ItemStack[]::new)));
        this.addSlot(new SlotSpecific(tileEntity, 3, 74, 64, CircuitFabricatorRecipes.getValidItems(2).toArray(ItemStack[]::new)));
        this.addSlot(new SlotSpecific(tileEntity, 4, 122, 46, CircuitFabricatorRecipes.getValidItems(3).toArray(ItemStack[]::new)));
        this.addSlot(new SlotSpecific(tileEntity, 5, 145, 20, CircuitFabricatorRecipes.getValidItems(4).toArray(ItemStack[]::new)));

        // Smelting result
        this.addSlot(new FurnaceResultSlot(playerInv.player, tileEntity, 6, 152, 86));

        int slot;

        for (slot = 0; slot < 3; ++slot)
        {
            for (int var4 = 0; var4 < 9; ++var4)
            {
                this.addSlot(new Slot(playerInv, var4 + slot * 9 + 9, 8 + var4 * 18, 110 + slot * 18));
            }
        }

        for (slot = 0; slot < 9; ++slot)
        {
            this.addSlot(new Slot(playerInv, slot, 8 + slot * 18, 168));
        }
    }

    public TileEntityCircuitFabricator getTile()
    {
        return this.tileEntity;
    }

    @Override
    public boolean stillValid(Player entityPlayer)
    {
        return this.tileEntity.stillValid(entityPlayer);
    }

    @Override
    public void slotsChanged(Container par1IInventory)
    {
        super.slotsChanged(par1IInventory);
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
        final int b = this.slots.size();

        if (slot != null && slot.hasItem())
        {
            ItemStack var4 = slot.getItem();
            var2 = var4.copy();

            if (par1 < b - 36)
            {
                if (!this.moveItemStackTo(var4, b - 36, b, true))
                {
                    return ItemStack.EMPTY;
                }

                if (par1 == 6)
                {
                    slot.onQuickCraft(var4, var2);
                }
            } else
            {
                Item i = var4.getItem();
                if (EnergyUtil.isElectricItem(var4))
                {
                    if (!this.moveItemStackTo(var4, 0, 1, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if (i == Items.DIAMOND)
                {
                    if (!this.moveItemStackTo(var4, 1, 2, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if (this.isSilicon(var4))
                {
                    if (!this.mergeEven(var4, 2, 4))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if (i == Items.REDSTONE)
                {
                    if (!this.moveItemStackTo(var4, 4, 5, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if (i == Items.REPEATER || i == new ItemStack(Blocks.REDSTONE_TORCH).getItem() || i == Items.LAPIS_LAZULI)
                {
                    if (!this.moveItemStackTo(var4, 5, 6, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if (par1 < b - 9)
                {
                    if (!this.moveItemStackTo(var4, b - 9, b, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(var4, b - 36, b - 9, false))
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

    private boolean mergeEven(ItemStack stack, int a, int b)
    {
        List<Slot> acceptSlots = new LinkedList<>();
        List<Integer> acceptQuantity = new LinkedList<>();
        int minQuantity = 64;
        int acceptTotal = 0;
        for (int i = a; i < b; i++)
        {
            Slot slot = (Slot) this.slots.get(i);

            if (slot != null)
            {
                ItemStack target = slot.getItem();
                if (matchingStacks(stack, target))
                {
                    acceptSlots.add(slot);
                    int availSpace = stack.getMaxStackSize() - target.getCount();
                    acceptQuantity.add(availSpace);
                    acceptTotal += availSpace;
                    if (availSpace < minQuantity)
                        minQuantity = availSpace;
                }
            }
        }

        for (Slot slot : acceptSlots)
        {
            ItemStack target = slot.getItem();
            if (target.isEmpty())
            {
                target = stack.copy();
                target.setCount(1);
                slot.set(target);
                stack.shrink(1);
                if (stack.isEmpty())
                {
                    return false;
                }
            }
        }

        // The stack more than exceeds what the crafting inventory requires
        if (stack.getCount() >= acceptTotal)
        {
            if (acceptTotal == 0)
                return false;

            for (Slot slot : acceptSlots)
            {
                ItemStack target = slot.getItem();
                stack.shrink(target.getMaxStackSize() - target.getCount());
                target.setCount(target.getMaxStackSize());
                slot.setChanged();
            }
            return true;
        }

        int uneven = 0;
        for (int q : acceptQuantity)
        {
            uneven += q - minQuantity;
        }

        // Use the whole stack to try to even up the neediest slots
        if (stack.getCount() <= uneven)
        {
            do
            {
                Slot neediest = null;
                int smallestStack = 64;
                for (Slot slot : acceptSlots)
                {
                    ItemStack target = slot.getItem();
                    if (target.getCount() < smallestStack)
                    {
                        smallestStack = target.getCount();
                        neediest = slot;
                    }
                }
                neediest.getItem().grow(1);
                stack.shrink(1);
            } while (!stack.isEmpty());
            for (Slot slot : acceptSlots)
            {
                slot.setChanged();
            }
            return true;
        }

        // Use some of the stack to even things up
        if (uneven > 0)
        {
            int targetSize = stack.getMaxStackSize() - minQuantity;
            for (Slot slot : acceptSlots)
            {
                ItemStack target = slot.getItem();
                stack.shrink(targetSize - target.getCount());
                acceptTotal -= targetSize - target.getCount();
                target.setCount(targetSize);
                slot.setChanged();
            }
        }

        // Spread the remaining stack over all slots evenly
        int average = stack.getCount() / acceptSlots.size();
        int modulus = stack.getCount() - average * acceptSlots.size();
        for (Slot slot : acceptSlots)
        {
            if (slot != null)
            {
                ItemStack target = slot.getItem();
                int transfer = average;
                if (modulus > 0)
                {
                    transfer++;
                    modulus--;
                }
                if (transfer > stack.getCount())
                    transfer = stack.getCount();
                stack.shrink(transfer);
                target.grow(transfer);
                if (target.getCount() > target.getMaxStackSize())
                {
                    GalacticraftCore.logger.info("Shift clicking - slot " + slot.index + " wanted more than it could accept:" + target.getCount());
                    stack.grow(target.getCount() - target.getMaxStackSize());
                    target.setCount(target.getMaxStackSize());
                }
                slot.setChanged();
                if (stack.isEmpty())
                    break;
            }
        }

        return true;
    }

    private boolean isSilicon(ItemStack test)
    {
        for (ItemStack stack : CircuitFabricatorRecipes.getValidItems(1))
        {
            if (GCItemData.sameItemAndMetadata(stack, test))
                return true;
        }
        return false;
    }

    private boolean matchingStacks(ItemStack stack, ItemStack target)
    {
        return target.isEmpty() || ItemStack.isSameItemSameComponents(stack, target)
            && (target.isStackable() && target.getCount() < target.getMaxStackSize());
    }
}
