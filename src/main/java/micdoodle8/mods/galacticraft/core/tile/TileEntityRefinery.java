/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import micdoodle8.mods.galacticraft.core.fluid.FluidRegistryLookup;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraftforge.fml.LogicalSide;
import javax.annotation.Nullable;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import micdoodle8.mods.galacticraft.core.wrappers.FluidTankSnapshot;

import micdoodle8.mods.miccore.Annotations.NetworkedField;

import micdoodle8.mods.galacticraft.annotations.ForRemoval;
import micdoodle8.mods.galacticraft.annotations.ReplaceWith;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.core.GCFluids;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.blocks.BlockRefinery;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseElectricBlockWithInventory;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.FluidUtil;
import micdoodle8.mods.galacticraft.core.wrappers.IFluidHandlerWrapper;

public class TileEntityRefinery extends TileBaseElectricBlockWithInventory implements WorldlyContainer, IFluidHandlerWrapper
{

    private final int tankCapacity = 24000;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public FluidTank oilTank = new FluidTank(this.tankCapacity);
    @NetworkedField(targetSide = LogicalSide.CLIENT) public FluidTank fuelTank = new FluidTank(this.tankCapacity);

    public static final int PROCESS_TIME_REQUIRED = 2;
    public static final int OUTPUT_PER_SECOND = 1;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public int processTicks = 0;

