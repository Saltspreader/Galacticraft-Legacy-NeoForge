/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.blocks.BlockLandingPadFull;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityBuggyFuelerSingle extends BlockEntity
{
    public TileEntityBuggyFuelerSingle(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.BUGGY_PAD.get(), pos, state);
    }

    public void update()
    {
        TileEntityLandingPadSingle.assemble(this, BlockLandingPadFull.EnumLandingPadFullType.BUGGY_PAD);
    }
}
