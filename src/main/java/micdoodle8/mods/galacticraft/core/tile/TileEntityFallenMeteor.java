/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.blocks.BlockFallenMeteor;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class TileEntityFallenMeteor extends BlockEntity
{
    public static final int MAX_HEAT_LEVEL = 5000;
    private int heatLevel;

    public TileEntityFallenMeteor(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.FALLEN_METEOR.get(), pos, state);
        this.heatLevel = MAX_HEAT_LEVEL * state.getValue(BlockFallenMeteor.HEAT) / 10;
    }

    public void cool()
    {
        if (this.heatLevel > 0)
        {
            this.setHeatLevel(this.heatLevel - 1);
        }
    }

    public int getHeatLevel()
    {
        return this.heatLevel;
    }

    public void setHeatLevel(int heatLevel)
    {
        this.heatLevel = Mth.clamp(heatLevel, 0, MAX_HEAT_LEVEL);
        this.setChanged();
        if (this.level != null && !this.level.isClientSide())
        {
            BlockState state = this.getBlockState();
            int tint = Mth.ceil(this.heatLevel * 10F / MAX_HEAT_LEVEL);
            if (state.getValue(BlockFallenMeteor.HEAT) != tint)
            {
                this.level.setBlock(this.worldPosition, state.setValue(BlockFallenMeteor.HEAT, tint), Block.UPDATE_CLIENTS);
            }
        }
    }

    @Override
    protected void loadAdditional(ValueInput input)
    {
        super.loadAdditional(input);
        this.heatLevel = Mth.clamp(input.getIntOr("MeteorHeatLevel", 0), 0, MAX_HEAT_LEVEL);
    }

    @Override
    protected void saveAdditional(ValueOutput output)
    {
        super.saveAdditional(output);
        output.putInt("MeteorHeatLevel", this.heatLevel);
    }
}
