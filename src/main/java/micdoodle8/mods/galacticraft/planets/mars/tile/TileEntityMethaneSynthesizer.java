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
import net.minecraft.core.BlockPos;
import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.IFluidHandler.FluidAction;
import micdoodle8.mods.galacticraft.core.fluid.FluidRegistryLookup;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.neoforged.fml.LogicalSide;
import java.util.ArrayList;
import micdoodle8.mods.galacticraft.annotations.ForRemoval;
import micdoodle8.mods.galacticraft.annotations.ReplaceWith;
import micdoodle8.mods.galacticraft.api.tile.IDisableableMachine;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.api.world.EnumAtmosphericGas;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseElectricBlockWithInventory;
import micdoodle8.mods.galacticraft.core.fluid.FluidNetwork;
import micdoodle8.mods.galacticraft.core.fluid.NetworkHelper;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenStorageModule;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.FluidUtil;
import micdoodle8.mods.galacticraft.core.util.OxygenUtil;
import micdoodle8.mods.galacticraft.core.wrappers.IFluidHandlerWrapper;
import micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems;
import micdoodle8.mods.galacticraft.planets.asteroids.items.ItemAtmosphericValve;
import micdoodle8.mods.galacticraft.planets.mars.blocks.BlockMachineMarsT2;
import micdoodle8.mods.galacticraft.planets.mars.items.MarsItems;
import micdoodle8.mods.miccore.Annotations.NetworkedField;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.templates.FluidTank;
import micdoodle8.mods.galacticraft.core.wrappers.FluidTankSnapshot;

public class TileEntityMethaneSynthesizer extends TileBaseElectricBlockWithInventory implements IDisableableMachine, IFluidHandlerWrapper
{

    private final int tankCapacity        = 4000;

    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public FluidTank  gasTank             = new FluidTank(this.tankCapacity);
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public FluidTank  gasTank2            = new FluidTank(this.tankCapacity / 2);
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public FluidTank  liquidTank          = new FluidTank(this.tankCapacity / 2);

    public int        processTimeRequired = 3;
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public int        processTicks        = -8;
    private int       hasCO2              = -1;
    private boolean   noCoal              = true;
    private int       coalPartial         = 0;

