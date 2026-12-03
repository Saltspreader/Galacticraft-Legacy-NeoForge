/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.energy.tile;

import java.util.EnumSet;
import micdoodle8.mods.galacticraft.api.item.ElectricItemHelper;
import micdoodle8.mods.galacticraft.api.item.IItemElectric;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.api.transmission.grid.IElectricityNetwork;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.core.energy.EnergyConfigHandler;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

public abstract class TileBaseUniversalElectricalSource extends TileBaseUniversalElectrical
{
    protected TileBaseUniversalElectricalSource(BlockEntityType<?> type, BlockPos pos, BlockState state, String tileName)
    {
        super(type, pos, state, tileName);
    }

    /*
     * The main function to output energy each tick from a source. The source
     * will attempt to produce into its outputDirections whatever energy it has
     * available, and will reduce its stored energy by the amount which is in
     * fact used. Max output = this.storage.maxExtract.
     * @return The amount of energy that was used.
     */
    public float produce()
    {
        this.storage.maxExtractRemaining = this.storage.maxExtract;
        float produced = this.extractEnergyGC(null, this.produce(false), false);
        this.storage.maxExtractRemaining -= produced;
        if (this.storage.maxExtractRemaining < 0)
        {
            this.storage.maxExtractRemaining = 0;
        }
        return produced;
    }

    /*
     * Function to produce energy each tick into the outputs of a source. If
     * simulate is true, no energy is in fact transferred. Note: even if
     * simulate is false this does NOT reduce the source's own energy storage by
     * the amount produced, that needs to be done elsewhere See this.produce()
     * for an example.
     */
    public float produce(boolean simulate)
    {
        float amountProduced = 0;

        Level level = this.getLevel();
        if (level != null && !level.isClientSide())
        {
            EnumSet<Direction> outputDirections = this.getElectricalOutputDirections();

            BlockVec3 origin = new BlockVec3(this);
            float available = this.extractEnergyGC(null, this.getEnergyStoredGC(), true);
            for (Direction direction : outputDirections)
            {
                BlockEntity tileAdj = origin.getTileEntityOnSide(level, direction);

                if (tileAdj != null)
                {
                    float toSend = Math.min(available - amountProduced, this.getEnergyStoredGC() / outputDirections.size());
                    if (toSend <= 0)
                    {
                        break;
                    }

                    if (tileAdj instanceof TileBaseConductor conductor && conductor.canConnect(direction.getOpposite(), NetworkType.POWER))
                    {
                        IElectricityNetwork network = conductor.getNetwork();
                        if (network != null)
                        {
                            amountProduced += (toSend - network.produce(toSend, !simulate, this.tierGC, this));
                        }
                    } else if (tileAdj instanceof TileBaseUniversalElectrical)
                    {
                        amountProduced += ((TileBaseUniversalElectrical) tileAdj).receiveElectricity(direction.getOpposite(), toSend, this.tierGC, !simulate);
                    } else
                    {
                        amountProduced += EnergyUtil.otherModsEnergyTransfer(tileAdj, direction.getOpposite(), toSend, simulate);
                    }
                }
            }
        }

        return amountProduced;
    }

    public void recharge(ItemStack stack)
    {
        if (stack == null || stack.isEmpty() || stack.getCount() != 1)
        {
            return;
        }

        float maxExtract = this.storage.getMaxExtract();
        if (this.tierGC > 1)
        {
            this.storage.setMaxExtract(maxExtract * 2.5F);
        }

        try
        {
            float available = this.storage.extractEnergyGC(this.storage.getMaxExtract(), true);
            if (stack.getItem() instanceof IItemElectric)
            {
                this.storage.extractEnergyGC(ElectricItemHelper.chargeItem(stack, available), false);
            }
            else if (!EnergyConfigHandler.disableFEOutput)
            {
                float ratio = EnergyConfigHandler.TO_RF_RATIO;
                int limit = Mth.floor(available * ratio);
                stack.getCapability(ForgeCapabilities.ENERGY).ifPresent(battery ->
                    this.storage.extractEnergyGC(battery.receiveEnergy(limit, false) / ratio, false));
            }
        }
        finally
        {
            if (this.tierGC > 1)
            {
                this.storage.setMaxExtract(maxExtract);
            }
        }
    }

    @Override
    public float getProvide(Direction direction)
    {
        return this.canOutputEnergy(direction) ? this.storage.extractEnergyGC(Float.MAX_VALUE, true) : 0F;
    }

    public Direction getElectricOutputDirection()
    {
        return null;
    }
}
