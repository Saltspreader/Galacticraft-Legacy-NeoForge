/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.api.transmission.grid.IGridNetwork;
import micdoodle8.mods.galacticraft.api.transmission.tile.INetworkProvider;
import micdoodle8.mods.galacticraft.api.transmission.tile.ITransmitter;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.core.tile.TileEntityAdvanced;
import micdoodle8.mods.galacticraft.planets.venus.tick.VenusTickHandlerServer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;

public abstract class TileEntitySolarTransmitter extends TileEntityAdvanced implements ITransmitter
{

    private IGridNetwork network;
    public BlockEntity[] adjacentConnections = null;
    private boolean validated;

    protected TileEntitySolarTransmitter(BlockEntityType<?> type, BlockPos pos, BlockState state, String tileName)
    {
        super(type, pos, state, tileName);
    }

    @Override
    public void clearRemoved()
    {
        this.validated = false;
        super.clearRemoved();
    }

    @Override
    public void setRemoved()
    {
        super.setRemoved();
        if (this.network != null)
        {
            this.network.split(this);
        }
    }

    @Override
    public void onChunkUnloaded()
    {
        this.setRemoved();
        super.onChunkUnloaded();
    }

    @Override
    public IGridNetwork getNetwork()
    {
        if (this.network == null)
        {
            this.resetNetwork();
        }

        return this.network;
    }

    @Override
    public boolean hasNetwork()
    {
        return this.network != null;
    }

    @Override
    public void onNetworkChanged()
    {
        BlockUtil.refreshBlockRender(this.getLevel(), this.getBlockPos());
    }

    @Override
    public void update()
    {
        if (!this.getLevel().isClientSide())
        {
            if (!this.validated)
            {
                VenusTickHandlerServer.solarTransmitterUpdates.add(this);
                this.validated = true;
            }
        }

        super.update();
    }

    protected void resetNetwork()
    {
        SolarModuleNetwork network = new SolarModuleNetwork();
        this.setNetwork(network);
        network.addTransmitter(this);
        network.register();
    }

    @Override
    public void setNetwork(IGridNetwork network)
    {
        if (this.network == network)
        {
            return;
        }

        if (this.getLevel().isClientSide() && this.network != null)
        {
            SolarModuleNetwork solarNetwork = (SolarModuleNetwork) this.network;
            solarNetwork.removeTransmitter(this);

            if (solarNetwork.getTransmitters().isEmpty())
            {
                solarNetwork.unregister();
            }
        }

        this.network = network;

        if (this.getLevel().isClientSide() && this.network != null)
        {
            ((SolarModuleNetwork) this.network).getTransmitters().add(this);
        }
    }

    @Override
    public void refresh()
    {
        if (!this.getLevel().isClientSide())
        {
            this.adjacentConnections = null;

            BlockVec3 thisVec = new BlockVec3(this);
            for (Direction side : Direction.values())
            {
                BlockEntity tileEntity = thisVec.getTileEntityOnSide(this.getLevel(), side);

                if (tileEntity != null)
                {
                    if (tileEntity.getClass() == this.getClass() && tileEntity instanceof INetworkProvider && ((INetworkProvider) tileEntity).hasNetwork())
                    {
                        if (!(tileEntity instanceof ITransmitter) || (((ITransmitter) tileEntity).canConnect(side.getOpposite(), ((ITransmitter) tileEntity).getNetworkType())))
                        {
                            if (!this.hasNetwork())
                            {
                                this.setNetwork(((INetworkProvider) tileEntity).getNetwork());
                                ((SolarModuleNetwork) this.getNetwork()).addTransmitter(this);
                            } else if (this.hasNetwork() && !this.getNetwork().equals(((INetworkProvider) tileEntity).getNetwork()))
                            {
                                this.setNetwork((IGridNetwork) this.getNetwork().merge(((INetworkProvider) tileEntity).getNetwork()));
                            }
                        }
                    }
                }
            }

            this.getNetwork().refresh();
        }
    }

    @Override
    public BlockEntity[] getAdjacentConnections()
    {
        /**
         * Cache the adjacentConnections.
         */
        if (this.adjacentConnections == null)
        {
            this.adjacentConnections = new BlockEntity[Direction.values().length];

            BlockVec3 thisVec = new BlockVec3(this);
            for (Direction direction : Direction.values())
            {
                BlockEntity tileEntity = thisVec.getTileEntityOnSide(this.getLevel(), direction);

                if (tileEntity instanceof TileEntitySolarArrayModule)
                {
                    if (this.getLevel().isClientSide() || ((TileEntitySolarArrayModule) tileEntity).canConnect(direction.getOpposite(), NetworkType.SOLAR_MODULE))
                    {
                        this.adjacentConnections[direction.ordinal()] = tileEntity;
                    }
                }
            }
        }

        return this.adjacentConnections;
    }

    @Override
    public boolean canConnect(Direction direction, NetworkType type)
    {
        return type == NetworkType.SOLAR_MODULE;
    }

    @Override
    public NetworkType getNetworkType()
    {
        return NetworkType.SOLAR_MODULE;
    }

    @Override
    public double getPacketRange()
    {
        return 0;
    }

    @Override
    public int getPacketCooldown()
    {
        return 0;
    }

    @Override
    public boolean isNetworkedTile()
    {
        return false;
    }
}
