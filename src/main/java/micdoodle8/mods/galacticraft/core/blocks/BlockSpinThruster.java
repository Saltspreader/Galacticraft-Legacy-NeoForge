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
import net.minecraft.world.item.context.BlockPlaceContext;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import micdoodle8.mods.galacticraft.api.block.IBlockFaceSupport;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraft.world.level.block.state.StateDefinition;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.redstone.Orientation;


import micdoodle8.mods.galacticraft.core.dimension.SpinManager;
import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.tile.TileEntityThruster;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class BlockSpinThruster extends BlockAdvanced implements IShiftDescription, EntityBlock, ISortableBlock, LegacyBlockMetadata
{

    public static final EnumProperty<Direction> FACING = EnumProperty.create("facing", Direction.class, direction -> direction.getAxis() != Direction.Axis.Y);
    public static final BooleanProperty ORIENTATION = BooleanProperty.create("rev");

    protected static final AABB NORTH_AABB = new AABB(0.2F, 0.2F, 0.4F, 0.8F, 0.8F, 1.0F);
    protected static final AABB SOUTH_AABB = new AABB(0.2F, 0.2F, 0.0F, 0.8F, 0.8F, 0.6F);
    protected static final AABB WEST_AABB = new AABB(0.4F, 0.2F, 0.2F, 1.0F, 0.8F, 0.8F);
    protected static final AABB EAST_AABB = new AABB(0.0F, 0.2F, 0.2F, 0.6F, 0.8F, 0.8F);

    public BlockSpinThruster(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_CORE, assetName)
            .mapColor(MapColor.NONE).strength(0.1F, 2.5F).sound(SoundType.METAL).noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ORIENTATION, false));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter source, BlockPos pos, CollisionContext context)
    {
        switch (state.getValue(FACING))
        {
            case EAST:
                return Shapes.create(EAST_AABB);
            case WEST:
                return Shapes.create(WEST_AABB);
            case SOUTH:
                return Shapes.create(SOUTH_AABB);
            default:
            case NORTH:
                return Shapes.create(NORTH_AABB);
        }
    }

    @Override
    public VoxelShape getBlockSupportShape(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        return Shapes.empty();
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction facing = context.getClickedFace();
        if (facing.getAxis().isHorizontal() && this.canBlockStay(world, pos, facing))
        {
            return this.defaultBlockState().setValue(FACING, facing);
        } else
        {
            for (Direction enumfacing : Direction.Plane.HORIZONTAL)
            {
                if (this.canBlockStay(world, pos, enumfacing))
                {
                    return this.defaultBlockState().setValue(FACING, enumfacing);
                }
            }
            return null;
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel worldIn, BlockPos pos, RandomSource rand)
    {
        if (this.getMetaFromState(state) == 0)
        {
            this.refreshStationSpin(worldIn, pos, state);
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston)
    {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide() && !oldState.is(this))
        {
            this.refreshStationSpin(level, pos, state);
        }
    }

    private void refreshStationSpin(Level worldIn, BlockPos pos, BlockState state)
    {
        int metadata = this.getMetaFromState(state);

        BlockPos baseBlock;
        switch (metadata)
        {
            case 1:
                baseBlock = pos.relative(Direction.WEST);
                break;
            case 2:
                baseBlock = pos.relative(Direction.EAST);
                break;
            case 3:
                baseBlock = pos.relative(Direction.NORTH);
                break;
            case 4:
                baseBlock = pos.relative(Direction.SOUTH);
                break;
            default:
                return;
        }

        SpinManager spin = SpinManager.get(worldIn);
        if (!worldIn.isClientSide() && spin != null)
        {
            spin.refresh(baseBlock, true);
        }
    }

    @Override
    public void neighborChanged(BlockState state, Level worldIn, BlockPos pos, Block blockIn, Orientation orientation, boolean movedByPiston)
    {
        Direction enumfacing = state.getValue(FACING);

        if (!this.canBlockStay(worldIn, pos, enumfacing))
        {
            Block.dropResources(state, worldIn, pos);
            worldIn.removeBlock(pos, false);
        }
        SpinManager spin = SpinManager.get(worldIn);
        if (!worldIn.isClientSide() && spin != null)
        {
            spin.refresh(pos, true);
        }
    }

    protected boolean canBlockStay(Level world, BlockPos pos, Direction facing)
    {
        return IBlockFaceSupport.isSturdy(world, pos.relative(facing.getOpposite()), facing, true);
    }

    @Override
    public void animateTick(BlockState stateIn, Level worldIn, BlockPos pos, RandomSource rand)
    {
        // TODO this is torch code as a placeholder, still need to adjust
        // positioning and particle type
        // Also make small thrust sounds
        SpinManager spin = SpinManager.get(worldIn);
        if (spin != null)
        {
            if (spin.thrustersFiring || rand.nextInt(80) == 0)
            {
                final int var6 = this.getMetaFromState(stateIn) & 7;
                final double var7 = pos.getX() + 0.5F;
                final double var9 = pos.getY() + 0.7F;
                final double var11 = pos.getZ() + 0.5F;
                final double var13 = 0.2199999988079071D;
                final double var15 = 0.27000001072883606D;

                if (var6 == 1)
                {
                    worldIn.addParticle(ParticleTypes.SMOKE, var7 - var15, var9 + var13, var11, 0.0D, 0.0D, 0.0D);
                } else if (var6 == 2)
                {
                    worldIn.addParticle(ParticleTypes.SMOKE, var7 + var15, var9 + var13, var11, 0.0D, 0.0D, 0.0D);
                } else if (var6 == 3)
                {
                    worldIn.addParticle(ParticleTypes.SMOKE, var7, var9 + var13, var11 - var15, 0.0D, 0.0D, 0.0D);
                } else if (var6 == 0)
                {
                    worldIn.addParticle(ParticleTypes.SMOKE, var7, var9 + var13, var11 + var15, 0.0D, 0.0D, 0.0D);
                }
            }
        }
    }

    @Override
    public boolean onUseWrench(Level world, BlockPos pos, Player entityPlayer, InteractionHand hand, ItemStack heldItem, Direction side, float hitX, float hitY, float hitZ)
    {
        BlockState state = world.getBlockState(pos);
        boolean orientation = state.getValue(ORIENTATION);

        Direction currentFacing = state.getValue(FACING);
//        if (this.canBlockStay(world, pos.offset(currentFacing.getOpposite()), currentFacing))
//        {
        world.setBlock(pos, state.setValue(ORIENTATION, !orientation), 2);
//        }
        // TODO else

        SpinManager spin = SpinManager.get(world);
        if (!world.isClientSide() && spin != null)
        {
            spin.refresh(pos, true);
        }
        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new TileEntityThruster(pos, state);
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel worldIn, BlockPos pos, boolean movedByPiston)
    {
        super.affectNeighborsAfterRemoval(state, worldIn, pos, movedByPiston);
        SpinManager spin = SpinManager.get(worldIn);
        if (spin != null)
        {
            spin.removeThruster(pos, !state.getValue(ORIENTATION));
            spin.updateSpinSpeed();
        }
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
    public BlockState getStateFromMeta(int meta)
    {
        Direction enumfacing = Direction.from2DDataValue(meta % 4);
        return this.defaultBlockState().setValue(FACING, enumfacing).setValue(ORIENTATION, meta >= 8);
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return state.getValue(FACING).get2DDataValue() + (state.getValue(ORIENTATION) ? 8 : 0);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(FACING, ORIENTATION);
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.MACHINE;
    }
}
