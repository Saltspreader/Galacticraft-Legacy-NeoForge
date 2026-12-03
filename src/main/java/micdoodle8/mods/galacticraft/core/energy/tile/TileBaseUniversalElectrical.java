/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.energy.tile;

import java.util.EnumMap;
import java.util.EnumSet;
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
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;

import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public abstract class TileBaseUniversalElectrical extends EnergyStorageTile
{
    private final EnumMap<Direction, EnergyHandler> energyPorts = new EnumMap<>(Direction.class);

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
            EnergyUtil.getItemEnergy(stack).ifPresent(battery ->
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
        if (this.getLevel() != null)
        {
            this.getLevel().invalidateCapabilities(this.getBlockPos());
        }
    }

    public EnergyHandler getEnergyHandler(Direction side)
    {
        if (this.isRemoved() || side == null ||
            (!this.getElectricalInputDirections().contains(side) && !this.canOutputEnergy(side)))
        {
            return null;
        }
        return this.energyPorts.computeIfAbsent(side, EnergyPort::new);
    }

    private record StoredEnergy(float amount, float remainingExtraction, int tier) { }

    private final SnapshotJournal<StoredEnergy> energyJournal = new SnapshotJournal<>()
    {
        @Override
        protected StoredEnergy createSnapshot()
        {
            return new StoredEnergy(storage.getEnergyStoredGC(), storage.maxExtractRemaining, poweredByTierGC);
        }

        @Override
        protected void revertToSnapshot(StoredEnergy original)
        {
            storage.setEnergyStored(original.amount());
            storage.maxExtractRemaining = original.remainingExtraction();
            poweredByTierGC = original.tier();
        }

        @Override
        protected void onRootCommit(StoredEnergy original)
        {
            setChanged();
        }
    };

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

    private class EnergyPort implements EnergyHandler
    {
        private final Direction side;

        private EnergyPort(Direction side)
        {
            this.side = side;
        }

        @Override
        public int insert(int maxReceive, TransactionContext transaction)
        {
            if (maxReceive <= 0 || !this.canReceive())
            {
                return 0;
            }

            float ratio = EnergyConfigHandler.RF_RATIO;
            int received = Mth.floor(receiveElectricity(this.side, maxReceive * ratio, 1, false) / ratio);
            if (received > 0)
            {
                energyJournal.updateSnapshots(transaction);
                receiveElectricity(this.side, received * ratio, 1, true);
            }
            return received;
        }

        @Override
        public int extract(int maxExtract, TransactionContext transaction)
        {
            int extracted = TileBaseUniversalElectrical.this.extractEnergy(this.side, maxExtract, true);
            if (extracted > 0)
            {
                energyJournal.updateSnapshots(transaction);
                return TileBaseUniversalElectrical.this.extractEnergy(this.side, maxExtract, false);
            }
            return 0;
        }

        @Override
        public long getAmountAsLong()
        {
            return Mth.floor(getEnergyStoredGC() / EnergyConfigHandler.RF_RATIO);
        }

        @Override
        public long getCapacityAsLong()
        {
            return Mth.floor(getMaxEnergyStoredGC() / EnergyConfigHandler.RF_RATIO);
        }

        private boolean canReceive()
        {
            return !isRemoved() && !EnergyConfigHandler.disableFEInput &&
                getElectricalInputDirections().contains(this.side);
        }

    }
}
