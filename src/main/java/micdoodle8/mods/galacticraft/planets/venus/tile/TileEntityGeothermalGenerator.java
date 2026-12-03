/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.tile;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.fml.LogicalSide;
import java.util.EnumSet;
import micdoodle8.mods.galacticraft.api.tile.IDisableableMachine;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.api.transmission.tile.IConnector;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseUniversalElectricalSource;
import micdoodle8.mods.galacticraft.core.inventory.IInventoryDefaults;
import micdoodle8.mods.galacticraft.core.tile.TileEntitySolar;
import micdoodle8.mods.galacticraft.planets.venus.client.fx.VenusParticles;
import micdoodle8.mods.galacticraft.planets.venus.VenusBlocks;
import micdoodle8.mods.galacticraft.planets.venus.VenusAcid;
import micdoodle8.mods.galacticraft.planets.venus.blocks.BlockGeothermalGenerator;
import micdoodle8.mods.miccore.Annotations;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;

public class TileEntityGeothermalGenerator extends TileBaseUniversalElectricalSource implements IInventoryDefaults, WorldlyContainer, IConnector, IDisableableMachine
{

    public static final int MAX_GENERATE_GJ_PER_TICK = 200;
    public static final int MIN_GENERATE_GJ_PER_TICK = 30;

    private boolean validSpout;

    @Annotations.NetworkedField(targetSide = LogicalSide.CLIENT) public boolean disabled = false;
    @Annotations.NetworkedField(targetSide = LogicalSide.CLIENT) public int disableCooldown = 0;

    @Annotations.NetworkedField(targetSide = LogicalSide.CLIENT) public int generateWatts = 0;

    public TileEntityGeothermalGenerator(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.GEOTHERMAL_GENERATOR.get(), pos, state, "container.geothermal_generator.name");
        this.storage.setMaxExtract(TileEntitySolar.MAX_GENERATE_WATTS);
        this.storage.setMaxReceive(TileEntitySolar.MAX_GENERATE_WATTS);
        this.inventory = NonNullList.withSize(1, ItemStack.EMPTY);
    }

    @Override
    public void update()
    {
        if (!this.getLevel().isClientSide())
        {
            this.receiveEnergyGC(null, this.generateWatts, false);
        }

        super.update();

        if (this.ticks % 20 == 0)
        {
            BlockPos below = this.getBlockPos().below();
            BlockState stateBelow = this.getLevel().getBlockState(below);

            this.validSpout = false;
            if (stateBelow.getBlock() == VenusBlocks.spout)
            {
                BlockPos pos1 = below.below();
                for (; this.getBlockPos().getY() - pos1.getY() < 20; pos1 = pos1.below())
                {
                    BlockState state = this.getLevel().getBlockState(pos1);
                    if (VenusAcid.isAcid(state.getFluidState()))
                    {
                        this.validSpout = true;
                        break;
                    } else if (!this.getLevel().getBlockState(pos1).isAir())
                    {
                        // Not valid
                        break;
                    }
                }
            }

        }

        if (!this.getLevel().isClientSide())
        {
            this.recharge(this.getInventory().get(0));

            if (this.disableCooldown > 0)
            {
                this.disableCooldown--;
            }

            this.generateWatts = Math.min(Math.max(this.getGenerate(), 0), TileEntityGeothermalGenerator.MAX_GENERATE_GJ_PER_TICK);
            BlockState state = this.getBlockState();
            boolean active = this.validSpout && !this.disabled;
            if (state.getValue(BlockGeothermalGenerator.ACTIVE) != active)
            {
                this.getLevel().setBlock(this.getBlockPos(), state.setValue(BlockGeothermalGenerator.ACTIVE, active), Block.UPDATE_CLIENTS);
            }
        } else
        {
            if (this.generateWatts > 0 && this.ticks % ((int) ((float) MAX_GENERATE_GJ_PER_TICK / (this.generateWatts + 1)) * 5 + 1) == 0)
            {
                BlockPos pos = this.getBlockPos();
                double posX = pos.getX() + 0.5;
                double posY = pos.getY() + 1.0;
                double posZ = pos.getZ() + 0.5;
                for (int x = -1; x <= 1; x++)
                {
                    for (int z = -1; z <= 1; z++)
                    {
                        VenusParticles.exhaust(posX + x * 0.25, posY, posZ + z * 0.25, 0.0, 0.025, 0.0);
                    }
                }
            }
        }

        this.produce();
    }

    private int getGenerate()
    {
        if (this.getDisabled(0))
        {
            return 0;
        }

        if (!this.validSpout)
        {
            return 0;
        }

        int diff = TileEntityGeothermalGenerator.MAX_GENERATE_GJ_PER_TICK - TileEntityGeothermalGenerator.MIN_GENERATE_GJ_PER_TICK;
        return (int) Math.floor((Math.sin(this.ticks / 50.0F) * 0.5F + 0.5F) * diff + TileEntityGeothermalGenerator.MIN_GENERATE_GJ_PER_TICK);
    }

    @Override
    public boolean canConnect(Direction direction, NetworkType type)
    {
        if (direction == null || type != NetworkType.POWER)
        {
            return false;
        }

        return direction == this.getElectricOutputDirection();
    }

    @Override
    public EnumSet<Direction> getElectricalInputDirections()
    {
        return EnumSet.noneOf(Direction.class);
    }

    public Direction byIndex()
    {
        BlockState state = this.getLevel().getBlockState(getBlockPos());
        if (state.getBlock() instanceof BlockGeothermalGenerator)
        {
            return state.getValue(BlockGeothermalGenerator.FACING);
        }
        return Direction.NORTH;
    }

    @Override
    public EnumSet<Direction> getElectricalOutputDirections()
    {
        return EnumSet.of(byIndex().getClockWise());
    }

    @Override
    public Direction getElectricOutputDirection()
    {
        return byIndex().getClockWise();
    }

    @Override
    public boolean hasCustomName()
    {
        return true;
    }

    @Override
    public void setDisabled(int index, boolean disabled)
    {
        if (this.disableCooldown == 0)
        {
            this.disabled = disabled;
            this.disableCooldown = 20;
        }
    }

    @Override
    public boolean getDisabled(int index)
    {
        return this.disabled;
    }

    public int getScaledElecticalLevel(int i)
    {
        return (int) Math.floor(this.getEnergyStoredGC() * i / this.getMaxEnergyStoredGC());
    }

    @Override
    public int getMaxStackSize()
    {
        return 1;
    }

    @Override
    public int[] getSlotsForFace(Direction side)
    {
        return new int[]
        {0};
    }

    @Override
    public boolean canTakeItemThroughFace(int slotID, ItemStack itemstack, Direction side)
    {
        return slotID == 0;
    }

    @Override
    public boolean canPlaceItem(int slotID, ItemStack itemstack)
    {
        return slotID == 0 && ItemElectricBase.isElectricItem(itemstack);
    }

    public boolean hasValidSpout()
    {
        return validSpout;
    }
}
