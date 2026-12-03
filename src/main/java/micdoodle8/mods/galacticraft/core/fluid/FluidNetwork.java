/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.fluid;

import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import micdoodle8.mods.galacticraft.core.wrappers.FluidHandlerWrapper;

import micdoodle8.mods.galacticraft.core.network.GalacticraftChannelHandler.TargetPoint;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.fml.LogicalSide;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.IFluidHandler;

import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.api.transmission.grid.IGridNetwork;
import micdoodle8.mods.galacticraft.api.transmission.grid.Pathfinder;
import micdoodle8.mods.galacticraft.api.transmission.grid.PathfinderChecker;
import micdoodle8.mods.galacticraft.api.transmission.tile.IBufferTransmitter;
import micdoodle8.mods.galacticraft.api.transmission.tile.INetworkConnection;
import micdoodle8.mods.galacticraft.api.transmission.tile.INetworkProvider;
import micdoodle8.mods.galacticraft.api.transmission.tile.ITransmitter;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.PacketFluidNetworkUpdate;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import org.apache.commons.lang3.tuple.Pair;

/**
 * Based heavily on Mekanism FluidNetwork
 *
 * @author aidancbrady
 */
public class FluidNetwork implements IGridNetwork<FluidNetwork, IBufferTransmitter<FluidStack>, BlockEntity>
{

    public Map<BlockPos, IFluidHandler> acceptors = Maps.newHashMap();
    public Map<BlockPos, EnumSet<Direction>> acceptorDirections = Maps.newHashMap();
    public final Set<IBufferTransmitter<FluidStack>> pipes = Sets.newHashSet();
    private Set<IBufferTransmitter<FluidStack>> pipesAdded = Sets.newHashSet();
    private Set<DelayQueue> updateQueue = Sets.newLinkedHashSet();
    public FluidStack buffer;
    private int capacity;
    private Level world;
    private int prevBufferAmount;
    private boolean needsUpdate;
    public float fluidScale;
    public Fluid refFluid;
    public boolean didTransfer;
    public boolean prevTransfer;
    public int transferDelay = 0;
    private int prevTransferAmount;
    private int updateDelay;
    private boolean firstUpdate = true;

    public FluidNetwork()
    {
    }

    public FluidNetwork(Collection<FluidNetwork> toMerge)
    {
        for (FluidNetwork network : toMerge)
        {
            if (network != null)
            {
                if (network.buffer != null)
                {
                    if (this.buffer == null)
                    {
                        this.buffer = network.buffer.copy();
                    } else
                    {
                        if (buffer.getFluid() == network.buffer.getFluid())
                        {
                            buffer.grow(network.buffer.getAmount());
                        } else if (network.buffer.getAmount() > buffer.getAmount())
                        {
                            this.buffer = network.buffer.copy();
                        }
                    }

                    network.buffer = null;
                }

                this.adoptNetwork(network);
                network.unregister();
            }
        }

        this.register();
    }

    public void adoptNetwork(FluidNetwork network)
    {
        for (IBufferTransmitter<FluidStack> transmitter : network.pipes)
        {
            transmitter.setNetwork(this);
            this.pipes.add(transmitter);
            this.pipesAdded.add(transmitter);
            this.updateDelay = this.firstUpdate ? 3 : 1;
        }

        this.acceptors.putAll(network.acceptors);

        for (Map.Entry<BlockPos, EnumSet<Direction>> e : network.acceptorDirections.entrySet())
        {
            BlockPos pos = e.getKey();

            if (this.acceptorDirections.containsKey(pos))
            {
                this.acceptorDirections.get(pos).addAll(e.getValue());
            } else
            {
                this.acceptorDirections.put(pos, e.getValue());
            }
        }
    }

    public void register()
    {
        GalacticraftCore.proxy.registerNetwork(this);
    }

    public void unregister()
    {
        GalacticraftCore.proxy.unregisterNetwork(this);
    }

    public void addTransmitter(IBufferTransmitter<FluidStack> transmitter)
    {
        this.pipes.add(transmitter);
        this.pipesAdded.add(transmitter);
        this.refresh();
        this.updateDelay = this.firstUpdate ? 20 : 1;
    }

