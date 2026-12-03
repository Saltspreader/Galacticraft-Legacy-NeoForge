/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.tile;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.util.SolarEnvironment;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraftforge.fml.LogicalSide;
import com.google.common.collect.Sets;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import micdoodle8.mods.galacticraft.api.tile.IDisableableMachine;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.api.transmission.tile.IConnector;
import micdoodle8.mods.galacticraft.api.transmission.tile.INetworkProvider;
import micdoodle8.mods.galacticraft.api.transmission.tile.ITransmitter;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseUniversalElectricalSource;
import micdoodle8.mods.galacticraft.core.inventory.IInventoryDefaults;
import micdoodle8.mods.galacticraft.planets.venus.blocks.BlockSolarArrayController;
import micdoodle8.mods.miccore.Annotations.NetworkedField;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;

public class TileEntitySolarArrayController extends TileBaseUniversalElectricalSource implements IDisableableMachine, IInventoryDefaults, WorldlyContainer, IConnector
{

    private int solarStrength = 0;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public boolean disabled = false;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public int disableCooldown = 0;
    public static final int MAX_GENERATE_WATTS = 1000;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public int generateWatts = 0;
    private Set<ITransmitter> solarArray = Sets.newHashSet();
    @NetworkedField(targetSide = LogicalSide.CLIENT) public int connectedInfo = 0;

    private boolean initialised = false;

    public TileEntitySolarArrayController(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.SOLAR_ARRAY_CONTROLLER.get(), pos, state, "container.solar_array_controller.name");
        this.storage.setMaxExtract(TileEntitySolarArrayController.MAX_GENERATE_WATTS);
        this.storage.setMaxReceive(TileEntitySolarArrayController.MAX_GENERATE_WATTS);
        this.storage.setCapacity(50000);
        this.initialised = true;
        this.inventory = NonNullList.withSize(1, ItemStack.EMPTY);
    }

    @Override
    public void update()
    {
        if (!this.initialised)
        {
            this.storage.setCapacity(50000);
            this.initialised = true;
        }

        if (!this.getLevel().isClientSide())
        {
            this.receiveEnergyGC(null, this.generateWatts, false);

            EnumSet<Direction> outputDirections = EnumSet.noneOf(Direction.class);
            outputDirections.addAll(java.util.List.of(Direction.SOUTH, Direction.WEST, Direction.NORTH, Direction.EAST));
            outputDirections.removeAll(this.getElectricalOutputDirections());

            BlockVec3 thisVec = new BlockVec3(this);
            solarArray.clear();
            for (Direction direction : outputDirections)
            {
                BlockEntity tileAdj = thisVec.getTileEntityOnSide(this.getLevel(), direction);

                if (tileAdj != null)
                {
                    if (tileAdj instanceof INetworkProvider)
                    {
                        if (tileAdj instanceof ITransmitter)
                        {
                            if (((ITransmitter) tileAdj).canConnect(direction.getOpposite(), NetworkType.SOLAR_MODULE))
                            {
                                if (((INetworkProvider) tileAdj).getNetwork() instanceof SolarModuleNetwork)
                                {
                                    solarArray.addAll(((SolarModuleNetwork) ((INetworkProvider) tileAdj).getNetwork()).getTransmitters());
                                }
                            }
                        } else
                        {
                            if (((INetworkProvider) tileAdj).getNetwork() instanceof SolarModuleNetwork)
                            {
                                solarArray.addAll(((SolarModuleNetwork) ((INetworkProvider) tileAdj).getNetwork()).getTransmitters());
                            }
                        }
                    }
                }
            }
        }

        super.update();

        if (!this.getLevel().isClientSide())
        {
            this.recharge(this.getInventory().get(0));

            if (this.disableCooldown > 0)
            {
                this.disableCooldown--;
            }

            if (this.ticks == 1 || this.ticks % 20 == 0)
            {
                this.refreshSunlight();
            }
            this.generateWatts = Math.clamp(this.getGenerate(), 0, MAX_GENERATE_WATTS);
        }

        this.produce();
    }

    private void refreshSunlight()
    {
        var level = this.getLevel();
        BlockPos controller = this.getBlockPos();
        boolean hasSunlight = level.isBrightOutside()
            && (SolarEnvironment.isGalacticraftDimension(level) || !level.isRaining() && !level.isThundering());

        for (BlockPos above = controller.above(); hasSunlight && above.getY() <= level.getMaxY(); above = above.above())
        {
            if (level.getBlockState(above).isSolidRender())
            {
                hasSunlight = false;
            }
        }

        this.solarStrength = 0;
        int connected = 0;
        for (ITransmitter transmitter : this.solarArray)
        {
            if (!(transmitter instanceof TileEntitySolarArrayModule module) || module.isRemoved())
            {
                continue;
            }
            BlockPos pos = module.getBlockPos();
            if (pos.getY() == controller.getY() && Math.abs(pos.getX() - controller.getX()) <= 16
                && Math.abs(pos.getZ() - controller.getZ()) <= 16)
            {
                connected++;
                if (hasSunlight && level.canSeeSky(pos.above()))
                {
                    this.solarStrength++;
                }
            }
        }
        this.connectedInfo = this.solarStrength << 16 | connected;
    }

    public int getGenerate()
    {
        if (this.getDisabled(0))
        {
            return 0;
        }

        return (int) Math.floor(solarStrength * 6.3F * this.getSolarBoost());
    }

    public float getSolarBoost()
    {
        var level = this.getLevel();
        float multiplier = SolarEnvironment.generationMultiplier(level, this.getBlockPos());
        return level != null && SolarEnvironment.isOrbitLevel(level) ? multiplier * 1.1F : multiplier;
    }

    @Override
    public double getPacketRange()
    {
        return 20.0D;
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);
        this.storage.setCapacity(nbt.getFloatOr("maxEnergy", 0.0F));
        this.disabled = nbt.getBooleanOr("disabled", false);
        this.disableCooldown = nbt.getIntOr("disabledCooldown", 0);

        this.initialised = false;
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        nbt.putFloat("maxEnergy", this.getMaxEnergyStoredGC());
        nbt.putInt("disabledCooldown", this.disableCooldown);
        nbt.putBoolean("disabled", this.getDisabled(0));

    }

    /*
     * @Override public float getRequest(EnumFacing direction) { return 0; }
     */

    @Override
    public EnumSet<Direction> getElectricalInputDirections()
    {
        return EnumSet.noneOf(Direction.class);
    }

    public Direction byIndex()
    {
        BlockState state = this.getLevel().getBlockState(getBlockPos());
        if (state.getBlock() instanceof BlockSolarArrayController)
        {
            return state.getValue(BlockSolarArrayController.FACING);
        }
        return Direction.NORTH;
    }

    @Override
    public EnumSet<Direction> getElectricalOutputDirections()
    {
        return EnumSet.of(byIndex());
    }

    @Override
    public Direction getElectricOutputDirection()
    {
        return this.byIndex();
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

    @Override
    public boolean canConnect(Direction direction, NetworkType type)
    {
        return type == NetworkType.POWER && direction == this.getElectricOutputDirection()
            || type == NetworkType.SOLAR_MODULE && direction != this.getElectricOutputDirection() && direction.getAxis() != Direction.Axis.Y;
    }

    public int getPossibleArraySize()
    {
        return connectedInfo & 0xFFFF;
    }

    public int getActualArraySize()
    {
        return (connectedInfo >> 16) & 0xFFFF;
    }
}
