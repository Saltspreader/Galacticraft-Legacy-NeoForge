/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.energy.grid;

import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.api.transmission.grid.IElectricityNetwork;
import micdoodle8.mods.galacticraft.api.transmission.tile.IConductor;
import micdoodle8.mods.galacticraft.api.transmission.tile.IElectrical;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerServer;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import micdoodle8.mods.galacticraft.core.compat.transfer.energy.IEnergyStorage;

//import buildcraft.api.power.PowerHandler.Type;

/**
 * A universal network that works with multiple energy systems.
 *
 * @author radfast, micdoodle8, Calclavia, Aidancbrady
 */
public class EnergyNetwork implements IElectricityNetwork
{


    /*
     * Re-written by radfast for better performance Imagine a 30 producer, 80
     * acceptor network... Before: it would have called the inner loop in
     * produce() 2400 times each tick. Not good! After: the inner loop runs 80
     * times - part of it is in doTickStartCalc() at/near the tick start, and
     * part of it is in doProduce() at the end of the tick
     */
    public static int tickCount = 0;
    private int tickDone = -1;
    private float totalRequested = 0F;
    private float totalStorageExcess = 0F;
    private float totalEnergy = 0F;

    private record BufferedEnergy(float amount, int tier) { }

    private final SnapshotJournal<BufferedEnergy> energyJournal = new SnapshotJournal<>()
    {
        @Override
        protected BufferedEnergy createSnapshot()
        {
            return new BufferedEnergy(totalEnergy, producersTierGC);
        }

        @Override
        protected void revertToSnapshot(BufferedEnergy snapshot)
        {
            totalEnergy = snapshot.amount();
            producersTierGC = snapshot.tier();
        }
    };

    public int insertEnergy(int amount, float ratio, TransactionContext transaction)
    {
        if (amount <= 0 || !(ratio > 0F))
        {
            return 0;
        }
        float offered = amount * ratio;
        int accepted = Math.clamp((int) ((offered - produce(offered, false, 1)) / ratio), 0, amount);
        if (accepted > 0)
        {
            this.energyJournal.updateSnapshots(transaction);
            produce(accepted * ratio, true, 1);
        }
        return accepted;
    }

    private float totalSent = 0F;
    private boolean doneScheduled = false;
    private boolean spamstop = false;
    private boolean loopPrevention = false;
    public int networkTierGC = 1;
    private int producersTierGC = 1;

    /*
     * connectedAcceptors is all the acceptors connected to this network
     * connectedDirections is the directions of those connections (from the
     * point of view of the acceptor tile) Note: each position in those two
     * linked lists matches so, an acceptor connected on two sides will be in
     * connectedAcceptors twice
     */
    private List<Object> connectedAcceptors = new LinkedList<>();
    private List<Direction> connectedDirections = new LinkedList<>();

    /*
     * availableAcceptors is the acceptors which can receive energy (this tick)
     * availableconnectedDirections is a map of those acceptors and the
     * directions they will receive from (from the point of view of the acceptor
     * tile) Note: each acceptor will only be included once in these collections
     * (there is no point trying to put power into a machine twice from two
     * different sides)
     */
    private Set<Object> availableAcceptors = new HashSet<>();
    private Map<Object, Direction> availableconnectedDirections = new HashMap<>();

    private Map<Object, Float> energyRequests = new HashMap<>();
    private List<BlockEntity> ignoreAcceptors = new LinkedList<>();

    private final Set<IConductor> conductors = new HashSet<>();

    // This is an energy per tick which exceeds what any normal machine will
    // request, so the requester must be an energy storage - for example, a
    // battery or an energy cube
    private final static float ENERGY_STORAGE_LEVEL = 200F;

    @Override
    public Set<IConductor> getTransmitters()
    {
        return this.conductors;
    }

