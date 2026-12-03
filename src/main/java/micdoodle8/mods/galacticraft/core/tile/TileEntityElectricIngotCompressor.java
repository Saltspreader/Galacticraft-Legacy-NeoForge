/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraftforge.fml.LogicalSide;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import micdoodle8.mods.galacticraft.api.recipe.CompressorRecipe;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.sounds.SoundSource;

import micdoodle8.mods.galacticraft.core.recipe.RecipeItemTags;

import micdoodle8.mods.miccore.Annotations.NetworkedField;

import micdoodle8.mods.galacticraft.annotations.ForRemoval;
import micdoodle8.mods.galacticraft.annotations.ReplaceWith;
import micdoodle8.mods.galacticraft.api.recipe.CompressorRecipes;
import micdoodle8.mods.galacticraft.api.recipe.ShapedRecipesGC;
import micdoodle8.mods.galacticraft.api.recipe.ShapelessOreRecipeGC;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachine2;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachine4;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachineBase;
import micdoodle8.mods.galacticraft.core.client.sounds.GCSounds;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseElectricBlock;
import micdoodle8.mods.galacticraft.core.inventory.IInventoryDefaults;
import micdoodle8.mods.galacticraft.core.inventory.PersistantInventoryCrafting;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class TileEntityElectricIngotCompressor extends TileBaseElectricBlock implements IInventoryDefaults, WorldlyContainer, IMachineSides
{

    private static final int PROCESS_TIME_REQUIRED_BASE = 200;
    private int processTimeRequiredBase;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public int processTimeRequired = PROCESS_TIME_REQUIRED_BASE;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public int processTicks = 0;
    private ItemStack producingStack = ItemStack.EMPTY;
    private long ticks;
    private static final int[] allSlots = new int[]
    {0, 3, 4, 5, 6, 7, 8, 9, 10, 11};
    private boolean advanced;

    public PersistantInventoryCrafting compressingCraftMatrix = new PersistantInventoryCrafting()
    {
        @Override
        public void setChanged()
        {
            super.setChanged();
            TileEntityElectricIngotCompressor.this.updateInput();
            TileEntityElectricIngotCompressor.this.setChanged();
        }
    };
    private static Random randnum = new Random();

    public TileEntityElectricIngotCompressor(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.ELECTRIC_COMPRESSOR.get(), pos, state,
            state.is(GCBlocks.machineBase4) ? "tile.machine4.11.name" : "tile.machine2.4.name");
        this.advanced = state.is(GCBlocks.machineBase4);
        this.processTimeRequiredBase = this.advanced ? PROCESS_TIME_REQUIRED_BASE * 3 / 5 : PROCESS_TIME_REQUIRED_BASE;
        this.processTimeRequired = this.processTimeRequiredBase;
        this.storage.setMaxExtract(ConfigManagerCore.hardMode ? 90 : 75);
        this.setTierGC(this.advanced ? 3 : 2);
        this.inventory = NonNullList.withSize(3, ItemStack.EMPTY);
    }

    @Override
    public void update()
    {
        super.update();

        if (!this.getLevel().isClientSide())
        {
            boolean updateInv = false;

            if (this.hasEnoughEnergyToRun)
            {
                if (this.canCompress())
                {
                    ++this.processTicks;

                    this.processTimeRequired = this.processTimeRequiredBase / (1 + this.poweredByTierGC * 2);

                    if (this.processTicks >= this.processTimeRequired)
                    {
                        if (this.advanced)
                            this.getLevel().playSound(null, this.getBlockPos(), GCSounds.advanced_compressor, SoundSource.BLOCKS, 0.23F, this.getLevel().getRandom().nextFloat() * 0.1F + 9.5F);
                        else
                            this.getLevel().playSound(null, this.getBlockPos(), SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.12F, this.getLevel().getRandom().nextFloat() * 0.1F - 9.5F);
                        this.processTicks = 0;
                        this.compressItems();
                        updateInv = true;
                    }
                } else
                {
                    this.processTicks = 0;
                }
            } else
            {
                this.processTicks = 0;
            }

            if (updateInv)
            {
                this.setChanged();
            }
        }

        this.ticks++;
    }

    private boolean canCompress()
    {
        ItemStack itemstack = this.producingStack;
        if (itemstack.isEmpty())
        {
            return false;
        }
        if (this.getInventory().get(1).isEmpty() && this.getInventory().get(2).isEmpty())
        {
            return true;
        }
        if (!this.getInventory().get(1).isEmpty() && !GCItemData.sameItemAndMetadata(this.getInventory().get(1), itemstack) || !this.getInventory().get(2).isEmpty() && !GCItemData.sameItemAndMetadata(this.getInventory().get(2), itemstack))
        {
            return false;
        }
        int contents1 = this.getInventory().get(1).getCount();
        int contents2 = this.getInventory().get(2).getCount();
        int result = itemstack.getCount();
        if (ConfigManagerCore.quickMode && GCItemData.translationKey(itemstack).contains("compressed"))
        {
            result += result;
        }
        result += (contents2 < contents1) ? contents2 : contents1;
        return result <= this.getMaxStackSize() && result <= itemstack.getMaxStackSize();
    }

    public void updateInput()
    {
        this.producingStack = CompressorRecipes.findMatchingRecipe(this.compressingCraftMatrix, this.getLevel());
    }

    public void compressItems()
    {
        int stackSize1 = this.getInventory().get(1).isEmpty() ? 0 : this.getInventory().get(1).getCount();
        int stackSize2 = this.getInventory().get(2).isEmpty() ? 0 : this.getInventory().get(2).getCount();

        if (stackSize1 <= stackSize2)
        {
            this.compressIntoSlot(1);
            this.compressIntoSlot(2);
        } else
        {
            this.compressIntoSlot(2);
            this.compressIntoSlot(1);
        }
    }

    private void compressIntoSlot(int slot)
    {
        if (this.canCompress())
        {
            ItemStack resultItemStack = this.producingStack.copy();
            if (ConfigManagerCore.quickMode)
            {
                if (GCItemData.translationKey(resultItemStack).contains("compressed"))
                {
                    resultItemStack.grow(resultItemStack.getCount());
                }
            }

            if (this.getInventory().get(slot).isEmpty())
            {
                this.getInventory().set(slot, resultItemStack);
            } else if (GCItemData.sameItemAndMetadata(this.getInventory().get(slot), resultItemStack))
            {
                if (this.getInventory().get(slot).getCount() + resultItemStack.getCount() > resultItemStack.getMaxStackSize())
                {
                    resultItemStack.grow(this.getInventory().get(slot).getCount() - resultItemStack.getMaxStackSize());
                    GCCoreUtil.spawnItem(this.getLevel(), this.getBlockPos(), resultItemStack);
                    this.getInventory().get(slot).setCount(resultItemStack.getMaxStackSize());
                } else
                {
                    this.getInventory().get(slot).grow(resultItemStack.getCount());
                }
            }

            for (int i = 0; i < this.compressingCraftMatrix.getContainerSize(); i++)
            {
                if (!this.compressingCraftMatrix.getItem(i).isEmpty() && this.compressingCraftMatrix.getItem(i).getItem() == Items.WATER_BUCKET)
                {
                    this.compressingCraftMatrix.setInventorySlotContentsNoUpdate(i, new ItemStack(Items.BUCKET));
                } else
                {
                    this.compressingCraftMatrix.removeItem(i, 1);
                }
            }

            this.updateInput();
        }
    }

    @Override
    protected boolean handleInventory()
    {
        return false;
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);
        this.advanced = nbt.getBooleanOr("adv", this.advanced);
        if (this.advanced)
        {
            this.processTimeRequiredBase = PROCESS_TIME_REQUIRED_BASE * 3 / 5;
            this.processTimeRequired = processTimeRequiredBase;
            this.setTierGC(3);
        }
        this.processTicks = nbt.getIntOr("smeltingTicks", 0);

        this.inventory = NonNullList.withSize(this.getContainerSize() - this.compressingCraftMatrix.getContainerSize(), ItemStack.EMPTY);

        this.compressingCraftMatrix.clearContent();
        for (ValueInput entry : nbt.childrenListOrEmpty("Items"))
        {
            int j = entry.getByteOr("Slot", (byte) -1) & 255;
            ItemStack stack = entry.read(ItemStack.MAP_CODEC).orElse(ItemStack.EMPTY);

            if (j >= 0 && j < this.inventory.size())
            {
                this.inventory.set(j, stack);
            } else if (j < this.inventory.size() + this.compressingCraftMatrix.getContainerSize())
            {
                this.compressingCraftMatrix.setItem(j - this.inventory.size(), stack);
            }
        }
        this.readMachineSidesFromNBT(nbt); // Needed by IMachineSides
        this.updateInput();
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        nbt.putBoolean("adv", this.advanced);
        nbt.putInt("smeltingTicks", this.processTicks);
        nbt.discard("Items");
        ValueOutput.ValueOutputList items = nbt.childrenList("Items");
        int i;

        for (i = 0; i < this.inventory.size(); ++i)
        {
            if (!this.inventory.get(i).isEmpty())
            {
                ValueOutput entry = items.addChild();
                entry.putByte("Slot", (byte) i);
                entry.store(ItemStack.MAP_CODEC, this.inventory.get(i));
            }
        }

        for (i = 0; i < this.compressingCraftMatrix.getContainerSize(); ++i)
        {
            if (!this.compressingCraftMatrix.getItem(i).isEmpty())
            {
                ValueOutput entry = items.addChild();
                entry.putByte("Slot", (byte) (i + this.inventory.size()));
                entry.store(ItemStack.MAP_CODEC, this.compressingCraftMatrix.getItem(i));
            }
        }

        this.addMachineSidesToNBT(nbt); // Needed by IMachineSides
    }

    @Override
    public int getContainerSize()
    {
        return super.getContainerSize() + this.compressingCraftMatrix.getContainerSize();
    }

    @Override
    public ItemStack getItem(int par1)
    {
        if (par1 >= this.getInventory().size())
        {
            return this.compressingCraftMatrix.getItem(par1 - this.inventory.size());
        }

        return this.inventory.get(par1);
    }

    @Override
    public ItemStack removeItem(int par1, int par2)
    {
        if (par1 >= this.inventory.size())
        {
            return this.compressingCraftMatrix.removeItem(par1 - this.inventory.size(), par2);
        }

        if (!this.inventory.get(par1).isEmpty())
        {
            ItemStack var3;

            if (this.inventory.get(par1).getCount() <= par2)
            {
                var3 = this.inventory.get(par1);
                this.inventory.set(par1, ItemStack.EMPTY);
                this.setChanged();
                return var3;
            } else
            {
                var3 = this.inventory.get(par1).split(par2);

                if (this.inventory.get(par1).isEmpty())
                {
                    this.inventory.set(par1, ItemStack.EMPTY);
                }

                this.setChanged();
                return var3;
            }
        } else
        {
            return ItemStack.EMPTY;
        }
    }

    @Override
    public ItemStack removeItemNoUpdate(int par1)
    {
        if (par1 >= this.inventory.size())
        {
            this.setChanged();
            return this.compressingCraftMatrix.removeItemNoUpdate(par1 - this.inventory.size());
        }

        if (!this.inventory.get(par1).isEmpty())
        {
            ItemStack var2 = this.inventory.get(par1);
            this.inventory.set(par1, ItemStack.EMPTY);
            this.setChanged();
            return var2;
        } else
        {
            return ItemStack.EMPTY;
        }
    }

    @Override
    public void setItem(int par1, ItemStack stack)
    {
        if (par1 >= this.inventory.size())
        {
            this.compressingCraftMatrix.setItem(par1 - this.inventory.size(), stack);
            return;
        } else
        {
            this.inventory.set(par1, stack);

            if (!stack.isEmpty() && stack.getCount() > this.getMaxStackSize())
            {
                stack.setCount(this.getMaxStackSize());
            }
        }
        this.setChanged();
    }

    @Override
    public int getMaxStackSize()
    {
        return 64;
    }

    @Override
    public boolean stillValid(Player entityplayer)
    {
        return this.getLevel().getBlockEntity(this.getBlockPos()) == this && entityplayer.distanceToSqr(this.getBlockPos().getX() + 0.5D, this.getBlockPos().getY() + 0.5D, this.getBlockPos().getZ() + 0.5D) <= 64.0D;
    }

