/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */
package micdoodle8.mods.galacticraft.core.tile;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraftforge.fml.LogicalSide;
import java.util.EnumSet;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.Items;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;


import micdoodle8.mods.miccore.Annotations.NetworkedField;

import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.api.transmission.tile.IConnector;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachineBase;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseUniversalElectricalSource;
import micdoodle8.mods.galacticraft.core.inventory.IInventoryDefaults;
import micdoodle8.mods.galacticraft.core.util.ItemUtil;

public class TileEntityCoalGenerator extends TileBaseUniversalElectricalSource implements IInventoryDefaults, WorldlyContainer, IConnector
{
    //
    // New energy rates:
    //
    // Tier 1 machine typically consumes 600 gJ/s = 30 gJ/t
    // Coal generator on max heat can power up to 4 Tier 1 machines
    // (fewer if one of them is an Electric Furnace)
    // Basic solar gen in full sun can power 1 Tier 1 machine
    // 1 lump of coal is equivalent to 38400 gJ
    // because on max heat it produces 120 gJ/t over 320 ticks
    // Below the min_generate, all heat is wasted
    // At max generate, 100% efficient conversion coal energy -> electric makes
    // 120 gJ/t
    public static final int    MAX_GENERATE_GJ_PER_TICK = 150;
    public static final int    MIN_GENERATE_GJ_PER_TICK = 30;
    private static final float BASE_ACCELERATION        = 0.3f;
    public float               prevGenerateWatts        = 0;
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public float               heatGJperTick            = 0;
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public int                 itemCookTime             = 0;

    public TileEntityCoalGenerator(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.COAL_GENERATOR.get(), pos, state, "tile.machine.0.name");
        this.storage.setMaxExtract(MAX_GENERATE_GJ_PER_TICK - MIN_GENERATE_GJ_PER_TICK);
        this.inventory = NonNullList.withSize(1, ItemStack.EMPTY);
    }

    @Override
    public void update()
    {
        if (!this.getLevel().isClientSide() && this.heatGJperTick - TileEntityCoalGenerator.MIN_GENERATE_GJ_PER_TICK > 0)
        {
            this.receiveEnergyGC(null, (this.heatGJperTick - TileEntityCoalGenerator.MIN_GENERATE_GJ_PER_TICK), false);
        }
        super.update();
        if (!this.getLevel().isClientSide())
        {
            if (this.itemCookTime > 0)
            {
                this.itemCookTime--;
                this.heatGJperTick = Math.min(this.heatGJperTick + Math.max(this.heatGJperTick * 0.005F, TileEntityCoalGenerator.BASE_ACCELERATION), TileEntityCoalGenerator.MAX_GENERATE_GJ_PER_TICK);
            }
            if (this.itemCookTime <= 0)
            {
                int burnTime = fuelTicks(this.getItem(0));
                if (burnTime > 0)
                {
                    this.itemCookTime = burnTime;
                    this.removeItem(0, 1);
                }
            }
            this.produce();
            if (this.itemCookTime <= 0)
            {
                this.heatGJperTick = Math.max(this.heatGJperTick - 0.3F, 0);
            }
            this.heatGJperTick = Math.min(Math.max(this.heatGJperTick, 0.0F), this.getMaxEnergyStoredGC());
        }
    }

    public static int fuelTicks(ItemStack stack)
    {
        if (stack.isEmpty())
        {
            return 0;
        }
        if (stack.is(Items.COAL))
        {
            return 320;
        }
        if (stack.is(Items.CHARCOAL))
        {
            return 160;
        }
        if (stack.is(Items.COAL_BLOCK))
        {
            return 3200;
        }
        if (ItemUtil.isOre(stack) || stack.is(Items.COAL_ORE) || stack.is(Items.DEEPSLATE_COAL_ORE))
        {
            return 0;
        }
        if (ItemUtil.hasOreDictSuffix(stack, "charcoal"))
        {
            return ItemUtil.isBlock(stack) ? 1600 : ItemUtil.isDust(stack) ? 120 : 160;
        }
        if (ItemUtil.hasOreDictSuffix(stack, "coal"))
        {
            return ItemUtil.isBlock(stack) ? 3200 : ItemUtil.isDust(stack) ? 220 : 320;
        }
        return 0;
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);
        this.itemCookTime = nbt.getIntOr("itemCookTime", 0);
        this.heatGJperTick = nbt.getFloatOr("generateRate", nbt.getIntOr("generateRateInt", 0));
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        nbt.putInt("itemCookTime", this.itemCookTime);
        nbt.putFloat("generateRate", this.heatGJperTick);
    }

    @Override
    public boolean canPlaceItem(int slotID, ItemStack itemstack)
    {
        return slotID == 0 && fuelTicks(itemstack) > 0;
    }

    @Override
    public int[] getSlotsForFace(Direction side)
    {
        return new int[] {0};
    }

    @Override
    public boolean canTakeItemThroughFace(int slotID, ItemStack itemstack, Direction direction)
    {
        return slotID == 0;
    }

    @Override
    public float receiveElectricity(Direction from, float energy, int tier, boolean doReceive)
    {
        return 0;
    }

    @Override
    public EnumSet<Direction> getElectricalInputDirections()
    {
        return EnumSet.noneOf(Direction.class);
    }

    @Override
    public EnumSet<Direction> getElectricalOutputDirections()
    {
        return EnumSet.of(this.getElectricOutputDirection());
    }

    public Direction byIndex()
    {
        return BlockMachineBase.byIndex(this.getLevel().getBlockState(getBlockPos()));
    }

    @Override
    public Direction getElectricOutputDirection()
    {
        return byIndex().getClockWise();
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
}