    public void removeTransmitter(IBufferTransmitter<FluidStack> transmitter)
    {
        this.pipes.remove(transmitter);
        this.updateCapacity();
    }

    public void onTransmitterAdded(IBufferTransmitter<FluidStack> transmitter)
    {
        FluidStack stack = transmitter.getBuffer();

        if (stack == null || stack.isEmpty() || stack.getAmount() == 0)
        {
            // Nothing to do
            return;
        }

        if (buffer == null || buffer.isEmpty() || buffer.getAmount() == 0)
        {
            // Set transmitter buffer to network buffer
            buffer = stack.copy();
            stack.setAmount(0);
            return;
        }

        if (FluidStack.isSameFluidSameComponents(buffer, stack))
        {
            // Add transmitter fluid to network buffer
            buffer.grow(stack.getAmount());
        }

        stack.setAmount(0);
    }

    public void clamp()
    {
        if (buffer != null && buffer.getAmount() > getCapacity())
        {
            buffer.setAmount(this.capacity);
        }
    }

    public void updateCapacity()
    {
        this.capacity = 0;

        for (IBufferTransmitter<FluidStack> transmitter : this.pipes)
        {
            this.capacity += transmitter.getCapacity();
        }
    }

    public int getCapacity()
    {
        return capacity;
    }

    public int getRequest()
    {
        return getCapacity() - (buffer != null ? buffer.getAmount() : 0);
    }

    private int emitToAcceptors(FluidStack toSend, boolean doTransfer)
    {
        List<Pair<BlockPos, Map<Direction, IFluidHandler>>> available = new ArrayList<>();
        available.addAll(this.getAcceptors(toSend));

        Collections.shuffle(available);

        int totalSend = 0;

        if (!available.isEmpty())
        {
            int divider = available.size();
            int remainder = toSend.getAmount() % divider;
            int each = (toSend.getAmount() - remainder) / divider;

            for (Pair<BlockPos, Map<Direction, IFluidHandler>> pair : available)
            {
                int currentSend = each;
                Map<Direction, IFluidHandler> acceptors = pair.getRight();
                EnumSet<Direction> sides = acceptorDirections.get(pair.getLeft());

                if (remainder > 0)
                {
                    currentSend++;
                    remainder--;
                }

                for (Direction side : sides)
                {
                    int prev = totalSend;
                    IFluidHandler acceptor = acceptors.get(side);

                    if (acceptor != null)
                    {
                        FluidStack copy = toSend.copy();
                        copy.setAmount(currentSend);
                        totalSend += acceptor.fill(copy, doTransfer ? FluidAction.EXECUTE : FluidAction.SIMULATE);
                    }

                    if (totalSend > prev)
                    {
                        // If fluid was sent to this handler, continue to next
                        break;
                    }
                }
            }
        }

        if (doTransfer && totalSend > 0 && GCCoreUtil.getEffectiveSide().isServer())
        {
            this.didTransfer = true;
            this.transferDelay = 2;
        }

        return totalSend;
    }

    private final SnapshotJournal<FluidStack> fluidJournal = new SnapshotJournal<>()
    {
        @Override
        protected FluidStack createSnapshot()
        {
            return buffer == null ? null : buffer.copy();
        }

        @Override
        protected void revertToSnapshot(FluidStack snapshot)
        {
            buffer = snapshot;
        }
    };

    public int insertFluid(FluidStack stack, TransactionContext transaction)
    {
        if (emitToBuffer(stack, false) <= 0)
        {
            return 0;
        }
        this.fluidJournal.updateSnapshots(transaction);
        return emitToBuffer(stack, true);
    }

    public int emitToBuffer(FluidStack toSend, boolean doTransfer)
    {
        if (toSend == null || toSend.isEmpty() || (buffer != null && !buffer.isEmpty() && !FluidStack.isSameFluidSameComponents(buffer, toSend)))
        {
            return 0;
        }

        int toUse = Math.clamp(getRequest(), 0, toSend.getAmount());

        if (doTransfer && toUse > 0)
        {
            if (buffer == null || buffer.isEmpty())
            {
                buffer = toSend.copy();
                buffer.setAmount(toUse);
            } else
            {
                // Add
                buffer.grow(toUse);
            }
        }

        return toUse;
    }

