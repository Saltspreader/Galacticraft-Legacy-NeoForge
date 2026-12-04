/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import net.minecraft.world.item.context.BlockPlaceContext;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraft.world.level.block.state.StateDefinition;
import java.util.Iterator;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import micdoodle8.mods.galacticraft.api.item.IKeyItem;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.redstone.Orientation;

import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.tile.TileEntityTreasureChest;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class BlockTier1TreasureChest extends Block implements EntityBlock, IShiftDescription, ISortableBlock, LegacyBlockMetadata
{

    public static final EnumProperty<Direction> FACING = EnumProperty.create("facing", Direction.class, direction -> direction.getAxis() != Direction.Axis.Y);
    protected static final AABB AABB = new AABB(0.0625, 0.0, 0.0625, 0.9375, 0.875, 0.9375);

    public BlockTier1TreasureChest(String assetName)
    {
        this(Constants.MOD_ID_CORE, assetName);
    }

    protected BlockTier1TreasureChest(String namespace, String assetName)
    {
        super(Properties.of().setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(namespace, assetName)))
            .sound(SoundType.STONE).strength(100000.0F).noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter source, BlockPos pos, CollisionContext context)
    {
        return Shapes.create(AABB);
    }

    @Override
    public VoxelShape getBlockSupportShape(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        return Shapes.empty();
    }

    @Override
    public RenderShape getRenderShape(BlockState state)
    {
        return RenderShape.INVISIBLE;
    }

    @Override
    public void onPlace(BlockState state, Level worldIn, BlockPos pos, BlockState previous, boolean movedByPiston)
    {
        super.onPlace(state, worldIn, pos, previous, movedByPiston);
        if (previous.is(this))
        {
            return;
        }
        this.checkForSurroundingChests(worldIn, pos, state);
        Iterator iterator = Direction.Plane.HORIZONTAL.iterator();

        while (iterator.hasNext())
        {
            Direction enumfacing = (Direction) iterator.next();
            BlockPos blockpos1 = pos.relative(enumfacing);
            BlockState iblockstate1 = worldIn.getBlockState(blockpos1);

            if (iblockstate1.getBlock() == this)
            {
                this.checkForSurroundingChests(worldIn, blockpos1, iblockstate1);
            }
        }
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        return this.canPlaceBlockAt(context.getLevel(), context.getClickedPos())
            ? this.defaultBlockState().setValue(FACING, context.getHorizontalDirection()) : null;
    }

    @Override
    public void setPlacedBy(Level worldIn, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack)
    {
        Direction enumfacing = Direction.from2DDataValue(Mth.floor((double) ((placer == null ? 0.0F : placer.getYRot()) * 4.0F / 360.0F) + 0.5D) & 3).getOpposite();
        state = state.setValue(FACING, enumfacing);
        BlockPos blockpos1 = pos.north();
        BlockPos blockpos2 = pos.south();
        BlockPos blockpos3 = pos.west();
        BlockPos blockpos4 = pos.east();
        boolean flag = this == worldIn.getBlockState(blockpos1).getBlock();
        boolean flag1 = this == worldIn.getBlockState(blockpos2).getBlock();
        boolean flag2 = this == worldIn.getBlockState(blockpos3).getBlock();
        boolean flag3 = this == worldIn.getBlockState(blockpos4).getBlock();

        if (!flag && !flag1 && !flag2 && !flag3)
        {
            worldIn.setBlock(pos, state, 3);
        } else if (enumfacing.getAxis() == Direction.Axis.X && (flag || flag1))
        {
            if (flag)
            {
                worldIn.setBlock(blockpos1, state, 3);
            } else
            {
                worldIn.setBlock(blockpos2, state, 3);
            }

            worldIn.setBlock(pos, state, 3);
        } else if (enumfacing.getAxis() == Direction.Axis.Z && (flag2 || flag3))
        {
            if (flag2)
            {
                worldIn.setBlock(blockpos3, state, 3);
            } else
            {
                worldIn.setBlock(blockpos4, state, 3);
            }

            worldIn.setBlock(pos, state, 3);
        }
    }

    public BlockState checkForSurroundingChests(Level worldIn, BlockPos pos, BlockState state)
    {
        if (worldIn.isClientSide())
        {
            return state;
        } else
        {
            BlockState iblockstate1 = worldIn.getBlockState(pos.north());
            BlockState iblockstate2 = worldIn.getBlockState(pos.south());
            BlockState iblockstate3 = worldIn.getBlockState(pos.west());
            BlockState iblockstate4 = worldIn.getBlockState(pos.east());
            Direction enumfacing = (Direction) state.getValue(FACING);
            Block block = iblockstate1.getBlock();
            Block block1 = iblockstate2.getBlock();
            Block block2 = iblockstate3.getBlock();
            Block block3 = iblockstate4.getBlock();

            if (block != this && block1 != this)
            {
                boolean flag = iblockstate1.isSolidRender();
                boolean flag1 = iblockstate2.isSolidRender();

                if (block2 == this || block3 == this)
                {
                    BlockPos blockpos2 = block2 == this ? pos.west() : pos.east();
                    BlockState iblockstate7 = worldIn.getBlockState(blockpos2.north());
                    BlockState iblockstate8 = worldIn.getBlockState(blockpos2.south());
                    enumfacing = Direction.SOUTH;
                    Direction enumfacing2;

                    if (block2 == this)
                    {
                        enumfacing2 = (Direction) iblockstate3.getValue(FACING);
                    } else
                    {
                        enumfacing2 = (Direction) iblockstate4.getValue(FACING);
                    }

                    if (enumfacing2 == Direction.NORTH)
                    {
                        enumfacing = Direction.NORTH;
                    }

                    Block block6 = iblockstate7.getBlock();
                    Block block7 = iblockstate8.getBlock();

                    if ((flag || iblockstate7.isSolidRender()) && !flag1 && !iblockstate8.isSolidRender())
                    {
                        enumfacing = Direction.SOUTH;
                    }

                    if ((flag1 || iblockstate8.isSolidRender()) && !flag && !iblockstate7.isSolidRender())
                    {
                        enumfacing = Direction.NORTH;
                    }
                }
            } else
            {
                BlockPos blockpos1 = block == this ? pos.north() : pos.south();
                BlockState iblockstate5 = worldIn.getBlockState(blockpos1.west());
                BlockState iblockstate6 = worldIn.getBlockState(blockpos1.east());
                enumfacing = Direction.EAST;
                Direction enumfacing1;

                if (block == this)
                {
                    enumfacing1 = (Direction) iblockstate1.getValue(FACING);
                } else
                {
                    enumfacing1 = (Direction) iblockstate2.getValue(FACING);
                }

                if (enumfacing1 == Direction.WEST)
                {
                    enumfacing = Direction.WEST;
                }

                Block block4 = iblockstate5.getBlock();
                Block block5 = iblockstate6.getBlock();

                if ((iblockstate3.isSolidRender() || iblockstate5.isSolidRender()) && !iblockstate4.isSolidRender() && !iblockstate6.isSolidRender())
                {
                    enumfacing = Direction.EAST;
                }

                if ((iblockstate4.isSolidRender() || iblockstate6.isSolidRender()) && !iblockstate3.isSolidRender() && !iblockstate5.isSolidRender())
                {
                    enumfacing = Direction.WEST;
                }
            }

            state = state.setValue(FACING, enumfacing);
            worldIn.setBlock(pos, state, 3);
            return state;
        }
    }

    public BlockState correctFacing(Level worldIn, BlockPos pos, BlockState state)
    {
        Direction enumfacing = null;
        Iterator iterator = Direction.Plane.HORIZONTAL.iterator();

        while (iterator.hasNext())
        {
            Direction enumfacing1 = (Direction) iterator.next();
            BlockState iblockstate1 = worldIn.getBlockState(pos.relative(enumfacing1));

            if (iblockstate1.getBlock() == this)
            {
                return state;
            }

            if (iblockstate1.isSolidRender())
            {
                if (enumfacing != null)
                {
                    enumfacing = null;
                    break;
                }

                enumfacing = enumfacing1;
            }
        }

        if (enumfacing != null)
        {
            return state.setValue(FACING, enumfacing.getOpposite());
        } else
        {
            Direction enumfacing2 = (Direction) state.getValue(FACING);
            BlockState state1 = worldIn.getBlockState(pos.relative(enumfacing2));

            if (state1.isSolidRender())
            {
                enumfacing2 = enumfacing2.getOpposite();
            }

            state1 = worldIn.getBlockState(pos.relative(enumfacing2));
            if (state1.isSolidRender())
            {
                enumfacing2 = enumfacing2.getClockWise();
            }

            state1 = worldIn.getBlockState(pos.relative(enumfacing2));
            if (state1.isSolidRender())
            {
                enumfacing2 = enumfacing2.getOpposite();
            }

            return state.setValue(FACING, enumfacing2);
        }
    }

    public boolean canPlaceBlockAt(Level worldIn, BlockPos pos)
    {
        int i = 0;
        BlockPos blockpos1 = pos.west();
        BlockPos blockpos2 = pos.east();
        BlockPos blockpos3 = pos.north();
        BlockPos blockpos4 = pos.south();

        if (worldIn.getBlockState(blockpos1).getBlock() == this)
        {
            if (this.isDoubleChest(worldIn, blockpos1))
            {
                return false;
            }

            ++i;
        }

        if (worldIn.getBlockState(blockpos2).getBlock() == this)
        {
            if (this.isDoubleChest(worldIn, blockpos2))
            {
                return false;
            }

            ++i;
        }

        if (worldIn.getBlockState(blockpos3).getBlock() == this)
        {
            if (this.isDoubleChest(worldIn, blockpos3))
            {
                return false;
            }

            ++i;
        }

        if (worldIn.getBlockState(blockpos4).getBlock() == this)
        {
            if (this.isDoubleChest(worldIn, blockpos4))
            {
                return false;
            }

            ++i;
        }

        return i <= 1;
    }

    private boolean isDoubleChest(Level worldIn, BlockPos pos)
    {
        if (worldIn.getBlockState(pos).getBlock() != this)
        {
            return false;
        } else
        {
            Iterator iterator = Direction.Plane.HORIZONTAL.iterator();
            Direction enumfacing;

            do
            {
                if (!iterator.hasNext())
                {
                    return false;
                }

                enumfacing = (Direction) iterator.next();
            } while (worldIn.getBlockState(pos.relative(enumfacing)).getBlock() != this);

            return true;
        }
    }

    @Override
    public void neighborChanged(BlockState state, Level worldIn, BlockPos pos, Block blockIn, Orientation orientation, boolean movedByPiston)
    {
        super.neighborChanged(state, worldIn, pos, blockIn, orientation, movedByPiston);
        BlockEntity tileentity = worldIn.getBlockEntity(pos);

        if (tileentity instanceof TileEntityTreasureChest chest)
        {
            chest.invalidateChestConnections();
        }
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
        Player player, InteractionHand hand, BlockHitResult hit)
    {
        if (!(level.getBlockEntity(pos) instanceof TileEntityTreasureChest chest))
        {
            return InteractionResult.PASS;
        }
        if (!chest.locked)
        {
            return this.useWithoutItem(state, level, pos, player, hit);
        }
        if (matchesKey(chest, stack))
        {
            chest.onValidKeyActivated(player, stack, hit.getDirection());
            openChest(chest, player);
            return InteractionResult.SUCCESS;
        }
        if (hand == InteractionHand.MAIN_HAND && matchesKey(chest, player.getOffhandItem()))
        {
            return InteractionResult.PASS;
        }
        chest.onActivatedWithoutKey(player, hit.getDirection());
        return InteractionResult.SUCCESS;
    }

    private static boolean matchesKey(TileEntityTreasureChest chest, ItemStack stack)
    {
        if (stack.isEmpty() || !(stack.getItem() instanceof IKeyItem key))
        {
            return false;
        }
        int tier = key.getTier(stack);
        return tier == -1 || tier == chest.getTierOfKeyRequired();
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit)
    {
        if (level.getBlockEntity(pos) instanceof TileEntityTreasureChest chest)
        {
            if (chest.locked)
            {
                chest.onActivatedWithoutKey(player, hit.getDirection());
            }
            else
            {
                openChest(chest, player);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    private static void openChest(TileEntityTreasureChest chest, Player player)
    {
        if (player instanceof ServerPlayer serverPlayer)
        {
            serverPlayer.openMenu(new SimpleMenuProvider(chest::createContainer,
                Component.translatable("container.treasurechest.name")));
        }
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new TileEntityTreasureChest(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
    {
        return (world, pos, blockState, tile) ->
        {
            if (tile instanceof TileEntityTreasureChest chest)
            {
                chest.update();
            }
        };
    }

    public int getSignal(BlockState state, BlockGetter worldIn, BlockPos pos, Direction side)
    {
        if (!this.isSignalSource(state))
        {
            return 0;
        } else
        {
            int i = 0;
            BlockEntity tileentity = worldIn.getBlockEntity(pos);

            if (tileentity instanceof TileEntityTreasureChest)
            {
                i = ((TileEntityTreasureChest) tileentity).numPlayersUsing;
            }

            return Mth.clamp(i, 0, 15);
        }
    }

    public int getDirectSignal(BlockState state, BlockGetter worldIn, BlockPos pos, Direction side)
    {
        return side == Direction.UP ? this.getSignal(state, worldIn, pos, side) : 0;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state)
    {
        return true;
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        Direction enumfacing = Direction.from3DDataValue(meta);

        if (enumfacing.getAxis() == Direction.Axis.Y)
        {
            enumfacing = Direction.NORTH;
        }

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
        builder.add(FACING);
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
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.TREASURE;
    }
}
