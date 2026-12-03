/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import java.util.List;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.state.BlockState;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.IFluidHandler.FluidAction;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraft.core.HolderLookup;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;

import javax.annotation.Nullable;

import net.minecraft.world.level.block.Block;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;

import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.templates.FluidTank;
import micdoodle8.mods.galacticraft.core.wrappers.FluidTankSnapshot;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerServer;
import micdoodle8.mods.galacticraft.core.util.DelayTimer;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.wrappers.IFluidHandlerWrapper;
import micdoodle8.mods.galacticraft.core.wrappers.ScheduledBlockChange;


public class TileEntityFluidTank extends TileEntityAdvanced implements IFluidHandlerWrapper
{

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state)
    {
        this.onBreak();
        super.preRemoveSideEffects(pos, state);
    }


    public FluidTankGC fluidTank = new FluidTankGC(16000, this);
    public boolean updateClient = false;
    private DelayTimer delayTimer = new DelayTimer(1);
    private AABB renderAABB;

    public TileEntityFluidTank(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.FLUID_TANK.get(), pos, state, "tile.fluid_tank.name");
    }

    @Override
    public int[] getSlotsForFace(Direction side)
    {
        return new int[0];
    }

    @Override
    protected boolean handleInventory()
    {
        return false;
    }

    public void onBreak()
    {
        if (!this.getLevel().isClientSide() && fluidTank.getFluidAmount() > 1000)
        {
            BlockState spilled = fluidTank.getFluid().getFluid().defaultFluidState().createLegacyBlock();
            if (!spilled.isAir())
            {
                TickHandlerServer.scheduleNewBlockChange(GCCoreUtil.getDimensionID(this.getLevel()),
                    new ScheduledBlockChange(this.getBlockPos(), spilled, Block.UPDATE_ALL));
            }
        }
    }

    @Override
    public void update()
    {
        super.update();

        if (!this.getLevel().isClientSide())
        {
            if (!fluidTank.isEmpty())
            {
                moveFluidDown();
            }

            if (updateClient && delayTimer.markTimeIfDelay(this.getLevel()))
            {
                this.setChanged();
                BlockState state = this.getBlockState();
                this.getLevel().sendBlockUpdated(this.getBlockPos(), state, state, Block.UPDATE_CLIENTS);
                this.updateClient = false;
            }
        }
    }

    @Override
    public int fill(Direction from, FluidStack resource, boolean doFill)
    {
        if (resource == null)
        {
            return 0;
        }

        FluidStack copy = resource.copy();
        int totalUsed = 0;
        TileEntityFluidTank toFill = getLastTank();

        FluidStack fluid = toFill.fluidTank.getFluid();
        if (fluid != null && fluid.getAmount() > 0 && !FluidStack.isSameFluidSameComponents(fluid, copy))
        {
            return 0;
        }

        while (toFill != null && copy.getAmount() > 0)
        {
            int used = toFill.fluidTank.fill(copy, doFill ? FluidAction.EXECUTE : FluidAction.SIMULATE);
            if (doFill && used > 0)
            {
                toFill.setChanged();
                toFill.updateClient = true;
            }
            copy.shrink(used);
            totalUsed += used;
            toFill = getNextTank(toFill.getBlockPos());
        }

        return totalUsed;
    }

    @Override
    public FluidStack drain(Direction from, FluidStack resource, boolean doDrain)
    {
        if (resource == null)
        {
            return null;
        }
        TileEntityFluidTank last = getLastTank();
        if (!FluidStack.isSameFluidSameComponents(resource, last.fluidTank.getFluid()))
        {
            return null;
        }
        return drain(from, resource.getAmount(), doDrain);
    }

    @Override
    public FluidStack drain(Direction from, int maxDrain, boolean doDrain)
    {
        TileEntityFluidTank last = getLastTank();
        FluidStack stack = last.fluidTank.drain(maxDrain, doDrain ? FluidAction.EXECUTE : FluidAction.SIMULATE);
        if (doDrain && stack != null && stack.getAmount() > 0)
        {
            last.setChanged();
            last.updateClient = true;
        }
        return stack;
    }

    @Override
    public boolean canFill(Direction from, Fluid fluid)
    {
        FluidStack stored = this.getLastTank().fluidTank.getFluid();
        return fluid == null || stored.isEmpty() || stored.getFluid() == fluid;
    }

    @Override
    public boolean canDrain(Direction from, Fluid fluid)
    {
        FluidStack stored = this.getLastTank().fluidTank.getFluid();
        return fluid == null || !stored.isEmpty() && stored.getFluid() == fluid;
    }

    @Override
    public List<FluidTank> getTransferTanks()
    {
        List<FluidTank> tanks = new java.util.ArrayList<>();
        for (TileEntityFluidTank tank = getLastTank(); tank != null; tank = getNextTank(tank.getBlockPos()))
        {
            tanks.add(tank.fluidTank);
        }
        return tanks;
    }

    @Override
    public FluidTankSnapshot[] getTankInfo(Direction from)
    {
        FluidTank compositeTank = new FluidTank(fluidTank.getCapacity());
        TileEntityFluidTank last = getLastTank();

        if (last != null && !last.fluidTank.isEmpty())
        {
            compositeTank.setFluid(last.fluidTank.getFluid().copy());
        } else
        {
            return new FluidTankSnapshot[]
            {new FluidTankSnapshot(compositeTank)};
        }

        int capacity = last.fluidTank.getCapacity();
        last = getNextTank(last.getBlockPos());

        while (last != null)
        {
            FluidStack fluid = last.fluidTank.getFluid();
            if (fluid == null || fluid.getAmount() == 0)
            {

            } else if (!FluidStack.isSameFluidSameComponents(compositeTank.getFluid(), fluid))
            {
                break;
            } else
            {
                compositeTank.getFluid().grow(fluid.getAmount());
            }

            capacity += last.fluidTank.getCapacity();
            last = getNextTank(last.getBlockPos());
        }

        compositeTank.setCapacity(capacity);
        return new FluidTankSnapshot[]
        {new FluidTankSnapshot(compositeTank)};
    }

    public void moveFluidDown()
    {
        TileEntityFluidTank next = getPreviousTank(this.getBlockPos());
        if (next != null)
        {
            int used = next.fluidTank.fill(fluidTank.getFluid(), FluidAction.EXECUTE);

            if (used > 0)
            {
                this.updateClient = true;
                next.updateClient = true;
                fluidTank.drain(used, FluidAction.EXECUTE);
            }
        }
    }

    public TileEntityFluidTank getLastTank()
    {
        TileEntityFluidTank lastTank = this;

        while (true)
        {
            TileEntityFluidTank tank = getPreviousTank(lastTank.getBlockPos());
            if (tank != null)
            {
                lastTank = tank;
            } else
            {
                break;
            }
        }

        return lastTank;
    }

    public TileEntityFluidTank getNextTank(BlockPos current)
    {
        BlockEntity above = this.getLevel() == null ? null : this.getLevel().getBlockEntity(current.above());
        if (above instanceof TileEntityFluidTank)
        {
            return (TileEntityFluidTank) above;
        }
        return null;
    }

    public TileEntityFluidTank getPreviousTank(BlockPos current)
    {
        BlockEntity below = this.getLevel() == null ? null : this.getLevel().getBlockEntity(current.below());
        if (below instanceof TileEntityFluidTank)
        {
            return (TileEntityFluidTank) below;
        }
        return null;
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);

        fluidTank.setFluid(FluidStack.EMPTY);
        nbt.read("fluidTank", CompoundTag.CODEC).ifPresent(fluidTank::readFromNBT);
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);

        if (!fluidTank.isEmpty()) {
            nbt.store("fluidTank", ExtraCodecs.NBT, fluidTank.writeToNBT(new CompoundTag()));
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries)
    {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket()
    {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public double getPacketRange()
    {
        return 40;
    }

    @Override
    public int getPacketCooldown()
    {
        return 1;
    }

    @Override
    public boolean isNetworkedTile()
    {
        return false;
    }


    @Nullable
    public AABB getRenderBoundingBox()
    {
        if (this.renderAABB == null)
        {
            this.renderAABB = new AABB(this.getBlockPos());
        }
        return this.renderAABB;
    }

    public double getMaxRenderDistanceSquared()
    {
        return Constants.RENDERDISTANCE_MEDIUM;
    }
}
