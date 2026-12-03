/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import micdoodle8.mods.galacticraft.api.block.IBlockFaceSupport;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;

public class BlockTorchBase extends Block implements LegacyBlockMetadata
{

    public static final EnumProperty<Direction> FACING = EnumProperty.create("facing", Direction.class, facing -> facing != Direction.DOWN);
    protected static final AABB STANDING_AABB = new AABB(0.4000000059604645D, 0.0D, 0.4000000059604645D, 0.6000000238418579D, 0.6000000238418579D, 0.6000000238418579D);
    protected static final AABB TORCH_NORTH_AABB = new AABB(0.3499999940395355D, 0.20000000298023224D, 0.699999988079071D, 0.6499999761581421D, 0.800000011920929D, 1.0D);
    protected static final AABB TORCH_SOUTH_AABB = new AABB(0.3499999940395355D, 0.20000000298023224D, 0.0D, 0.6499999761581421D, 0.800000011920929D, 0.30000001192092896D);
    protected static final AABB TORCH_WEST_AABB = new AABB(0.699999988079071D, 0.20000000298023224D, 0.3499999940395355D, 1.0D, 0.800000011920929D, 0.6499999761581421D);
    protected static final AABB TORCH_EAST_AABB = new AABB(0.0D, 0.20000000298023224D, 0.3499999940395355D, 0.30000001192092896D, 0.800000011920929D, 0.6499999761581421D);

    public BlockTorchBase(Properties properties)
    {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter source, BlockPos pos, CollisionContext context)
    {
        switch (state.getValue(FACING))
        {
            case EAST:
                return Shapes.create(TORCH_EAST_AABB);
            case WEST:
                return Shapes.create(TORCH_WEST_AABB);
            case SOUTH:
                return Shapes.create(TORCH_SOUTH_AABB);
            case NORTH:
                return Shapes.create(TORCH_NORTH_AABB);
            default:
                return Shapes.create(STANDING_AABB);
        }
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, BlockGetter worldIn, BlockPos pos, CollisionContext context)
    {
        return Shapes.empty();
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        Level worldIn = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction facing = context.getClickedFace();
        if (this.canPlaceAt(worldIn, pos, facing))
        {
            return this.defaultBlockState().setValue(FACING, facing);
        } else
        {
            for (Direction enumfacing : Direction.Plane.HORIZONTAL)
            {
                if (IBlockFaceSupport.isSturdy(worldIn, pos.relative(enumfacing.getOpposite()), enumfacing, true))
                {
                    return this.defaultBlockState().setValue(FACING, enumfacing);
                }
            }

            return this.canPlaceAt(worldIn, pos, Direction.UP)
                ? this.defaultBlockState().setValue(FACING, Direction.UP) : null;
        }
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos)
    {
        return this.canPlaceAt(level, pos, state.getValue(FACING));
    }

    protected boolean canPlaceAt(LevelReader worldIn, BlockPos pos, Direction facing)
    {
        BlockPos blockpos = pos.relative(facing.getOpposite());
        boolean flag = facing.getAxis().isHorizontal();
        return flag && IBlockFaceSupport.isSturdy(worldIn, blockpos, facing, true) || facing.equals(Direction.UP) && this.canPlaceOn(worldIn, blockpos);
    }

    protected boolean canPlaceOn(LevelReader worldIn, BlockPos pos)
    {
        BlockState state = worldIn.getBlockState(pos);
        if (IBlockFaceSupport.isSturdy(state, worldIn, pos, Direction.UP))
        {
            return true;
        } else
        {
            return Block.canSupportCenter(worldIn, pos, Direction.UP);
        }
    }

    protected boolean checkForDrop(Level worldIn, BlockPos pos, BlockState state)
    {
        if (state.getBlock() == this && this.canPlaceAt(worldIn, pos, (Direction) state.getValue(FACING)))
        {
            return true;
        } else
        {
            if (state.getBlock() == this)
            {
                Block.dropResources(state, worldIn, pos);
                worldIn.removeBlock(pos, false);
            }

            return false;
        }
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        BlockState iblockstate = this.defaultBlockState();

        switch (meta)
        {
            case 1:
                iblockstate = iblockstate.setValue(FACING, Direction.EAST);
                break;
            case 2:
                iblockstate = iblockstate.setValue(FACING, Direction.WEST);
                break;
            case 3:
                iblockstate = iblockstate.setValue(FACING, Direction.SOUTH);
                break;
            case 4:
                iblockstate = iblockstate.setValue(FACING, Direction.NORTH);
                break;
            case 5:
            default:
                iblockstate = iblockstate.setValue(FACING, Direction.UP);
        }

        return iblockstate;
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        int i = 0;

        switch ((Direction) state.getValue(FACING))
        {
            case EAST:
                i = i | 1;
                break;
            case WEST:
                i = i | 2;
                break;
            case SOUTH:
                i = i | 3;
                break;
            case NORTH:
                i = i | 4;
                break;
            case DOWN:
            case UP:
            default:
                i = i | 5;
        }

        return i;
    }

    @Override
    public VoxelShape getBlockSupportShape(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        return Shapes.empty();
    }
}
