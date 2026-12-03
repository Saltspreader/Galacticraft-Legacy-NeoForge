/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.tile;

import java.util.List;

import micdoodle8.mods.galacticraft.core.fluid.GCProcessFluids;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.IFluidHandler.FluidAction;
import micdoodle8.mods.galacticraft.core.fluid.FluidRegistryLookup;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.neoforged.fml.LogicalSide;
import java.util.ArrayList;
import micdoodle8.mods.galacticraft.annotations.ForRemoval;
import micdoodle8.mods.galacticraft.annotations.ReplaceWith;
import micdoodle8.mods.galacticraft.api.tile.IDisableableMachine;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.api.transmission.tile.IOxygenReceiver;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.api.world.EnumAtmosphericGas;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseElectricBlockWithInventory;
import micdoodle8.mods.galacticraft.core.fluid.FluidNetwork;
import micdoodle8.mods.galacticraft.core.fluid.NetworkHelper;
import micdoodle8.mods.galacticraft.core.items.ItemCanisterGeneric;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.FluidUtil;
import micdoodle8.mods.galacticraft.core.wrappers.IFluidHandlerWrapper;
import micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems;
import micdoodle8.mods.galacticraft.planets.asteroids.items.ItemAtmosphericValve;
import micdoodle8.mods.galacticraft.planets.mars.blocks.BlockMachineMarsT2;
import micdoodle8.mods.miccore.Annotations.NetworkedField;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.templates.FluidTank;
import micdoodle8.mods.galacticraft.core.wrappers.FluidTankSnapshot;

public class TileEntityGasLiquefier extends TileBaseElectricBlockWithInventory implements IDisableableMachine, IFluidHandlerWrapper, IOxygenReceiver
{

    private final int tankCapacity = 2000;
    public static final int OUTPUT_PER_SECOND = 1;
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public FluidTank gasTank = new FluidTank(this.tankCapacity * 2);
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public FluidTank liquidTank = new FluidTank(this.tankCapacity);

    public int processTimeRequired = 3;
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public int processTicks = -10;
    private int airProducts = -1;

    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public int gasTankType = -1;
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public int fluidTankType = -1;

    public enum TankGases
    {

        METHANE(0, "methane", ConfigManagerCore.useOldFuelFluidID ? "fuelgc" : "fuel"), OXYGEN(1, "oxygen", "liquidoxygen"), NITROGEN(2, "nitrogen", "liquidnitrogen"), ARGON(3, "argon", "liquidargon"), AIR(4, "atmosphericgases", "xxyyzz");

        int index;
        String gas;
        String liquid;

        TankGases(int id, String fluidname, String outputname)
        {
            this.index = id;
            this.gas = fluidname;
            this.liquid = outputname;
        }
    }

