/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.core.fluid.GCProcessFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntityType;
import micdoodle8.mods.galacticraft.core.fluid.FluidRegistryLookup;
import java.util.List;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.templates.FluidTank;
import net.minecraft.core.HolderLookup;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.neoforged.fml.LogicalSide;
import java.util.EnumSet;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;

import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import micdoodle8.mods.galacticraft.core.wrappers.FluidTankSnapshot;

import micdoodle8.mods.miccore.Annotations.NetworkedField;

import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.api.transmission.tile.IOxygenReceiver;
import micdoodle8.mods.galacticraft.api.transmission.tile.IOxygenStorage;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseElectricBlock;
import micdoodle8.mods.galacticraft.core.fluid.FluidNetwork;
import micdoodle8.mods.galacticraft.core.fluid.NetworkHelper;
import micdoodle8.mods.galacticraft.core.wrappers.IFluidHandlerWrapper;


public abstract class TileEntityOxygen extends TileBaseElectricBlock implements IOxygenReceiver, IOxygenStorage, IFluidHandlerWrapper
{

    public int         oxygenPerTick;
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public FluidTankGC tank;
    public float       lastStoredOxygen;
    public static int  timeSinceOxygenRequest;

    protected TileEntityOxygen(BlockEntityType<?> type, BlockPos pos, BlockState state, String tileName, int maxOxygen, int oxygenPerTick)
    {
        super(type, pos, state, tileName);
        this.tank = new FluidTankGC(maxOxygen, this);
        this.oxygenPerTick = oxygenPerTick;
    }

    public int getScaledOxygenLevel(int scale)
    {
        return (int) Math.floor(this.getOxygenStored() * scale / (this.getMaxOxygenStored() - this.oxygenPerTick));
    }

    public abstract boolean shouldUseOxygen();

    public int getCappedScaledOxygenLevel(int scale)
    {
        return (int) Math.max(Math.min(Math.floor((double) this.tank.getFluidAmount() / (double) this.tank.getCapacity() * scale), scale), 0);
    }

    @Override
    public void update()
    {
        super.update();

        if (!this.getLevel().isClientSide())
        {
            if (TileEntityOxygen.timeSinceOxygenRequest > 0)
            {
                TileEntityOxygen.timeSinceOxygenRequest--;
            }

            if (this.shouldUseOxygen())
            {
                if (!this.tank.isEmpty())
                {
                    FluidStack fluid = this.tank.getFluid().copy();
                    fluid.setAmount(Math.max(fluid.getAmount() - this.oxygenPerTick, 0));
                    this.tank.setFluid(fluid);
                }
            }
        }

        this.lastStoredOxygen = this.tank.getFluidAmount();
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);

        if (nbt.read("storedOxygen", ExtraCodecs.NBT).isPresent())
        {
            this.tank.setFluid(new FluidStack(GCProcessFluids.OXYGEN.get(), nbt.getIntOr("storedOxygen", 0)));
        } else if (nbt.read("storedOxygenF", ExtraCodecs.NBT).isPresent())
        {
            int oxygen = (int) nbt.getFloatOr("storedOxygenF", 0.0F);
            oxygen = Math.min(this.tank.getCapacity(), oxygen);
            this.tank.setFluid(new FluidStack(GCProcessFluids.OXYGEN.get(), oxygen));
        } else
        {
            CompoundTag fluid = new CompoundTag();
            for (String key : List.of("FluidName", "Amount", "Tag", "Empty"))
            {
                nbt.read(key, ExtraCodecs.NBT).ifPresent(value -> fluid.put(key, value));
            }
            this.tank.readFromNBT(fluid);
        }
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        CompoundTag fluid = this.tank.writeToNBT(new CompoundTag());
        for (String key : fluid.keySet())
        {
            nbt.store(key, ExtraCodecs.NBT, fluid.get(key));
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries)
    {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public void setOxygenStored(int oxygen)
    {
        this.tank.setFluid(new FluidStack(GCProcessFluids.OXYGEN.get(), Math.max(Math.min(oxygen, this.getMaxOxygenStored()), 0)));
    }

    @Override
    public int getOxygenStored()
    {
        return this.tank.getFluidAmount();
    }

    @Override
    public int getMaxOxygenStored()
    {
        return this.tank.getCapacity();
    }

    public EnumSet<Direction> getOxygenInputDirections()
    {
        return EnumSet.allOf(Direction.class);
    }

    public EnumSet<Direction> getOxygenOutputDirections()
    {
        return EnumSet.noneOf(Direction.class);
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
            return this.getOxygenInputDirections().contains(direction) || this.getOxygenOutputDirections().contains(direction);
        }
        if (type == NetworkType.POWER)
        // return this.nodeAvailable(new EnergySourceAdjacent(direction));
        {
            return super.canConnect(direction, type);
        }

        return false;
    }