    /**
     * Get the total energy request in this network
     *
     * @param ignoreTiles Tiles to ignore in the request calculations (NOTE:
     *        only used in initial (internal) check.
     * @return Amount of energy requested in this network
     */
    @Override
    public float getRequest(BlockEntity... ignoreTiles)
    {
        if (EnergyNetwork.tickCount != this.tickDone)
        {
            // Start the new tick - initialise everything
            this.ignoreAcceptors.clear();
            this.ignoreAcceptors.addAll(Arrays.asList(ignoreTiles));
            this.doTickStartCalc();
        }
        return this.totalRequested - this.totalEnergy - this.totalSent;
    }

    /**
     * Produce energy into the network
     *
     * @param energy Amount of energy to send into the network
     * @param doReceive Whether to put energy into the network (true) or just
     *        simulate (false)
     * @param ignoreTiles TileEntities to ignore for energy transfers.
     * @return Amount of energy REMAINING from the passed energy parameter
     */
    @Override
    public float produce(float energy, boolean doReceive, int producerTier, BlockEntity... ignoreTiles)
    {
        if (this.loopPrevention)
        {
            return energy;
        }

        if (energy > 0F)
        {
            if (EnergyNetwork.tickCount != this.tickDone)
            {
                this.tickDone = EnergyNetwork.tickCount;
                // Start the new tick - initialise everything
                this.ignoreAcceptors.clear();
                this.ignoreAcceptors.addAll(Arrays.asList(ignoreTiles));
                this.producersTierGC = 1;
                this.doTickStartCalc();
            } else
            {
                this.ignoreAcceptors.addAll(Arrays.asList(ignoreTiles));
            }

            if (!this.doneScheduled && this.totalRequested > 0.0F)
            {
                TickHandlerServer.scheduleNetworkTick(this);
                this.doneScheduled = true;
            }

            // On a regular mid-tick produce(), just figure out how much is
            // totalEnergy this tick and return the used amount
            // This will return 0 if totalRequested is 0 - for example a network
            // with no acceptors
            float totalEnergyLast = this.totalEnergy;

            // Add the energy for distribution by this grid later this tick
            // Note: totalEnergy cannot exceed totalRequested
            if (doReceive)
            {
                this.totalEnergy += Math.min(energy, this.totalRequested - totalEnergyLast);
                // The field producersTierGC will be the *highest* of any
                // producers putting energy into the network this tick
                if (producerTier > this.producersTierGC)
                {
                    this.producersTierGC = producerTier;
                }
            }

            if (this.totalRequested >= totalEnergyLast + energy)
            {
                return 0F; // All the electricity will be used
            }
            if (totalEnergyLast >= this.totalRequested)
            {
                return energy; // None of the electricity will be used
            }
            return totalEnergyLast + energy - this.totalRequested; // Some of
            // the
            // electricity
            // will be
            // used
        }
        return energy;
    }

    /**
     * Called on server tick end, from the Galacticraft Core tick handler.
     */
    public void tickEnd()
    {
        this.doneScheduled = false;
        this.loopPrevention = true;

        // Finish the last tick if there was some to send and something to
        // receive it
        if (this.totalEnergy > 0F)
        {
            // Call doTickStartCalc a second time in case anything has updated
            // meanwhile
            this.doTickStartCalc();

            if (this.totalRequested > 0F)
            {
                this.totalSent = this.doProduce();
                if (this.totalSent < this.totalEnergy)
                {
                    // Any spare energy left is retained for the next tick
                    this.totalEnergy -= this.totalSent;
                } else
                {
                    this.totalEnergy = 0F;
                }
            } else
            {
                this.totalEnergy = 0F;
            }
        } else
        {
            this.totalEnergy = 0F;
        }

        this.loopPrevention = false;
    }