    public void tickEnd()
    {
        this.onUpdate();
    }

    public void addUpdate(ServerPlayer player, BlockPos position)
    {
        this.updateQueue.add(new DelayQueue(player, position));
    }

    private IPacket getAddTransmitterUpdate()
    {
        BlockPos pos = ((BlockEntity) this.pipes.iterator().next()).getBlockPos();
        return PacketFluidNetworkUpdate.getAddTransmitterUpdate(GCCoreUtil.getDimensionID(this.world), pos, this.firstUpdate, this.pipesAdded);
    }

    public void onUpdate()
    {
        if (this.world instanceof ServerLevel && !this.pipes.isEmpty())
        {
            Iterator<DelayQueue> iterator = this.updateQueue.iterator();

            while (iterator.hasNext())
            {
                DelayQueue queued = iterator.next();
                if (queued.player.isRemoved() || queued.player.level() != this.world)
                {
                    iterator.remove();
                }
                else if (queued.delay-- <= 0)
                {
                    int dimensionId = GCCoreUtil.getDimensionID(this.world);
                    if (this.world.getBlockEntity(queued.position) instanceof IBufferTransmitter<?> transmitter
                        && transmitter.hasNetwork() && transmitter.getNetwork() == this)
                    {
                        GalacticraftCore.packetPipeline.sendTo(PacketFluidNetworkUpdate.getAddTransmitterUpdate(
                                dimensionId, queued.position, true, this.pipes), queued.player);
                        GalacticraftCore.packetPipeline.sendTo(PacketFluidNetworkUpdate.getFluidUpdate(
                                dimensionId, queued.position, this.buffer, this.didTransfer), queued.player);
                    }
                    iterator.remove();
                }
            }

            if (this.updateDelay > 0)
            {
                this.updateDelay--;

                if (this.updateDelay == 0)
                {
                    BlockPos pos = ((BlockEntity) this.pipes.iterator().next()).getBlockPos();
                    GalacticraftCore.packetPipeline.sendToAllAround(this.getAddTransmitterUpdate(),
                        new TargetPoint(GCCoreUtil.getDimensionID(this.world), pos.getX(), pos.getY(), pos.getZ(), 30.0));
                    this.firstUpdate = false;
                    this.pipesAdded.clear();
                    this.needsUpdate = true;
                }
            }

            this.prevTransferAmount = 0;

            if (this.transferDelay == 0)
            {
                this.didTransfer = false;
            } else
            {
                this.transferDelay--;
            }

            int stored = buffer != null ? buffer.getAmount() : 0;

            if (stored != this.prevBufferAmount)
            {
                this.needsUpdate = true;
            }

            this.prevBufferAmount = stored;

            if (this.didTransfer != this.prevTransfer || this.needsUpdate)
            {
                BlockPos pos = ((BlockEntity) this.pipes.iterator().next()).getBlockPos();
                GalacticraftCore.packetPipeline.sendToAllAround(PacketFluidNetworkUpdate.getFluidUpdate(GCCoreUtil.getDimensionID(this.world), pos, this.buffer, this.didTransfer),
                    new TargetPoint(GCCoreUtil.getDimensionID(this.world), pos.getX(), pos.getY(), pos.getZ(), 20.0));
                this.needsUpdate = false;
            }

            this.prevTransfer = this.didTransfer;

            if (buffer != null)
            {
                this.prevTransferAmount = this.emitToAcceptors(buffer, true);
                if (buffer != null)
                {
                    buffer.shrink(this.prevTransferAmount);

                    if (buffer.getAmount() <= 0)
                    {
                        this.buffer = null;
                    }
                }
            }
        }
    }

    public void clientTick()
    {
        this.fluidScale = Math.max(this.fluidScale, this.getScale());

        if (this.didTransfer && this.fluidScale < 1.0F)
        {
            this.fluidScale = Math.max(this.getScale(), Math.min(1, fluidScale + 0.02F));
        } else if (!this.didTransfer && fluidScale > 0.0F)
        {
            this.fluidScale = this.getScale();

            if (this.fluidScale == 0.0F)
            {
                this.buffer = null;
            }
        }
    }

