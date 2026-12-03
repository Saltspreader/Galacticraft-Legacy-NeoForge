/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.core.recipe.MachineCooking;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraftforge.fml.LogicalSide;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;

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

import micdoodle8.mods.galacticraft.api.recipe.CompressorRecipes;
import micdoodle8.mods.galacticraft.api.recipe.ShapedRecipesGC;
import micdoodle8.mods.galacticraft.api.recipe.ShapelessOreRecipeGC;
import micdoodle8.mods.galacticraft.core.inventory.IInventoryDefaults;
import micdoodle8.mods.galacticraft.core.inventory.PersistantInventoryCrafting;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class TileEntityIngotCompressor extends TileEntityAdvanced implements IInventoryDefaults, WorldlyContainer
{

    public static final int PROCESS_TIME_REQUIRED = 200;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public int processTicks = 0;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public int furnaceBurnTime = 0;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public int currentItemBurnTime = 0;
    private long ticks;

    private ItemStack producingStack = ItemStack.EMPTY;
    public PersistantInventoryCrafting compressingCraftMatrix = new PersistantInventoryCrafting()
    {
        @Override
        public void setChanged()
        {
            super.setChanged();
            TileEntityIngotCompressor.this.updateInput();
            TileEntityIngotCompressor.this.setChanged();
        }
    };
    public final Set<Player> playersUsing = new HashSet<Player>();
    private static Random random = new Random();

    public TileEntityIngotCompressor(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.INGOT_COMPRESSOR.get(), pos, state, "tile.machine.3.name");
        this.inventory = NonNullList.withSize(2, ItemStack.EMPTY);
    }

    @Override
    public void update()
    {
        super.update();

        if (!this.getLevel().isClientSide())
        {
            boolean updateInv = false;
            boolean flag = this.furnaceBurnTime > 0;

            if (this.furnaceBurnTime > 0)
            {
                --this.furnaceBurnTime;
            }

            if (this.furnaceBurnTime == 0 && this.canSmelt())
            {
                ItemStack fuel = this.getInventory().get(0);
                this.currentItemBurnTime = this.furnaceBurnTime = MachineCooking.burnTime(this, fuel);

                if (this.furnaceBurnTime > 0)
                {
                    updateInv = true;

                    if (!fuel.isEmpty())
                    {
                        if (fuel.getCount() == 1)
                        {
                            var remainder = fuel.getItem().getCraftingRemainder(fuel);
                            this.getInventory().set(0, remainder == null ? ItemStack.EMPTY : remainder.create());
                        }
                        else
                        {
                            fuel.shrink(1);
                        }
                    }
                }
            }

            if (this.furnaceBurnTime > 0 && this.canSmelt())
            {
                ++this.processTicks;

                if (this.processTicks % 40 == 0 && this.processTicks > TileEntityIngotCompressor.PROCESS_TIME_REQUIRED / 2)
                {
                    this.getLevel().playSound(null, this.getBlockPos(), SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.3F, this.getLevel().getRandom().nextFloat() * 0.1F + 0.9F);
                }

                if (this.processTicks == TileEntityIngotCompressor.PROCESS_TIME_REQUIRED)
                {
                    this.processTicks = 0;
                    this.smeltItem();
                    updateInv = true;
                }
            } else
            {
                this.processTicks = 0;
            }

            if (flag != this.furnaceBurnTime > 0)
            {
                updateInv = true;
            }

            if (updateInv)
            {
                this.setChanged();
            }
        }

        this.ticks++;
    }

    public void updateInput()
    {
        this.producingStack = CompressorRecipes.findMatchingRecipe(this.compressingCraftMatrix, this.getLevel());
    }

    private boolean canSmelt()
    {
        ItemStack itemstack = this.producingStack;
        if (itemstack.isEmpty())
        {
            return false;
        }
        if (this.getInventory().get(1).isEmpty())
        {
            return true;
        }
        if (!GCItemData.sameItemAndMetadata(this.getInventory().get(1), itemstack))
        {
            return false;
        }
        int result = this.getInventory().get(1).getCount() + itemstack.getCount();
        return result <= this.getMaxStackSize() && result <= itemstack.getMaxStackSize();
    }

    public static boolean isItemCompressorInput(ItemStack stack)
    {
        for (CompressorRecipe recipe : CompressorRecipes.getRecipeList())
        {
            if (recipe instanceof ShapedRecipesGC)
            {
                for (ItemStack itemstack1 : ((ShapedRecipesGC) recipe).recipeItems)
                {
                    if (stack.getItem() == itemstack1.getItem() && (GCItemData.variant(itemstack1) == 32767 || GCItemData.variant(stack) == GCItemData.variant(itemstack1)))
                    {
                        return true;
                    }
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
                        {
                            match++;
                        }
                    } else if (next instanceof List)
                    {
                        for (ItemStack itemStack : ((List<ItemStack>) next))
                        {
                            if (RecipeItemTags.itemMatches(itemStack, stack, false))
                            {
                                match++;
                                break;
                            }
                        }
                    }
                }

                if (match == 0)
                {
                    continue;
                }

                if (match == 1)
                {
                    return true;
                }

                return random.nextInt(match) == 0;
            }
        }

        return false;
    }

    private void smeltItem()
    {
        if (this.canSmelt())
        {
            ItemStack resultItemStack = this.producingStack;
            if (ConfigManagerCore.quickMode)
            {
                if (GCItemData.translationKey(resultItemStack).contains("compressed"))
                {
                    resultItemStack.grow(resultItemStack.getCount());
                }
            }

            if (this.getInventory().get(1).isEmpty())
            {
                this.getInventory().set(1, resultItemStack.copy());
            } else if (GCItemData.sameItemAndMetadata(this.getInventory().get(1), resultItemStack))
            {
                if (this.getInventory().get(1).getCount() + resultItemStack.getCount() > 64)
                {
                    resultItemStack.grow(this.getInventory().get(1).getCount() - 64);
                    GCCoreUtil.spawnItem(this.getLevel(), this.getBlockPos(), resultItemStack);
                    this.getInventory().get(1).setCount(64);
                } else
                {
                    this.getInventory().get(1).grow(resultItemStack.getCount());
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
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);
        this.processTicks = nbt.getIntOr("smeltingTicks", 0);

        this.inventory = NonNullList.withSize(this.getContainerSize() - this.compressingCraftMatrix.getContainerSize(), ItemStack.EMPTY);


        this.compressingCraftMatrix.clearContent();
        for (ValueInput entry : nbt.childrenListOrEmpty("Items"))
        {
            int j = entry.getByteOr("Slot", (byte) -1) & 255;
            ItemStack stack = entry.read(ItemStack.MAP_CODEC).orElse(ItemStack.EMPTY);

            if (j >= 0 && j < this.getInventory().size())
            {
                this.getInventory().set(j, stack);
            } else if (j < this.getInventory().size() + this.compressingCraftMatrix.getContainerSize())
            {
                this.compressingCraftMatrix.setItem(j - this.getInventory().size(), stack);
            }
        }

        this.updateInput();
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        nbt.putInt("smeltingTicks", this.processTicks);
        nbt.discard("Items");
        ValueOutput.ValueOutputList items = nbt.childrenList("Items");
        int i;

        for (i = 0; i < this.getInventory().size(); ++i)
        {
            if (!this.getInventory().get(i).isEmpty())
            {
                ValueOutput entry = items.addChild();
                entry.putByte("Slot", (byte) i);
                entry.store(ItemStack.MAP_CODEC, this.getInventory().get(i));
            }
        }

        for (i = 0; i < this.compressingCraftMatrix.getContainerSize(); ++i)
        {
            if (!this.compressingCraftMatrix.getItem(i).isEmpty())
            {
                ValueOutput entry = items.addChild();
                entry.putByte("Slot", (byte) (i + this.getInventory().size()));
                entry.store(ItemStack.MAP_CODEC, this.compressingCraftMatrix.getItem(i));
            }
        }

    }

    @Override
    protected boolean handleInventory()
    {
        return false;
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
            return this.compressingCraftMatrix.getItem(par1 - this.getInventory().size());
        }

        return this.getInventory().get(par1);
    }

    @Override
    public ItemStack removeItem(int par1, int par2)
    {
        if (par1 >= this.getInventory().size())
        {
            return this.compressingCraftMatrix.removeItem(par1 - this.getInventory().size(), par2);
        }

        if (!this.getInventory().get(par1).isEmpty())
        {
            ItemStack var3;

            if (this.getInventory().get(par1).getCount() <= par2)
            {
                var3 = this.getInventory().get(par1);
                this.getInventory().set(par1, ItemStack.EMPTY);
                this.setChanged();
                return var3;
            } else
            {
                var3 = this.getInventory().get(par1).split(par2);

                if (this.getInventory().get(par1).isEmpty())
                {
                    this.getInventory().set(par1, ItemStack.EMPTY);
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
        if (par1 >= this.getInventory().size())
        {
            this.setChanged();
            return this.compressingCraftMatrix.removeItemNoUpdate(par1 - this.getInventory().size());
        }

        if (!this.getInventory().get(par1).isEmpty())
        {
            ItemStack var2 = this.getInventory().get(par1);
            this.getInventory().set(par1, ItemStack.EMPTY);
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
        if (par1 >= this.getInventory().size())
        {
            this.compressingCraftMatrix.setItem(par1 - this.getInventory().size(), stack);
            return;
        } else
        {
            this.getInventory().set(par1, stack);

            if (!stack.isEmpty() && stack.getCount() > this.getMaxStackSize())
            {
                stack.setCount(this.getMaxStackSize());
            }
        }
        this.setChanged();
    }

    @Override
    public boolean isEmpty()
    {
        for (ItemStack itemstack : this.getInventory())
        {
            if (!itemstack.isEmpty())
            {
                return false;
            }
        }

        return true;
    }

    @Override
    public int getMaxStackSize()
    {
        return 64;
    }

    @Override
    public boolean stillValid(Player entityPlayer)
    {
        return this.getLevel().getBlockEntity(this.getBlockPos()) == this && entityPlayer.distanceToSqr(this.getBlockPos().getX() + 0.5D, this.getBlockPos().getY() + 0.5D, this.getBlockPos().getZ() + 0.5D) <= 64.0D;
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
            return MachineCooking.isFuel(this, itemStack);
        } else if (slotID >= 2)
        {
            if (!this.producingStack.isEmpty())
            {
                ItemStack stackInSlot = this.getItem(slotID);
                return !stackInSlot.isEmpty() && GCItemData.sameItemAndMetadata(stackInSlot, itemStack);
            }
            return TileEntityIngotCompressor.isItemCompressorInput(itemStack);
        }

        return false;
    }

    @Override
    public int[] getSlotsForFace(Direction side)
    {
        if (side == Direction.DOWN)
        {
            return new int[]
            {1};
        }
        int[] slots = new int[]
        {0, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        ArrayList<Integer> removeSlots = new ArrayList<>();

        for (int i = 2; i < 11; i++)
        {
            if (removeSlots.contains(i))
            {
                continue;
            }
            ItemStack stack1 = this.getItem(i);
            if (stack1.isEmpty())
            {
                continue;
            }

            for (int j = i + 1; j < 11; j++)
            {
                if (removeSlots.contains(j))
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
                    if (stack2.getCount() >= stack1.getCount())
                    {
                        removeSlots.add(j);
                    } else
                    {
                        removeSlots.add(i);
                    }
                    break;
                }
            }
        }

        if (removeSlots.size() > 0)
        {
            int[] returnSlots = new int[slots.length - removeSlots.size()];
            int j = 0;
            for (int i = 0; i < slots.length; i++)
            {
                if (i > 0 && removeSlots.contains(slots[i]))
                {
                    continue;
                }
                returnSlots[j] = slots[i];
                j++;
            }

            return returnSlots;
        }

        return slots;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slotID, ItemStack par2ItemStack, Direction par3)
    {
        return this.canPlaceItem(slotID, par2ItemStack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slotID, ItemStack par2ItemStack, Direction par3)
    {
        return slotID == 1;
    }

    @Override
    public double getPacketRange()
    {
        return 12.0D;
    }

    @Override
    public int getPacketCooldown()
    {
        return 3;
    }

    @Override
    public boolean isNetworkedTile()
    {
        return true;
    }
}
