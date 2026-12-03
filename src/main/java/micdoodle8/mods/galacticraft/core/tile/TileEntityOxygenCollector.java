/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.core.fluid.GCProcessFluids;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.tags.BlockTags;
import net.minecraftforge.fml.LogicalSide;
import java.util.EnumSet;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;

import net.minecraftforge.fluids.FluidStack;

import micdoodle8.mods.miccore.Annotations.NetworkedField;

import micdoodle8.mods.galacticraft.annotations.ForRemoval;
import micdoodle8.mods.galacticraft.annotations.ReplaceWith;
import micdoodle8.mods.galacticraft.api.world.EnumAtmosphericGas;
import micdoodle8.mods.galacticraft.core.blocks.BlockOxygenCollector;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;

public class TileEntityOxygenCollector extends TileEntityOxygen
{

    public boolean active;
    public static final int OUTPUT_PER_TICK = 100;
    public static float OXYGEN_PER_PLANT = 0.75F;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public float lastOxygenCollected;
    private boolean noAtmosphericOxygen = true;
    private boolean isInitialised = false;
    private boolean producedLastTick = false;

    public TileEntityOxygenCollector(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.OXYGEN_COLLECTOR.get(), pos, state, "container.oxygencollector.name", 6000, 0);
        this.noRedstoneControl = true;
        inventory = NonNullList.withSize(1, ItemStack.EMPTY);
    }

    @Override
    public int getCappedScaledOxygenLevel(int scale)
    {
        return (int) Math.max(Math.min(Math.floor((double) this.getOxygenStored() / (double) this.getMaxOxygenStored() * scale), scale), 0);
    }

    @Override
    public void update()
    {
        super.update();

        if (!this.getLevel().isClientSide())
        {
            producedLastTick = this.getOxygenStored() < this.getMaxOxygenStored();

            this.produceOxygen();

            // Approximately once every 40 ticks, search out oxygen producing
            // blocks
            if (this.getLevel().getRandom().nextInt(10) == 0)
            {
                if (this.hasEnoughEnergyToRun)
                {
                    // The later calculations are more efficient if power is a
                    // float, so
                    // there are fewer casts
                    float nearbyLeaves = 0;

                    if (!this.isInitialised)
                    {
                        var body = GalaxyRegistry.getCelestialBodyFromDimensionID(GCCoreUtil.getDimensionID(this.getLevel()));
                        this.noAtmosphericOxygen = body != null && !body.atmosphere.composition.contains(EnumAtmosphericGas.OXYGEN);
                        this.isInitialised = true;
                    }

                    if (this.noAtmosphericOxygen)
                    {
                        BlockPos center = this.getBlockPos();
                        int minY = Math.max(center.getY() - 5, this.getLevel().getMinY());
                        int maxY = Math.min(center.getY() + 5, this.getLevel().getMaxY());
                        BlockPos.MutableBlockPos scan = new BlockPos.MutableBlockPos();
                        for (int x = center.getX() - 5; x <= center.getX() + 5; x++)
                        {
                            for (int z = center.getZ() - 5; z <= center.getZ() + 5; z++)
                            {
                                if (!this.getLevel().hasChunkAt(scan.set(x, center.getY(), z)))
                                {
                                    continue;
                                }
                                for (int y = minY; y <= maxY; y++)
                                {
                                    BlockState plant = this.getLevel().getBlockState(scan.set(x, y, z));
                                    if (plant.is(BlockTags.LEAVES) || plant.is(BlockTags.CROPS))
                                    {
                                        nearbyLeaves += OXYGEN_PER_PLANT;
                                    }
                                }
                            }
                        }
                    } else
                    {
                        nearbyLeaves = 9.3F * 10F;
                    }

                    nearbyLeaves = (float) Math.floor(nearbyLeaves);

                    this.lastOxygenCollected = nearbyLeaves / 10F;

                    this.tank.setFluid(new FluidStack(GCProcessFluids.OXYGEN.get(), (int) Math.max(Math.min(this.getOxygenStored() + nearbyLeaves, this.getMaxOxygenStored()), 0)));
                } else
                {
                    this.lastOxygenCollected = 0;
                }
            }
        }
    }

    // ISidedInventory Implementation:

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

    @Override
    public boolean shouldUseEnergy()
    {
        return this.getOxygenStored() > 0F && producedLastTick;
    }

    @Override
    public Direction byIndex()
    {
        BlockState state = this.getLevel().getBlockState(getBlockPos());
        if (state.getBlock() instanceof BlockOxygenCollector)
        {
            return state.getValue(BlockOxygenCollector.FACING);
        }
        return Direction.NORTH;
    }

    @Override
    public Direction getElectricInputDirection()
    {
        return byIndex().getClockWise();
    }

    @Override
    public ItemStack getBatteryInSlot()
    {
        return this.getItem(0);
    }

    @Override
    public boolean shouldPullOxygen()
    {
        return false;
    }

    @Override
    public boolean shouldUseOxygen()
    {
        return false;
    }

    @Override
    public EnumSet<Direction> getOxygenInputDirections()
    {
        return EnumSet.noneOf(Direction.class);
    }

    @Override
    public EnumSet<Direction> getOxygenOutputDirections()
    {
        return EnumSet.of(this.getElectricInputDirection().getOpposite());
    }

    @Override
    public int getOxygenProvide(Direction direction)
    {
        return this.getOxygenOutputDirections().contains(direction) ? Math.min(TileEntityOxygenStorageModule.OUTPUT_PER_TICK, this.getOxygenStored()) : 0;
    }
    
    @Override
    @Deprecated
    @ForRemoval(deadline = "4.1.0")
    @ReplaceWith("byIndex()")
    public Direction getFront()
    {
        return this.byIndex();
    }
}
