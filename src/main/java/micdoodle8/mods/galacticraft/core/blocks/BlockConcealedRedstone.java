/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.api.block.IBlockFaceSupport;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraft.world.level.block.state.StateDefinition;
import java.util.List;
import java.util.Set;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.redstone.Orientation;

import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

public class BlockConcealedRedstone extends Block implements ISortableBlock, LegacyBlockMetadata, IBlockFaceSupport
{

    public static final IntegerProperty POWER = IntegerProperty.create("power", 0, 15);
    private boolean canProvidePower = true;
    private final Set<BlockPos> blocksNeedingUpdate = Sets.<BlockPos>newHashSet();

    public BlockConcealedRedstone(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_CORE, assetName)
            .mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(1.0F, 3.0F).sound(SoundType.METAL));
        this.registerDefaultState(this.stateDefinition.any().setValue(POWER, Integer.valueOf(0)));
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.DECORATION;
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        return this.defaultBlockState().setValue(POWER, Integer.valueOf(meta));
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return ((Integer) state.getValue(POWER)).intValue();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(POWER);
    }

    private BlockState updateSurroundingRedstone(Level worldIn, BlockPos pos, BlockState state)
    {
        state = this.calculateCurrentChanges(worldIn, pos, pos, state);
        List<BlockPos> list = Lists.newArrayList(this.blocksNeedingUpdate);
        this.blocksNeedingUpdate.clear();

        for (BlockPos blockpos : list)
        {
            worldIn.updateNeighborsAt(blockpos, this, null);
        }

        return state;
    }

    private BlockState calculateCurrentChanges(Level worldIn, BlockPos pos1, BlockPos pos2, BlockState state)
    {
        BlockState iblockstate = state;
        int currentPower = ((Integer) state.getValue(POWER)).intValue();
        int maxPower = 0;
        maxPower = this.getMaxCurrentStrength(worldIn, pos2, maxPower);
        this.canProvidePower = false;
        int k;
        try
        {
            k = worldIn.getBestNeighborSignal(pos1);
        }
        finally
        {
            this.canProvidePower = true;
        }

        if (k > 0 && k > maxPower - 1)
        {
            maxPower = k;
        }

        int l = 0;

        for (Direction enumfacing : Direction.Plane.HORIZONTAL)
        {
            BlockPos blockpos = pos1.relative(enumfacing);
            boolean flag = blockpos.getX() != pos2.getX() || blockpos.getZ() != pos2.getZ();

            if (flag)
            {
                l = this.getMaxCurrentStrength(worldIn, blockpos, l);
            }

            BlockState bs = worldIn.getBlockState(blockpos);
            BlockState bsUp = worldIn.getBlockState(pos1.above());
            if (bs.isRedstoneConductor(worldIn, blockpos) && !bsUp.isRedstoneConductor(worldIn, pos1.above()))
            {
                if (flag && pos1.getY() >= pos2.getY())
                {
                    l = this.getMaxCurrentStrength(worldIn, blockpos.above(), l);
                }
            } else if (!bs.isRedstoneConductor(worldIn, blockpos) && flag && pos1.getY() <= pos2.getY())
            {
                l = this.getMaxCurrentStrength(worldIn, blockpos.below(), l);
            }
        }

        if (l > maxPower)
        {
            maxPower = l - 1;
        } else if (maxPower > 0)
        {
            maxPower--;
        } else
        {
            maxPower = 0;
        }

        if (k > maxPower - 1)
        {
            maxPower = k;
        }

        if (currentPower != maxPower)
        {
            state = state.setValue(POWER, Integer.valueOf(maxPower));

            if (worldIn.getBlockState(pos1) == iblockstate)
            {
                worldIn.setBlock(pos1, state, Block.UPDATE_CLIENTS);
            }

            this.blocksNeedingUpdate.add(pos1);

            for (Direction enumfacing1 : Direction.values())
            {
                this.blocksNeedingUpdate.add(pos1.relative(enumfacing1));
            }
        }

        return state;
    }

    private void notifyWireNeighborsOfStateChange(Level worldIn, BlockPos pos)
    {
        Block b = worldIn.getBlockState(pos).getBlock();
        if (b == this || b == Blocks.REDSTONE_WIRE)
        {
            worldIn.updateNeighborsAt(pos, this, null);

            for (Direction enumfacing : Direction.values())
            {
                worldIn.updateNeighborsAt(pos.relative(enumfacing), this, null);
            }
        }
    }

    @Override
    protected void onPlace(BlockState state, Level worldIn, BlockPos pos, BlockState oldState, boolean movedByPiston)
    {
        super.onPlace(state, worldIn, pos, oldState, movedByPiston);
        if (!worldIn.isClientSide() && !oldState.is(this))
        {
            this.updateSurroundingRedstone(worldIn, pos, state);

            for (Direction enumfacing : Direction.Plane.VERTICAL)
            {
                worldIn.updateNeighborsAt(pos.relative(enumfacing), this, null);
            }

            for (Direction enumfacing1 : Direction.Plane.HORIZONTAL)
            {
                this.notifyWireNeighborsOfStateChange(worldIn, pos.relative(enumfacing1));
            }

            this.notifyNeighbors(worldIn, pos);
        }
    }

    private void notifyNeighbors(Level worldIn, BlockPos pos)
    {
        for (Direction enumfacing2 : Direction.Plane.HORIZONTAL)
        {
            BlockPos blockpos = pos.relative(enumfacing2);

            BlockState bs = worldIn.getBlockState(blockpos);
            if (bs.isRedstoneConductor(worldIn, blockpos))
            {
                this.notifyWireNeighborsOfStateChange(worldIn, blockpos.above());
            } else
            {
                this.notifyWireNeighborsOfStateChange(worldIn, blockpos.below());
            }
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel worldIn, BlockPos pos, boolean movedByPiston)
    {
        super.affectNeighborsAfterRemoval(state, worldIn, pos, movedByPiston);

        if (!worldIn.isClientSide())
        {
            for (Direction enumfacing : Direction.values())
            {
                worldIn.updateNeighborsAt(pos.relative(enumfacing), this, null);
            }

            this.updateSurroundingRedstone(worldIn, pos, state);

            for (Direction enumfacing1 : Direction.Plane.HORIZONTAL)
            {
                this.notifyWireNeighborsOfStateChange(worldIn, pos.relative(enumfacing1));
            }

            this.notifyNeighbors(worldIn, pos);
        }
    }

    private int getMaxCurrentStrength(Level worldIn, BlockPos pos, int strength)
    {
        if (worldIn.getBlockState(pos).getBlock() != this)
        {
            return strength;
        } else
        {
            int i = (Integer) worldIn.getBlockState(pos).getValue(POWER);
            return i > strength ? i : strength;
        }
    }

    @Override
    public void neighborChanged(BlockState state, Level worldIn, BlockPos pos, Block blockIn, Orientation orientation, boolean movedByPiston)
    {
        if (!worldIn.isClientSide())
        {
            this.updateSurroundingRedstone(worldIn, pos, state);
        }
    }

    @Override
    public int getDirectSignal(BlockState state, BlockGetter worldIn, BlockPos pos, Direction side)
    {
        return !this.canProvidePower ? 0 : this.getSignal(state, worldIn, pos, side);
    }

    @Override
    public int getSignal(BlockState state, BlockGetter blockAccess, BlockPos pos, Direction side)
    {
        if (!this.canProvidePower)
        {
            return 0;
        } else
        {
            return ((Integer) state.getValue(POWER)).intValue();
        }
    }

    @Override
    protected boolean shouldRedstoneWireConnectTo(BlockState state, BlockGetter level, BlockPos pos, Direction side)
    {
        return true;
    }

    @Override
    public boolean isSignalSource(BlockState state)
    {
        return this.canProvidePower;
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
}
