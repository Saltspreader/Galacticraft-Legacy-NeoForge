/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import micdoodle8.mods.galacticraft.core.wrappers.FluidHandlerWrapper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.OnlyIn;

import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.items.ItemCanisterGeneric;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFluidTank;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.FluidUtil;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class BlockFluidTank extends Block implements IShiftDescription, ISortableBlock, EntityBlock, LegacyBlockMetadata
{

    public static final BooleanProperty UP = BooleanProperty.create("up");
    public static final BooleanProperty DOWN = BooleanProperty.create("down");
    private static final AABB BOUNDS = new AABB(0.05F, 0.0F, 0.05F, 0.95F, 1.0F, 0.95F);

    public BlockFluidTank(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_CORE, assetName)
            .mapColor(MapColor.NONE).strength(3.0F, 4.8F).sound(SoundType.GLASS).noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(UP, false).setValue(DOWN, false));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter source, BlockPos pos, CollisionContext context)
    {
        return Shapes.create(BOUNDS);
    }

    @Override
    public VoxelShape getBlockSupportShape(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        return Shapes.empty();
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.GENERAL;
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
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(UP, DOWN);
    }

    private BlockState connectedState(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        BlockState stateAbove = worldIn.getBlockState(pos.above());
        BlockState stateBelow = worldIn.getBlockState(pos.below());
        return state.setValue(UP, stateAbove.getBlock() == this).setValue(DOWN, stateBelow.getBlock() == this);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        return this.connectedState(this.defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
        Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random)
    {
        if (direction == Direction.UP)
        {
            return state.setValue(UP, neighborState.is(this));
        }
        if (direction == Direction.DOWN)
        {
            return state.setValue(DOWN, neighborState.is(this));
        }
        return state;
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        return this.defaultBlockState();
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return 0;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new TileEntityFluidTank(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
    {
        return (world, pos, blockState, blockEntity) ->
        {
            if (blockEntity instanceof TileEntityFluidTank tank)
            {
                tank.update();
            }
        };
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
        Player player, InteractionHand hand, BlockHitResult hit)
    {
        if (level.getBlockEntity(pos) instanceof TileEntityFluidTank tank)
        {
            if (level.isClientSide() && stack.getItem() instanceof ItemCanisterGeneric)
            {
                return InteractionResult.SUCCESS;
            }
            var result = FluidUtil.interactWithFluidHandler(stack, new FluidHandlerWrapper(tank, hit.getDirection()), player);
            if (result.isSuccess())
            {
                if (!level.isClientSide())
                {
                    player.setItemInHand(hand, result.getResult());
                }
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    public int getLightEmission(BlockState state, BlockGetter world, BlockPos pos)
    {
        BlockEntity tile = world.getBlockEntity(pos);

        if (tile instanceof TileEntityFluidTank)
        {
            TileEntityFluidTank tank = (TileEntityFluidTank) tile;
            return tank.fluidTank.isEmpty() || tank.fluidTank.getFluid().getAmount() == 0 ? 0 : tank.fluidTank.getFluid().getFluid().getFluidType().getLightLevel(tank.fluidTank.getFluid());
        }

        return 0;
    }
}
