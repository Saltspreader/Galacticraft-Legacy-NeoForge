/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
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

import micdoodle8.mods.galacticraft.api.item.IItemElectricBase;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.api.transmission.tile.IConnector;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachineBase;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachineTiered;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseUniversalElectricalSource;
import micdoodle8.mods.galacticraft.core.inventory.IInventoryDefaults;

public class TileEntityEnergyStorageModule extends TileBaseUniversalElectricalSource implements WorldlyContainer, IInventoryDefaults, IConnector, IMachineSides
{

    private final static float BASE_CAPACITY = 500000;
    private final static float TIER2_CAPACITY = 2500000;

    public final Set<Player> playersUsing = new HashSet<Player>();
    public int scaledEnergyLevel;
    public int lastScaledEnergyLevel;
    private float lastEnergy = 0;

    /*
     * @param tier: 1 = Electric Furnace 2 = Electric Arc Furnace
     */
    public TileEntityEnergyStorageModule(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.ENERGY_STORAGE_MODULE.get(), pos, state,
            state.getValue(BlockMachineTiered.TYPE).getTranslationKey() + ".name");
        this.configureTier(state.getValue(BlockMachineTiered.TYPE) == BlockMachineTiered.EnumTieredMachineType.STORAGE_CLUSTER ? 2 : 1);
    }

    private void configureTier(int tier)
    {
        this.inventory = NonNullList.withSize(2, ItemStack.EMPTY);
        if (tier == 1)
        {
            // Designed so that Tier 1 Energy Storage can power up to 10 Tier 1
            // machines
            this.storage.setCapacity(BASE_CAPACITY);
            this.storage.setMaxExtract(300);
            return;
        }

        this.setTier2();
    }

    private void setTier2()
    {
        this.storage.setCapacity(TIER2_CAPACITY);
        this.storage.setMaxExtract(1800);
        this.setTierGC(2);
    }

    @Override
    public void update()
    {
        float energy = this.storage.getEnergyStoredGC();
        if (this.getTierGC() == 1 && !this.getLevel().isClientSide())
        {
            if (this.lastEnergy - energy > this.storage.getMaxExtract() - 1)
            {
                // Deplete faster if being drained at maximum output
                this.storage.extractEnergyGC(25, false);
            }
        }
        this.lastEnergy = energy;

        super.update();

        this.scaledEnergyLevel = (int) Math.floor((this.getEnergyStoredGC() + 49) * 16 / this.getMaxEnergyStoredGC());

        if (this.scaledEnergyLevel != this.lastScaledEnergyLevel)
        {
            this.getLevel().getLightEngine().checkBlock(this.getBlockPos());
        }

        if (!this.getLevel().isClientSide())
        {
            this.recharge(this.getInventory().get(0));
            this.discharge(this.getInventory().get(1));
        }

        if (!this.getLevel().isClientSide())
        {
            this.produce();
        }

        this.lastScaledEnergyLevel = this.scaledEnergyLevel;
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
        if (this.tierGC == 1 && this.storage.getEnergyStoredGC() > BASE_CAPACITY)
        {
            this.storage.setEnergyStored(BASE_CAPACITY);
        }

        super.saveAdditional(nbt);

        this.addMachineSidesToNBT(nbt); // Needed by IMachineSides

    }

    @Override
    public int getMaxStackSize()
    {
        return 1;
    }

    @Override
    public int[] getSlotsForFace(Direction side)
    {
        return new int[0];
    }

    @Override
    public boolean canPlaceItem(int slotID, ItemStack itemstack)
    {
        return ItemElectricBase.isElectricItem(itemstack);
    }

//    @Override
//    public int[] getAccessibleSlotsFromSide(int slotID)
//    {
//        return new int[] { 0, 1 };
//    }

    @Override
    public boolean canPlaceItemThroughFace(int slotID, ItemStack itemstack, Direction side)
    {
        if (itemstack.getItem() instanceof IItemElectricBase)
        {
            if (slotID == 0)
            {
                return ((IItemElectricBase) itemstack.getItem()).getTransfer(itemstack) > 0;
            } else if (slotID == 1)
            {
                return ((IItemElectricBase) itemstack.getItem()).getElectricityStored(itemstack) > 0;
            }
        }
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int slotID, ItemStack itemstack, Direction side)
    {
        if (itemstack.getItem() instanceof IItemElectricBase)
        {
            if (slotID == 0)
            {
                return ((IItemElectricBase) itemstack.getItem()).getTransfer(itemstack) <= 0;
            } else if (slotID == 1)
            {
                return ((IItemElectricBase) itemstack.getItem()).getElectricityStored(itemstack) <= 0 || this.getEnergyStoredGC() >= this.getMaxEnergyStoredGC();
            }
        }

        return false;

    }

    @Override
    public EnumSet<Direction> getElectricalInputDirections()
    {
        return EnumSet.of(getElectricInputDirection());
    }

    @Override
    public EnumSet<Direction> getElectricalOutputDirections()
    {
        return EnumSet.of(getElectricOutputDirection());
    }

    @Override
    public boolean canConnect(Direction direction, NetworkType type)
    {
        if (direction == null || type != NetworkType.POWER)
        {
            return false;
        }

        return getElectricalInputDirections().contains(direction) || getElectricalOutputDirections().contains(direction);
    }

    @Override
    public Direction byIndex()
    {
        return BlockMachineBase.byIndex(this.getLevel().getBlockState(getBlockPos()));
    }

    @Override
    public Direction getElectricInputDirection()
    {
        switch (this.getSide(MachineSide.ELECTRIC_IN))
        {
            case LEFT:
                return byIndex().getClockWise();
            case REAR:
                return byIndex().getOpposite();
            case TOP:
                return Direction.UP;
            case BOTTOM:
                return Direction.DOWN;
            case RIGHT:
            default:
                return byIndex().getCounterClockWise();
        }
    }

    @Override
    public Direction getElectricOutputDirection()
    {
        switch (this.getSide(MachineSide.ELECTRIC_OUT))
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

    // ------------------
    // Added these methods and field to implement IMachineSides properly
    // ------------------
    @Override
    public MachineSide[] listConfigurableSides()
    {
        return new MachineSide[]
        {MachineSide.ELECTRIC_IN, MachineSide.ELECTRIC_OUT};
    }

    @Override
    public Face[] listDefaultFaces()
    {
        return new Face[]
        {Face.RIGHT, Face.LEFT};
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
        return BlockMachineTiered.MACHINESIDES_RENDERTYPE;
    }
    // ------------------END OF IMachineSides implementation
}
