/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.energy.tile;

import java.util.EnumMap;
import java.util.List;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.api.transmission.grid.IElectricityNetwork;
import micdoodle8.mods.galacticraft.core.energy.EnergyConfigHandler;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;

public abstract class TileBaseUniversalConductor extends TileBaseConductor
{
    private final EnumMap<Direction, LazyOptional<IEnergyStorage>> energyPorts = new EnumMap<>(Direction.class);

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

    @Override
    public void invalidateCaps()
    {
        super.invalidateCaps();
        this.invalidateEnergyPorts();
    }

    protected void invalidateEnergyPorts()
    {
        var ports = List.copyOf(this.energyPorts.values());
        this.energyPorts.clear();
        ports.forEach(LazyOptional::invalidate);
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side)
    {
        if (capability == ForgeCapabilities.ENERGY)
        {
            if (side == null || this.isRemoved() || !this.canConnect(side, NetworkType.POWER))
            {
                return LazyOptional.empty();
            }
            return this.energyPorts.computeIfAbsent(side, direction ->
                LazyOptional.of(() -> new EnergyPort(direction))).cast();
        }
        return super.getCapability(capability, side);
    }

    private class EnergyPort implements IEnergyStorage
    {
        private final Direction side;

        private EnergyPort(Direction side)
        {
            this.side = side;
        }

        @Override
        public int receiveEnergy(int maxReceive, boolean simulate)
        {
            if (maxReceive <= 0 || !this.canReceive() || getLevel().isClientSide())
            {
                return 0;
            }

            IElectricityNetwork network = getNetwork();
            float ratio = EnergyConfigHandler.RF_RATIO;
            float offered = maxReceive * ratio;
            float remainder = network.produce(offered, false, 1);
            int received = Mth.floor((offered - remainder) / ratio);
            if (!simulate && received > 0)
            {
                network.produce(received * ratio, true, 1);
            }
            return received;
        }

        @Override
        public boolean canReceive()
        {
            return !isRemoved() && getLevel() != null && !EnergyConfigHandler.disableFEInput &&
                canConnect(this.side, NetworkType.POWER);
        }

        @Override
        public int getEnergyStored()
        {
            return 0;
        }

        @Override
        public int getMaxEnergyStored()
        {
            return this.canReceive() && !getLevel().isClientSide()
                ? Mth.floor(getNetwork().getRequest(TileBaseUniversalConductor.this) / EnergyConfigHandler.RF_RATIO)
                : 0;
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate)
        {
            return 0;
        }

        @Override
        public boolean canExtract()
        {
            return false;
        }
    }
}
