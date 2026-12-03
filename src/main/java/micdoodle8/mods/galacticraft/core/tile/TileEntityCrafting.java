/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import net.minecraft.server.level.ServerLevel;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import java.util.Random;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.CraftingInput;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;


import micdoodle8.mods.galacticraft.core.inventory.IInventoryDefaults;
import micdoodle8.mods.galacticraft.core.inventory.IInventorySettable;
import micdoodle8.mods.galacticraft.core.inventory.PersistantInventoryCrafting;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class TileEntityCrafting extends BlockEntity implements IInventoryDefaults, WorldlyContainer, IInventorySettable
{

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state)
    {
        super.preRemoveSideEffects(pos, state);
        if (this.getLevel() instanceof ServerLevel level)
        {
            Containers.dropContents(level, pos, this.craftMatrix);
            this.dropHiddenOutputBuffer(level, pos);
        }
    }


    private static final int SIZEINVENTORY = 9;
    private int matrixRevision;
    public PersistantInventoryCrafting craftMatrix = new PersistantInventoryCrafting()
    {
        @Override
        public void setChanged()
        {
            super.setChanged();
            TileEntityCrafting.this.matrixRevision++;
            TileEntityCrafting.this.setChanged();
            TileEntityCrafting.this.overriddenStatus = null;
        }
    };
    public NonNullList<ItemStack> memory = NonNullList.withSize(SIZEINVENTORY, ItemStack.EMPTY);
    private ItemStack hiddenOutputBuffer = ItemStack.EMPTY; // Used for
                                                            // Buildcraft pipes
                                                            // and other
                                                            // inventory-slot
                                                            // setters which do
                                                            // not fully clear
                                                            // the results slot
                                                            // - see
                                                            // setItem()
    private Boolean overriddenStatus;
    private ItemStack memoryResult;

    public TileEntityCrafting(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.MAGNETIC_CRAFTING_TABLE.get(), pos, state);
    }

    public int getMatrixRevision()
    {
        return this.matrixRevision;
    }

    private ItemStack findCraftingResult(PersistantInventoryCrafting matrix)
    {
        if (!(this.getLevel() instanceof ServerLevel level))
        {
            return ItemStack.EMPTY;
        }
        CraftingInput input = matrix.asCraftInput();
        return level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, level)
            .map(recipe -> recipe.value().assemble(input)).orElse(ItemStack.EMPTY);
    }

    public void rememberCurrentRecipe()
    {
        this.updateMemory(this.findCraftingResult(this.craftMatrix));
    }

    public void updateMemory(ItemStack craftingResult)
    {
        if (craftingResult.isEmpty() || !(this.getLevel() instanceof ServerLevel))
            return;
        this.setMemoryHeld(craftingResult);
        for (int i = 0; i < SIZEINVENTORY; i++)
        {
            ItemStack stack = this.craftMatrix.getItem(i);
            if (stack.isEmpty())
            {
                this.memory.set(i, ItemStack.EMPTY);
            } else
            {
                ItemStack stack2 = stack.copy();
                stack2.setCount(1);
                this.memory.set(i, stack2);
            }
        }
        this.overriddenStatus = null;
        this.setChanged();
    }

    public ItemStack getMemory(int i)
    {
        return this.memory.get(i);
    }

    @Override
    public int getContainerSize()
    {
        return SIZEINVENTORY;
    }

    @Override
    public ItemStack getItem(int par1)
    {
        if (par1 < SIZEINVENTORY)
            return this.craftMatrix.getItem(par1);

        // Results slot
        // First, try to clear the hidden output buffer before generating new
        // results items
        if (!this.hiddenOutputBuffer.isEmpty())
        {
            return this.hiddenOutputBuffer;
        }

        return this.findCraftingResult(this.craftMatrix);
    }

    @Override
    public ItemStack removeItem(int par1, int par2)
    {
        if (par1 >= 0 && par1 < SIZEINVENTORY)
        {
            ItemStack result = this.craftMatrix.removeItem(par1, par2);
            this.setChanged();
            this.updateOverriddenStatus();
            return result;
        } else if (par1 == SIZEINVENTORY)
        {
            if (!this.hiddenOutputBuffer.isEmpty())
            {
                return this.hiddenOutputBuffer.split(par2);
            }
            if (this.stillMatchesRecipe())
            {
                ItemStack craftingResult = this.findCraftingResult(this.craftMatrix);
                if (!craftingResult.isEmpty())
                {
                    this.pullOneResultStack();
                    this.setChanged();
                    this.updateOverriddenStatus();
                    ItemStack result = craftingResult.split(par2);
                    this.hiddenOutputBuffer = craftingResult; // save any
                                                              // balance
                    return result;
                }
            }
        }
        return ItemStack.EMPTY;
    }

    private void pullOneResultStack()
    {
//        Thread.dumpStack();
        if (!(this.getLevel() instanceof ServerLevel level))
        {
            return;
        }
        CraftingInput.Positioned positioned = this.craftMatrix.asPositionedCraftInput();
        CraftingInput input = positioned.input();
        var match = level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, level);
        if (match.isEmpty())
        {
            return;
        }
        var remaining = match.get().value().getRemainingItems(input);
        for (int y = 0; y < input.height(); y++)
        {
            for (int x = 0; x < input.width(); x++)
            {
                int slot = positioned.left() + x + (positioned.top() + y) * this.craftMatrix.getWidth();
                ItemStack remainder = remaining.get(x + y * input.width());
                this.craftMatrix.removeItem(slot, 1);
                if (!remainder.isEmpty())
                {
                    if (this.craftMatrix.getItem(slot).isEmpty())
                    {
                        this.craftMatrix.setItem(slot, remainder);
                    }
                    else
                    {
                        GCCoreUtil.spawnItem(level, this.getBlockPos(), remainder);
                    }
                }
            }
        }
    }


    protected boolean stillMatchesRecipe()
    {
        int emptyCount = 0;
        for (int i = 0; i < SIZEINVENTORY; i++)
        {
            ItemStack stack = this.craftMatrix.getItem(i);
            ItemStack targetOther = this.memory.get(i);
            if (targetOther.isEmpty() && stack.isEmpty())
                continue;

            if (targetOther.isEmpty() || stack.isEmpty() || !sameItem(targetOther, stack))
            {
                return false;
            }
        }
        return emptyCount < SIZEINVENTORY;
    }

    @Override
    public boolean isEmpty()
    {
        return this.craftMatrix.isEmpty() && this.hiddenOutputBuffer.isEmpty();
    }

    @Override
    public ItemStack removeItemNoUpdate(int par1)
    {
        if (par1 >= 0 && par1 < SIZEINVENTORY)
        {
            ItemStack removed = this.craftMatrix.removeItemNoUpdate(par1);
            if (!removed.isEmpty())
            {
                this.craftMatrix.setChanged();
            }
            return removed;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void setItem(int par1, ItemStack stack)
    {
        if (par1 >= 0 && par1 < SIZEINVENTORY)
        {
            this.craftMatrix.setItem(par1, stack);
        } else if (par1 == SIZEINVENTORY)
        {
            if (stack.isEmpty())
            {
                if (this.hiddenOutputBuffer.isEmpty())
                {
                    // Standard behaviour: hiddenOutputBuffer not in use
                    this.craftOutput();
                }
            } else
            // Buildcraft pipes and some other extractors may not fully clear
            // the results slot, but instead set it to partial contents
            {
                if (!GCItemData.sameItemAndMetadata(stack, this.hiddenOutputBuffer)) // also true if
                                                                 // hiddenOutputBuffer
                                                                 // is empty,
                                                                 // e.g. craft 9
                                                                 // new items
                                                                 // and pipe
                                                                 // takes 4,
                                                                 // setting
                                                                 // output stack
                                                                 // to 5 items
                {
                    this.dropHiddenOutputBuffer(this.getLevel(), this.getBlockPos());
                    this.craftOutput();
                }
            }
            this.hiddenOutputBuffer = stack;
        }
        this.setChanged();
        this.updateOverriddenStatus();
    }

    private void craftOutput()
    {
        if (this.stillMatchesRecipe())
        {
            ItemStack craftingResult = this.findCraftingResult(this.craftMatrix);
            if (!craftingResult.isEmpty())
            {
                this.pullOneResultStack();
            }
        }
    }

    @Override
    public String getName()
    {
        return GCCoreUtil.translate("container.magneticcrafting.name");
    }

    @Override
    public boolean hasCustomName()
    {
        return true;
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);
        if (this.getLevel() == null || !this.getLevel().isClientSide())
        {
            this.craftMatrix.clearContent();
            for (int i = 0; i < SIZEINVENTORY; ++i)
                this.memory.set(i, ItemStack.EMPTY);
            for (ValueInput entry : nbt.childrenListOrEmpty("Items"))
            {
                int slot = entry.getByteOr("Slot", (byte) -1) & 255;
                ItemStack stack = entry.read(ItemStack.MAP_CODEC).orElse(ItemStack.EMPTY);
                if (slot < SIZEINVENTORY)
                {
                    this.craftMatrix.setItem(slot, stack);
                }
                else if (slot < 2 * SIZEINVENTORY)
                {
                    this.memory.set(slot - SIZEINVENTORY, stack);
                }
            }
            this.hiddenOutputBuffer = nbt.childOrEmpty("buf").read(ItemStack.MAP_CODEC).orElse(ItemStack.EMPTY);
            this.memoryResult = nbt.childOrEmpty("MemoryResult").read(ItemStack.MAP_CODEC).orElse(null);
        }
        this.updateOverriddenStatus();
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        nbt.discard("Items");
        ValueOutput.ValueOutputList items = nbt.childrenList("Items");
        for (int i = 0; i < SIZEINVENTORY; ++i)
        {
            if (!this.craftMatrix.getItem(i).isEmpty())
            {
                ValueOutput entry = items.addChild();
                entry.putByte("Slot", (byte) (i));
                entry.store(ItemStack.MAP_CODEC, this.craftMatrix.getItem(i));
            }
        }
        for (int i = 0; i < SIZEINVENTORY; ++i)
        {
            if (!this.memory.get(i).isEmpty())
            {
                ValueOutput entry = items.addChild();
                entry.putByte("Slot", (byte) (i + SIZEINVENTORY));
                entry.store(ItemStack.MAP_CODEC, this.memory.get(i));
            }
        }

        if (!this.hiddenOutputBuffer.isEmpty())
        {
            nbt.child("buf").store(ItemStack.MAP_CODEC, this.hiddenOutputBuffer);
        }
        if (!this.getMemoryHeld().isEmpty())
        {
            nbt.child("MemoryResult").store(ItemStack.MAP_CODEC, this.getMemoryHeld());
        }
    }

    @Override
    public int getMaxStackSize()
    {
        return 64;
    }

    @Override
    public boolean stillValid(Player player)
    {
        return this.getLevel() != null && player.level() == this.getLevel() && this.getLevel().getBlockEntity(this.getBlockPos()) == this && player.distanceToSqr(this.getBlockPos().getX() + 0.5D, this.getBlockPos().getY() + 0.5D, this.getBlockPos().getZ() + 0.5D) <= 64.0D;
    }

    @Override
    public boolean canPlaceItem(int par1, ItemStack par2ItemStack)
    {
        return true;
    }

    @Override
    public int[] getSlotsForFace(Direction side)
    {
        return new int[]
        {0, 1, 2, 3, 4, 5, 6, 7, 8, 9};
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack stack, Direction direction)
    {
        if (index >= SIZEINVENTORY || stack.isEmpty())
            return false;
        boolean override = this.overriddenMemory();
        ItemStack target = override ? this.craftMatrix.getItem(index) : this.memory.get(index);

        if (!target.isEmpty() && sameItem(target, stack))
        {
            ItemStack is3 = this.getItem(index);
            if (is3.isEmpty())
                return true;
            int currentSize = is3.getCount();

            // If any other slot matching this item has a smaller stacksize,
            // return false (and hopefully that slot will be filled instead)
            for (int i = 0; i < SIZEINVENTORY; i++)
            {
                if (i == index)
                    continue;
                ItemStack targetOther = override ? this.craftMatrix.getItem(i) : this.memory.get(i);

                // It's another memory slot matching this item, and may be a
                // more suitable recipient if the stack count is lower
                if (!targetOther.isEmpty() && sameItem(targetOther, stack))
                {
                    ItemStack itemstack2;
                    if (override)
                    {
                        itemstack2 = targetOther; // Performance shortcut as we
                                                  // already know that
                                                  // targetOther is not empty
                    } else
                    {
                        itemstack2 = this.craftMatrix.getItem(i);
                        if (itemstack2.isEmpty())
                            return false; // A totally empty slot in the recipe
                                          // needs this item
                    }

                    if (override || sameItem(stack, itemstack2))
                    {
                        if (itemstack2.getCount() < currentSize)
                            return false; // A less well-filled slot in the
                                          // recipe needs this item
                    }
                }
            }

            return true;
        }
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction)
    {
        return index == SIZEINVENTORY && (!this.hiddenOutputBuffer.isEmpty() || this.stillMatchesRecipe());
    }

    /**
     * Does not include a null check, do a null check first
     */
    private boolean sameItem(ItemStack target, ItemStack stack)
    {
        return ItemStack.isSameItemSameComponents(stack, target);
    }

    public boolean overrideMemory(ItemStack itemstack1, NonNullList<ItemStack> memory2)
    {
        boolean allEmpty = true;
        for (int i = 0; i < 9; i++)
        {
            if (!this.craftMatrix.getItem(i).isEmpty())
            {
                allEmpty = false;
                break;
            }
        }
        if (allEmpty)
            return false;
        if (!this.findCraftingResult(this.craftMatrix).isEmpty())
        {
            // Valid recipe on the table. Does it fuzzy match this tile's memory
            // (empty slots which should have recipe components are OK)
            boolean fuzzyMatch = true;
            for (int i = 0; i < 9; i++)
            {
                if (!this.craftMatrix.getItem(i).isEmpty() && !matchingStacks(this.craftMatrix.getItem(i), this.getMemory(i)))
                {
                    fuzzyMatch = false;
                    break;
                }
            }

            // If it's a valid recipe and CAN'T match the memory, then override
            // the remembered recipe
            if (!fuzzyMatch)
            {
                for (int i = 0; i < 9; i++)
                {
                    if (matchingStacks(itemstack1, this.craftMatrix.getItem(i)))
                    {
                        for (int j = 0; j < 9; j++)
                        {
                            memory2.set(j, this.craftMatrix.getItem(j).copy());
                        }
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean overriddenMemory()
    {
        if (this.overriddenStatus != null)
            return this.overriddenStatus;
        if (!this.findCraftingResult(this.craftMatrix).isEmpty())
        {
            // Valid recipe on the table. Does it fuzzy match this tile's memory
            // (empty slots which should have recipe components are OK)
            for (int i = 0; i < 9; i++)
            {
                if (!this.craftMatrix.getItem(i).isEmpty() && !matchingStacks(this.craftMatrix.getItem(i), this.getMemory(i)))
                {
                    this.overriddenStatus = true;
                    return true;
                }
            }
        }
        this.overriddenStatus = false;
        return false;
    }

    private void updateOverriddenStatus()
    {
        this.overriddenStatus = null;
    }

    private boolean matchingStacks(ItemStack stack, ItemStack target)
    {
        return !target.isEmpty() && ItemStack.isSameItemSameComponents(stack, target)
            && target.isStackable() && target.getCount() < target.getMaxStackSize();
    }

    public void dropHiddenOutputBuffer(Level worldIn, BlockPos pos)
    {
        ItemStack var7 = this.hiddenOutputBuffer;

        if (var7 != null && !var7.isEmpty())
        {
            Random syncRandom = GCCoreUtil.getRandom(pos);

            float var8 = syncRandom.nextFloat() * 0.8F + 0.1F;
            float var9 = syncRandom.nextFloat() * 0.8F + 0.1F;
            float var10 = syncRandom.nextFloat() * 0.8F + 0.1F;

            while (!var7.isEmpty())
            {
                ItemEntity var12 = new ItemEntity(worldIn, pos.getX() + var8, pos.getY() + var9, pos.getZ() + var10, var7.split(syncRandom.nextInt(21) + 10));
                float var13 = 0.05F;
                var12.setDeltaMovement(syncRandom.nextGaussian() * var13, syncRandom.nextGaussian() * var13 + 0.2,
                    syncRandom.nextGaussian() * var13);
                worldIn.addFreshEntity(var12);
            }
        }
    }

    public void setMemoryHeld(ItemStack stack)
    {
        this.memoryResult = stack.copy();
    }

    public ItemStack getMemoryHeld()
    {
        if (this.memoryResult == null && this.getLevel() instanceof ServerLevel)
        {
            this.updateMemoryItem();
        }
        return this.memoryResult == null ? ItemStack.EMPTY : this.memoryResult;
    }

    private void updateMemoryItem()
    {
        PersistantInventoryCrafting memCopy = new PersistantInventoryCrafting();
        for (int i = 0; i < SIZEINVENTORY; i++)
        {
            memCopy.setItem(i, this.getMemory(i));
        }
        this.setMemoryHeld(this.findCraftingResult(memCopy));
    }

    public void setStacksClientSide(ItemStack[] stacks)
    {
        for (int i = 0; i < SIZEINVENTORY; i++)
        {
            this.setItem(i, stacks[i]);
        }
        if (stacks.length > SIZEINVENTORY)
            this.setMemoryHeld(stacks[SIZEINVENTORY]);
    }

    @Override
    public void setSizeInventory(int size)
    {
        // Intentionally no operation
    }
}