    public TileEntityGasLiquefier(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.GAS_LIQUEFIER.get(), pos, state, "tile.mars_machine.4.name");
        this.storage.setMaxExtract(ConfigManagerCore.hardMode ? 90 : 60);
        this.setTierGC(2);
        this.inventory = NonNullList.withSize(3, ItemStack.EMPTY);
    }

    @Override
    public void setRemoved()
    {
        super.setRemoved();
    }

    @Override
    public void update()
    {
        super.update();

        if (this.airProducts == -1)
        {
            this.airProducts = this.getAirProducts();
        }

        if (!this.getLevel().isClientSide())
        {
            FluidStack currentgas = this.gasTank.getFluid();
            if (currentgas == null || currentgas.getAmount() <= 0)
            {
                this.gasTankType = -1;
            } else
            {
                this.gasTankType = this.getIdFromName(FluidRegistryLookup.name(currentgas.getFluid()));
            }

            // If somehow it has air in an airless dimension, flush it out
            if (this.airProducts == 0 && this.gasTankType == TankGases.AIR.index)
            {
                this.gasTank.drain(this.gasTank.getFluidAmount(), FluidAction.EXECUTE);
            }

            FluidStack currentLiquid = this.liquidTank.getFluid();
            if (currentLiquid == null || currentLiquid.getAmount() == 0)
            {
                this.fluidTankType = -1;
            } else
            {
                this.fluidTankType = this.getProductIdFromName(FluidRegistryLookup.name(currentLiquid.getFluid()));
            }

            // First, see if any gas needs to be put into the gas storage
            ItemStack inputCanister = getInventory().get(1);
            if (!inputCanister.isEmpty())
            {
                if (inputCanister.getItem() instanceof ItemAtmosphericValve && this.airProducts > 0)
                {
                    // Air -> Air tank
                    if (this.gasTankType == -1 || (this.gasTankType == TankGases.AIR.index && this.gasTank.getFluid().getAmount() < this.gasTank.getCapacity()))
                    {
                        BlockState stateAbove = this.getLevel().getBlockState(getBlockPos().above());
                        if (stateAbove.isAir() && stateAbove.getBlock() != GCBlocks.breatheableAir && stateAbove.getBlock() != GCBlocks.brightBreatheableAir)
                        {
                            FluidStack gcAtmosphere = FluidRegistryLookup.stack(TankGases.AIR.gas, 4);
                            this.gasTank.fill(gcAtmosphere, FluidAction.EXECUTE);
                            this.gasTankType = TankGases.AIR.index;
                        }
                    }
                } else if (inputCanister.getItem() instanceof ItemCanisterGeneric)
                {
                    int amount = ItemCanisterGeneric.EMPTY - GCItemData.variant(inputCanister);
                    if (amount > 0)
                    {
                        Item canisterType = inputCanister.getItem();
                        FluidStack canisterGas = null;
                        int factor = 1;
                        if (this.gasTankType <= 0 && canisterType == AsteroidsItems.methaneCanister)
                        {
                            this.gasTankType = TankGases.METHANE.index;
                            canisterGas = FluidRegistryLookup.stack(TankGases.METHANE.gas, amount);
                        }
                        if ((this.gasTankType == TankGases.OXYGEN.index || this.gasTankType == -1) && canisterType == AsteroidsItems.canisterLOX)
                        {
                            this.gasTankType = TankGases.OXYGEN.index;
                            canisterGas = FluidRegistryLookup.stack(TankGases.OXYGEN.gas, amount * 2);
                            factor = 2;
                        }
                        if ((this.gasTankType == TankGases.NITROGEN.index || this.gasTankType == -1) && canisterType == AsteroidsItems.canisterLN2)
                        {
                            this.gasTankType = TankGases.NITROGEN.index;
                            canisterGas = FluidRegistryLookup.stack(TankGases.NITROGEN.gas, amount * 2);
                            factor = 2;
                        }

                        if (canisterGas != null)
                        {
                            int used = this.gasTank.fill(canisterGas, FluidAction.EXECUTE) / factor;
                            if (used == amount)
                            {
                                getInventory().set(1, GCItemData.fromLegacyMetadata(GCItems.oilCanister, 1, ItemCanisterGeneric.EMPTY));
                            } else
                            {
                                getInventory().set(1, GCItemData.fromLegacyMetadata(canisterType, 1, ItemCanisterGeneric.EMPTY - amount + used));
                            }
                        }
                    }
                } else
                {
                    FluidStack liquid = micdoodle8.mods.galacticraft.core.compat.transfer.fluids.FluidUtil.getFluidContained(inputCanister).orElse(FluidStack.EMPTY);
                    if (liquid != null && liquid.getAmount() > 0)
                    {
                        String inputName = FluidRegistryLookup.name(liquid);
                        // Methane -> Methane tank
                        if (this.gasTankType <= 0 && inputName.contains("methane"))
                        {
                            if (currentgas == null || currentgas.getAmount() + liquid.getAmount() <= this.gasTank.getCapacity())
                            {
                                FluidStack gcMethane = FluidRegistryLookup.stack(TankGases.METHANE.gas, liquid.getAmount());
                                this.gasTank.fill(gcMethane, FluidAction.EXECUTE);
                                this.gasTankType = 0;
                                ItemStack stack = FluidUtil.getUsedContainer(inputCanister);
                                getInventory().set(1, stack == null ? ItemStack.EMPTY : stack);
                            }
                            // Oxygen -> Oxygen tank
                        } else if ((this.gasTankType == TankGases.OXYGEN.index || this.gasTankType == -1) && inputName.contains("oxygen"))
                        {
                            int tankedAmount = liquid.getAmount() * (inputName.contains("liquid") ? 2 : 1);
                            if (currentgas == null || currentgas.getAmount() + tankedAmount <= this.gasTank.getCapacity())
                            {
                                FluidStack gcgas = FluidRegistryLookup.stack(TankGases.OXYGEN.gas, tankedAmount);
                                this.gasTank.fill(gcgas, FluidAction.EXECUTE);
                                this.gasTankType = TankGases.OXYGEN.index;
                                ItemStack stack = FluidUtil.getUsedContainer(inputCanister);
                                getInventory().set(1, stack == null ? ItemStack.EMPTY : stack);
                            }
                            // Nitrogen -> Nitrogen tank
                        } else if ((this.gasTankType == TankGases.NITROGEN.index || this.gasTankType == -1) && inputName.contains("nitrogen"))
                        {
                            int tankedAmount = liquid.getAmount() * (inputName.contains("liquid") ? 2 : 1);
                            if (currentgas == null || currentgas.getAmount() + tankedAmount <= this.gasTank.getCapacity())
                            {
                                FluidStack gcgas = FluidRegistryLookup.stack(TankGases.NITROGEN.gas, tankedAmount);
                                this.gasTank.fill(gcgas, FluidAction.EXECUTE);
                                this.gasTankType = TankGases.NITROGEN.index;
                                ItemStack stack = FluidUtil.getUsedContainer(inputCanister);
                                getInventory().set(1, stack == null ? ItemStack.EMPTY : stack);
                            }
                        }
                    }
                }
            }

            // Now see if any liquids from the output tanks need to be put into the output slot
            checkFluidTankTransfer(2, this.liquidTank);

            if (this.hasEnoughEnergyToRun && this.canProcess())
            {
                // 50% extra speed boost for Tier 2 machine if powered by Tier 2 power
                if (this.tierGC == 2)
                {
                    this.processTimeRequired = Math.max(1, 4 - this.poweredByTierGC);
                }

                if (this.processTicks <= 0)
                {
                    this.processTicks = this.processTimeRequired;
                } else
                {
                    if (--this.processTicks <= 0)
                    {
                        this.doLiquefaction();
                        this.processTicks = this.canProcess() ? this.processTimeRequired : 0;
                    }
                }
            } else
            {
                if (this.processTicks > 0)
                {
                    this.processTicks = 0;
                } else if (--this.processTicks <= -10)
                {
                    this.processTicks = -10;
                }
            }
            this.produceOutput(this.getGasInputDirection().getOpposite());

        }

    }

    private void checkFluidTankTransfer(int slot, FluidTank tank)
    {
        if (FluidUtil.isValidContainer(this.getInventory().get(slot)))
        {
            final FluidStack liquid = tank.getFluid();

            if (liquid != null && liquid.getAmount() > 0)
            {
                String liquidname = FluidRegistryLookup.name(liquid.getFluid());
                if (liquidname.startsWith("fuel"))
                {
                    FluidUtil.tryFillContainerFuel(tank, this.getInventory(), slot);
                } else if (liquidname.equals(TankGases.OXYGEN.liquid))
                {
                    FluidUtil.tryFillContainer(tank, liquid, this.getInventory(), slot, AsteroidsItems.canisterLOX);
                } else if (liquidname.equals(TankGases.NITROGEN.liquid))
                {
                    FluidUtil.tryFillContainer(tank, liquid, this.getInventory(), slot, AsteroidsItems.canisterLN2);
                }
            }
        } else if (!this.getInventory().get(slot).isEmpty() && this.getInventory().get(slot).getItem() instanceof ItemAtmosphericValve)
        {
            tank.drain(4, FluidAction.EXECUTE);
        }
    }

    public int getIdFromName(String gasname)
    {
        for (TankGases type : TankGases.values())
        {
            if (type.gas.equals(gasname))
            {
                return type.index;
            }
        }

        return -1;
    }

    public int getProductIdFromName(String gasname)
    {
        for (TankGases type : TankGases.values())
        {
            if (type.liquid.equals(gasname))
            {
                return type.index;
            }
        }

        return -1;
    }

    public int getScaledGasLevel(int i)
    {
        return !this.gasTank.isEmpty() ? this.gasTank.getFluid().getAmount() * i / this.gasTank.getCapacity() : 0;
    }

    public int getScaledFuelLevel(int i)
    {
        return !this.liquidTank.isEmpty() ? this.liquidTank.getFluid().getAmount() * i / this.liquidTank.getCapacity() : 0;
    }

    public boolean canProcess()
    {
        if (this.gasTank.isEmpty() || this.gasTank.getFluid().getAmount() <= 0 || this.getDisabled(0))
        {
            return false;
        }

        if (this.fluidTankType == -1)
        {
            return true;
        }

        boolean tank1HasSpace = this.liquidTank.getFluidAmount() < this.liquidTank.getCapacity();

        if (this.gasTankType == TankGases.AIR.index)
        {
            int airProducts = this.airProducts;
            do
            {
                int thisProduct = (airProducts & 15) - 1;
                if (thisProduct == this.fluidTankType && tank1HasSpace)
                {
                    return true;
                }
                airProducts = airProducts >> 4;
            } while (airProducts > 0);
            return false;
        }

        return (this.gasTankType == this.fluidTankType && tank1HasSpace);
    }

    public int getAirProducts()
    {
        if (this.getLevel().dimension().equals(Level.OVERWORLD))
        {
            return 35;
        }
        var body = GalaxyRegistry.getCelestialBodyFromDimensionID(GCCoreUtil.getDimensionID(this.getLevel()));
        if (body != null)
        {
            int result = 0;
            ArrayList<EnumAtmosphericGas> atmos = body.atmosphere.composition;
            if (atmos.size() > 0)
            {
                result = this.getIdFromName(atmos.get(0).name().toLowerCase()) + 1;
            }
            if (atmos.size() > 1)
            {
                result += 16 * (this.getIdFromName(atmos.get(1).name().toLowerCase()) + 1);
            }
            if (atmos.size() > 2)
            {
                result += 256 * (this.getIdFromName(atmos.get(2).name().toLowerCase()) + 1);
            }

            return result;
        }

        return 35;
    }

    public void doLiquefaction()
    {
        // Can't be called if the gasTank fluid is null
        final int gasAmount = this.gasTank.getFluid().getAmount();
        if (gasAmount == 0)
        {
            return;
        }

        if (this.gasTankType == TankGases.AIR.index)
        {
            int airProducts = this.airProducts;
            int amountToDrain = Math.min(gasAmount / 2, (airProducts > 15) ? 2 : 3);
            if (amountToDrain == 0)
            {
                amountToDrain = 1;
            }

            do
            {
                int thisProduct = (airProducts & 15) - 1;
                // -1 indicates a gas which can't be liquefied (e.g. Carbon Dioxide)
                if (thisProduct >= 0)
                {
                    this.gasTank.drain(this.placeIntoFluidTanks(thisProduct, amountToDrain) * 2, FluidAction.EXECUTE);
                }
                airProducts = airProducts >> 4;
                amountToDrain = amountToDrain >> 1;
                if (amountToDrain == 0)
                {
                    amountToDrain = 1;
                }
            } while (airProducts > 0);
        } else
        {
            if (gasAmount == 1)
            {
                this.gasTank.drain(this.placeIntoFluidTanks(this.gasTankType, 1), FluidAction.EXECUTE);
            } else
            {
                this.gasTank.drain(this.placeIntoFluidTanks(this.gasTankType, Math.min(gasAmount / 2, 3)) * 2, FluidAction.EXECUTE);
            }
        }
    }

    private int placeIntoFluidTanks(int thisProduct, int amountToDrain)
    {
        final int fuelSpace = this.liquidTank.getCapacity() - this.liquidTank.getFluidAmount();

        if ((thisProduct == this.fluidTankType || this.fluidTankType == -1) && fuelSpace > 0)
        {
            if (amountToDrain > fuelSpace)
            {
                amountToDrain = fuelSpace;
            }
            this.liquidTank.fill(FluidRegistryLookup.stack(TankGases.values()[thisProduct].liquid, amountToDrain), FluidAction.EXECUTE);
            this.fluidTankType = thisProduct;
        } else
        {
            amountToDrain = 0;
        }
        return amountToDrain;
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);
        this.processTicks = nbt.getIntOr("smeltingTicks", 0);

        if (nbt.read("gasTank", ExtraCodecs.NBT).isPresent())
        {
            this.gasTank.readFromNBT(nbt.read("gasTank", CompoundTag.CODEC).orElseGet(CompoundTag::new));
        }

        if (nbt.read("liquidTank", ExtraCodecs.NBT).isPresent())
        {
            this.liquidTank.readFromNBT(nbt.read("liquidTank", CompoundTag.CODEC).orElseGet(CompoundTag::new));
        }

    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        nbt.putInt("smeltingTicks", this.processTicks);

        if (!this.gasTank.isEmpty())
        {
            nbt.store("gasTank", ExtraCodecs.NBT, this.gasTank.writeToNBT(new CompoundTag()));
        }

        if (!this.liquidTank.isEmpty())
        {
            nbt.store("liquidTank", ExtraCodecs.NBT, this.liquidTank.writeToNBT(new CompoundTag()));
        }

    }

    @Override
    public boolean hasCustomName()
    {
        return true;
    }

    // ISidedInventory Implementation:

    @Override
    public int[] getSlotsForFace(Direction side)
    {
       
       
        return side == Direction.UP ? new int[] { 0 } : new int[] { 0, 1, 2 };
    }

    @Override
    public boolean canPlaceItemThroughFace(int slotID, ItemStack itemstack, Direction side)
    {
        if (this.canPlaceItem(slotID, itemstack))
        {
            switch (slotID)
            {
                case 0:
                    return ItemElectricBase.isElectricItemCharged(itemstack);
                case 1:
                    return FluidUtil.isMethaneContainerAny(itemstack);
                case 2:
                    return FluidUtil.isEmptyContainerFor(itemstack, this.liquidTank.getFluid());

                default:
                    return false;
            }
        }
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int slotID, ItemStack itemstack, Direction side)
    {
        switch (slotID)
        {
            case 0:
                return ItemElectricBase.isElectricItemEmpty(itemstack);
            case 1:
                return FluidUtil.isEmptyContainer(itemstack);
            case 2:
        
                return FluidUtil.isFullContainer(itemstack);

            default:
                return false;
        }
    }

    @Override
    public boolean canPlaceItem(int slotID, ItemStack itemstack)
    {
        switch (slotID)
        {
            case 0:
                return ItemElectricBase.isElectricItem(itemstack);
            case 1:
            case 2:
            
                return FluidUtil.isValidContainer(itemstack);
        }

        return false;
    }

    @Override
    public boolean shouldUseEnergy()
    {
        return this.canProcess();
    }

    @Override
    public double getPacketRange()
    {
        return 320.0D;
    }

    @Override
    public Direction getElectricInputDirection()
    {
        return Direction.DOWN;
    }

    @Override
    public boolean canDrain(Direction from, Fluid fluid)
    {


        if (from == getGasInputDirection().getOpposite())
        {
            return !this.liquidTank.isEmpty() && this.liquidTank.getFluidAmount() > 0;
        }

        return false;
    }

    @Override
    public FluidStack drain(Direction from, FluidStack resource, boolean doDrain)
    {


        if (from == getGasInputDirection().getOpposite())
        {
            if (resource != null && FluidStack.isSameFluidSameComponents(resource, this.liquidTank.getFluid()))
            {
                return this.liquidTank.drain(resource.getAmount(), doDrain ? FluidAction.EXECUTE : FluidAction.SIMULATE);
            }
        }

        return null;
    }

    @Override
    public FluidStack drain(Direction from, int maxDrain, boolean doDrain)
    {


        if (from == getGasInputDirection().getOpposite())
        {
            return this.liquidTank.drain(maxDrain, doDrain ? FluidAction.EXECUTE : FluidAction.SIMULATE);
        }

        return null;
    }

    @Override
    public boolean canFill(Direction from, Fluid fluid)
    {
        if (from.equals(this.getGasInputDirection()))
        {
            // Can fill with gases
            return fluid == null || this.getIdFromName(FluidRegistryLookup.name(fluid)) > -1;
        }

        return false;
    }

    @Override
    public int fill(Direction from, FluidStack resource, boolean doFill)
    {
        int used = 0;

        if (resource != null && this.canFill(from, resource.getFluid()))
        {
            int type = this.getIdFromName(FluidRegistryLookup.name(resource));

            if (this.gasTankType == -1 || (this.gasTankType == type && this.gasTank.getFluidAmount() < this.gasTank.getCapacity()))
            {
                used = this.gasTank.fill(resource, doFill ? FluidAction.EXECUTE : FluidAction.SIMULATE);
            }
        }

        return used;
    }

    @Override
    public List<FluidTank> getTransferTanks()
    {
        return List.of(gasTank, liquidTank);
    }

    @Override
    public FluidTankSnapshot[] getTankInfo(Direction from)
    {
        FluidTankSnapshot[] tankInfo = new FluidTankSnapshot[] {};

        if (from == this.getGasInputDirection())
        {
            tankInfo = new FluidTankSnapshot[] {new FluidTankSnapshot(this.gasTank)};
        }

        if (getGasInputDirection().getOpposite() == from)
        {
            tankInfo = new FluidTankSnapshot[] {new FluidTankSnapshot(this.liquidTank)};
        }

        return tankInfo;
    }

    @Override
    public boolean shouldPullOxygen()
    {
        return this.gasTankType == -1 || (this.gasTankType == 1 && this.gasTank.getFluidAmount() < this.gasTank.getCapacity());
    }

    @Override
    public int receiveOxygen(Direction from, int receive, boolean doReceive)
    {
        if (from == this.getGasInputDirection() && this.shouldPullOxygen())
        {
            // Special conversion ratio for breathable air
            float conversion = 2F * Constants.LOX_GAS_RATIO;
            FluidStack fluidToFill = new FluidStack(GCProcessFluids.OXYGEN.get(), (int) (receive * conversion));
            int used = Mth.ceil(this.gasTank.fill(fluidToFill, doReceive ? FluidAction.EXECUTE : FluidAction.SIMULATE) / conversion);
            return used;
        }

        return 0;
    }

    @Override
    public int provideOxygen(Direction from, int request, boolean doProvide)
    {
        return 0;
    }

    @Override
    public int getOxygenRequest(Direction direction)
    {
        return this.receiveOxygen(direction, 1000000, false);
    }

    @Override
    public int getOxygenProvide(Direction direction)
    {
        return 0;
    }

    @Override
    public boolean canConnect(Direction direction, NetworkType type)
    {
        if (direction == null)
        {
            return false;
        }

        if (type == NetworkType.FLUID)
        {
            return direction == getGasInputDirection() || direction == this.getGasInputDirection().getOpposite() || direction == this.getGasInputDirection().getClockWise();
        }

        if (type == NetworkType.POWER)
        {
            return direction == Direction.DOWN;
        }

        return false;
    }

    @Override
    public Direction byIndex()
    {
        BlockState state = this.getLevel().getBlockState(getBlockPos());
        if (state.getBlock() instanceof BlockMachineMarsT2)
        {
            return state.getValue(BlockMachineMarsT2.FACING);
        }
        return Direction.NORTH;
    }

    public Direction getGasInputDirection()
    {
        return this.byIndex().getClockWise();
    }

    private boolean produceOutput(Direction outputDirection)
    {
        // Used produceOutput() function from TileEntityMethaneSynthesizer as reference for this one

        int provide = Math.min(this.liquidTank.getFluidAmount(), TileEntityGasLiquefier.OUTPUT_PER_SECOND);

        if (provide > 0)
        {
            BlockEntity outputTile = new BlockVec3(this).getTileEntityOnSide(this.getLevel(), outputDirection);
            FluidNetwork outputNetwork = NetworkHelper.getFluidNetworkFromTile(outputTile, outputDirection);

            if (outputNetwork != null)
            {
                int fuelRequested = outputNetwork.getRequest();

                if (fuelRequested > 0)
                {
                    int usedFuel = outputNetwork.emitToBuffer(this.liquidTank.getFluid().copyWithAmount(provide), true);
                    this.liquidTank.drain(usedFuel, FluidAction.EXECUTE);

                    return true;
                }
            }
        }

        return false;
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