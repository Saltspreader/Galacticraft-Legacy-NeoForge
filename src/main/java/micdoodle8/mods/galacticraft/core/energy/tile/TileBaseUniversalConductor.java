/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.energy.tile;

import micdoodle8.mods.galacticraft.core.energy.grid.EnergyNetwork;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.EnumMap;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.core.energy.EnergyConfigHandler;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class TileBaseUniversalConductor extends TileBaseConductor
{
    private final EnumMap<Direction, EnergyHandler> energyPorts = new EnumMap<>(Direction.class);

    protected TileBaseUniversalConductor(BlockEntityType<?> type, BlockPos pos, BlockState state)
    {
        super(type, pos, state);
    }

    @Override
    public void onNetworkChanged()
    {
    }

    @Override
    public BlockEntity[] getAdjacentConnections()
    {
        return EnergyUtil.getAdjacentPowerConnections(this);
    }

    protected void invalidateEnergyPorts()
    {
        if (this.getLevel() != null)
        {
            this.getLevel().invalidateCapabilities(this.getBlockPos());
        }
    }

    public EnergyHandler getEnergyHandler(Direction side)
    {
        if (side == null || this.isRemoved() || !this.canConnect(side, NetworkType.POWER))
        {
            return null;
        }
        return this.energyPorts.computeIfAbsent(side, EnergyPort::new);
    }

    private class EnergyPort implements EnergyHandler
    {
        private final Direction side;

        private EnergyPort(Direction side)
        {
            this.side = side;
        }

        @Override
        public int insert(int amount, TransactionContext transaction)
        {
            if (isRemoved() || getLevel() == null || getLevel().isClientSide() || EnergyConfigHandler.disableFEInput
                    || !canConnect(this.side, NetworkType.POWER))
            {
                return 0;
            }
            return getNetwork() instanceof EnergyNetwork network
                    ? network.insertEnergy(amount, EnergyConfigHandler.RF_RATIO, transaction) : 0;
        }

        @Override
        public int extract(int amount, TransactionContext transaction)
        {
            return 0;
        }

        @Override
        public long getAmountAsLong()
        {
            return 0;
        }

        @Override
        public long getCapacityAsLong()
        {
            return !isRemoved() && canConnect(this.side, NetworkType.POWER) && !EnergyConfigHandler.disableFEInput
                    ? Integer.MAX_VALUE : 0;
        }
    }
}