    public TileEntityMethaneSynthesizer(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.METHANE_SYNTHESIZER.get(), pos, state, "tile.mars_machine.5.name");
        this.storage.setMaxExtract(ConfigManagerCore.hardMode ? 90 : 45);
        this.setTierGC(2);
        this.inventory = NonNullList.withSize(5, ItemStack.EMPTY);
    }

    @Override
    public void update()
    {
        super.update();

        if (this.hasCO2 == -1)
        {
            this.hasCO2 = this.getAirProducts();
        }

        if (!this.getLevel().isClientSide())
        {
            // If somehow it has CO2 in a CO2-free dimension, flush it out
            if (this.hasCO2 == 0 && this.gasTank2.getFluidAmount() > 0)
            {
                this.gasTank2.drain(this.gasTank2.getFluidAmount(), FluidAction.EXECUTE);
            }

            // Now check the CO2 storage
            ItemStack inputCanister = this.getInventory().get(2);
            if (!inputCanister.isEmpty())
            {
                if (inputCanister.getItem() instanceof ItemAtmosphericValve && this.hasCO2 > 0)
                {
                    // CO2 -> CO2 tank
                    if (this.gasTank2.getFluidAmount() < this.gasTank2.getCapacity())
                    {
                        BlockState stateAbove = this.getLevel().getBlockState(this.getBlockPos().above());
                        Block blockAbove = stateAbove.getBlock();
                        if (stateAbove.isAir() && blockAbove != GCBlocks.breatheableAir && blockAbove != GCBlocks.brightBreatheableAir)
                        {
                            if (!OxygenUtil.inOxygenBubble(this.getLevel(), this.getBlockPos().getX() + 0.5D, this.getBlockPos().getY() + 1D, this.getBlockPos().getZ() + 0.5D))
                            {
                                FluidStack gcAtmosphere = FluidRegistryLookup.stack("carbondioxide", 4);
                                this.gasTank2.fill(gcAtmosphere, FluidAction.EXECUTE);
                            }
                        }
                    }
                }
            }

            // Now see if any methane from the methane tank needs to be put into
            // the output slot
            checkFluidTankTransfer(4, this.liquidTank);

            if (this.hasEnoughEnergyToRun && this.canProcess())
            {
                // 50% extra speed boost for Tier 2 machine if powered by Tier 2
                // power
                if (this.tierGC == 2)
                {
                    this.processTimeRequired = Math.max(1, 4 - this.poweredByTierGC);
                }

                if (this.processTicks <= 0)
                {
                    this.processTicks = this.processTimeRequired;
                }
                else
                {
                    if (--this.processTicks <= 0)
                    {
                        this.doLiquefaction();
                        this.processTicks = this.canProcess() ? this.processTimeRequired : 0;
                    }
                }
            }
            else
            {
                if (this.processTicks > 0)
                {
                    this.processTicks = 0;
                }
                else if (--this.processTicks <= -8)
                {
                    this.processTicks = -8;
                }
            }

            this.produceOutput(this.getHydrogenInputDirection().getOpposite());
        }
    }

    private void checkFluidTankTransfer(int slot, FluidTank tank)
    {
        if (FluidUtil.isValidContainer(this.getInventory().get(slot)))
        {
            final FluidStack liquid = tank.getFluid();

            if (liquid != null)
            {
                FluidUtil.tryFillContainer(tank, liquid, this.getInventory(), slot, AsteroidsItems.methaneCanister);
            }
        }
        else if (!this.getInventory().get(slot).isEmpty() && this.getInventory().get(slot).getItem() instanceof ItemAtmosphericValve)
        {
            tank.drain(4, FluidAction.EXECUTE);
        }
    }

    public int getScaledGasLevel(int i)
    {
        return !this.gasTank.isEmpty() ? this.gasTank.getFluid().getAmount() * i / this.gasTank.getCapacity() : 0;
    }

    public int getScaledGasLevel2(int i)
    {
        return !this.gasTank2.isEmpty() ? this.gasTank2.getFluid().getAmount() * i / this.gasTank2.getCapacity() : 0;
    }

    public int getScaledFuelLevel(int i)
    {
        return !this.liquidTank.isEmpty() ? this.liquidTank.getFluid().getAmount() * i / this.liquidTank.getCapacity() : 0;
    }

    public boolean canProcess()
    {
        if (this.gasTank.isEmpty() || this.gasTank.getFluid().getAmount() <= 0 || this.getDisabled(0))
        {
            return false;
        }

        this.noCoal = this.getInventory().get(3).isEmpty() || this.getInventory().get(3).getItem() != MarsItems.carbonFragments;

        if (this.noCoal && this.coalPartial == 0 && (this.gasTank2.isEmpty() || this.gasTank2.getFluidAmount() <= 0))
        {
            return false;
        }

        return this.liquidTank.getFluidAmount() < this.liquidTank.getCapacity();
    }

    public int getAirProducts()
    {
        var body = GalaxyRegistry.getCelestialBodyFromDimensionID(GCCoreUtil.getDimensionID(this.getLevel()));
        if (body != null)
        {
            ArrayList<EnumAtmosphericGas> atmos = body.atmosphere.composition;
            if (atmos.size() > 0)
            {
                if (atmos.get(0) == EnumAtmosphericGas.CO2)
                {
                    return 1;
                }
            }
            if (atmos.size() > 1)
            {
                if (atmos.get(1) == EnumAtmosphericGas.CO2)
                {
                    return 1;
                }
            }
            if (atmos.size() > 2)
            {
                if (atmos.get(2) == EnumAtmosphericGas.CO2)
                {
                    return 1;
                }
            }

            return 0;
        }

        return 0;
    }

    public void doLiquefaction()
    {
        if (this.noCoal && this.coalPartial == 0)
        {
            if (this.gasTank2.isEmpty() || this.gasTank2.drain(1, FluidAction.EXECUTE).getAmount() < 1)
            {
                return;
            }
        }
        else
        {
            if (this.coalPartial == 0)
            {
                this.removeItem(3, 1);
            }
            this.coalPartial++;
            if (this.coalPartial == 40)
            {
                this.coalPartial = 0;
            }
        }
        this.gasTank.drain(this.placeIntoFluidTanks(2) * 8, FluidAction.EXECUTE);
    }

    private int placeIntoFluidTanks(int amountToDrain)
    {
        final int fuelSpace = this.liquidTank.getCapacity() - this.liquidTank.getFluidAmount();

        if (fuelSpace > 0)
        {
            if (amountToDrain > fuelSpace)
            {
                amountToDrain = fuelSpace;
            }
            this.liquidTank.fill(FluidRegistryLookup.stack("methane", amountToDrain), FluidAction.EXECUTE);
        }
        else
        {
            amountToDrain = 0;
        }

        return amountToDrain;
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);
        this.processTicks = nbt.getIntOr("smeltingTicks", 0);

        if (nbt.read("gasTank", ExtraCodecs.NBT).isPresent())
        {
            this.gasTank.readFromNBT(nbt.read("gasTank", CompoundTag.CODEC).orElseGet(CompoundTag::new));
        }

        if (nbt.read("gasTank2", ExtraCodecs.NBT).isPresent())
        {
            this.gasTank2.readFromNBT(nbt.read("gasTank2", CompoundTag.CODEC).orElseGet(CompoundTag::new));
        }

        if (nbt.read("liquidTank", ExtraCodecs.NBT).isPresent())
        {
            this.liquidTank.readFromNBT(nbt.read("liquidTank", CompoundTag.CODEC).orElseGet(CompoundTag::new));
        }
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        nbt.putInt("smeltingTicks", this.processTicks);

        if (!this.gasTank.isEmpty())
        {
            nbt.store("gasTank", ExtraCodecs.NBT, this.gasTank.writeToNBT(new CompoundTag()));
        }

        if (!this.gasTank2.isEmpty())
        {
            nbt.store("gasTank2", ExtraCodecs.NBT, this.gasTank2.writeToNBT(new CompoundTag()));
        }

        if (!this.liquidTank.isEmpty())
        {
            nbt.store("liquidTank", ExtraCodecs.NBT, this.liquidTank.writeToNBT(new CompoundTag()));
        }

    }

    @Override
    public boolean hasCustomName()
    {
        return true;
    }

    // ISidedInventory Implementation:

    @Override
    public int[] getSlotsForFace(Direction side)
    {
        return new int[]
        {0, 1, 2, 3, 4};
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
                case 3:
                    return itemstack.getItem() == MarsItems.carbonFragments;
                case 4:
                    return FluidUtil.isPartialContainer(itemstack, AsteroidsItems.methaneCanister);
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
                    return ItemElectricBase.isElectricItemEmpty(itemstack) || !this.shouldPullEnergy();
                case 4:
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
                return ItemElectricBase.isElectricItem(itemstack);
            case 1:
                return false;
            case 2:
                return itemstack.getItem() instanceof ItemAtmosphericValve;
            case 3:
                return itemstack.getItem() == MarsItems.carbonFragments;
            case 4:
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
        if (from == this.getHydrogenInputDirection().getOpposite())
        {
            return !this.liquidTank.isEmpty() && this.liquidTank.getFluidAmount() > 0;
        }

        return false;
    }

    @Override
    public FluidStack drain(Direction from, FluidStack resource, boolean doDrain)
    {
        if (from == this.getHydrogenInputDirection().getOpposite())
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
        if (from == getHydrogenInputDirection().getOpposite())
        {
            return this.liquidTank.drain(maxDrain, doDrain ? FluidAction.EXECUTE : FluidAction.SIMULATE);
        }

        return null;
    }

    @Override
    public boolean canFill(Direction from, Fluid fluid)
    {
        if (from == this.getHydrogenInputDirection())
        {
            return fluid == null || "hydrogen".equals(FluidRegistryLookup.name(fluid));
        }

        return false;
    }

    @Override
    public int fill(Direction from, FluidStack resource, boolean doFill)
    {
        int used = 0;

        if (resource != null && this.canFill(from, resource.getFluid()))
        {
            if (this.gasTank.getFluidAmount() < this.gasTank.getCapacity())
            {
                used = this.gasTank.fill(resource, doFill ? FluidAction.EXECUTE : FluidAction.SIMULATE);
            }
        }

        return used;
    }

    @Override
    public List<FluidTank> getTransferTanks()
    {
        return List.of(gasTank, gasTank2, liquidTank);
    }

    @Override
    public FluidTankSnapshot[] getTankInfo(Direction from)
    {
        FluidTankSnapshot[] tankInfo = new FluidTankSnapshot[] {};

        if (from == this.getHydrogenInputDirection())
        {
            tankInfo = new FluidTankSnapshot[]
            {new FluidTankSnapshot(this.gasTank)};
        }
        else if (from == this.getHydrogenInputDirection().getOpposite())
        {
            tankInfo = new FluidTankSnapshot[]
            {new FluidTankSnapshot(this.liquidTank)};
        }

        return tankInfo;
    }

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

        // Hydrogen pipe
        if (type == NetworkType.FLUID)
        {
            return direction == this.getHydrogenInputDirection() || direction == this.getHydrogenInputDirection().getOpposite();
        }

        return false;
    }

    public int getHydrogenRequest(Direction direction)
    {
        return this.receiveHydrogen(direction, 1000000F, false);
    }

    public boolean shouldPullHydrogen()
    {
        return this.gasTank.getFluidAmount() < this.gasTank.getCapacity();
    }

    public int receiveHydrogen(Direction from, float receive, boolean doReceive)
    {
        if (from == this.getHydrogenInputDirection() && this.shouldPullHydrogen())
        {
            FluidStack fluidToFill = FluidRegistryLookup.stack("hydrogen", (int) (receive));
            return this.gasTank.fill(fluidToFill, doReceive ? FluidAction.EXECUTE : FluidAction.SIMULATE);
        }

        return 0;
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

    public Direction getHydrogenInputDirection()
    {
        return this.byIndex().getClockWise();
    }

    private boolean produceOutput(Direction outputDirection)
    {
        int provide = this.getMethaneProvide();

        if (provide > 0)
        {
            BlockEntity outputTile = new BlockVec3(this).getTileEntityOnSide(this.getLevel(), outputDirection);
            FluidNetwork outputNetwork = NetworkHelper.getFluidNetworkFromTile(outputTile, outputDirection);

            if (outputNetwork != null)
            {
                int gasRequested = outputNetwork.getRequest();

                if (gasRequested > 0)
                {
                    int usedGas = outputNetwork.emitToBuffer(new FluidStack(GCProcessFluids.METHANE.get(), Math.min(gasRequested, provide)), true);
                    this.liquidTank.drain(usedGas, FluidAction.EXECUTE);
                    return true;
                }
            }
        }

        return false;
    }

    private int getMethaneProvide()
    {
        return Math.min(TileEntityOxygenStorageModule.OUTPUT_PER_TICK, this.liquidTank.getFluidAmount());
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
