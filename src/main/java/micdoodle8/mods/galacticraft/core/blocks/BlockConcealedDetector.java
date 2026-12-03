/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.item.ItemStack;
import java.util.List;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.api.block.IBlockFaceSupport;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraft.world.level.block.state.StateDefinition;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

import micdoodle8.mods.galacticraft.core.tile.TileEntityPlayerDetector;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.RedstoneUtil;

public class BlockConcealedDetector extends Block implements ISortableBlock, EntityBlock, LegacyBlockMetadata, IBlockFaceSupport
{

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        return List.of();
    }


    public static final IntegerProperty VARIANT = IntegerProperty.create("var", 0, 1);
    public static final IntegerProperty FACING = IntegerProperty.create("facing", 0, 3);
    public static final BooleanProperty DETECTED = BooleanProperty.create("det");

    public BlockConcealedDetector(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_CORE, assetName)
            .mapColor(MapColor.METAL).strength(1.0F, 3.0F).sound(SoundType.METAL));
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Integer.valueOf(0)).setValue(VARIANT, Integer.valueOf(0)).setValue(DETECTED, false));
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.DECORATION;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().get2DDataValue());
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        int facing = meta & 3;
        int var = (meta >> 2) & 1;
        return this.defaultBlockState().setValue(FACING, Integer.valueOf(facing)).setValue(VARIANT, Integer.valueOf(var)).setValue(DETECTED, Boolean.valueOf(meta >= 8));
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return state.getValue(FACING).intValue() + state.getValue(VARIANT).intValue() * 4 + (state.getValue(DETECTED) ? 8 : 0);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(FACING, VARIANT, DETECTED);
    }

    @Override
    protected int getLightDampening(BlockState state)
    {
        return 0;
    }

    @Override
    public boolean supportsBlockFace(BlockState state, BlockGetter world, BlockPos pos, Direction side)
    {
        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new TileEntityPlayerDetector(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
    {
        if (level.isClientSide() || type != GCBlockEntities.PLAYER_DETECTOR.get())
        {
            return null;
        }
        return (tickLevel, pos, detectorState, blockEntity) -> {
            if (tickLevel instanceof ServerLevel serverLevel && blockEntity instanceof TileEntityPlayerDetector detector)
            {
                detector.tick(serverLevel, pos, detectorState);
            }
        };
    }

    @Override
    public boolean isSignalSource(BlockState state)
    {
        return true;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter worldIn, BlockPos pos, Direction side)
    {
        if (worldIn instanceof Level && RedstoneUtil.isBlockReceivingDirectRedstone((Level) worldIn, pos))
            return 0;

        return state.getValue(DETECTED) ? 0 : 15;
    }

    public void updateState(Level worldObj, BlockPos pos, boolean result)
    {
        BlockState bs = worldObj.getBlockState(pos);
        if (bs.is(this) && result != bs.getValue(DETECTED))
        {
            worldObj.setBlock(pos, bs.setValue(DETECTED, result), 3);
        }
    }

}
