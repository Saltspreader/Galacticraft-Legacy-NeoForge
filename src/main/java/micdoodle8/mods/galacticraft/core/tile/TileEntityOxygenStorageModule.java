/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;

import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import micdoodle8.mods.galacticraft.core.wrappers.FluidTankSnapshot;

import micdoodle8.mods.galacticraft.annotations.ForRemoval;
import micdoodle8.mods.galacticraft.annotations.ReplaceWith;
import micdoodle8.mods.galacticraft.api.item.IItemOxygenSupply;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachine2;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachineBase;
import micdoodle8.mods.galacticraft.core.inventory.IInventoryDefaults;
import micdoodle8.mods.galacticraft.core.util.FluidUtil;

public class TileEntityOxygenStorageModule extends TileEntityOxygen implements IInventoryDefaults, WorldlyContainer, IMachineSides
{

    public final Set<Player> playersUsing = new HashSet<>();
    public int scaledOxygenLevel;
    private int lastScaledOxygenLevel;

    public static final int OUTPUT_PER_TICK = 500;
    public static final int OXYGEN_CAPACITY = 60000;

    public TileEntityOxygenStorageModule(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.OXYGEN_STORAGE.get(), pos, state, "tile.machine2.6.name", OXYGEN_CAPACITY, 40);
        this.storage.setCapacity(0);
        this.storage.setMaxExtract(0);
        inventory = NonNullList.withSize(1, ItemStack.EMPTY);
    }

    @Override
    public void update()
    {
        if (!this.getLevel().isClientSide())
        {
            BlockState state = this.getBlockState();
            BlockState configured = IMachineSides.addPropertyForTile(state, this, BlockMachine2.MACHINESIDES_RENDERTYPE, BlockMachine2.SIDES);
            if (state != configured)
            {
                this.getLevel().setBlock(this.getBlockPos(), configured, Block.UPDATE_CLIENTS);
            }
            ItemStack oxygenItemStack = this.getItem(0);
            if (oxygenItemStack != null && oxygenItemStack.getItem() instanceof IItemOxygenSupply)
            {
                IItemOxygenSupply oxygenItem = (IItemOxygenSupply) oxygenItemStack.getItem();
                int oxygenDraw = (int) Math.floor(Math.min(this.oxygenPerTick * 2.5F, this.getMaxOxygenStored() - this.getOxygenStored()));
                this.setOxygenStored(getOxygenStored() + oxygenItem.discharge(oxygenItemStack, oxygenDraw));
                if (this.getOxygenStored() > this.getMaxOxygenStored())
                {
                    this.setOxygenStored(this.getOxygenStored());
                }
            }
        }

        super.update();

        this.scaledOxygenLevel = this.getScaledOxygenLevel(16);

        if (this.scaledOxygenLevel != this.lastScaledOxygenLevel)
        {
            this.getLevel().getLightEngine().checkBlock(this.getBlockPos());
        }

        this.lastScaledOxygenLevel = this.scaledOxygenLevel;

        this.produceOxygen();
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);

        this.readMachineSidesFromNBT(nbt); // Needed by IMachineSides
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        this.addMachineSidesToNBT(nbt); // Needed by IMachineSides
    }

    @Override
    public EnumSet<Direction> getElectricalInputDirections()
    {
        return EnumSet.noneOf(Direction.class);
    }

    @Override
    public EnumSet<Direction> getElectricalOutputDirections()
    {
        return EnumSet.noneOf(Direction.class);
    }

    @Override
    public boolean shouldPullEnergy()
    {
        return false;
    }

    @Override
    public boolean shouldUseEnergy()
    {
        return false;
    }

    @Override
    public Direction getElectricInputDirection()
    {
        return null;
    }

    @Override
    public ItemStack getBatteryInSlot()
    {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean shouldUseOxygen()
    {
        return false;
    }

    @Override
    public int getOxygenProvide(Direction direction)
    {
        return this.getOxygenOutputDirections().contains(direction) ? Math.min(TileEntityOxygenStorageModule.OUTPUT_PER_TICK, this.getOxygenStored()) : 0;
    }

    @Override
    public Direction byIndex()
    {
        return BlockMachineBase.byIndex(this.getLevel().getBlockState(getBlockPos()));
    }

    @Override
    public boolean canPlaceItem(int slotID, ItemStack itemstack)
    {
        return slotID == 0 && itemstack != null && itemstack.getItem() instanceof IItemOxygenSupply;
    }

    // WorldlyContainer
    @Override
    public int[] getSlotsForFace(Direction side)
    {
        return new int[]
        {0};
    }

    @Override
    public boolean canPlaceItemThroughFace(int slotID, ItemStack itemstack, Direction side)
    {
        if (slotID == 0 && this.canPlaceItem(slotID, itemstack))
        {
            return GCItemData.variant(itemstack) < itemstack.getMaxDamage();
        }
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int slotID, ItemStack itemstack, Direction side)
    {
        if (slotID == 0 && !itemstack.isEmpty())
        {
            return FluidUtil.isEmptyContainer(itemstack);
        }
        return false;
    }

    // IFluidHandler methods - to allow this to accept Liquid Oxygen
    @Override
    public boolean canDrain(Direction from, Fluid fluid)
    {
        return super.canDrain(from, fluid);
    }

    @Override
    public FluidStack drain(Direction from, FluidStack resource, boolean doDrain)
    {
        return super.drain(from, resource, doDrain);
    }

    @Override
    public FluidStack drain(Direction from, int maxDrain, boolean doDrain)
    {
        return super.drain(from, maxDrain, doDrain);
    }

    @Override
    public boolean canFill(Direction from, Fluid fluid)
    {
//        if (from.ordinal() == this.getBlockMetadata() - BlockMachine2.OXYGEN_STORAGE_MODULE_METADATA + 2 && GalacticraftCore.isPlanetsLoaded)
//        {
//            //Can fill with LOX only
//            return fluid != null && fluid.getName().equals(AsteroidsModule.fluidLiquidOxygen.getName());
//        }

        return super.canFill(from, fluid);
    }

    @Override
    public int fill(Direction from, FluidStack resource, boolean doFill)
    {
//        int used = 0;
//
//        if (resource != null && this.canFill(from, resource.getFluid()))
//        {
//            used = (int) (this.receiveOxygen((int) Math.floor(resource.getAmount() / Constants.LOX_GAS_RATIO), doFill) * Constants.LOX_GAS_RATIO);
//        }

        return super.fill(from, resource, doFill);
    }

    @Override
    public FluidTankSnapshot[] getTankInfo(Direction from)
    {
//        FluidTankSnapshot[] tankInfo = new FluidTankSnapshot[] {};
//        int metaside = this.getBlockMetadata() - BlockMachine2.OXYGEN_STORAGE_MODULE_METADATA + 2;
//        int side = from.ordinal();
//
//        if (metaside == side && GalacticraftCore.isPlanetsLoaded)
//        {
//            tankInfo = new FluidTankSnapshot[] { new FluidTankSnapshot(new FluidStack(AsteroidsModule.fluidLiquidOxygen, (int) (this.getOxygenStored() * Constants.LOX_GAS_RATIO)), (int) (OXYGEN_CAPACITY * Constants.LOX_GAS_RATIO)) };
//        }
//        return tankInfo;
        return super.getTankInfo(from);
    }

    @Override
    public EnumSet<Direction> getOxygenInputDirections()
    {
        Direction dir;
        switch (this.getSide(MachineSide.ELECTRIC_IN))
        {
            case REAR:
                dir = byIndex().getOpposite();
                break;
            case TOP:
                dir = Direction.UP;
                break;
            case BOTTOM:
                dir = Direction.DOWN;
                break;
            case RIGHT:
                dir = byIndex().getCounterClockWise();
                break;
            case LEFT:
            default:
                dir = byIndex().getClockWise();
        }
        return EnumSet.of(dir);
    }

    @Override
    public EnumSet<Direction> getOxygenOutputDirections()
    {
        Direction dir;
        switch (this.getSide(MachineSide.PIPE_OUT))
        {
            case REAR:
                dir = byIndex().getOpposite();
                break;
            case TOP:
                dir = Direction.UP;
                break;
            case BOTTOM:
                dir = Direction.DOWN;
                break;
            case LEFT:
                dir = byIndex().getClockWise();
                break;
            case RIGHT:
            default:
                dir = byIndex().getCounterClockWise();
        }
        return EnumSet.of(dir);
    }

    // ------------------
    // Added these methods and field to implement IMachineSides properly
    // ------------------
    @Override
    public MachineSide[] listConfigurableSides()
    {
        // Have to use Electric_In for compatibility with other BlockMachine2,
        // as all use same blockstate
        return new MachineSide[]
        {MachineSide.ELECTRIC_IN, MachineSide.PIPE_OUT};
    }

    @Override
    public Face[] listDefaultFaces()
    {
        return new Face[]
        {Face.LEFT, Face.RIGHT};
    }

    private MachineSidePack[] machineSides;

    @Override
    public synchronized MachineSidePack[] getAllMachineSides()
    {
        if (this.machineSides == null)
        {
            this.initialiseSides();
        }

        return this.machineSides;
    }

    @Override
    public void setupMachineSides(int length)
    {
        this.machineSides = new MachineSidePack[length];
    }

    @Override
    public void onLoad()
    {
        this.clientOnLoad();
    }

    @Override
    public IMachineSidesProperties getConfigurationType()
    {
        return BlockMachine2.MACHINESIDES_RENDERTYPE;
    }
    // ------------------END OF IMachineSides implementation
    
    @Override
    @Deprecated
    @ForRemoval(deadline = "4.1.0")
    @ReplaceWith("byIndex()")
    public Direction getFront()
    {
        return this.byIndex();
    }
}
