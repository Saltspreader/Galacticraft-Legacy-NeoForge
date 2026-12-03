/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.world.item.context.BlockPlaceContext;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.redstone.Orientation;

import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.tile.TileEntityArclamp;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.RedstoneUtil;

public class BlockBrightLamp extends BlockAdvanced implements IShiftDescription, EntityBlock, ISortableBlock, LegacyBlockMetadata
{

    public static final EnumProperty<Direction> FACING = EnumProperty.create("facing", Direction.class);
//    public static final PropertyBool ACTIVE = PropertyBool.create("active");

    protected static final AABB DOWN_AABB = new AABB(0.2F, 0.0F, 0.2F, 0.8F, 0.6F, 0.8F);
    protected static final AABB UP_AABB = new AABB(0.2F, 0.4F, 0.2F, 0.8F, 1.0F, 0.8F);
    protected static final AABB NORTH_AABB = new AABB(0.2F, 0.2F, 0.0F, 0.8F, 0.8F, 0.6F);
    protected static final AABB SOUTH_AABB = new AABB(0.2F, 0.2F, 0.4F, 0.8F, 0.8F, 1.0F);
    protected static final AABB WEST_AABB = new AABB(0.0F, 0.2F, 0.2F, 0.6F, 0.8F, 0.8F);
    protected static final AABB EAST_AABB = new AABB(0.4F, 0.2F, 0.2F, 1.0F, 0.8F, 0.8F);

    // Metadata: bits 0-2 are the side of the base plate using standard side
    // convention (0-5)

    public BlockBrightLamp(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_CORE, assetName)
            .mapColor(MapColor.NONE).strength(0.1F, 2.5F).sound(SoundType.METAL).noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.UP)); // .setValue(ACTIVE,
                                                                                                  // true));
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
            case NORTH:
                return Shapes.create(NORTH_AABB);
            case DOWN:
                return Shapes.create(DOWN_AABB);
            case UP:
            default:
                return Shapes.create(UP_AABB);
        }
    }

    @Override
    public int getLightEmission(BlockState state, BlockGetter world, BlockPos pos)
    {
        Block block = state.getBlock();
        if (block != this)
        {
            return state.getLightEmission(world, pos);
        }
        /**
         * Gets the light value of the specified block coords. Args: x, y, z
         */

        if (world instanceof Level)
        {
            return RedstoneUtil.isBlockReceivingRedstone((Level) world, pos) ? 0 : 13;
        }

        return 0;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, BlockGetter worldIn, BlockPos pos, CollisionContext context)
    {
        return Shapes.box(0.2, 0.2, 0.2, 0.8, 0.8, 0.8);
    }

    @Override
    public VoxelShape getBlockSupportShape(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        return Shapes.empty();
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction preferredSupport = context.getClickedFace().getOpposite();
        if (hasSupport(level, pos, preferredSupport))
        {
            return this.defaultBlockState().setValue(FACING, preferredSupport);
        }
        for (Direction direction : Direction.values())
        {
            if (hasSupport(level, pos, direction))
            {
                return this.defaultBlockState().setValue(FACING, direction);
            }
        }
        return null;
    }

    private static boolean hasSupport(Level level, BlockPos pos, Direction direction)
    {
        BlockPos supportPos = pos.relative(direction);
        return level.getBlockState(supportPos).isFaceSturdy(level, supportPos, direction.getOpposite());
    }

    /**
     * Lets the block know when one of its neighbor changes. Doesn't know which
     * neighbor changed (coordinates passed are their own) Args: x, y, z,
     * neighbor blockID
     */
    @Override
    public void neighborChanged(BlockState state, Level worldIn, BlockPos pos, Block blockIn, Orientation orientation, boolean movedByPiston)
    {
        Direction side = state.getValue(FACING);

        BlockPos offsetPos = pos.relative(side);
        BlockState state1 = worldIn.getBlockState(offsetPos);
        if (state1.isFaceSturdy(worldIn, offsetPos, Direction.from3DDataValue(side.get3DDataValue() ^ 1)))
        {
            return;
        }

        Block.dropResources(state, worldIn, pos);
        worldIn.removeBlock(pos, false);
    }

    @Override
    public boolean onUseWrench(Level world, BlockPos pos, Player entityPlayer, InteractionHand hand, ItemStack heldItem, Direction side, float hitX, float hitY, float hitZ)
    {
        if (!world.isClientSide())
        {
            BlockEntity tile = world.getBlockEntity(pos);
            if (tile instanceof TileEntityArclamp)
            {
                ((TileEntityArclamp) tile).facingChanged();
            }
        }
        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new TileEntityArclamp(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
    {
        return (world, pos, blockState, blockEntity) -> {
            if (blockEntity instanceof TileEntityArclamp lamp)
            {
                lamp.update();
            }
        };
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
        Direction enumfacing = Direction.from3DDataValue(meta);
        return this.defaultBlockState().setValue(FACING, enumfacing);
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return (state.getValue(FACING)).get3DDataValue();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(FACING); // , ACTIVE });
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.MACHINE;
    }

    @Override
    public RenderShape getRenderShape(BlockState state)
    {
        return RenderShape.MODEL;
    }
}
