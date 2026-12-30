/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.api.block.IBlockFaceSupport;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenDetector;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class BlockOxygenDetector extends Block implements EntityBlock, IShiftDescription, ISortableBlock, LegacyBlockMetadata, IBlockFaceSupport
{

    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    public BlockOxygenDetector(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_CORE, assetName)
            .mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(1F).sound(SoundType.METAL));
        this.registerDefaultState(this.stateDefinition.any().setValue(ACTIVE, false));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new TileEntityOxygenDetector(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
    {
        return level.isClientSide() ? null : (world, pos, current, tile) -> {
            if (tile instanceof TileEntityOxygenDetector detector)
            {
                detector.tick(world, pos, current);
            }
        };
    }

    @Override
    public boolean isSignalSource(BlockState state)
    {
        return true;
    }

    @Override
    public int getSignal(BlockState blockState, BlockGetter blockAccess, BlockPos pos, Direction side)
    {
        return getMetaFromState(blockState) == 1 ? 15 : 0;
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        return this.defaultBlockState().setValue(ACTIVE, meta > 0);
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return state.getValue(ACTIVE) ? 1 : 0;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(ACTIVE);
    }

    @Override
    public String getShiftDescription(int meta)
    {
        return GCCoreUtil.translate(GCItemData.legacyBlockKey(this) + ".description");
    }

    @Override
    public boolean showDescription(int meta)
    {
        return true;
    }

    @Override
    public boolean supportsBlockFace(BlockState base_state, BlockGetter world, BlockPos pos, Direction side)
    {
        return true;
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.MACHINE;
    }
}
