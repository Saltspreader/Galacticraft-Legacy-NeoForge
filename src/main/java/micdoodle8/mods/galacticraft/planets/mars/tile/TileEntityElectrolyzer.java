/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.tile;

import java.util.List;

import micdoodle8.mods.galacticraft.core.fluid.GCProcessFluids;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.IFluidHandler.FluidAction;
import micdoodle8.mods.galacticraft.core.fluid.FluidRegistryLookup;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.neoforged.fml.LogicalSide;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.Items;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;

import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.templates.FluidTank;
import micdoodle8.mods.galacticraft.core.wrappers.FluidTankSnapshot;

import micdoodle8.mods.miccore.Annotations.NetworkedField;

import micdoodle8.mods.galacticraft.annotations.ForRemoval;
import micdoodle8.mods.galacticraft.annotations.ReplaceWith;
import micdoodle8.mods.galacticraft.api.tile.IDisableableMachine;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.api.transmission.tile.IOxygenReceiver;
import micdoodle8.mods.galacticraft.api.transmission.tile.IOxygenStorage;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseElectricBlockWithInventory;
import micdoodle8.mods.galacticraft.core.fluid.FluidNetwork;
import micdoodle8.mods.galacticraft.core.fluid.NetworkHelper;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenStorageModule;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.FluidUtil;
import micdoodle8.mods.galacticraft.core.wrappers.IFluidHandlerWrapper;
import micdoodle8.mods.galacticraft.planets.asteroids.items.ItemAtmosphericValve;
import micdoodle8.mods.galacticraft.planets.mars.blocks.BlockMachineMarsT2;


public class TileEntityElectrolyzer extends TileBaseElectricBlockWithInventory implements WorldlyContainer, IDisableableMachine, IFluidHandlerWrapper, IOxygenStorage, IOxygenReceiver
{

    private final int tankCapacity        = 4000;

    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public FluidTank  waterTank           = new FluidTank(this.tankCapacity);
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public FluidTank  liquidTank          = new FluidTank(this.tankCapacity);
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public FluidTank  liquidTank2         = new FluidTank(this.tankCapacity);

    public int        processTimeRequired = 3;
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public int        processTicks        = 0;

