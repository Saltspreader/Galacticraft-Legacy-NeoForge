/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;

public class TileEntityAirLock extends TileEntityAdvanced
{

    public TileEntityAirLock(BlockPos pos, BlockState state)
    {
        this(GCBlockEntities.AIR_LOCK_FRAME.get(), pos, state, "tile.air_lock_seal.name");
    }

    protected TileEntityAirLock(BlockEntityType<?> type, BlockPos pos, BlockState state, String name)
    {
        super(type, pos, state, name);
    }

    @Override
    public void update()
    {
        super.update();
    }

    @Override
    public double getPacketRange()
    {
        return 0;
    }

    @Override
    public int getPacketCooldown()
    {
        return 0;
    }

    @Override
    public boolean isNetworkedTile()
    {
        return false;
    }

    @Override
    public int[] getSlotsForFace(Direction side)
    {
        return new int[0];
    }

    @Override
    protected boolean handleInventory()
    {
        return false;
    }
}