    /**
     * Refreshes all tiles in network, and updates requested energy
     */
    private void doTickStartCalc()
    {
        this.tickDone = EnergyNetwork.tickCount;
        this.totalSent = 0F;
        this.refreshAcceptors();

        if (this.conductors.size() == 0)
        {
            return;
        }

        this.loopPrevention = true;

        this.availableAcceptors.clear();
        this.availableconnectedDirections.clear();
        this.energyRequests.clear();
        this.totalRequested = 0.0F;
        this.totalStorageExcess = 0F;

        if (!this.connectedAcceptors.isEmpty())
        {
            float e;
            final Iterator<Direction> acceptorDirection = this.connectedDirections.iterator();
            for (Object acceptor : this.connectedAcceptors)
            {
                // This tries all sides of the acceptor which are connected (see
                // refreshAcceptors())
                Direction sideFrom = acceptorDirection.next();

                // But the grid will only put energy into the acceptor from one
                // side - once it's in availableAcceptors
                if (!this.ignoreAcceptors.contains(acceptor) && !this.availableAcceptors.contains(acceptor))
                {
                    e = 0.0F;

                    if (acceptor instanceof IElectrical)
                    {
                        e = ((IElectrical) acceptor).getRequest(sideFrom);
                    }
                    else if (acceptor instanceof IEnergyStorage storage)
                    {
                        e = EnergyUtil.getForgeEnergyDemand(storage);
                    }

                    if (e > 0.0F)
                    {
                        this.availableAcceptors.add(acceptor);
                        this.availableconnectedDirections.put(acceptor, sideFrom);
                        this.energyRequests.put(acceptor, e);
                        this.totalRequested += e;
                        if (e > EnergyNetwork.ENERGY_STORAGE_LEVEL)
                        {
                            this.totalStorageExcess += e - EnergyNetwork.ENERGY_STORAGE_LEVEL;
                        }
                    }
                }
            }
        }

        this.loopPrevention = false;
    }

    /**
     * Complete the energy transfer. Called internally on server tick end.
     *
     * @return Amount of energy SENT to all acceptors
     */
    private float doProduce()
    {
        float sent = 0.0F;

        if (!this.availableAcceptors.isEmpty())
        {
            float energyNeeded = this.totalRequested;
            float energyAvailable = this.totalEnergy;
            float reducor = 1.0F;
            float energyStorageReducor = 1.0F;

            if (energyNeeded > energyAvailable)
            {
                // If not enough energy, try reducing what goes into energy
                // storage (if any)
                energyNeeded -= this.totalStorageExcess;
                // If there's still not enough, put the minimum into energy
                // storage (if any) and, anyhow, reduce everything
                // proportionately
                if (energyNeeded > energyAvailable)
                {
                    energyStorageReducor = 0F;
                    reducor = energyAvailable / energyNeeded;
                } else
                {
                    // Energyavailable exceeds the total needed but only if
                    // storage does not fill all in one go - this is a common
                    // situation
                    energyStorageReducor = (energyAvailable - energyNeeded) / this.totalStorageExcess;
                }
            }

            float currentSending;
            float sentToAcceptor;
            int tierProduced = Math.min(this.producersTierGC, this.networkTierGC);

            Object debugTE = null;
            try
            {
                for (Object tileEntity : this.availableAcceptors)
                {
                    debugTE = tileEntity;
                    // Exit the loop if there is no energy left at all (should
                    // normally not happen, should be some even for the last
                    // acceptor)
                    if (sent >= energyAvailable)
                    {
                        break;
                    }

                    // The base case is to give each acceptor what it is
                    // requesting
                    currentSending = this.energyRequests.get(tileEntity);

                    // If it's an energy store, we may need to damp it down if
                    // energyStorageReducor is less than 1
                    if (currentSending > EnergyNetwork.ENERGY_STORAGE_LEVEL)
                    {
                        currentSending = EnergyNetwork.ENERGY_STORAGE_LEVEL + (currentSending - EnergyNetwork.ENERGY_STORAGE_LEVEL) * energyStorageReducor;
                    }

                    // Reduce everything proportionately if there is not enough
                    // energy for all needs
                    currentSending *= reducor;

                    if (currentSending > energyAvailable - sent)
                    {
                        currentSending = energyAvailable - sent;
                    }

                    Direction sideFrom = this.availableconnectedDirections.get(tileEntity);

                    if (tileEntity instanceof IElectrical)
                    {
                        sentToAcceptor = ((IElectrical) tileEntity).receiveElectricity(sideFrom, currentSending, tierProduced, true);
                    }
                    else if (tileEntity instanceof IEnergyStorage storage)
                    {
                        sentToAcceptor = EnergyUtil.transferForgeEnergy(storage, currentSending, false);
                    }
                    else
                    {
                        sentToAcceptor = 0F;
                    }

                    if (sentToAcceptor > currentSending * 1.002F && sentToAcceptor > 0.01F)
                    {
                        if (!this.spamstop)
                        {
                            GalacticraftCore.logger.info("Energy network: acceptor took too much energy, offered " + currentSending + ", took " + sentToAcceptor + ". " + tileEntity.toString());
                            this.spamstop = true;
                        }
                        sentToAcceptor = currentSending;
                    }

                    sent += sentToAcceptor;
                }
            } catch (Exception e)
            {
                GalacticraftCore.logger.error("DEBUG Energy network loop issue, please report this");
                if (debugTE instanceof BlockEntity)
                {
                    GalacticraftCore.logger.error("Problem was likely caused by tile in dim " + GCCoreUtil.getDimensionID(((BlockEntity) debugTE).getLevel()) + " at " + ((BlockEntity) debugTE).getBlockPos() + " Type:"
                        + debugTE.getClass().getSimpleName());
                }
            }
        }

        if (EnergyNetwork.tickCount % 200 == 0)
        {
            this.spamstop = false;
        }

        float returnvalue = sent;
        if (returnvalue > this.totalEnergy)
        {
            returnvalue = this.totalEnergy;
        }
        if (returnvalue < 0F)
        {
            returnvalue = 0F;
        }
        return returnvalue;
    }

