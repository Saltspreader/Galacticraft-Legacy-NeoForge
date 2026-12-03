/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import java.util.LinkedList;
import java.util.List;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.blocks.BlockMulti;
import micdoodle8.mods.galacticraft.core.blocks.BlockMulti.EnumBlockMultiType;

public class TileEntitySpaceStationBase extends TileEntityMulti implements IMultiBlock
{

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state)
    {
        if (this.getLevel() != null && !this.getLevel().isClientSide())
        {
            this.removeParts();
        }
        super.preRemoveSideEffects(pos, state);
    }


    public TileEntitySpaceStationBase(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.SPACE_STATION_BASE.get(), pos, state);
    }

    private boolean initialised;
    private boolean removingParts;

    public void update()
    {
        if (!this.initialised)
        {
            this.initialised = this.initialiseMultiTiles(this.getBlockPos(), this.getLevel());
        }
    }

    @Override
    public boolean onActivated(Player entityPlayer)
    {
        return false;
    }

    @Override
    public void onCreate(Level world, BlockPos placedPosition)
    {
        this.mainBlockPosition = placedPosition;
        this.setChanged();

        List<BlockPos> positions = new LinkedList<>();
        this.getPositions(placedPosition, positions);
        ((BlockMulti) GCBlocks.fakeBlock).makeFakeBlock(world, positions, placedPosition, this.getMultiType());
    }

    @Override
    public BlockMulti.EnumBlockMultiType getMultiType()
    {
        return EnumBlockMultiType.SPACE_STATION_BASE;
    }

    @Override
    public void getPositions(BlockPos placedPosition, List<BlockPos> positions)
    {
        int buildHeight = this.getLevel().getMaxY();

        for (int y = 1; y < 3; y++)
        {
            if (placedPosition.getY() + y > buildHeight)
            {
                return;
            }
            positions.add(new BlockPos(placedPosition.getX(), placedPosition.getY() + y, placedPosition.getZ()));
        }
    }

    @Override
    public void onDestroy(BlockEntity callingBlock)
    {
        if (!this.removingParts)
        {
            this.removeParts();
            BlockUtil.destroyIfStillPlaced(this, false);
        }
    }

    private void removeParts()
    {
        Level level = this.getLevel();
        if (level == null || level.isClientSide() || this.removingParts)
        {
            return;
        }
        this.removingParts = true;
        try
        {
            BlockPos origin = this.getBlockPos();
            List<BlockPos> positions = new LinkedList<>();
            this.getPositions(origin, positions);
            for (BlockPos pos : positions)
            {
                if (!level.hasChunkAt(pos))
                {
                    continue;
                }
                BlockState state = level.getBlockState(pos);
                if (state.is(GCBlocks.MULTIBLOCK_PART.get()) && state.getValue(BlockMulti.MULTI_TYPE) == this.getMultiType()
                    && level.getBlockEntity(pos) instanceof TileEntityMulti part && origin.equals(part.mainBlockPosition))
                {
                    level.removeBlock(pos, false);
                }
            }
        }
        finally
        {
            this.removingParts = false;
        }
    }
}
