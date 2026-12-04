/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.templates.FluidTank;

import java.util.List;


import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import net.minecraft.server.level.ServerLevel;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.IFluidHandler.FluidAction;
import net.minecraft.core.HolderLookup;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import micdoodle8.mods.galacticraft.core.util.GCDyeColors;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.DyeColor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import micdoodle8.mods.galacticraft.core.wrappers.FluidTankSnapshot;

import micdoodle8.mods.galacticraft.api.tile.IColorable;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.api.transmission.grid.IGridNetwork;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.blocks.BlockFluidPipe;
import micdoodle8.mods.galacticraft.core.fluid.FluidNetwork;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;


public class TileEntityFluidPipe extends TileEntityFluidTransmitter implements IColorable
{

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state)
    {
        if (!this.switchingMode && this.getLevel() instanceof ServerLevel level && state.getBlock() instanceof BlockFluidPipe pipe)
        {
            int color = GCDyeColors.toLegacyDamage(state.getValue(BlockFluidPipe.COLOR));
            if (color != 15)
            {
                pipe.spawnItem(level, pos, color);
            }
        }
        super.preRemoveSideEffects(pos, state);
    }


    public FluidTankGC    buffer      = new FluidTankGC(1000, this);
    private boolean       dataRequest = false;
    private AABB renderAABB;
    private boolean switchingMode;

    public TileEntityFluidPipe(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.FLUID_PIPE.get(), pos, state, "tile.fluid_pipe.name", 100);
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

    @Override
    public boolean canConnect(Direction direction, NetworkType type)
    {
        BlockEntity adjacentTile = new BlockVec3(this).getTileEntityOnSide(this.getLevel(), direction);

        if (type == NetworkType.FLUID)
        {
            if (adjacentTile instanceof IColorable)
            {
                BlockState state             = this.getLevel().getBlockState(this.getBlockPos());
                BlockState adjacentTileState = adjacentTile.getLevel().getBlockState(adjacentTile.getBlockPos());
                byte        thisCol           = this.getColor(state);
                byte        otherCol          = ((IColorable) adjacentTile).getColor(adjacentTileState);
                return thisCol == otherCol || thisCol == GCDyeColors.toLegacyDamage(DyeColor.WHITE) || otherCol == GCDyeColors.toLegacyDamage(DyeColor.WHITE);
            }

            return true;
        }

        return false;
    }

    @Override
    public double getPacketRange()
    {
        return 12.0D;
    }

    @Override
    public int getPacketCooldown()
    {
        return 5;
    }

    @Override
    public boolean isNetworkedTile()
    {
        return false;
    }

    @Override
    public void onLoad()
    {
        if (this.getLevel().isClientSide())
        {
            this.getLevel().getLightEngine().checkBlock(getBlockPos());
            GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(PacketSimple.EnumSimplePacket.S_REQUEST_DATA, GCCoreUtil.getDimensionID(this.getLevel()), new Object[] {GCCoreUtil.getDimensionID(this.getLevel()), this.getBlockPos()}));
        }
    }

    @Override
    public void onColorUpdate()
    {
        if (this.getLevel() != null)
        {
            if (this.getLevel().isClientSide())
            {
                this.getLevel().getLightEngine().checkBlock(getBlockPos());
            } else
            {
                this.getNetwork().split(this);
                this.resetNetwork();
            }
        }
    }

    @Override
    public byte getColor(BlockState state)
    {
        if (state.getBlock() instanceof BlockFluidPipe)
        {
            return (byte) GCDyeColors.toLegacyDamage(state.getValue(BlockFluidPipe.COLOR));
        }
        return 15;
    }

    @Override
    public void onAdjacentColorChanged(Direction direction)
    {
        BlockState state = this.getLevel().getBlockState(this.getBlockPos());
        this.getLevel().sendBlockUpdated(this.getBlockPos(), state, state, 3);

        if (!this.getLevel().isClientSide())
        {
            this.refresh();
        }
    }

    @Override
    public void saveAdditional(ValueOutput tagCompound)
    {
        super.saveAdditional(tagCompound);
        if (!this.buffer.isEmpty())
        {
            tagCompound.store("buff", ExtraCodecs.NBT, this.buffer.writeToNBT(new CompoundTag()));
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries)
    {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public void loadAdditional(ValueInput tagCompound)
    {
        super.loadAdditional(tagCompound);

        if (tagCompound.read("pipeColor", ExtraCodecs.NBT).isPresent())
        {
            // Backwards compatibility
            this.getLevel().setBlockAndUpdate(getBlockPos(), this.getLevel().getBlockState(getBlockPos()).setValue(BlockFluidPipe.COLOR, GCDyeColors.fromLegacyDamage(tagCompound.getByteOr("pipeColor", (byte) 0))));
        }

        if (tagCompound.read("buff", ExtraCodecs.NBT).isPresent())
        {
            this.buffer.readFromNBT(tagCompound.read("buff", CompoundTag.CODEC).orElseGet(CompoundTag::new));
        }
    }

    @Override
    public FluidStack getBuffer()
    {
        return buffer.isEmpty() ? null : buffer.getFluid();
    }

    @Override
    public int getCapacity()
    {
        return 200;
    }

    @Override
    public int fill(Direction from, FluidStack resource, boolean doFill)
    {
        IGridNetwork network = this.getNetwork();
        if (network instanceof FluidNetwork)
        {
            FluidNetwork fluidNetwork = (FluidNetwork) network;
            return fluidNetwork.emitToBuffer(resource, doFill);
        } else
        {
            return this.buffer.fill(resource, doFill ? FluidAction.EXECUTE : FluidAction.SIMULATE);
        }
    }

    @Override
    public FluidStack drain(Direction from, FluidStack resource, boolean doDrain)
    {
        return null;
    }

    @Override
    public FluidStack drain(Direction from, int maxDrain, boolean doDrain)
    {
        return null;
    }

    @Override
    public boolean canFill(Direction from, Fluid fluid)
    {
        return true;
    }

    @Override
    public boolean canDrain(Direction from, Fluid fluid)
    {
        return false;
    }

    @Override
    public List<FluidTank> getTransferTanks()
    {
        return List.of(this.buffer);
    }

    @Override
    public FluidTankSnapshot[] getTankInfo(Direction from)
    {
        return new FluidTankSnapshot[] { new FluidTankSnapshot(this.buffer) };
    }

    public boolean switchType()
    {
        if (this.ticks < 10 || !(this.getLevel() instanceof ServerLevel level)
            || !(this.getBlockState().getBlock() instanceof BlockFluidPipe pipe))
        {
            return false;
        }

        BlockPos pos = this.getBlockPos();
        BlockFluidPipe target = (BlockFluidPipe) (pipe.getMode() == BlockFluidPipe.EnumPipeMode.NORMAL ? GCBlocks.oxygenPipePull : GCBlocks.oxygenPipe);
        BlockState replacement = target.defaultBlockState().setValue(BlockFluidPipe.COLOR, this.getBlockState().getValue(BlockFluidPipe.COLOR));
        replacement = target.connectedState(replacement, level, pos);
        FluidStack contents = this.buffer.getFluid().copy();
        this.switchingMode = true;
        try
        {
            if (!level.setBlockAndUpdate(pos, replacement))
            {
                return false;
            }
        }
        finally
        {
            this.switchingMode = false;
        }
        if (level.getBlockEntity(pos) instanceof TileEntityFluidPipe newPipe)
        {
            newPipe.buffer.setFluid(contents);
            newPipe.setChanged();
            newPipe.refresh();
        }
        return true;
    }

    @Override
    public boolean canTransmit()
    {
        Block currentType = this.getBlockState().getBlock();

        if (!(currentType instanceof BlockFluidPipe))
        {
            // Walkway blocks, etc
            return true;
        }

        return ((BlockFluidPipe) currentType).getMode() != BlockFluidPipe.EnumPipeMode.PULL;
    }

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
        return 16384; // 128 squared
    }
}
