/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import net.minecraft.core.HolderLookup;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import net.minecraft.world.level.block.entity.BlockEntityType;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockAdvanced;
import micdoodle8.mods.galacticraft.core.blocks.BlockMulti;

public class TileEntityMulti extends BlockEntity
{

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state)
    {
        if (state.is(GCBlocks.fakeBlock))
        {
            this.onBlockRemoval();
        }
        super.preRemoveSideEffects(pos, state);
    }

    // NOTE: No need for networking in 1.8+: see comment in
    // initialiseMultiTiles()

    // The the position of the main block
    public BlockPos mainBlockPosition;

    public TileEntityMulti(BlockPos pos, BlockState state)
    {
        this(GCBlockEntities.DUMMY_BLOCK.get(), pos, state);
    }

    protected TileEntityMulti(BlockEntityType<?> type, BlockPos pos, BlockState state)
    {
        super(type, pos, state);
    }

    // Compatibility for subclasses still using legacy construction.
    public TileEntityMulti(BlockPos mainBlockPosition)
    {
        this(BlockPos.ZERO, GCBlocks.fakeBlock.defaultBlockState());
        this.mainBlockPosition = mainBlockPosition;
    }

    public void setMainBlockPosition(BlockPos pos)
    {
        if (!pos.equals(this.mainBlockPosition))
        {
            this.mainBlockPosition = pos.immutable();
            this.setChanged();
            if (this.getLevel() instanceof ServerLevel level)
            {
                level.getChunkSource().blockChanged(this.getBlockPos());
            }
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries)
    {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket()
    {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public void onBlockRemoval()
    {
        if (this.mainBlockPosition != null)
        {
            BlockEntity tileEntity = this.getLevel().getBlockEntity(this.mainBlockPosition);

            if (tileEntity instanceof IMultiBlock && this.getLevel().getBlockState(this.mainBlockPosition).is(tileEntity.getBlockState().getBlock()))
            {
                IMultiBlock mainBlock = (IMultiBlock) tileEntity;
                BlockUtil.removeMultiblockFromPart(mainBlock, this);
            }
        }
    }

    public boolean onBlockActivated(Level worldIn, BlockPos pos, Player player)
    {
        if (this.mainBlockPosition != null)
        {
            BlockEntity tileEntity = this.getLevel().getBlockEntity(this.mainBlockPosition);

            if (tileEntity instanceof IMultiBlock)
            {
                return ((IMultiBlock) tileEntity).onActivated(player);
            }
        }

        return false;
    }

    public boolean onBlockWrenched(Level world, BlockPos pos, Player entityPlayer, InteractionHand hand, Direction side, float hitX, float hitY, float hitZ)
    {
        if (this.mainBlockPosition != null)
        {
            BlockState state = this.getLevel().getBlockState(this.mainBlockPosition);

            if (state.getBlock() instanceof BlockAdvanced)
            {
                return ((BlockAdvanced) state.getBlock()).onBlockActivated(world, this.mainBlockPosition, state, entityPlayer, hand, side, hitX, hitY, hitZ);
            }
        }

        return false;
    }

    public BlockEntity getMainBlockTile()
    {
        if (this.mainBlockPosition != null)
        {
            return this.getLevel().getBlockEntity(this.mainBlockPosition);
        }

        return null;
    }

    /**
     * Reads a tile entity from NBT.
     */
    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);
        this.mainBlockPosition = nbt.read("mainBlockPosition", CompoundTag.CODEC)
            .map(tag -> new BlockPos(tag.getIntOr("x", 0), tag.getIntOr("y", 0), tag.getIntOr("z", 0)))
            .orElse(null);
    }

    /**
     * Writes a tile entity to NBT.
     */
    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);

        if (this.mainBlockPosition != null)
        {
            CompoundTag tag = new CompoundTag();
            tag.putInt("x", this.mainBlockPosition.getX());
            tag.putInt("y", this.mainBlockPosition.getY());
            tag.putInt("z", this.mainBlockPosition.getZ());
            nbt.store("mainBlockPosition", ExtraCodecs.NBT, tag);
        }

    }

    protected boolean initialiseMultiTiles(BlockPos pos, Level world)
    {
        IMultiBlock thisTile = (IMultiBlock) this;

        // Client can create its own fake blocks and tiles - no need for
        // networking in 1.8+
        if (world.isClientSide())
        {
            thisTile.onCreate(world, pos);
        }

        List<BlockPos> positions = new ArrayList<>();
        thisTile.getPositions(pos, positions);
        boolean result = true;
        for (BlockPos vecToAdd : positions)
        {
            BlockEntity tile = world.getBlockEntity(vecToAdd);
            if (tile instanceof TileEntityMulti part && tile.getBlockState().is(GCBlocks.fakeBlock))
            {
                if (!world.isClientSide())
                {
                    part.setMainBlockPosition(pos);
                }
            }
            else
            {
                result = false;
            }
        }
        return result;
    }
}
