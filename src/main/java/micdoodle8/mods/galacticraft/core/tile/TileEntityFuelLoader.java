/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import micdoodle8.mods.galacticraft.core.fluid.FluidRegistryLookup;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraftforge.fml.LogicalSide;
import javax.annotation.Nullable;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import micdoodle8.mods.galacticraft.core.wrappers.FluidTankSnapshot;

import micdoodle8.mods.miccore.Annotations.NetworkedField;

import micdoodle8.mods.galacticraft.annotations.ForRemoval;
import micdoodle8.mods.galacticraft.annotations.ReplaceWith;
import micdoodle8.mods.galacticraft.api.entity.IFuelable;
import micdoodle8.mods.galacticraft.api.tile.ILandingPadAttachable;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.core.GCFluids;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.blocks.BlockFuelLoader;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseElectricBlockWithInventory;
import micdoodle8.mods.galacticraft.core.util.FluidUtil;
import micdoodle8.mods.galacticraft.core.wrappers.IFluidHandlerWrapper;

public class TileEntityFuelLoader extends TileBaseElectricBlockWithInventory implements WorldlyContainer, IFluidHandlerWrapper, ILandingPadAttachable, IMachineSides
{

    private final int tankCapacity = 12000;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public FluidTank fuelTank = new FluidTank(this.tankCapacity);
    public IFuelable attachedFuelable;
    private boolean loadedFuelLastTick = false;