    public float getScale()
    {
        if (this.buffer == null || this.getCapacity() == 0)
        {
            return 0.0F;
        }

        return Math.min(1.0F, this.buffer.getAmount() / (float) this.getCapacity());
    }

    public List<Pair<BlockPos, Map<Direction, IFluidHandler>>> getAcceptors(FluidStack toSend)
    {
        List<Pair<BlockPos, Map<Direction, IFluidHandler>>> toReturn = new LinkedList<>();

        if (GCCoreUtil.getEffectiveSide() == LogicalSide.CLIENT)
        {
            return toReturn;
        }

        if (this.acceptors == null || this.acceptors.isEmpty())
        {
            this.refreshAcceptors();
        }

        List<BlockPos> acceptorsCopy = new ArrayList<>();
        acceptorsCopy.addAll(acceptors.keySet());

        for (BlockPos coords : acceptorsCopy)
        {
            EnumSet<Direction> sides = acceptorDirections.get(coords);
            if (sides == null || sides.isEmpty())
            {
                continue;
            }

            BlockEntity tile = this.world.getBlockEntity(coords);

            if (tile == null)
            {
                continue;
            }

            Map<Direction, IFluidHandler> handlers = Maps.newHashMap();

            IFluidHandler handler;
            Fluid fluidToSend = toSend.getFluid();
            for (Direction side : sides)
            {
                handler = FluidHandlerWrapper.find(tile, side);
                if (handler != null && handler.fill(new FluidStack(fluidToSend, 1), FluidAction.SIMULATE) > 0)
                {
                    handlers.put(side, handler);
                }
            }

            toReturn.add(Pair.of(coords, handlers));
        }

        return toReturn;
    }

    @Override
    public void refresh()
    {
        if (this.acceptors != null)
        {
            this.acceptors.clear();
        }

        try
        {
            Iterator<IBufferTransmitter<FluidStack>> it = this.pipes.iterator();

            while (it.hasNext())
            {
                ITransmitter transmitter = it.next();
                BlockEntity tileTransmitter = (BlockEntity) transmitter;

                if (transmitter == null)
                {
                    it.remove();
                    continue;
                }

                transmitter.onNetworkChanged();

                if (tileTransmitter.isRemoved() || tileTransmitter.getLevel() == null)
                {
                    it.remove();
                    continue;
                } else
                {
                    if (this.world == null)
                    {
                        this.world = tileTransmitter.getLevel();
                    }

                    transmitter.setNetwork(this);
                }
            }

            updateCapacity();
            clamp();
        } catch (Exception e)
        {
            GalacticraftCore.logger.error("Failed to refresh liquid pipe network.");
            e.printStackTrace();
        }
    }

    public void refreshAcceptors()
    {
        if (this.acceptors == null)
        {
            this.acceptors = Maps.newHashMap();
        } else
        {
            this.acceptors.clear();
        }

        try
        {
            Iterator<IBufferTransmitter<FluidStack>> it = this.pipes.iterator();

            while (it.hasNext())
            {
                IBufferTransmitter<FluidStack> transmitter = it.next();
                BlockEntity tile = (BlockEntity) transmitter;

                if (transmitter == null || tile.isRemoved() || tile.getLevel() == null)
                {
                    it.remove();
                    continue;
                }

                if (!transmitter.canTransmit())
                {
                    continue;
                }

                int i = 0;
                for (BlockEntity acceptor : transmitter.getAdjacentConnections())
                {
                    if (!(acceptor instanceof IBufferTransmitter) && acceptor != null)
                    {
                        Direction facing = Direction.from3DDataValue(i).getOpposite();
                        IFluidHandler handler = FluidHandlerWrapper.find(acceptor, facing);
                        if (handler != null)
                        {
                            BlockPos acceptorPos = tile.getBlockPos().relative(facing.getOpposite());
                            EnumSet<Direction> facingSet = this.acceptorDirections.get(acceptorPos);
                            if (facingSet != null)
                            {
                                facingSet.add(facing);
                            } else
                            {
                                facingSet = EnumSet.of(facing);
                            }
                            this.acceptors.put(acceptorPos, handler);
                            this.acceptorDirections.put(acceptorPos, facingSet);
                        }
                    }
                    i++;
                }
            }
        } catch (Exception e)
        {
            GalacticraftCore.logger.fatal("Failed to refresh liquid acceptors");
            e.printStackTrace();
        }
    }

