/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import net.minecraft.core.Direction;

public class TileEntitySolarArrayModule extends TileEntitySolarTransmitter
{

    public TileEntitySolarArrayModule(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.SOLAR_ARRAY_MODULE.get(), pos, state, "container.solar_array_module.name");
    }

    @Override
    public int[] getSlotsForFace(Direction side)
    {
        return new int[0];
    }

    @Override
    public boolean canConnect(Direction direction, NetworkType type)
    {
        return type == NetworkType.SOLAR_MODULE && direction.getAxis() != Direction.Axis.Y;
    }

    @Override
    public boolean isNetworkedTile()
    {
        return false;
    }

    @Override
    public void saveAdditional(ValueOutput compound)
    {
        super.saveAdditional(compound);
    }

    @Override
    public void loadAdditional(ValueInput compound)
    {
        super.loadAdditional(compound);
    }

    @Override
    public boolean canTransmit()
    {
        return true;
    }

    protected boolean handleInventory()
    {
        return false;
    }
}