    /**
     * Refresh validity of each conductor in the network
     */
    public void refreshWithChecks()
    {
        int tierfound = Integer.MAX_VALUE;
        Iterator<IConductor> it = this.conductors.iterator();
        while (it.hasNext())
        {
            IConductor conductor = it.next();

            if (conductor == null)
            {
                it.remove();
                continue;
            }

            BlockEntity tile = (BlockEntity) conductor;
            Level world = tile.getLevel();
            // Remove any conductors in unloaded chunks
            if (tile.isRemoved() || world == null || !world.hasChunkAt(tile.getBlockPos()))
            {
                it.remove();
                continue;
            }

            if (conductor != world.getBlockEntity(tile.getBlockPos()))
            {
                it.remove();
                continue;
            }

            if (conductor.getTierGC() < tierfound)
            {
                tierfound = conductor.getTierGC();
            }

            if (conductor.getNetwork() != this)
            {
                conductor.setNetwork(this);
                conductor.onNetworkChanged();
            }
        }

        // This will set the network tier to 2 if all the conductors are tier 2
        if (tierfound == Integer.MAX_VALUE)
        {
            tierfound = 1;
        }
        this.networkTierGC = tierfound;
    }

    @Override
    public void refresh()
    {
        int tierfound = Integer.MAX_VALUE;
        Iterator<IConductor> it = this.conductors.iterator();
        while (it.hasNext())
        {
            IConductor conductor = it.next();

            if (conductor == null)
            {
                it.remove();
                continue;
            }

            BlockEntity tile = (BlockEntity) conductor;
            Level world = tile.getLevel();
            // Remove any conductors in unloaded chunks
            if (tile.isRemoved() || world == null)
            {
                it.remove();
                continue;
            }

            if (conductor.getTierGC() < tierfound)
            {
                tierfound = conductor.getTierGC();
            }

            if (conductor.getNetwork() != this)
            {
                conductor.setNetwork(this);
                conductor.onNetworkChanged();
            }
        }

        // This will set the network tier to 2 if all the conductors are tier 2,
        // etc
        if (tierfound == Integer.MAX_VALUE)
        {
            tierfound = 1;
        }
        this.networkTierGC = tierfound;
    }

    /**
     * Refresh all energy acceptors in the network
     */
    private void refreshAcceptors()
    {
        this.connectedAcceptors.clear();
        this.connectedDirections.clear();

        this.refreshWithChecks();

        try
        {
            LinkedList<IConductor> conductorsCopy = new LinkedList<>();
            conductorsCopy.addAll(this.conductors);
            // This prevents concurrent modifications if something in the loop
            // causes chunk loading
            // (Chunk loading can change the network if new conductors are
            // found)
            for (IConductor conductor : conductorsCopy)
            {
                EnergyUtil.setAdjacentPowerConnections((BlockEntity) conductor, this.connectedAcceptors, this.connectedDirections);
            }
        } catch (Exception e)
        {
            GalacticraftCore.logger.error("GC Aluminium Wire: Error when testing whether another mod's tileEntity can accept energy.");
            e.printStackTrace();
        }
    }