    @Override
    public ImmutableSet<IBufferTransmitter<FluidStack>> getTransmitters()
    {
        return ImmutableSet.copyOf(this.pipes);
    }

    @Override
    public FluidNetwork merge(FluidNetwork network)
    {
        if (network != null && network != this)
        {
            FluidNetwork newNetwork = new FluidNetwork(Lists.newArrayList(this, network));
            newNetwork.refresh();
            return newNetwork;
        }

        return this;
    }

    @SuppressWarnings({"unchecked", "unlikely-arg-type"})
    @Override
    public void split(IBufferTransmitter<FluidStack> splitPoint)
    {
        if (splitPoint instanceof BlockEntity)
        {
            this.pipes.remove(splitPoint);

            /**
             * Loop through the connected blocks and attempt to see if there are
             * connections between the two points elsewhere.
             */
            BlockEntity[] connectedBlocks = splitPoint.getAdjacentConnections();

            for (BlockEntity connectedBlockA : connectedBlocks)
            {
                if (connectedBlockA instanceof INetworkConnection)
                {
                    for (final BlockEntity connectedBlockB : connectedBlocks)
                    {
                        if (connectedBlockA != connectedBlockB && connectedBlockB instanceof INetworkConnection)
                        {
                            Pathfinder finder = new PathfinderChecker(((BlockEntity) splitPoint).getLevel(), (INetworkConnection) connectedBlockB, NetworkType.FLUID, splitPoint);
                            finder.init(new BlockVec3(connectedBlockA));

                            if (finder.results.size() > 0)
                            {
                                /**
                                 * The connections A and B are still intact
                                 * elsewhere. Set all references of wire
                                 * connection into one network.
                                 */

                                for (BlockVec3 node : finder.closedSet)
                                {
                                    BlockEntity nodeTile = node.getTileEntity(((BlockEntity) splitPoint).getLevel());

                                    if (nodeTile instanceof INetworkProvider)
                                    {
                                        if (nodeTile != splitPoint)
                                        {
                                            ((INetworkProvider) nodeTile).setNetwork(this);
                                        }
                                    }
                                }
                            } else
                            {
                                /**
                                 * The connections A and B are not connected
                                 * anymore. Give both of them a new network.
                                 */
                                FluidNetwork newNetwork = new FluidNetwork();

                                for (BlockVec3 node : finder.closedSet)
                                {
                                    BlockEntity nodeTile = node.getTileEntity(((BlockEntity) splitPoint).getLevel());

                                    if (nodeTile instanceof IBufferTransmitter)
                                    {
                                        if (nodeTile != splitPoint)
                                        {
                                            newNetwork.pipes.add((IBufferTransmitter<FluidStack>) nodeTile);
                                            newNetwork.pipesAdded.add((IBufferTransmitter<FluidStack>) nodeTile);
                                            newNetwork.onTransmitterAdded((IBufferTransmitter<FluidStack>) nodeTile);
                                            this.pipes.remove(nodeTile);
                                        }
                                    }
                                }

                                newNetwork.refresh();
                                newNetwork.register();
                            }
                        }
                    }
                }
            }

            if (this.pipes.isEmpty())
            {
                this.unregister();
            } else
            {
                this.updateCapacity();
            }
        }
    }

    @Override
    public String toString()
    {
        return "FluidNetwork[" + this.hashCode() + "|Pipes:" + this.pipes.size() + "|Acceptors:" + (this.acceptors == null ? 0 : this.acceptors.size()) + "]";
    }

    public static class DelayQueue
    {

        public final ServerPlayer player;
        public final BlockPos position;
        public int delay = 5;

        public DelayQueue(ServerPlayer player, BlockPos position)
        {
            this.player = player;
            this.position = position.immutable();
        }

        @Override
        public int hashCode()
        {
            return this.player.hashCode();
        }

        @Override
        public boolean equals(Object obj)
        {
            return obj instanceof DelayQueue && ((DelayQueue) obj).player.equals(this.player);
        }
    }
}
