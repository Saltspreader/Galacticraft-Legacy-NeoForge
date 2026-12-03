/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.tile;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import java.util.ArrayList;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class TileEntityMinerBaseSingle extends BlockEntity
{

    private int corner = 0;

    public TileEntityMinerBaseSingle(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.MINER_BASE_COMPONENT.get(), pos, state);
    }

    public void update()
    {
        if (!this.getLevel().isClientSide() && this.corner == 0)
        {
            final ArrayList<BlockEntity> attachedBaseBlocks = new ArrayList<BlockEntity>();

            final int thisX = this.getBlockPos().getX();
            final int thisY = this.getBlockPos().getY();
            final int thisZ = this.getBlockPos().getZ();

            boolean success = true;
            SEARCH: for (int x = 0; x < 2; x++)
            {
                for (int y = 0; y < 2; y++)
                {
                    for (int z = 0; z < 2; z++)
                    {
                        BlockPos pos = new BlockPos(x + thisX, y + thisY, z + thisZ);
                        final BlockEntity tile = this.getLevel().hasChunkAt(pos) ? this.getLevel().getBlockEntity(pos) : null;

                        if (tile instanceof TileEntityMinerBaseSingle && !tile.isRemoved() && ((TileEntityMinerBaseSingle) tile).corner == 0)
                        {
                            attachedBaseBlocks.add(tile);
                        } else
                        {
                            success = false;
                            break SEARCH;
                        }
                    }
                }
            }

            if (success)
            {
                TileEntityMinerBase.addNewMinerBase(GCCoreUtil.getDimensionID(this), this.getBlockPos());
                for (final BlockEntity tile : attachedBaseBlocks)
                {
                    ((TileEntityMinerBaseSingle) tile).corner = 1;
                    this.getLevel().removeBlock(this.getBlockPos(), false);
                }
                // Don't try setting a new block with a TileEntity, because new
                // tiles can
                // get removed after the end of this tileEntity.update() tick -
                // setting a new block
                // here would automatically invalidate this tile.
                //
                // (It's because if this tileEntity is now invalid,
                // World.updateEntities() removes
                // *any* tileEntity at this position - see call to
                // Chunk.removeTileEntity(pos)nee!)
                //
                // Equally if any others of these TileEntityMinerBaseSingle are
                // ticked AFTER this
                // in the same server update tick, then those new ones will also
                // be removed
                // because their TileEntityMinerBaseSingle is now, inevitably,
                // invalid!
            }
        }
    }
}