    public TileEntityRefinery(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.REFINERY.get(), pos, state, "container.refinery.name");
        this.storage.setMaxExtract(ConfigManagerCore.hardMode ? 90 : 60);
        this.inventory = NonNullList.withSize(3, ItemStack.EMPTY);
    }

    @Override
    public void update()
    {
        super.update();

        if (!this.getLevel().isClientSide())
        {
            final FluidStack liquid = FluidUtil.getFluidContained(this.getInventory().get(1));
            if (FluidUtil.isOil(liquid))
            {
                FluidUtil.loadFromContainer(this.oilTank, GCFluids.OIL.source.get(), this.getInventory(), 1, liquid.getAmount());
            }

            checkFluidTankTransfer(2, this.fuelTank);

            if (this.canProcess() && this.hasEnoughEnergyToRun)
            {
                if (this.processTicks == 0)
                {
                    this.processTicks = this.getProcessTimeRequired();
                } else
                {
                    if (--this.processTicks <= 0)
                    {
                        this.smeltItem();
                        this.processTicks = this.canProcess() ? this.getProcessTimeRequired() : 0;
                    }
                }
            } else
            {
                this.processTicks = 0;
            }
        }
    }

    private int getProcessTimeRequired()
    {
        return (this.poweredByTierGC > 1) ? 1 : TileEntityRefinery.PROCESS_TIME_REQUIRED;
    }

    private void checkFluidTankTransfer(int slot, FluidTank tank)
    {
        FluidUtil.tryFillContainerFuel(tank, this.getInventory(), slot);
    }

    public int getScaledOilLevel(int i)
    {
        return this.oilTank.getFluidAmount() * i / this.oilTank.getCapacity();
    }

    public int getScaledFuelLevel(int i)
    {
        return this.fuelTank.getFluidAmount() * i / this.fuelTank.getCapacity();
    }

    public boolean canProcess()
    {
        if (this.oilTank.getFluidAmount() <= 0)
        {
            return false;
        }

        if (this.fuelTank.getFluidAmount() >= this.fuelTank.getCapacity())
        {
            return false;
        }

        return !this.getDisabled(0);

    }

    public void smeltItem()
    {
        if (this.canProcess())
        {
            final int oilAmount = this.oilTank.getFluidAmount();
            final int fuelSpace = this.fuelTank.getCapacity() - this.fuelTank.getFluidAmount();

            final int amountToDrain = Math.min(Math.min(oilAmount, fuelSpace), TileEntityRefinery.OUTPUT_PER_SECOND);

            FluidStack output = FluidRegistryLookup.stack(ConfigManagerCore.useOldFuelFluidID ? "fuelgc" : "fuel", amountToDrain);
            int produced = this.fuelTank.fill(output, FluidAction.EXECUTE);
            if (produced > 0)
            {
                this.oilTank.drain(produced, FluidAction.EXECUTE);
                this.setChanged();
            }
        }
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);
        this.processTicks = nbt.getIntOr("smeltingTicks", 0);

        if (nbt.read("oilTank", ExtraCodecs.NBT).isPresent())
        {
            this.oilTank.readFromNBT(nbt.read("oilTank", CompoundTag.CODEC).orElseGet(CompoundTag::new));
        }
        if (!this.oilTank.isEmpty() && this.oilTank.getFluid().getFluid() != GCFluids.OIL.source.get())
        {
            this.oilTank.setFluid(new FluidStack(GCFluids.OIL.source.get(), this.oilTank.getFluidAmount()));
        }

        if (nbt.read("fuelTank", ExtraCodecs.NBT).isPresent())
        {
            this.fuelTank.readFromNBT(nbt.read("fuelTank", CompoundTag.CODEC).orElseGet(CompoundTag::new));
        }
        if (!this.fuelTank.isEmpty() && this.fuelTank.getFluid().getFluid() != GCFluids.FUEL.source.get())
        {
            this.fuelTank.setFluid(new FluidStack(GCFluids.FUEL.source.get(), this.fuelTank.getFluidAmount()));
        }
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        nbt.putInt("smeltingTicks", this.processTicks);

        if (!this.oilTank.isEmpty())
        {
            nbt.store("oilTank", ExtraCodecs.NBT, this.oilTank.writeToNBT(new CompoundTag()));
        }

        if (!this.fuelTank.isEmpty())
        {
            nbt.store("fuelTank", ExtraCodecs.NBT, this.fuelTank.writeToNBT(new CompoundTag()));
        }
    }

    @Override
    public boolean hasCustomName()
    {
        return true;
    }

    // WorldlyContainer Implementation:

    @Override
    public int[] getSlotsForFace(Direction side)
    {
        return new int[]
        {0, 1, 2};
    }

    @Override
    public boolean canPlaceItemThroughFace(int slotID, ItemStack itemstack, Direction side)
    {
        if (!itemstack.isEmpty() && this.canPlaceItem(slotID, itemstack))
        {
            switch (slotID)
            {
                case 0:
                    return ItemElectricBase.isElectricItemCharged(itemstack);
                case 1:
                    return FluidUtil.isOilContainerAny(itemstack);
                case 2:
                    return FluidUtil.isPartialContainer(itemstack, GCItems.fuelCanister);
                default:
                    return false;
            }
        }
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int slotID, ItemStack itemstack, Direction side)
    {
        if (!itemstack.isEmpty() && this.canPlaceItem(slotID, itemstack))
        {
            switch (slotID)
            {
                case 0:
                    return ItemElectricBase.isElectricItemEmpty(itemstack) || !this.shouldPullEnergy();
                case 1:
                    return FluidUtil.isEmptyContainer(itemstack);
                case 2:
                    return FluidUtil.isFullContainer(itemstack);
                default:
                    return false;
            }
        }
        return false;
    }

    @Override
    public boolean canPlaceItem(int slotID, ItemStack itemstack)
    {
        switch (slotID)
        {
            case 0:
                return !itemstack.isEmpty() && ItemElectricBase.isElectricItem(itemstack);
            case 1:
            case 2:
                return FluidUtil.isValidContainer(itemstack);
        }

        return false;
    }

    @Override
    public boolean shouldUseEnergy()
    {
        return this.canProcess();
    }

    @Override
    public Direction getElectricInputDirection()
    {
        return Direction.UP;
    }

    @Override
    public Direction byIndex()
    {
        BlockState state = this.getLevel().getBlockState(getBlockPos());
        if (state.getBlock() instanceof BlockRefinery)
        {
            return state.getValue(BlockRefinery.FACING);
        }
        return Direction.NORTH;
    }

    private Direction getOilPipe()
    {
        return byIndex().getClockWise();
    }

    private Direction getFuelPipe()
    {
        return byIndex().getCounterClockWise();
    }

    @Override
    public boolean canDrain(Direction from, Fluid fluid)
    {
        if (from == getFuelPipe())
        {
            return !this.fuelTank.isEmpty() && this.fuelTank.getFluidAmount() > 0;
        }

        return false;
    }

    @Override
    public FluidStack drain(Direction from, FluidStack resource, boolean doDrain)
    {
        if (from == getFuelPipe() && resource != null)
        {
            return this.fuelTank.drain(resource.getAmount(), doDrain ? FluidAction.EXECUTE : FluidAction.SIMULATE);
        }

        return null;
    }

    @Override
    public FluidStack drain(Direction from, int maxDrain, boolean doDrain)
    {
        if (from == getFuelPipe())
        {
            return this.drain(from, new FluidStack(GCFluids.FUEL.source.get(), maxDrain), doDrain);
        }

        return null;
    }

    @Override
    public boolean canFill(Direction from, Fluid fluid)
    {
        if (from == getOilPipe())
        {
            return this.oilTank.isEmpty() || this.oilTank.getFluidAmount() < this.oilTank.getCapacity();
        }

        return false;
    }

    @Override
    public int fill(Direction from, FluidStack resource, boolean doFill)
    {
        int used = 0;

        if (from == getOilPipe() && resource != null)
        {
            final String liquidName = FluidRegistryLookup.name(resource);

            if (liquidName != null && FluidUtil.testOil(liquidName))
            {
                if (liquidName.equals(FluidRegistryLookup.name(GCFluids.OIL.source.get())))
                {
                    used = this.oilTank.fill(resource, doFill ? FluidAction.EXECUTE : FluidAction.SIMULATE);
                } else
                {
                    used = this.oilTank.fill(new FluidStack(GCFluids.OIL.source.get(), resource.getAmount()), doFill ? FluidAction.EXECUTE : FluidAction.SIMULATE);
                }
            }
        }

        return used;
    }

    @Override
    public FluidTankSnapshot[] getTankInfo(Direction from)
    {
        FluidTankSnapshot[] tankInfo = new FluidTankSnapshot[]
        {};

        if (from == getOilPipe())
        {
            tankInfo = new FluidTankSnapshot[]
            {new FluidTankSnapshot(this.oilTank)};
        } else if (from == getFuelPipe())
        {
            tankInfo = new FluidTankSnapshot[]
            {new FluidTankSnapshot(this.fuelTank)};
        }

        return tankInfo;
    }

    @Override
    public boolean hasCapability(Capability<?> capability, @Nullable Direction facing)
    {
        return capability == ForgeCapabilities.FLUID_HANDLER || super.hasCapability(capability, facing);
    }

    @Nullable
    @Override
    public boolean canConnect(Direction direction, NetworkType type)
    {
        if (direction == null)
        {
            return false;
        }
        if (type == NetworkType.POWER)
        {
            return direction == this.getElectricInputDirection();
        }
        if (type == NetworkType.FLUID)
        {
            Direction pipeSide = getFuelPipe();
            return direction == pipeSide || direction == pipeSide.getOpposite();
        }
        return false;
    }
    
    @Override
    @Deprecated
    @ForRemoval(deadline = "4.1.0")
    @ReplaceWith("byIndex()")
    public Direction getFront()
    {
        return this.byIndex();
    }
}