    public TileEntityElectrolyzer(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.ELECTROLYZER.get(), pos, state, "tile.mars_machine.6.name");
        this.storage.setMaxExtract(ConfigManagerCore.hardMode ? 150 : 120);
        this.setTierGC(2);
        this.inventory = NonNullList.withSize(4, ItemStack.EMPTY);
    }

    @Override
    public void update()
    {
        super.update();

        if (!this.getLevel().isClientSide())
        {
            final FluidStack liquid = FluidUtil.getFluidContained(this.getInventory().get(1));
            if (liquid != null && !liquid.isEmpty() && liquid.getFluid() == Fluids.WATER)
            {
                FluidUtil.loadFromContainer(waterTank, Fluids.WATER, this.getInventory(), 1, liquid.getAmount());
            }

            // Only drain with atmospheric valve
            checkFluidTankTransfer(2, this.liquidTank);
            checkFluidTankTransfer(3, this.liquidTank2);

            if (this.hasEnoughEnergyToRun && this.canProcess())
            {
                // 50% extra speed boost for Tier 2 machine if powered by Tier 2
                // power
                if (this.tierGC == 2)
                {
                    this.processTimeRequired = Math.max(1, 4 - this.poweredByTierGC);
                }

                if (this.processTicks == 0)
                {
                    this.processTicks = this.processTimeRequired;
                }
                else
                {
                    if (--this.processTicks <= 0)
                    {
                        this.doElectrolysis();
                        this.processTicks = this.canProcess() ? this.processTimeRequired : 0;
                    }
                }
            }
            else
            {
                this.processTicks = 0;
            }

            this.produceOxygen(this.getOxygenOutputDirection());
            this.produceHydrogen(this.getHydrogenOutputDirection());
        }
    }

    private void doElectrolysis()
    {
        // Can't be called if the gasTank fluid is null
        final int waterAmount = this.waterTank.getFluid().getAmount();
        if (waterAmount == 0)
        {
            return;
        }

        this.placeIntoFluidTanks(2);
        this.waterTank.drain(1, FluidAction.EXECUTE);
    }

    private int placeIntoFluidTanks(int amountToDrain)
    {
        final int fuelSpace = this.liquidTank.getCapacity() - this.liquidTank.getFluidAmount();
        final int fuelSpace2 = this.liquidTank2.getCapacity() - this.liquidTank2.getFluidAmount();
        int amountToDrain2 = amountToDrain * 2;

        if (amountToDrain > fuelSpace)
        {
            amountToDrain = fuelSpace;
        }
        this.liquidTank.fill(FluidRegistryLookup.stack("oxygen", amountToDrain), FluidAction.EXECUTE);

        if (amountToDrain2 > fuelSpace2)
        {
            amountToDrain2 = fuelSpace2;
        }
        this.liquidTank2.fill(FluidRegistryLookup.stack("hydrogen", amountToDrain2), FluidAction.EXECUTE);

        return amountToDrain;
    }

    private void checkFluidTankTransfer(int slot, FluidTank tank)
    {
        if (!this.getInventory().get(slot).isEmpty() && this.getInventory().get(slot).getItem() instanceof ItemAtmosphericValve)
        {
            tank.drain(4, FluidAction.EXECUTE);
        }
    }

    public int getScaledGasLevel(int i)
    {
        return !this.waterTank.isEmpty() ? this.waterTank.getFluid().getAmount() * i / this.waterTank.getCapacity() : 0;
    }

    public int getScaledFuelLevel(int i)
    {
        return !this.liquidTank.isEmpty() ? this.liquidTank.getFluid().getAmount() * i / this.liquidTank.getCapacity() : 0;
    }

    public int getScaledFuelLevel2(int i)
    {
        return !this.liquidTank2.isEmpty() ? this.liquidTank2.getFluid().getAmount() * i / this.liquidTank2.getCapacity() : 0;
    }

    public boolean canProcess()
    {
        if (this.waterTank.isEmpty() || this.waterTank.getFluid().getAmount() <= 0 || this.getDisabled(0))
        {
            return false;
        }

        boolean tank1HasSpace = this.liquidTank.getFluidAmount() < this.liquidTank.getCapacity();
        boolean tank2HasSpace = this.liquidTank2.getFluidAmount() < this.liquidTank2.getCapacity();

        return tank1HasSpace || tank2HasSpace;
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);
        this.processTicks = nbt.getIntOr("processTicks", 0);

        if (nbt.read("waterTank", ExtraCodecs.NBT).isPresent())
        {
            this.waterTank.readFromNBT(nbt.read("waterTank", CompoundTag.CODEC).orElseGet(CompoundTag::new));
        }

        if (nbt.read("gasTank", ExtraCodecs.NBT).isPresent())
        {
            this.liquidTank.readFromNBT(nbt.read("gasTank", CompoundTag.CODEC).orElseGet(CompoundTag::new));
        }
        if (nbt.read("gasTank2", ExtraCodecs.NBT).isPresent())
        {
            this.liquidTank2.readFromNBT(nbt.read("gasTank2", CompoundTag.CODEC).orElseGet(CompoundTag::new));
        }
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        nbt.putInt("processTicks", this.processTicks);

        if (!this.waterTank.isEmpty())
        {
            nbt.store("waterTank", ExtraCodecs.NBT, this.waterTank.writeToNBT(new CompoundTag()));
        }

        if (!this.liquidTank.isEmpty())
        {
            nbt.store("gasTank", ExtraCodecs.NBT, this.liquidTank.writeToNBT(new CompoundTag()));
        }
        if (!this.liquidTank2.isEmpty())
        {
            nbt.store("gasTank2", ExtraCodecs.NBT, this.liquidTank2.writeToNBT(new CompoundTag()));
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
        return new int[] {0, 1};
    }

    @Override
    public boolean canPlaceItemThroughFace(int slotID, ItemStack itemstack, Direction side)
    {
        if (this.canPlaceItem(slotID, itemstack))
        {
            switch (slotID)
            {
                case 0:
                    return ItemElectricBase.isElectricItemCharged(itemstack);
                case 1:
                    return itemstack.getItem() == Items.WATER_BUCKET;
                default:
                    return false;
            }
        }
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int slotID, ItemStack itemstack, Direction side)
    {
        if (this.canPlaceItem(slotID, itemstack))
        {
            switch (slotID)
            {
                case 0:
                    return ItemElectricBase.isElectricItemEmpty(itemstack);
                case 1:
                    return itemstack.getItem() == Items.BUCKET;
                default:
                    return false;
            }
        }
        return false;
    }

    @Override
    public boolean canPlaceItem(int slotID, ItemStack itemstack)
    {
        Item item = itemstack.getItem();
        switch (slotID)
        {
            case 0:
                return ItemElectricBase.isElectricItem(itemstack);
            case 1:
                return item == Items.BUCKET || item == Items.WATER_BUCKET;
        }

        return false;
    }

    @Override
    public boolean shouldUseEnergy()
    {
        return this.canProcess();
    }

    @Override
    public double getPacketRange()
    {
        return 320.0D;
    }

    @Override
    public Direction getElectricInputDirection()
    {
        return Direction.DOWN;
    }

    @Override
    public boolean canDrain(Direction from, Fluid fluid)
    {
        if (from == this.getHydrogenOutputDirection())
        {
            return !this.liquidTank2.isEmpty() && this.liquidTank2.getFluidAmount() > 0;
        }
        if (from == this.getOxygenOutputDirection())
        {
            return !this.liquidTank.isEmpty() && this.liquidTank.getFluidAmount() > 0;
        }

        return false;
    }

    @Override
    public FluidStack drain(Direction from, FluidStack resource, boolean doDrain)
    {
        if (from == this.getHydrogenOutputDirection())
        {
            if (resource != null && FluidStack.isSameFluidSameComponents(resource, this.liquidTank2.getFluid()))
            {
                return this.liquidTank2.drain(resource.getAmount(), doDrain ? FluidAction.EXECUTE : FluidAction.SIMULATE);
            }
        }

        if (from == this.getOxygenOutputDirection())
        {
            if (resource != null && FluidStack.isSameFluidSameComponents(resource, this.liquidTank.getFluid()))
            {
                return this.liquidTank.drain(resource.getAmount(), doDrain ? FluidAction.EXECUTE : FluidAction.SIMULATE);
            }
        }

        return null;
    }

    @Override
    public FluidStack drain(Direction from, int maxDrain, boolean doDrain)
    {
        if (from == this.getHydrogenOutputDirection())
        {
            return this.liquidTank2.drain(maxDrain, doDrain ? FluidAction.EXECUTE : FluidAction.SIMULATE);
        }

        if (from == this.getOxygenOutputDirection())
        {
            return this.liquidTank.drain(maxDrain, doDrain ? FluidAction.EXECUTE : FluidAction.SIMULATE);
        }

        return null;
    }

    @Override
    public boolean canFill(Direction from, Fluid fluid)
    {
        if (from == this.byIndex().getClockWise())
        {
            // Can fill with water
            return fluid == null || fluid == Fluids.WATER;
        }

        return false;
    }

    @Override
    public int fill(Direction from, FluidStack resource, boolean doFill)
    {
        int used = 0;

        if (resource != null && this.canFill(from, resource.getFluid()))
        {
            used = this.waterTank.fill(resource, doFill ? FluidAction.EXECUTE : FluidAction.SIMULATE);
        }

        return used;
    }

    @Override
    public List<FluidTank> getTransferTanks()
    {
        return List.of(waterTank, liquidTank, liquidTank2);
    }

    @Override
    public FluidTankSnapshot[] getTankInfo(Direction from)
    {
        FluidTankSnapshot[] tankInfo = new FluidTankSnapshot[] {};

        if (from == this.byIndex().getClockWise())
        {
            tankInfo = new FluidTankSnapshot[] {new FluidTankSnapshot(this.waterTank)};
        }
        else if (from == this.getHydrogenOutputDirection())
        {
            tankInfo = new FluidTankSnapshot[] {new FluidTankSnapshot(this.liquidTank2)};
        }
        else if (from == this.getOxygenOutputDirection())
        {
            tankInfo = new FluidTankSnapshot[] {new FluidTankSnapshot(this.liquidTank)};
        }

        return tankInfo;
    }

    @Override
    public void setOxygenStored(int amount)
    {
        this.liquidTank.setFluid(new FluidStack(GCProcessFluids.OXYGEN.get(), amount));
    }

    @Override
    public int getOxygenStored()
    {
        return this.liquidTank.getFluidAmount();
    }

    public int getHydrogenStored()
    {
        return this.liquidTank2.getFluidAmount();
    }

    @Override
    public int getMaxOxygenStored()
    {
        return this.liquidTank.getCapacity();
    }

    private Direction getOxygenOutputDirection()
    {
        return this.byIndex().getOpposite();
    }

    private Direction getHydrogenOutputDirection()
    {
        return this.byIndex().getCounterClockWise();
    }

    private boolean produceOxygen(Direction outputDirection)
    {
        int provide = this.getOxygenProvide(outputDirection);

        if (provide > 0)
        {
            BlockEntity outputTile = new BlockVec3(this).modifyPositionFromSide(outputDirection).getTileEntity(this.getLevel());
            FluidNetwork outputNetwork = NetworkHelper.getFluidNetworkFromTile(outputTile, outputDirection);

            if (outputNetwork != null)
            {
                int gasRequested = outputNetwork.getRequest();

                if (gasRequested > 0)
                {
                    int usedGas = outputNetwork.emitToBuffer(new FluidStack(GCProcessFluids.OXYGEN.get(), Math.min(gasRequested, provide)), true);

                    this.drawOxygen(usedGas, true);
                    return true;
                }
            }
            else if (outputTile instanceof IOxygenReceiver)
            {
                float requestedOxygen = ((IOxygenReceiver) outputTile).getOxygenRequest(outputDirection.getOpposite());

                if (requestedOxygen > 0)
                {
                    int toSend = Math.min(this.getOxygenStored(), provide);
                    int acceptedOxygen = ((IOxygenReceiver) outputTile).receiveOxygen(outputDirection.getOpposite(), toSend, true);
                    this.drawOxygen(acceptedOxygen, true);
                    return true;
                }
            }
        }

        return false;
    }

    private boolean produceHydrogen(Direction outputDirection)
    {
        int provide = this.getHydrogenProvide(outputDirection);

        if (provide > 0)
        {
            BlockEntity outputTile = new BlockVec3(this).modifyPositionFromSide(outputDirection).getTileEntity(this.getLevel());
            FluidNetwork outputNetwork = NetworkHelper.getFluidNetworkFromTile(outputTile, outputDirection);

            if (outputNetwork != null)
            {
                int gasRequested = outputNetwork.getRequest();

                if (gasRequested > 0)
                {
                    int usedGas = outputNetwork.emitToBuffer(new FluidStack(FluidRegistryLookup.find("hydrogen"), Math.min(gasRequested, provide)), true);

                    this.drawHydrogen(usedGas, true);
                    return true;
                }
            }
            else if (outputTile instanceof TileEntityMethaneSynthesizer)
            {
                float requestedHydrogen = ((TileEntityMethaneSynthesizer) outputTile).getHydrogenRequest(outputDirection.getOpposite());

                if (requestedHydrogen > 0)
                {
                    int toSend = Math.min(this.getHydrogenStored(), provide);
                    int acceptedHydrogen = ((TileEntityMethaneSynthesizer) outputTile).receiveHydrogen(outputDirection.getOpposite(), toSend, true);
                    this.drawHydrogen(acceptedHydrogen, true);
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public int provideOxygen(Direction from, int request, boolean doProvide)
    {
        if (this.getOxygenOutputDirection() == from)
        {
            return this.drawOxygen(request, doProvide);
        }

        return 0;
    }

    public int drawOxygen(int request, boolean doProvide)
    {
        if (request > 0)
        {
            int requestedOxygen = Math.min(request, this.liquidTank.getFluidAmount());

            if (doProvide)
            {
                this.setOxygenStored(this.liquidTank.getFluidAmount() - requestedOxygen);
            }

            return requestedOxygen;
        }

        return 0;
    }

    public int drawHydrogen(int request, boolean doProvide)
    {
        if (request > 0)
        {
            int currentHydrogen = this.liquidTank2.getFluidAmount();
            int requestedHydrogen = Math.min(request, currentHydrogen);

            if (doProvide)
            {
                this.liquidTank2.setFluid(new FluidStack(FluidRegistryLookup.find("hydrogen"), currentHydrogen - requestedHydrogen));
            }

            return requestedHydrogen;
        }

        return 0;
    }

    @Override
    public int getOxygenProvide(Direction direction)
    {
        return this.getOxygenOutputDirection() == direction ? Math.min(TileEntityOxygenStorageModule.OUTPUT_PER_TICK, this.getOxygenStored()) : 0;
    }

    public int getHydrogenProvide(Direction direction)
    {
        return this.getHydrogenOutputDirection() == direction ? Math.min(TileEntityOxygenStorageModule.OUTPUT_PER_TICK, this.getHydrogenStored()) : 0;
    }

    @Override
    public boolean shouldPullOxygen()
    {
        return false;
    }

    @Override
    public int receiveOxygen(Direction from, int receive, boolean doReceive)
    {
        return 0;
    }

    @Override
    public int getOxygenRequest(Direction direction)
    {
        return 0;
    }

    @Override
    public boolean canConnect(Direction direction, NetworkType type)
    {
        if (direction == null)
        {
            return false;
        }

        if (type == NetworkType.FLUID)
        {
            return this.getOxygenOutputDirection() == direction || this.getHydrogenOutputDirection() == direction || direction == this.byIndex().getClockWise();
        }

        if (type == NetworkType.POWER)
        {
            return direction == this.getElectricInputDirection();
        }

        return false;
    }

    @Override
    public Direction byIndex()
    {
        BlockState state = this.getLevel().getBlockState(getBlockPos());
        if (state.getBlock() instanceof BlockMachineMarsT2)
        {
            return state.getValue(BlockMachineMarsT2.FACING);
        }
        return Direction.NORTH;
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
