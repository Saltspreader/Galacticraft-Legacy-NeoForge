/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.energy.tile;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import micdoodle8.mods.galacticraft.api.item.ElectricItemHelper;
import micdoodle8.mods.galacticraft.api.item.IItemElectric;
import micdoodle8.mods.galacticraft.core.energy.EnergyConfigHandler;
import micdoodle8.mods.galacticraft.core.tile.ReceiverMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;

public abstract class TileBaseUniversalElectrical extends EnergyStorageTile
{
    private final EnumMap<Direction, LazyOptional<IEnergyStorage>> energyPorts = new EnumMap<>(Direction.class);

    protected TileBaseUniversalElectrical(BlockEntityType<?> type, BlockPos pos, BlockState state, String tileName)
    {
        super(type, pos, state, tileName);
    }

    @Override
    public double getPacketRange()
    {
        return 12.0D;
    }

    @Override
    public int getPacketCooldown()
    {
        return 3;
    }

    @Override
    public boolean isNetworkedTile()
    {
        return true;
    }

    public EnumSet<Direction> getElectricalInputDirections()
    {
        return EnumSet.allOf(Direction.class);
    }

    public EnumSet<Direction> getElectricalOutputDirections()
    {
        return EnumSet.noneOf(Direction.class);
    }

    @Override
    public float getRequest(Direction direction)
    {
        if (this.getElectricalInputDirections().contains(direction) || direction == null)
        {
            return super.getRequest(direction);
        }

        return 0F;
    }

    @Override
    public float receiveElectricity(Direction from, float receive, int tier, boolean doReceive)
    {
        if (this.getElectricalInputDirections().contains(from) || from == null)
        {
            return super.receiveElectricity(from, receive, tier, doReceive);
        }

        return 0F;
    }

    public void discharge(ItemStack stack)
    {
        if (stack == null || stack.isEmpty())
        {
            return;
        }

        float request = this.getRequest(null);
        if (stack.getItem() instanceof IItemElectric item)
        {
            this.storage.receiveEnergyGC(ElectricItemHelper.dischargeItem(stack, request));
            this.poweredByTierGC = item.getTierGC(stack);
        }
        else if (!EnergyConfigHandler.disableFEInput)
        {
            float ratio = EnergyConfigHandler.RF_RATIO;
            int limit = Mth.floor(request / ratio);
            stack.getCapability(ForgeCapabilities.ENERGY).ifPresent(battery ->
                this.receiveElectricity(null, battery.extractEnergy(limit, false) * ratio, 1, true));
        }
    }

    public boolean canOutputEnergy(Direction side)
    {
        return this.getElectricalOutputDirections().contains(side);
    }

    @Override
    public ReceiverMode getModeFromDirection(Direction direction)
    {
        if (this.getElectricalInputDirections().contains(direction))
        {
            return ReceiverMode.RECEIVE;
        } else if (this.getElectricalOutputDirections().contains(direction))
        {
            return ReceiverMode.EXTRACT;
        }

        return null;
    }

    public void updateFacing()
    {
        this.invalidateEnergyPorts();
    }

    private void invalidateEnergyPorts()
    {
        var ports = List.copyOf(this.energyPorts.values());
        this.energyPorts.clear();
        ports.forEach(LazyOptional::invalidate);
    }

    @Override
    public void invalidateCaps()
    {
        super.invalidateCaps();
        this.invalidateEnergyPorts();
    }

    public boolean hasCapability(Capability<?> capability, Direction side)
    {
        return this.getCapability(capability, side).isPresent();
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side)
    {
        if (capability == ForgeCapabilities.ENERGY)
        {
            if (this.isRemoved() || side == null ||
                (!this.getElectricalInputDirections().contains(side) && !this.canOutputEnergy(side)))
            {
                return LazyOptional.empty();
            }
            return this.energyPorts.computeIfAbsent(side, direction ->
                LazyOptional.of(() -> new EnergyPort(direction))).cast();
        }
        return super.getCapability(capability, side);
    }

    public int extractEnergy(Direction side, int maxExtract, boolean simulate)
    {
        if (maxExtract <= 0 || this.isRemoved() || EnergyConfigHandler.disableFEOutput || !this.canOutputEnergy(side))
        {
            return 0;
        }

        float ratio = EnergyConfigHandler.TO_RF_RATIO;
        int extracted = Mth.floor(this.extractEnergyGC(null, maxExtract / ratio, true) * ratio);
        if (!simulate && extracted > 0)
        {
            float used = this.extractEnergyGC(null, extracted / ratio, false);
            this.storage.maxExtractRemaining = Math.max(0, this.storage.maxExtractRemaining - used);
        }
        return extracted;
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
            if (maxReceive <= 0 || !this.canReceive())
            {
                return 0;
            }

            float ratio = EnergyConfigHandler.RF_RATIO;
            int received = Mth.floor(receiveElectricity(this.side, maxReceive * ratio, 1, false) / ratio);
            if (!simulate && received > 0)
            {
                receiveElectricity(this.side, received * ratio, 1, true);
            }
            return received;
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate)
        {
            return TileBaseUniversalElectrical.this.extractEnergy(this.side, maxExtract, simulate);
        }

        @Override
        public int getEnergyStored()
        {
            return Mth.floor(getEnergyStoredGC() / EnergyConfigHandler.RF_RATIO);
        }

        @Override
        public int getMaxEnergyStored()
        {
            return Mth.floor(getMaxEnergyStoredGC() / EnergyConfigHandler.RF_RATIO);
        }

        @Override
        public boolean canReceive()
        {
            return !isRemoved() && !EnergyConfigHandler.disableFEInput &&
                getElectricalInputDirections().contains(this.side);
        }

        @Override
        public boolean canExtract()
        {
            return !isRemoved() && !EnergyConfigHandler.disableFEOutput && canOutputEnergy(this.side);
        }
    }
}