    @Override
    public int receiveOxygen(Direction from, int receive, boolean doReceive)
    {
        if (this.getOxygenInputDirections().contains(from))
        {
            if (!doReceive)
            {
                return this.getOxygenRequest(from);
            }

            return this.receiveOxygen(receive, doReceive);
        }

        return 0;
    }

    public int receiveOxygen(int receive, boolean doReceive)
    {
        if (receive > 0)
        {
            int prevOxygenStored = this.getOxygenStored();
            int newStoredOxygen  = Math.min(prevOxygenStored + receive, this.getMaxOxygenStored());

            if (doReceive)
            {
                TileEntityOxygen.timeSinceOxygenRequest = 20;
                this.setOxygenStored(newStoredOxygen);
            }

            return Math.max(newStoredOxygen - prevOxygenStored, 0);
        }

        return 0;
    }

    @Override
    public int provideOxygen(Direction from, int request, boolean doProvide)
    {
        if (this.getOxygenOutputDirections().contains(from))
        {
            return this.drawOxygen(request, doProvide);
        }

        return 0;
    }

    public int drawOxygen(int request, boolean doProvide)
    {
        if (request > 0)
        {
            int requestedOxygen = Math.min(request, this.getOxygenStored());

            if (doProvide)
            {
                this.setOxygenStored(this.getOxygenStored() - requestedOxygen);
            }

            return requestedOxygen;
        }

        return 0;
    }

    public void produceOxygen()
    {
        if (!this.getLevel().isClientSide())
        {
            for (Direction direction : this.getOxygenOutputDirections())
            {
                if (direction != null)
                {
                    this.produceOxygen(direction);
                }
            }
        }
    }

    public boolean produceOxygen(Direction outputDirection)
    {
        int provide = this.getOxygenProvide(outputDirection);

        if (provide > 0)
        {
            BlockEntity   outputTile    = new BlockVec3(this).getTileEntityOnSide(this.getLevel(), outputDirection);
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
            } else if (outputTile instanceof IOxygenReceiver)
            {
                float requestedOxygen = ((IOxygenReceiver) outputTile).getOxygenRequest(outputDirection.getOpposite());

                if (requestedOxygen > 0)
                {
                    int acceptedOxygen = ((IOxygenReceiver) outputTile).receiveOxygen(outputDirection.getOpposite(), provide, true);
                    this.drawOxygen(acceptedOxygen, true);
                    return true;
                }
            }

        }

        return false;
    }

    @Override
    public int getOxygenRequest(Direction direction)
    {
        if (this.shouldPullOxygen())
        {
            return Math.min(this.oxygenPerTick * 2, this.getMaxOxygenStored() - this.getOxygenStored());
        } else
        {
            return 0;
        }
    }

    @Override
    public boolean shouldPullOxygen()
    {
        return this.getOxygenStored() < this.getMaxOxygenStored();
    }

    /**
     * Make sure this does not exceed the oxygen stored. This should return 0 if
     * no oxygen is stored. Implementing tiles must respect this or you will
     * generate infinite oxygen.
     */
    @Override
    public int getOxygenProvide(Direction direction)
    {
        return 0;
    }

    @Override
    public int fill(Direction from, FluidStack resource, boolean doFill)
    {
        if (this.getOxygenInputDirections().contains(from) && resource != null)
        {
            if (!doFill)
            {
                return this.getOxygenRequest(from);
            }

            return this.receiveOxygen(resource.getAmount(), doFill);
        }

        return 0;
    }

    @Override
    public FluidStack drain(Direction from, FluidStack resource, boolean doDrain)
    {
        return resource == null ? null : drain(from, resource.getAmount(), doDrain);
    }

    @Override
    public FluidStack drain(Direction from, int maxDrain, boolean doDrain)
    {
        if (this.getOxygenOutputDirections().contains(from))
        {
            return new FluidStack(GCProcessFluids.OXYGEN.get(), this.drawOxygen(maxDrain, doDrain));
        }

        return null;
    }

    @Override
    public boolean canFill(Direction from, Fluid fluid)
    {
        return this.getOxygenInputDirections().contains(from) && (fluid == null || FluidRegistryLookup.name(fluid).equals("oxygen"));
    }

    @Override
    public boolean canDrain(Direction from, Fluid fluid)
    {
        return this.getOxygenOutputDirections().contains(from) && (fluid == null || FluidRegistryLookup.name(fluid).equals("oxygen"));
    }

    @Override
    public List<FluidTank> getTransferTanks()
    {
        return List.of(tank);
    }

    @Override
    public FluidTankSnapshot[] getTankInfo(Direction from)
    {
        if (canConnect(from, NetworkType.FLUID))
        {
            return new FluidTankSnapshot[] {new FluidTankSnapshot(this.tank)};
        }

        return new FluidTankSnapshot[] {};
    }
}
