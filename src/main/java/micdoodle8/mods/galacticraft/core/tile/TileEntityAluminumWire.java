/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.blocks.BlockAluminumWire;
import micdoodle8.mods.galacticraft.core.blocks.BlockEnclosed;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.nbt.CompoundTag;


import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseUniversalConductor;


public class TileEntityAluminumWire extends TileBaseUniversalConductor
{

    public int tier;

    public TileEntityAluminumWire(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.ALUMINUM_WIRE.get(), pos, state);
        if (state.hasProperty(BlockAluminumWire.WIRE_TYPE))
        {
            this.tier = 1 + state.getValue(BlockAluminumWire.WIRE_TYPE).getMeta() % 2;
        }
        else if (state.hasProperty(BlockEnclosed.TYPE))
        {
            this.tier = state.getValue(BlockEnclosed.TYPE) == BlockEnclosed.EnumEnclosedBlockType.ALUMINUM_WIRE_HEAVY ? 2 : 1;
        }
        else
        {
            this.tier = 2;
        }
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);
        this.tier = nbt.getIntOr("tier", this.tier);
        // For legacy worlds (e.g. converted from 1.6.4)
        if (this.tier == 0)
        {
            this.tier = 1;
        }
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        nbt.putInt("tier", this.tier);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries)
    {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public int getTierGC()
    {
        return this.tier;
    }
}
