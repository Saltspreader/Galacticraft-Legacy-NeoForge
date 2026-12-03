/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.network;

import micdoodle8.mods.galacticraft.core.fluid.FluidRegistryLookup;
import java.util.Collection;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;

import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;


import micdoodle8.mods.galacticraft.api.transmission.tile.IBufferTransmitter;
import micdoodle8.mods.galacticraft.core.fluid.FluidNetwork;

import com.google.common.collect.Sets;

import io.netty.buffer.ByteBuf;

public class PacketFluidNetworkUpdate extends PacketBase
{

    private PacketType type;
    private BlockPos pos;

    private FluidStack stack;
    private Fluid fluidType;
    private boolean didTransfer;

    private boolean newNetwork;
    private Collection<BlockPos> transmittersCoords;

    public PacketFluidNetworkUpdate()
    {
    }

    public static PacketFluidNetworkUpdate getFluidUpdate(int dimensionID, BlockPos pos, FluidStack stack, boolean didTransfer)
    {
        return new PacketFluidNetworkUpdate(PacketType.FLUID, dimensionID, pos, stack, didTransfer);
    }

    public static PacketFluidNetworkUpdate getAddTransmitterUpdate(int dimensionID, BlockPos pos, boolean newNetwork, Collection<IBufferTransmitter<FluidStack>> transmittersAdded)
    {
        return new PacketFluidNetworkUpdate(PacketType.ADD_TRANSMITTER, dimensionID, pos, newNetwork, transmittersAdded);
    }

    private PacketFluidNetworkUpdate(PacketType type, int dimensionID, BlockPos pos, FluidStack stack, boolean didTransfer)
    {
        super(dimensionID);
        this.type = type;
        this.pos = pos;
        this.stack = stack == null || stack.isEmpty() ? null : stack.copy();
        this.didTransfer = didTransfer;
    }

    private PacketFluidNetworkUpdate(PacketType type, int dimensionID, BlockPos pos, boolean newNetwork, Collection<IBufferTransmitter<FluidStack>> transmittersAdded)
    {
        super(dimensionID);
        this.type = type;
        this.pos = pos;
        this.newNetwork = newNetwork;
        this.transmittersCoords = transmittersAdded.stream()
                .map(transmitter -> ((BlockEntity) transmitter).getBlockPos().immutable())
                .toList();
    }

    @Override
    public void encodeInto(ByteBuf buffer)
    {
        super.encodeInto(buffer);
        buffer.writeInt(this.pos.getX());
        buffer.writeInt(this.pos.getY());
        buffer.writeInt(this.pos.getZ());
        buffer.writeInt(this.type.ordinal());

        switch (this.type)
        {
            case ADD_TRANSMITTER:
                buffer.writeBoolean(this.newNetwork);
                buffer.writeInt(this.transmittersCoords.size());

                for (BlockPos position : this.transmittersCoords)
                {
                    buffer.writeInt(position.getX());
                    buffer.writeInt(position.getY());
                    buffer.writeInt(position.getZ());
                }
                break;
            case FLUID:
                if (this.stack != null)
                {
                    buffer.writeBoolean(true);
                    GalacticraftPacketBuffer.writeString(buffer, FluidRegistryLookup.name(this.stack));
                    buffer.writeInt(this.stack.getAmount());
                } else
                {
                    buffer.writeBoolean(false);
                }

                buffer.writeBoolean(this.didTransfer);
                break;
        }
    }

    @Override
    public void decodeInto(ByteBuf buffer)
    {
        super.decodeInto(buffer);
        this.pos = new BlockPos(buffer.readInt(), buffer.readInt(), buffer.readInt());
        this.type = PacketType.values()[buffer.readInt()];

        switch (this.type)
        {
            case ADD_TRANSMITTER:
                this.newNetwork = buffer.readBoolean();
                this.transmittersCoords = Sets.newHashSet();
                int transmitterCount = buffer.readInt();

                for (int i = 0; i < transmitterCount; ++i)
                {
                    this.transmittersCoords.add(new BlockPos(buffer.readInt(), buffer.readInt(), buffer.readInt()));
                }
                break;
            case FLUID:
                if (buffer.readBoolean())
                {
                    this.fluidType = FluidRegistryLookup.find(GalacticraftPacketBuffer.readString(buffer));
                    int amount = buffer.readInt();
                    this.stack = this.fluidType != null && amount > 0 ? new FluidStack(this.fluidType, amount) : null;
                } else
                {
                    this.fluidType = null;
                    this.stack = null;
                }

                this.didTransfer = buffer.readBoolean();
                break;
        }
    }

    @Override
    public void handleClientSide(Player player)
    {
        BlockEntity tile = player.level().getBlockEntity(this.pos);

        if (tile instanceof IBufferTransmitter)
        {
            IBufferTransmitter<FluidStack> transmitter = (IBufferTransmitter<FluidStack>) tile;

            switch (this.type)
            {
                case ADD_TRANSMITTER:
                {
                    FluidNetwork network = transmitter.hasNetwork() && !this.newNetwork ? (FluidNetwork) transmitter.getNetwork() : new FluidNetwork();
                    network.register();
                    transmitter.setNetwork(network);

                    for (BlockPos pos : this.transmittersCoords)
                    {
                        BlockEntity transmitterTile = player.level().getBlockEntity(pos);

                        if (transmitterTile instanceof IBufferTransmitter)
                        {
                            ((IBufferTransmitter) transmitterTile).setNetwork(network);
                        }
                    }

                    network.updateCapacity();
                }
                    break;
                case FLUID:
                    if (transmitter.getNetwork() != null)
                    {
                        FluidNetwork network = (FluidNetwork) transmitter.getNetwork();

                        if (this.fluidType != null)
                        {
                            network.refFluid = this.fluidType;
                        }

                        network.buffer = this.stack;
                        network.didTransfer = this.didTransfer;
                    }
                    break;
            }
        }
    }

    @Override
    public void handleServerSide(Player player)
    {

    }

    public enum PacketType
    {
        ADD_TRANSMITTER, FLUID,
    }
}
