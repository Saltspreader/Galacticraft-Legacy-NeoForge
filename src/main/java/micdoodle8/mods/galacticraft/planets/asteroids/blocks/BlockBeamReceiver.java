/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.blocks;

import net.minecraft.world.level.storage.loot.LootParams;
import java.util.List;
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.world.item.context.BlockPlaceContext;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.network.chat.Component;
import micdoodle8.mods.galacticraft.api.transmission.tile.IConductor;
import micdoodle8.mods.galacticraft.core.blocks.BlockAdvanced;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import micdoodle8.mods.galacticraft.core.blocks.ISortableBlock;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import micdoodle8.mods.galacticraft.core.energy.tile.EnergyStorageTile;
import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityBeamReceiver;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.NonNullList;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.redstone.Orientation;

public class BlockBeamReceiver extends BlockAdvanced implements EntityBlock, IShiftDescription, ISortableBlock, LegacyBlockMetadata, CreativeVariants
{

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        return BlockUtil.miningDrops(loot, this, 1, 0);
    }


    public static final EnumProperty<Direction> FACING = EnumProperty.create("facing", Direction.class);
    protected static final AABB UP_AABB = new AABB(0.3F, 0.3F, 0.3F, 0.7F, 1.0F, 0.7F);
    protected static final AABB DOWN_AABB = new AABB(0.2F, 0.0F, 0.2F, 0.8F, 0.42F, 0.8F);
    protected static final AABB EAST_AABB = new AABB(0.58F, 0.2F, 0.2F, 1.0F, 0.8F, 0.8F);
    protected static final AABB WEST_AABB = new AABB(0.0F, 0.2F, 0.2F, 0.42F, 0.8F, 0.8F);
    protected static final AABB NORTH_AABB = new AABB(0.2F, 0.2F, 0.0F, 0.8F, 0.8F, 0.42F);
    protected static final AABB SOUTH_AABB = new AABB(0.2F, 0.2F, 0.58F, 0.8F, 0.8F, 1.0F);

    public BlockBeamReceiver(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_PLANETS, assetName)
            .mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(0.6F, 2.5F).sound(SoundType.METAL).noOcclusion());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter source, BlockPos pos, CollisionContext context)
    {
        switch (state.getValue(FACING))
        {
            case UP:
                return Shapes.create(UP_AABB);
            case DOWN:
                return Shapes.create(DOWN_AABB);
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
    public void neighborChanged(BlockState state, Level worldIn, BlockPos pos, Block blockIn, Orientation orientation, boolean movedByPiston)
    {
        int oldMeta = getMetaFromState(state);
        int meta = this.getMetadataFromAngle(worldIn, pos, Direction.from3DDataValue(oldMeta).getOpposite());

        if (meta == -1)
        {
            worldIn.destroyBlock(pos, true);
        } else if (meta != oldMeta)
        {
            worldIn.setBlock(pos, getStateFromMeta(meta), 3);
            BlockEntity thisTile = worldIn.getBlockEntity(pos);
            if (thisTile instanceof TileEntityBeamReceiver)
            {
                TileEntityBeamReceiver thisReceiver = (TileEntityBeamReceiver) thisTile;
                thisReceiver.setFacing(Direction.from3DDataValue(meta));
                thisReceiver.invalidateReflector();
                thisReceiver.initiateReflector();
            }
        }

        super.neighborChanged(state, worldIn, pos, blockIn, orientation, movedByPiston);
    }

    @Override
    protected void onPlace(BlockState state, Level world, BlockPos pos, BlockState previous, boolean moving)
    {
        BlockEntity thisTile = world.getBlockEntity(pos);
        if (thisTile instanceof TileEntityBeamReceiver)
        {
            ((TileEntityBeamReceiver) thisTile).setFacing(Direction.from3DDataValue(getMetaFromState(state)));
        }
    }

    private int getMetadataFromAngle(Level world, BlockPos pos, Direction side)
    {
        Direction direction = side.getOpposite();

        BlockEntity tileAt = world.getBlockEntity(pos.offset(direction.getStepX(), direction.getStepY(), direction.getStepZ()));

        if (tileAt instanceof EnergyStorageTile)
        {
            if (((EnergyStorageTile) tileAt).getModeFromDirection(direction.getOpposite()) != null)
            {
                return direction.ordinal();
            } else
            {
                return -1;
            }
        }

        if (EnergyUtil.otherModCanReceive(tileAt, direction.getOpposite()))
        {
            return direction.ordinal();
        }

        for (Direction adjacentDir : Direction.values())
        {
            if (adjacentDir == direction)
            {
                continue;
            }
            tileAt = world.getBlockEntity(pos.offset(adjacentDir.getStepX(), adjacentDir.getStepY(), adjacentDir.getStepZ()));

            if (tileAt instanceof IConductor)
            {
                continue;
            }

            if (tileAt instanceof EnergyStorageTile && ((EnergyStorageTile) tileAt).getModeFromDirection(adjacentDir.getOpposite()) != null)
            {
                return adjacentDir.ordinal();
            }

            if (EnergyUtil.otherModCanReceive(tileAt, adjacentDir.getOpposite()))
            {
                return adjacentDir.ordinal();
            }
        }

        return -1;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        int metadata = this.getMetadataFromAngle(context.getLevel(), context.getClickedPos(), context.getClickedFace());
        if (metadata != -1)
        {
            return this.getStateFromMeta(metadata);
        }

        Player player = context.getPlayer();
        if (player != null && context.getLevel().isClientSide())
        {
            player.sendSystemMessage(Component.literal(EnumColor.RED + GCCoreUtil.translate("gui.receiver.cannot_attach")));
        }
        return null;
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
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new TileEntityBeamReceiver(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
    {
        return (world, pos, blockState, blockEntity) -> {
            if (blockEntity instanceof TileEntityBeamReceiver beam)
            {
                beam.update();
            }
        };
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        list.add(new ItemStack(this, 1));
    }

    @Override
    public boolean onMachineActivated(Level worldIn, BlockPos pos, BlockState state, Player playerIn, InteractionHand hand, ItemStack heldItem, Direction side, float hitX, float hitY, float hitZ)
    {
        BlockEntity tile = worldIn.getBlockEntity(pos);

        if (tile instanceof TileEntityBeamReceiver)
        {
            return ((TileEntityBeamReceiver) tile).onMachineActivated(worldIn, pos, state, playerIn, hand, heldItem, side, hitX, hitY, hitZ);
        }

        return false;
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
        builder.add(FACING);
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.MACHINE;
    }
}
