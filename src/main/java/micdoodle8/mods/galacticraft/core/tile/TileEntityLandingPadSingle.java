/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockLandingPadFull;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityLandingPadSingle extends BlockEntity
{
    public TileEntityLandingPadSingle(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.LANDING_PAD.get(), pos, state);
    }

    public void update()
    {
        assemble(this, BlockLandingPadFull.EnumLandingPadFullType.ROCKET_PAD);
    }

    static void assemble(BlockEntity center, BlockLandingPadFull.EnumLandingPadFullType padType)
    {
        if (!(center.getLevel() instanceof ServerLevel level))
        {
            return;
        }
        BlockPos pos = center.getBlockPos();
        BlockEntityType<?> type = center.getType();
        for (int x = -1; x <= 1; x++)
        {
            for (int z = -1; z <= 1; z++)
            {
                BlockPos partPos = pos.offset(x, 0, z);
                if (!level.hasChunkAt(partPos) || level.getBlockEntity(partPos) == null
                    || level.getBlockEntity(partPos).getType() != type)
                {
                    return;
                }
            }
        }

        BlockState fullPad = GCBlocks.landingPadFull.defaultBlockState().setValue(BlockLandingPadFull.PAD_TYPE, padType);
        if (level.setBlock(pos, fullPad, Block.UPDATE_CLIENTS) && level.getBlockEntity(pos) instanceof IMultiBlock pad)
        {
            pad.onCreate(level, pos);
        }
    }
}
