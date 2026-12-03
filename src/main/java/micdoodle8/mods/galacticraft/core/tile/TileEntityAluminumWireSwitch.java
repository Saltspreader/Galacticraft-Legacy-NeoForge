/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.blocks.BlockAluminumWire;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;

import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.api.transmission.grid.IElectricityNetwork;
import micdoodle8.mods.galacticraft.api.transmission.grid.IGridNetwork;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import micdoodle8.mods.galacticraft.api.transmission.tile.INetworkProvider;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.core.energy.grid.EnergyNetwork;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseConductor;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseUniversalConductor;
import micdoodle8.mods.galacticraft.core.util.RedstoneUtil;


public class TileEntityAluminumWireSwitch extends TileBaseUniversalConductor
{

    public int tier;
    private boolean disableConnections;

    public TileEntityAluminumWireSwitch(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.SWITCHABLE_ALUMINUM_WIRE.get(), pos, state);
        this.tier = state.hasProperty(BlockAluminumWire.WIRE_TYPE)
            ? 1 + state.getValue(BlockAluminumWire.WIRE_TYPE).getMeta() % 2
            : 1;
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);
        this.tier = nbt.getIntOr("tier", this.tier);
        // For legacy worlds (e.g. converted from 1.6.4)
        if (this.tier == 0)
        {
            this.tier = 1;
        }
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        nbt.putInt("tier", this.tier);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries)
    {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public int getTierGC()
    {
        return this.tier;
    }

    @Override
    public void refresh()
    {
        if (this.getLevel() == null)
        {
            return;
        }

        boolean newDisableConnections = this.disableConnections();
        if (newDisableConnections != this.disableConnections)
        {
            this.invalidateEnergyPorts();
        }
        if (newDisableConnections && !this.disableConnections)
        {
            this.disableConnections = newDisableConnections;
            if (!this.getLevel().isClientSide())
            {
                this.disConnect();
            }
        } else if (!newDisableConnections && this.disableConnections)
        {
            this.disableConnections = newDisableConnections;
            if (!this.getLevel().isClientSide())
            {
                this.setNetwork(null); // Force a full network refresh of this
                                       // and conductors either side
            }
        }

        if (!this.getLevel().isClientSide())
        {
            this.adjacentConnections = null;
            if (!this.disableConnections)
            {
                this.getNetwork().refresh();

                BlockVec3 thisVec = new BlockVec3(this);
                for (Direction side : Direction.values())
                {
                    if (this.canConnect(side, NetworkType.POWER))
                    {
                        BlockEntity tileEntity = thisVec.getTileEntityOnSide(this.getLevel(), side);

                        if (tileEntity instanceof TileBaseConductor && ((TileBaseConductor) tileEntity).canConnect(side.getOpposite(), NetworkType.POWER))
                        {
                            IGridNetwork otherNet = ((INetworkProvider) tileEntity).getNetwork();
                            if (!this.getNetwork().equals(otherNet))
                            {
                                if (!otherNet.getTransmitters().isEmpty())
                                {
                                    otherNet.merge(this.getNetwork());
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void disConnect()
    {
        EnergyNetwork net = (EnergyNetwork) this.getNetwork();
        if (net != null)
        {
            net.split(this);
        }
    }

    private boolean disableConnections()
    {
        return this.getLevel() != null && RedstoneUtil.isBlockReceivingRedstone(this.getLevel(), this.getBlockPos());
    }

    @Override
    public boolean canConnect(Direction direction, NetworkType type)
    {
        return type == NetworkType.POWER && !this.disableConnections();
    }

    @Override
    public IElectricityNetwork getNetwork()
    {
        if (this.network == null)
        {
            EnergyNetwork network = new EnergyNetwork();
            if (!this.disableConnections)
                network.getTransmitters().add(this);
            this.setNetwork(network);
        }

        return (IElectricityNetwork) this.network;
    }

    @Override
    public BlockEntity[] getAdjacentConnections()
    {
        return this.disableConnections() ? new BlockEntity[Direction.values().length]
            : EnergyUtil.getAdjacentPowerConnections(this);
    }
}
