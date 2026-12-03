/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;


import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockMulti;
import micdoodle8.mods.galacticraft.core.blocks.BlockMulti.EnumBlockMultiType;

public class TileEntityNasaWorkbench extends TileEntityMulti implements IMultiBlock
{

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state)
    {
        if (this.getLevel() instanceof ServerLevel level)
        {
            List<BlockPos> positions = new ArrayList<>();
            this.getPositions(pos, positions);
            long remaining = positions.stream().filter(part -> level.getBlockState(part).is(GCBlocks.fakeBlock)).count();
            if (remaining >= 11)
            {
                this.onDestroy(this);
            }
        }
        super.preRemoveSideEffects(pos, state);
    }


    private boolean initialised;

    public TileEntityNasaWorkbench(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.NASA_WORKBENCH.get(), pos, state);
    }

    @Override
    public boolean onActivated(Player entityPlayer)
    {
        if (entityPlayer instanceof ServerPlayer server)
        {
            GCMachineMenus.openNasaWorkbench(server, this.getBlockPos());
        }
        return true;
    }

    public void update()
    {
        if (!this.initialised)
        {
            this.initialised = this.initialiseMultiTiles(this.getBlockPos(), this.getLevel());
        }
    }

    @Override
    public void onCreate(Level world, BlockPos placedPosition)
    {
        this.mainBlockPosition = placedPosition;
        this.setChanged();
        List<BlockPos> positions = new ArrayList<>();
        this.getPositions(placedPosition, positions);
        ((BlockMulti) GCBlocks.fakeBlock).makeFakeBlock(world, positions, placedPosition, this.getMultiType());
    }

    @Override
    public BlockMulti.EnumBlockMultiType getMultiType()
    {
        return EnumBlockMultiType.NASA_WORKBENCH;
    }

    @Override
    public void getPositions(BlockPos placedPosition, List<BlockPos> positions)
    {
        this.getPositions(this.getLevel(), placedPosition, positions);
    }

    @Override
    public void getPositions(LevelHeightAccessor height, BlockPos placedPosition, List<BlockPos> positions)
    {
        int buildHeight = height.getMaxY();

        for (int y = 1; y < 3; y++)
        {
            if (placedPosition.getY() + y > buildHeight)
            {
                return;
            }

            for (int x = -1; x < 2; x++)
            {
                for (int z = -1; z < 2; z++)
                {
                    if (Math.abs(x) != 1 || Math.abs(z) != 1)
                    {
                        positions.add(new BlockPos(placedPosition.getX() + x, placedPosition.getY() + y, placedPosition.getZ() + z));
                    }
                }
            }
        }

        if (placedPosition.getY() + 3 <= buildHeight)
        {
            positions.add(new BlockPos(placedPosition.getX(), placedPosition.getY() + 3, placedPosition.getZ()));
        }
    }

    @Override
    public void onDestroy(BlockEntity callingBlock)
    {
        final BlockPos thisBlock = getBlockPos();
        List<BlockPos> positions = new ArrayList<>();
        this.getPositions(thisBlock, positions);

        for (BlockPos pos : positions)
        {
            BlockState stateAt = this.getLevel().getBlockState(pos);

            if (stateAt.getBlock() == GCBlocks.fakeBlock && stateAt.getValue(BlockMulti.MULTI_TYPE) == EnumBlockMultiType.NASA_WORKBENCH)
            {
                this.getLevel().removeBlock(pos, false);
            }
        }
        BlockUtil.destroyIfStillPlaced(this, true);
    }

}
