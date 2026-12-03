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

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.sounds.SoundSource;


import micdoodle8.mods.miccore.Annotations.NetworkedField;

import micdoodle8.mods.galacticraft.annotations.ForRemoval;
import micdoodle8.mods.galacticraft.annotations.ReplaceWith;
import micdoodle8.mods.galacticraft.api.recipe.CircuitFabricatorRecipes;
import micdoodle8.mods.galacticraft.api.world.IZeroGDimension;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.GCItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachine2;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachineBase;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseElectricBlockWithInventory;
import micdoodle8.mods.galacticraft.core.items.ItemBasic;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class TileEntityCircuitFabricator extends TileBaseElectricBlockWithInventory implements WorldlyContainer, IMachineSides
{

    public static final int PROCESS_TIME_REQUIRED = 300;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public int processTicks = 0;
    private ItemStack producingStack = ItemStack.EMPTY;
    private long ticks;

    public TileEntityCircuitFabricator(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.CIRCUIT_FABRICATOR.get(), pos, state, "tile.machine2.5.name");
        this.storage.setMaxExtract(ConfigManagerCore.hardMode ? 40 : 20);
        this.inventory = NonNullList.withSize(7, ItemStack.EMPTY);
    }

    @Override
    public void update()
    {
        super.update();

        this.updateInput();

        if (!this.getLevel().isClientSide())
        {
            boolean updateInv = false;

            if (this.hasEnoughEnergyToRun)
            {
                if (this.canCompress())
                {
                    ++this.processTicks;

                    if (this.processTicks >= this.getProcessTimeRequired())
                    {
                        this.getLevel().playSound(null, this.getBlockPos(), SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.3F, this.getLevel().getRandom().nextFloat() * 0.1F + 0.9F);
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

    public int getProcessTimeRequired()
    {
        return TileEntityCircuitFabricator.PROCESS_TIME_REQUIRED * 2 / (1 + this.poweredByTierGC);
    }

    public void updateInput()
    {
        this.producingStack = CircuitFabricatorRecipes.getOutputForInput(this.getInventory().subList(1, 6));
    }

    private boolean canCompress()
    {
        if (this.producingStack.isEmpty())
        {
            return false;
        }
        if (this.getInventory().get(6).isEmpty())
        {
            return true;
        }
        if (!this.getInventory().get(6).isEmpty() && !GCItemData.sameItemAndMetadata(this.getInventory().get(6), this.producingStack))
        {
            return false;
        }
        int result = this.getInventory().get(6).isEmpty() ? 0 : this.getInventory().get(6).getCount() + this.producingStack.getCount();
        return result <= this.getMaxStackSize() && result <= this.producingStack.getMaxStackSize();
    }

    public void compressItems()
    {
        if (this.canCompress())
        {
            ItemStack resultItemStack = this.producingStack.copy();
            if (this.getLevel() instanceof IZeroGDimension)
            {
                if (resultItemStack.getItem() == GCItems.basicItem)
                {
                    if (GCItemData.variant(resultItemStack) == ItemBasic.WAFER_BASIC)
                    {
                        resultItemStack.setCount(5);
                    } else if (GCItemData.variant(resultItemStack) == 12) // Solar
                                                                      // panels
                    {
                        resultItemStack.setCount(15);
                    } else
                    {
                        resultItemStack.setCount(resultItemStack.getCount() * 2);
                    }
                }
            }

            if (this.getInventory().get(6).isEmpty())
            {
                this.getInventory().set(6, resultItemStack);
            } else if (GCItemData.sameItemAndMetadata(this.getInventory().get(6), resultItemStack))
            {
                if (this.getInventory().get(6).getCount() + resultItemStack.getCount() > 64)
                {
                    resultItemStack.setCount(this.getInventory().get(6).getCount() + resultItemStack.getCount() - 64);
                    GCCoreUtil.spawnItem(this.getLevel(), this.getBlockPos(), resultItemStack);
                    this.getInventory().get(6).setCount(64);
                } else
                {
                    this.getInventory().get(6).grow(resultItemStack.getCount());
                }
            }
        }

        for (int i = 1; i < 6; i++)
        {
            this.removeItem(i, 1);
        }
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);
        this.processTicks = nbt.getIntOr("smeltingTicks", 0);
        this.readMachineSidesFromNBT(nbt); // Needed by IMachineSides
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        nbt.putInt("smeltingTicks", this.processTicks);
        this.addMachineSidesToNBT(nbt); // Needed by IMachineSides
    }

    @Override
    public boolean hasCustomName()
    {
        return false;
    }

    @Override
    public boolean canPlaceItem(int slotID, ItemStack itemStack)
    {
        if (slotID == 0)
        {
            return itemStack != null && ItemElectricBase.isElectricItem(itemStack);
        }

        if (slotID > 5)
        {
            return false;
        }

        for (ItemStack test : CircuitFabricatorRecipes.getValidItems(slotID - 1))
        {
            if (GCItemData.sameItemAndMetadata(test, itemStack))
            {
                return true;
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
            {6};
        }

        // Offer whichever silicon slot has less silicon
        boolean siliconFlag = !this.getInventory().get(2).isEmpty() && (this.getInventory().get(3).isEmpty() || this.getInventory().get(3).getCount() < this.getInventory().get(2).getCount());
        return siliconFlag ? new int[]
        {0, 1, 3, 4, 5} : new int[]
        {0, 1, 2, 4, 5};
    }

    @Override
    public boolean canPlaceItemThroughFace(int slotID, ItemStack par2ItemStack, Direction par3)
    {
        return slotID < 6 && this.canPlaceItem(slotID, par2ItemStack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slotID, ItemStack par2ItemStack, Direction par3)
    {
        return slotID == 6;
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
        return BlockMachine2.MACHINESIDES_RENDERTYPE;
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
