/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.energy;

import java.util.List;
import java.util.Optional;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.access.ItemAccess;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import micdoodle8.mods.galacticraft.core.compat.transfer.energy.IEnergyStorage;

import micdoodle8.mods.galacticraft.api.item.IItemElectric;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.api.transmission.tile.IConductor;
import micdoodle8.mods.galacticraft.api.transmission.tile.IConnector;
import micdoodle8.mods.galacticraft.api.transmission.tile.IElectrical;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.core.energy.tile.EnergyStorageTile;


public class EnergyUtil
{

    public static BlockEntity[] getAdjacentPowerConnections(BlockEntity conductor)
    {
        BlockEntity[] connections = new BlockEntity[Direction.values().length];
        Level level = conductor.getLevel();
        if (level == null)
        {
            return connections;
        }
        BlockVec3 origin = new BlockVec3(conductor);
        for (Direction direction : Direction.values())
        {
            BlockEntity neighbor = origin.getTileEntityOnSide(level, direction);
            Direction side = direction.getOpposite();
            if (neighbor instanceof IConnector connector)
            {
                if (connector.canConnect(side, NetworkType.POWER))
                {
                    connections[direction.get3DDataValue()] = neighbor;
                }
            }
            else if (neighbor != null && forgeEnergyConnects(neighbor, side))
            {
                connections[direction.get3DDataValue()] = neighbor;
            }
        }
        return connections;
    }

    private static boolean forgeEnergyConnects(BlockEntity tile, Direction side)
    {
        return Optional.ofNullable(getBlockEnergy(tile, side)).map(storage ->
            !EnergyConfigHandler.disableFEInput && storage.canExtract()
                || !EnergyConfigHandler.disableFEOutput && storage.canReceive()).orElse(false);
    }

    public static void setAdjacentPowerConnections(BlockEntity conductor, List<Object> connectedAcceptors, List<Direction> directions)
    {
        Level level = conductor.getLevel();
        if (level == null)
        {
            return;
        }
        BlockVec3 origin = new BlockVec3(conductor);
        for (Direction direction : Direction.values())
        {
            BlockEntity neighbor = origin.getTileEntityOnSide(level, direction);
            if (neighbor == null || neighbor instanceof IConductor)
            {
                continue;
            }

            Direction side = direction.getOpposite();
            if (neighbor instanceof IElectrical electrical)
            {
                if (electrical.canConnect(side, NetworkType.POWER))
                {
                    connectedAcceptors.add(electrical);
                    directions.add(side);
                }
            }
            else if (!EnergyConfigHandler.disableFEOutput)
            {
                Optional.ofNullable(getBlockEnergy(neighbor, side)).ifPresent(storage -> {
                    if (storage.canReceive())
                    {
                        connectedAcceptors.add(storage);
                        directions.add(side);
                    }
                });
            }
        }
    }

    public static float getForgeEnergyDemand(IEnergyStorage storage)
    {
        return transferForgeEnergy(storage, Float.MAX_VALUE, true);
    }

    public static float transferForgeEnergy(IEnergyStorage storage, float energy, boolean simulate)
    {
        float ratio = EnergyConfigHandler.TO_RF_RATIO;
        if (EnergyConfigHandler.disableFEOutput || !storage.canReceive() || !(energy > 0F) || !(ratio > 0F))
        {
            return 0F;
        }
        int offered = (int) Math.min(Integer.MAX_VALUE, (double) energy * ratio);
        if (offered <= 0)
        {
            return 0F;
        }
        return Math.clamp(storage.receiveEnergy(offered, simulate), 0, offered) / ratio;
    }

    public static float otherModsEnergyTransfer(BlockEntity tile, Direction side, float energy, boolean simulate)
    {
        IEnergyStorage storage = getBlockEnergy(tile, side);
        return storage == null ? 0F : transferForgeEnergy(storage, energy, simulate);
    }

    public static float otherModsEnergyExtract(BlockEntity tile, Direction side, float energy, boolean simulate)
    {
        float ratio = EnergyConfigHandler.TO_RF_RATIO;
        if (EnergyConfigHandler.disableFEInput || !(energy > 0F) || !(ratio > 0F))
        {
            return 0F;
        }
        IEnergyStorage storage = getBlockEnergy(tile, side);
        int requested = (int) Math.min(Integer.MAX_VALUE, (double) energy * ratio);
        if (storage == null || !storage.canExtract() || requested <= 0)
        {
            return 0F;
        }
        return Math.clamp(storage.extractEnergy(requested, simulate), 0, requested) / ratio;
    }

    public static boolean otherModCanReceive(BlockEntity tile, Direction side)
    {
        if (EnergyConfigHandler.disableFEOutput || tile instanceof IConductor || tile instanceof EnergyStorageTile)
        {
            return false;
        }
        IEnergyStorage storage = getBlockEnergy(tile, side);
        return storage != null && storage.canReceive();
    }

    public static boolean otherModCanProduce(BlockEntity tile, Direction side)
    {
        if (EnergyConfigHandler.disableFEInput || tile instanceof IConductor || tile instanceof EnergyStorageTile)
        {
            return false;
        }
        IEnergyStorage storage = getBlockEnergy(tile, side);
        return storage != null && storage.canExtract();
    }

    public static boolean isElectricItem(ItemStack stack)
    {
        return stack != null && !stack.isEmpty() &&
            (stack.getItem() instanceof IItemElectric ||
                getItemEnergy(stack).isPresent());
    }

    public static boolean isChargedElectricItem(ItemStack stack)
    {
        if (stack == null || stack.isEmpty())
        {
            return false;
        }
        if (stack.getItem() instanceof IItemElectric item)
        {
            return item.getElectricityStored(stack) > 0;
        }

        return !EnergyConfigHandler.disableFEInput && getItemEnergy(stack)
            .map(battery -> battery.canExtract() && battery.getEnergyStored() > 0).orElse(false);
    }

    public static boolean isFillableElectricItem(ItemStack stack)
    {
        if (stack == null || stack.isEmpty())
        {
            return false;
        }
        if (stack.getItem() instanceof IItemElectric item)
        {
            return item.getElectricityStored(stack) < item.getMaxElectricityStored(stack);
        }

        return !EnergyConfigHandler.disableFEOutput && getItemEnergy(stack)
            .map(battery -> battery.canReceive() && battery.getEnergyStored() < battery.getMaxEnergyStored())
            .orElse(false);
    }

    private static IEnergyStorage getBlockEnergy(BlockEntity tile, Direction side)
    {
        if (tile == null || tile.isRemoved() || tile.getLevel() == null)
        {
            return null;
        }
        var handler = tile.getLevel().getCapability(Capabilities.Energy.BLOCK, tile.getBlockPos(), side);
        return handler == null ? null : IEnergyStorage.of(handler);
    }

    public static Optional<IEnergyStorage> getItemEnergy(ItemStack stack)
    {
        if (stack.isEmpty())
        {
            return Optional.empty();
        }
        return Optional.ofNullable(ItemAccess.forStack(stack).getCapability(Capabilities.Energy.ITEM))
                .map(IEnergyStorage::of);
    }
}
