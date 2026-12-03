/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;

import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;

public class BlockStairsGC extends StairBlock implements ISortableBlock
{

    private final int pickaxeTier;

    public BlockStairsGC(String namespace, String name, BlockState state, float hardness, int pickaxeTier)
    {
        super(state, Properties.ofFullCopy(state.getBlock())
            .mapColor(state.getMapColor(EmptyBlockGetter.INSTANCE, BlockPos.ZERO))
            .strength(hardness)
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(namespace, name))));
        this.pickaxeTier = pickaxeTier;
    }

    @Override
    public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player)
    {
        return BlockUtil.canHarvestWithPickaxe(player, this.pickaxeTier);
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos)
    {
        return BlockUtil.destroyProgress(state, level, player, pos, state.getDestroySpeed(level, pos),
            BlockUtil.pickaxeReference(this.pickaxeTier));
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.STAIRS;
    }

    // Override the interaction with StructuredComponent to do nothing here,
    // otherwise messes up our Abandoned Base generation code merged from 1.8.9
    @Override
    protected BlockState rotate(BlockState state, Rotation rot)
    {
        return state;
    }

    // Override the interaction with StructuredComponent to do nothing here,
    // otherwise messes up our Abandoned Base generation code merged from 1.8.9
    @Override
    protected BlockState mirror(BlockState state, Mirror mirrorIn)
    {
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random)
    {
        BlockState updated = super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
        return direction.getAxis().isHorizontal() ? updated.setValue(SHAPE, getStairsShape(updated, level, pos)) : updated;
    }

    // Correct bugged version in vanilla Minecraft
    private static StairsShape getStairsShape(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        Direction enumfacing = state.getValue(FACING);
        BlockState iblockstate = worldIn.getBlockState(pos.relative(enumfacing));
        boolean top = state.getValue(HALF) == Half.TOP;

        if (iblockstate.getBlock() instanceof StairBlock && state.getValue(HALF) == iblockstate.getValue(HALF))
        {
            Direction enumfacing1 = iblockstate.getValue(FACING);

            if (enumfacing1.getAxis() != (state.getValue(FACING)).getAxis() && isDifferentStairs(state, worldIn, pos, enumfacing1.getOpposite()))
            {
                if (enumfacing1 == (top ? enumfacing.getClockWise() : enumfacing.getCounterClockWise()))
                {
                    return StairsShape.OUTER_LEFT;
                }

                return StairsShape.OUTER_RIGHT;
            }
        }

        BlockState iblockstate1 = worldIn.getBlockState(pos.relative(enumfacing.getOpposite()));

        if (iblockstate1.getBlock() instanceof StairBlock && state.getValue(HALF) == iblockstate1.getValue(HALF))
        {
            Direction enumfacing2 = iblockstate1.getValue(FACING);

            if (enumfacing2.getAxis() != (state.getValue(FACING)).getAxis() && isDifferentStairs(state, worldIn, pos, enumfacing2))
            {
                if (enumfacing2 == (top ? enumfacing.getClockWise() : enumfacing.getCounterClockWise()))
                {
                    return StairsShape.INNER_LEFT;
                }

                return StairsShape.INNER_RIGHT;
            }
        }

        return StairsShape.STRAIGHT;
    }

    private static boolean isDifferentStairs(BlockState state, BlockGetter worldIn, BlockPos pos, Direction side)
    {
        BlockState iblockstate = worldIn.getBlockState(pos.relative(side));
        return !(iblockstate.getBlock() instanceof StairBlock) || iblockstate.getValue(FACING) != state.getValue(FACING) || iblockstate.getValue(HALF) != state.getValue(HALF);
    }
}