    /**
     * Combine this network with another electricitynetwork
     *
     * @param network Network to merge with
     * @return The final, joined network
     */
    @Override
    public IElectricityNetwork merge(IElectricityNetwork network)
    {
        if (network != null && network != this)
        {
            Set<IConductor> thisNetwork = this.conductors;
            Set<IConductor> thatNetwork = network.getTransmitters();
            if (thisNetwork.size() < thatNetwork.size())
            {
                thatNetwork.addAll(thisNetwork);
                network.refresh();
                this.destroy();
                return network;
            }
            thisNetwork.addAll(thatNetwork);
            this.refresh();
            if (network instanceof EnergyNetwork)
            {
                ((EnergyNetwork) network).destroy();
            }
        }

        return this;
    }

    private void destroy()
    {
        this.conductors.clear();
        this.connectedAcceptors.clear();
        this.availableAcceptors.clear();
        this.totalEnergy = 0F;
        this.totalRequested = 0F;
        TickHandlerServer.removeNetworkTick(this);
    }

    @SuppressWarnings("unlikely-arg-type")
    @Override
    public void split(IConductor splitPoint)
    {
        if (splitPoint instanceof BlockEntity)
        {
            this.getTransmitters().remove(splitPoint);
            splitPoint.setNetwork(null);

            // If the size of the residual network is 1, it should simply be
            // preserved
            if (this.getTransmitters().size() > 1)
            {
                Level world = ((BlockEntity) splitPoint).getLevel();

                if (this.getTransmitters().size() > 0)
                {
                    BlockEntity[] nextToSplit = new BlockEntity[6];
                    boolean[] toDo =
                    {true, true, true, true, true, true};
                    BlockVec3 pos = new BlockVec3((BlockEntity) splitPoint);

                    for (int j = 0; j < 6; j++)
                    {
                        Direction direction = Direction.from3DDataValue(j);
                        BlockEntity tileEntity = pos.getTileEntityOnSide(world, direction);
                        if (tileEntity instanceof IConductor conductor && conductor.canConnect(direction.getOpposite(), NetworkType.POWER))
                        {
                            nextToSplit[j] = tileEntity;
                        } else
                        {
                            toDo[j] = false;
                        }
                    }

                    for (int i1 = 0; i1 < 6; i1++)
                    {
                        if (toDo[i1])
                        {
                            BlockEntity connectedBlockA = nextToSplit[i1];
                            NetworkFinder finder = new NetworkFinder(world, new BlockVec3(connectedBlockA), pos);
                            List<IConductor> partNetwork = finder.exploreNetwork();

                            // Mark any others still to do in the nextToSplit
                            // array which are connected to this, as dealt with
                            for (int i2 = i1 + 1; i2 < 6; i2++)
                            {
                                BlockEntity connectedBlockB = nextToSplit[i2];

                                if (toDo[i2])
                                {
                                    if (partNetwork.contains(connectedBlockB))
                                    {
                                        toDo[i2] = false;
                                    }
                                }
                            }

                            // Now make the new network from partNetwork
                            EnergyNetwork newNetwork = new EnergyNetwork();
                            newNetwork.getTransmitters().addAll(partNetwork);
                            newNetwork.refreshWithChecks();
                        }
                    }

                    this.destroy();
                }
            }
            // Splitting a 1-block network leaves nothing
            else if (this.getTransmitters().size() == 0)
            {
                this.destroy();
            }
        }
    }

    @Override
    public String toString()
    {
        return "EnergyNetwork[" + this.hashCode() + "|Wires:" + this.getTransmitters().size() + "|Acceptors:" + this.connectedAcceptors.size() + "]";
    }
}
