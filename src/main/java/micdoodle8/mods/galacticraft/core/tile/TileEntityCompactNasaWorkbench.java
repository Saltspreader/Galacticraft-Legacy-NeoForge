/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityCompactNasaWorkbench extends BlockEntity
{
    public TileEntityCompactNasaWorkbench(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.COMPACT_NASA_WORKBENCH.get(), pos, state);
    }

    public boolean onActivated(Player player)
    {
        if (player instanceof ServerPlayer server)
        {
            GCMachineMenus.openNasaWorkbench(server, this.getBlockPos());
        }
        return true;
    }
}