//    @Override
//    public boolean hasCustomName()
//    {
//        return true;
//    }

    @Override
    public boolean canPlaceItem(int slotID, ItemStack itemStack)
    {
        if (slotID == 0)
        {
            return itemStack != null && !itemStack.isEmpty() && ItemElectricBase.isElectricItem(itemStack);
        } else if (slotID >= 3)
        {
            if (!this.producingStack.isEmpty())
            {
                ItemStack stackInSlot = this.getItem(slotID);
                return !stackInSlot.isEmpty() && GCItemData.sameItemAndMetadata(stackInSlot, itemStack);
            }
            return this.isItemCompressorInput(itemStack, slotID - 3);
        }

        return false;
    }

    public boolean isItemCompressorInput(ItemStack stack, int id)
    {
        for (CompressorRecipe recipe : CompressorRecipes.getRecipeList())
        {
            if (recipe instanceof ShapedRecipesGC)
            {
                if (id >= ((ShapedRecipesGC) recipe).recipeItems.length)
                    continue;
                ItemStack itemstack1 = ((ShapedRecipesGC) recipe).recipeItems[id];
                if (stack.getItem() == itemstack1.getItem() && (GCItemData.variant(itemstack1) == 32767 || GCItemData.variant(stack) == GCItemData.variant(itemstack1)))
                {
                    for (int i = 0; i < ((ShapedRecipesGC) recipe).recipeItems.length; i++)
                    {
                        if (i == id)
                            continue;
                        ItemStack itemstack2 = ((ShapedRecipesGC) recipe).recipeItems[i];
                        if (stack.getItem() == itemstack2.getItem() && (GCItemData.variant(itemstack2) == 32767 || GCItemData.variant(stack) == GCItemData.variant(itemstack2)))
                        {
                            ItemStack is3 = this.getItem(id + 3);
                            ItemStack is4 = this.getItem(i + 3);
                            return is3.isEmpty() || !is4.isEmpty() && is3.getCount() < is4.getCount();
                        }
                    }
                    return true;
                }
            } else if (recipe instanceof ShapelessOreRecipeGC)
            {
                ArrayList<Object> required = new ArrayList<Object>(((ShapelessOreRecipeGC) recipe).getInput());

                Iterator<Object> req = required.iterator();

                int match = 0;

                while (req.hasNext())
                {
                    Object next = req.next();

                    if (next instanceof ItemStack)
                    {
                        if (RecipeItemTags.itemMatches((ItemStack) next, stack, false))
                            match++;
                    } else if (next instanceof List)
                    {
                        Iterator<ItemStack> itr = ((List<ItemStack>) next).iterator();
                        while (itr.hasNext())
                        {
                            if (RecipeItemTags.itemMatches(itr.next(), stack, false))
                            {
                                match++;
                                break;
                            }
                        }
                    }
                }

                if (match == 0)
                    continue;

                if (match == 1)
                    return true;

                // Shapeless recipe can go into (match) number of slots
                int slotsFilled = 0;
                for (int i = 3; i < 12; i++)
                {
                    ItemStack inMatrix = this.getItem(i);
                    if (!inMatrix.isEmpty() && GCItemData.sameItemAndMetadata(inMatrix, stack))
                        slotsFilled++;
                }
                if (slotsFilled < match)
                {
                    return this.getItem(id + 3).isEmpty();
                }

                return randnum.nextInt(match) == 0;
            }
        }

        return false;
    }

    @Override
    public int[] getSlotsForFace(Direction side)
    {
        if (side == Direction.DOWN)
        {
            return new int[]
            {1, 2};
        }
        ArrayList<Integer> removeSlots = new ArrayList<>();
        ArrayList<Integer> doneSlots = new ArrayList<>();

        for (int i = 3; i < 12; i++)
        {
            if (doneSlots.contains(i))
            {
                continue;
            }
            ItemStack stack1 = this.getItem(i);
            if (stack1.isEmpty())
            {
                continue;
            }

            int lowestCount = stack1.getCount();
            int lowestSlot = i;
            ArrayList<Integer> slotsWithSameItem = new ArrayList<>();
            for (int j = i + 1; j < 12; j++)
            {
                if (doneSlots.contains(j))
                {
                    continue;
                }
                ItemStack stack2 = this.getItem(j);
                if (stack2.isEmpty())
                {
                    continue;
                }

                if (GCItemData.sameItemAndMetadata(stack1, stack2))
                {
                    slotsWithSameItem.add(j);
                    if (stack2.getCount() < lowestCount)
                    {
                        lowestCount = stack2.getCount();
                        lowestSlot = j;
                    }
                }
            }
            if (!slotsWithSameItem.isEmpty())
            {
                if (lowestSlot != i)
                    removeSlots.add(i);
                for (Integer k : slotsWithSameItem)
                {
                    doneSlots.add(k);
                    if (k.intValue() != lowestSlot)
                        removeSlots.add(k);
                }
            }
        }

        if (removeSlots.size() > 0)
        {
            int[] returnSlots = new int[10 - removeSlots.size()];
            returnSlots[0] = 0;
            int j = 1;
            for (int i = 3; i < 12; i++)
            {
                if (removeSlots.contains(i))
                {
                    continue;
                }
                returnSlots[j++] = i;
            }

            return returnSlots;
        }

        return allSlots;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slotID, ItemStack par2ItemStack, Direction par3)
    {
        return this.canPlaceItem(slotID, par2ItemStack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slotID, ItemStack par2ItemStack, Direction par3)
    {
        return slotID == 1 || slotID == 2;
    }

    @Override
    public boolean shouldUseEnergy()
    {
        return this.processTicks > 0;
    }

    @Override
    public Direction byIndex()
    {
        return BlockMachineBase.byIndex(this.getLevel().getBlockState(getBlockPos()));
    }

    @Override
    public Direction getElectricInputDirection()
    {
        switch (this.getSide(MachineSide.ELECTRIC_IN))
        {
            case RIGHT:
                return byIndex().getCounterClockWise();
            case REAR:
                return byIndex().getOpposite();
            case TOP:
                return Direction.UP;
            case BOTTOM:
                return Direction.DOWN;
            case LEFT:
            default:
                return byIndex().getClockWise();
        }
    }

    @Override
    public ItemStack getBatteryInSlot()
    {
        return this.getItem(0);
    }

    // ------------------
    // Added these methods and field to implement IMachineSides properly
    // ------------------
    @Override
    public MachineSide[] listConfigurableSides()
    {
        return new MachineSide[]
        {MachineSide.ELECTRIC_IN};
    }

    @Override
    public Face[] listDefaultFaces()
    {
        return new Face[]
        {Face.LEFT};
    }

    private MachineSidePack[] machineSides;

    @Override
    public synchronized MachineSidePack[] getAllMachineSides()
    {
        if (this.machineSides == null)
        {
            this.initialiseSides();
        }

        return this.machineSides;
    }

    @Override
    public void setupMachineSides(int length)
    {
        this.machineSides = new MachineSidePack[length];
    }

    @Override
    public void onLoad()
    {
        this.clientOnLoad();
    }

    @Override
    public IMachineSidesProperties getConfigurationType()
    {
        return this.advanced ? BlockMachine4.MACHINESIDES_RENDERTYPE : BlockMachine2.MACHINESIDES_RENDERTYPE;
    }
    // ------------------END OF IMachineSides implementation
    
    @Override
    @Deprecated
    @ForRemoval(deadline = "4.1.0")
    @ReplaceWith("byIndex()")
    public Direction getFront()
    {
        return this.byIndex();
    }
}