    public TileEntityFuelLoader(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.FUEL_LOADER.get(), pos, state, "container.fuelloader.name");
        this.storage.setMaxExtract(30);
        this.inventory = NonNullList.withSize(2, ItemStack.EMPTY);
    }

    public int getScaledFuelLevel(int i)
    {
        final double fuelLevel = this.fuelTank.isEmpty() ? 0 : this.fuelTank.getFluid().getAmount();

        return (int) (fuelLevel * i / this.tankCapacity);
    }

    @Override
    public void update()
    {
        super.update();

        if (!this.getLevel().isClientSide())
        {
            BlockState state = this.getBlockState();
            BlockState configured = IMachineSides.addPropertyForTile(state, this, BlockFuelLoader.MACHINESIDES_RENDERTYPE,
                BlockFuelLoader.SIDES);
            if (state != configured)
            {
                this.getLevel().setBlock(this.getBlockPos(), configured, Block.UPDATE_CLIENTS);
            }
            this.loadedFuelLastTick = false;

            final FluidStack liquidContained = FluidUtil.getFluidContained(this.getInventory().get(1));
            if (FluidUtil.isFuel(liquidContained))
            {
                FluidUtil.loadFromContainer(this.fuelTank, GCFluids.FUEL.source.get(), this.getInventory(), 1, liquidContained.getAmount());
            }

            if (this.attachedFuelable == null || this.ticks % 100 == 0
                || this.attachedFuelable instanceof BlockEntity pad && pad.isRemoved())
            {
                this.attachedFuelable = null;

                BlockVec3 thisVec = new BlockVec3(this);
                for (final Direction dir : Direction.values())
                {
                    final BlockEntity pad = thisVec.getTileEntityOnSide(this.getLevel(), dir);

                    if (pad instanceof TileEntityMulti)
                    {
                        final BlockEntity mainTile = ((TileEntityMulti) pad).getMainBlockTile();

                        if (mainTile instanceof IFuelable)
                        {
                            this.attachedFuelable = (IFuelable) mainTile;
                            break;
                        }
                    } else if (pad instanceof IFuelable)
                    {
                        this.attachedFuelable = (IFuelable) pad;
                        break;
                    }
                }

            }

            if (this.fuelTank != null && !this.fuelTank.isEmpty() && this.fuelTank.getFluid().getAmount() > 0)
            {
                final FluidStack liquid = new FluidStack(GCFluids.FUEL.source.get(), Math.min(2, this.fuelTank.getFluidAmount()));

                if (this.attachedFuelable != null && this.hasEnoughEnergyToRun && !this.disabled)
                {
                    int filled = this.attachedFuelable.addFuel(liquid, true);
                    this.loadedFuelLastTick = filled > 0;
                    if (this.loadedFuelLastTick)
                    {
                        this.fuelTank.drain(filled, FluidAction.EXECUTE);
                        this.setChanged();
                    }
                }
            }
        }
    }

    @Override
    public void loadAdditional(ValueInput par1NBTTagCompound)
    {
        super.loadAdditional(par1NBTTagCompound);

        if (par1NBTTagCompound.read("fuelTank", ExtraCodecs.NBT).isPresent())
        {
            this.fuelTank.readFromNBT(par1NBTTagCompound.read("fuelTank", CompoundTag.CODEC).orElseGet(CompoundTag::new));
        }

        this.readMachineSidesFromNBT(par1NBTTagCompound); // Needed by
                                                          // IMachineSides
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);

        if (!this.fuelTank.isEmpty())
        {
            nbt.store("fuelTank", ExtraCodecs.NBT, this.fuelTank.writeToNBT(new CompoundTag()));
        }

        this.addMachineSidesToNBT(nbt); // Needed by IMachineSides

    }

    @Override
    public int getMaxStackSize()
    {
        return 1;
    }

    // WorldlyContainer Implementation:

    @Override
    public int[] getSlotsForFace(Direction side)
    {
        return new int[]
        {0, 1};
    }

    @Override
    public boolean canPlaceItemThroughFace(int slotID, ItemStack itemstack, Direction side)
    {
        return this.canPlaceItem(slotID, itemstack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slotID, ItemStack itemstack, Direction side)
    {
        if (slotID == 1 && !itemstack.isEmpty())
        {
            return FluidUtil.isEmptyContainer(itemstack);
        }
        return false;
    }

    @Override
    public boolean hasCustomName()
    {
        return false;
    }

    @Override
    public boolean canPlaceItem(int slotID, ItemStack itemstack)
    {
        return (slotID == 1 && itemstack != null && itemstack.getItem() == GCItems.fuelCanister) || (slotID == 0 ? ItemElectricBase.isElectricItem(itemstack) : false);
    }

    @Override
    public boolean canDrain(Direction from, Fluid fluid)
    {
        return false;
    }

    @Override
    public FluidStack drain(Direction from, FluidStack resource, boolean doDrain)
    {
        return null;
    }

    @Override
    public FluidStack drain(Direction from, int maxDrain, boolean doDrain)
    {
        return null;
    }

    @Override
    public boolean canFill(Direction from, Fluid fluid)
    {
        if (this.getPipeInputDirection().equals(from))
        {
            return this.fuelTank.isEmpty() || this.fuelTank.getFluidAmount() < this.fuelTank.getCapacity();
        }
        return false;
    }

    @Override
    public int fill(Direction from, FluidStack resource, boolean doFill)
    {
        int used = 0;

        if (this.getPipeInputDirection().equals(from) && resource != null)
        {
            if (FluidUtil.testFuel(FluidRegistryLookup.name(resource)))
            {
                used = this.fuelTank.fill(resource, doFill ? FluidAction.EXECUTE : FluidAction.SIMULATE);
            }
        }

        return used;
    }

    @Override
    public FluidTankSnapshot[] getTankInfo(Direction from)
    {
        if (this.getPipeInputDirection().equals(from))
        {
            return new FluidTankSnapshot[]
            {new FluidTankSnapshot(this.fuelTank)};
        }
        return null;
    }

    @Override
    public boolean shouldUseEnergy()
    {
        return !this.fuelTank.isEmpty() && this.fuelTank.getFluid().getAmount() > 0 && !this.getDisabled(0) && loadedFuelLastTick;
    }

    @Override
    public boolean canAttachToLandingPad(BlockGetter world, BlockPos pos)
    {
        return true;
    }

    @Override
    public Direction byIndex()
    {
        BlockState state = this.getLevel().getBlockState(getBlockPos());
        if (state.getBlock() instanceof BlockFuelLoader)
        {
            return state.getValue(BlockFuelLoader.FACING);
        }
        return Direction.NORTH;
    }

    @Override
    public boolean hasCapability(Capability<?> capability, @Nullable Direction facing)
    {
        return capability == ForgeCapabilities.FLUID_HANDLER || super.hasCapability(capability, facing);
    }

    @Nullable
    @Override
    public boolean canConnect(Direction direction, NetworkType type)
    {
        if (direction == null)
        {
            return false;
        }
        if (type == NetworkType.POWER)
        {
            return direction == this.getElectricInputDirection();
        }
        if (type == NetworkType.FLUID)
        {
            return direction == this.getPipeInputDirection();
        }
        return false;
    }

    @Override
    public Direction getElectricInputDirection()
    {
        switch (this.getSide(MachineSide.ELECTRIC_IN))
        {
            case RIGHT:
                return byIndex().getCounterClockWise();
            case REAR:
                return byIndex().getOpposite();
            case TOP:
                return Direction.UP;
            case BOTTOM:
                return Direction.DOWN;
            case LEFT:
            default:
                return byIndex().getClockWise();
        }
    }

    @Override
    public Direction getPipeInputDirection()
    {
        switch (this.getSide(MachineSide.PIPE_IN))
        {
            case RIGHT:
            default:
                return byIndex().getCounterClockWise();
            case REAR:
                return byIndex().getOpposite();
            case TOP:
                return Direction.UP;
            case BOTTOM:
                return Direction.DOWN;
            case LEFT:
                return byIndex().getClockWise();
        }
    }

    // ------------------
    // Added these methods and field to implement IMachineSides properly
    // ------------------
    @Override
    public MachineSide[] listConfigurableSides()
    {
        return new MachineSide[]
        {MachineSide.ELECTRIC_IN, MachineSide.PIPE_IN};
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
        return BlockFuelLoader.MACHINESIDES_RENDERTYPE;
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
