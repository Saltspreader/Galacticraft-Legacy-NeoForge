/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.blocks;

import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.storage.loot.LootParams;
import java.util.List;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import micdoodle8.mods.galacticraft.api.block.IBlockFaceSupport;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.neoforged.api.distmarker.Dist;
import net.minecraft.world.level.block.state.StateDefinition;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.core.blocks.BlockTransmitter;
import micdoodle8.mods.galacticraft.core.blocks.ISortableBlock;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.tile.TileEntityAluminumWire;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFluidPipe;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.OxygenUtil;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.core.NonNullList;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.OnlyIn;

public class BlockWalkway extends BlockTransmitter implements EntityBlock, IShiftDescription, ISortableBlock, LegacyBlockMetadata, CreativeVariants
{

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        return BlockUtil.miningDrops(loot, this, 1, this.getMetaFromState(state));
    }


    public static final EnumProperty<EnumWalkwayType> WALKWAY_TYPE = EnumProperty.create("type", EnumWalkwayType.class);
    protected static final AABB AABB_UNCONNECTED = new AABB(0.0, 0.32, 0.0, 1.0, 1.0, 1.0);
    protected static final AABB AABB_CONNECTED_DOWN = new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);

    public enum EnumWalkwayType implements StringRepresentable
    {

        WALKWAY(0, "walkway"), WALKWAY_WIRE(1, "walkway_wire"), WALKWAY_PIPE(2, "walkway_pipe");

        private final int meta;
        private final String name;

        private EnumWalkwayType(int meta, String name)
        {
            this.meta = meta;
            this.name = name;
        }

        public int getMeta()
        {
            return this.meta;
        }

        private final static EnumWalkwayType[] values = values();

        public static EnumWalkwayType byMetadata(int meta)
        {
            return values[meta % values.length];
        }

        @Override
        public String getSerializedName()
        {
            return this.getName();
        }

        public String getName()
        {
            return this.name;
        }
    }

    protected BlockWalkway(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_PLANETS, assetName)
            .mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(1.0F, 2.5F).sound(SoundType.METAL).noOcclusion().dynamicShape());
        this.registerDefaultState(this.stateDefinition.any().setValue(WALKWAY_TYPE, EnumWalkwayType.WALKWAY));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter source, BlockPos pos, CollisionContext context)
    {
        state = this.connectedState(state, source, pos);

        if (state.getValue(DOWN))
        {
            return Shapes.create(AABB_CONNECTED_DOWN);
        }

        return Shapes.create(AABB_UNCONNECTED);
    }

    @Override
    public VoxelShape getBlockSupportShape(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        return Shapes.empty();
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
    {
        return (world, pos, blockState, tile) ->
        {
            if (tile instanceof TileEntityFluidPipe pipe)
            {
                pipe.update();
            }
        };
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        int metadata = this.getMetaFromState(state);
        if (metadata == EnumWalkwayType.WALKWAY_PIPE.getMeta())
        {
            return new TileEntityFluidPipe(pos, state);
        }

        if (metadata == EnumWalkwayType.WALKWAY_WIRE.getMeta())
        {
            return new TileEntityAluminumWire(pos, state);
        }

        return null;
    }

    @Override
    public NetworkType getNetworkType(BlockState state)
    {
        if (state.getValue(WALKWAY_TYPE) == EnumWalkwayType.WALKWAY_PIPE)
        {
            return NetworkType.FLUID;
        }

        if (state.getValue(WALKWAY_TYPE) == EnumWalkwayType.WALKWAY_WIRE)
        {
            return NetworkType.POWER;
        }

        return null;
    }

    @Override
    public String getShiftDescription(int meta)
    {
        if (meta == EnumWalkwayType.WALKWAY.getMeta())
        {
            return GCCoreUtil.translate("tile.walkway.walkway.description");
        } else if (meta == EnumWalkwayType.WALKWAY_WIRE.getMeta())
        {
            return GCCoreUtil.translate("tile.walkway.walkway_wire.description");
        } else if (meta == EnumWalkwayType.WALKWAY_PIPE.getMeta())
        {
            return GCCoreUtil.translate("tile.walkway.walkway_pipe.description");
        }

        return "";
    }

    @Override
    public boolean showDescription(int meta)
    {
        return true;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
        Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random)
    {
        return this.connectedState(state, level, pos);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(WALKWAY_TYPE, NORTH, EAST, SOUTH, WEST, DOWN);
    }

    @Override
    public BlockState connectedState(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        Object[] connectable = new Object[Direction.values().length];

        BlockEntity tileEntity = null;

        if (state.getValue(WALKWAY_TYPE) != EnumWalkwayType.WALKWAY)
        {
            tileEntity = worldIn.getBlockEntity(pos);
        }
        for (Direction direction : Direction.values())
        {
            if (direction == Direction.UP || (direction == Direction.DOWN && tileEntity == null))
            {
                continue;
            }

            if (state.getValue(WALKWAY_TYPE) == EnumWalkwayType.WALKWAY)
            {
                BlockPos neighbour = pos.relative(direction);
                Block block = worldIn.getBlockState(neighbour).getBlock();

                if (block == this || IBlockFaceSupport.isSturdy(worldIn, neighbour, direction.getOpposite(), false))
                {
                    connectable[direction.ordinal()] = block;
                }
            } else if (tileEntity != null && state.getValue(WALKWAY_TYPE) == EnumWalkwayType.WALKWAY_PIPE)
            {
                connectable = OxygenUtil.getAdjacentFluidConnections(tileEntity);
            } else if (tileEntity != null && state.getValue(WALKWAY_TYPE) == EnumWalkwayType.WALKWAY_WIRE)
            {
                connectable = EnergyUtil.getAdjacentPowerConnections(tileEntity);
            }
        }

        return state.setValue(NORTH, Boolean.valueOf(connectable[Direction.NORTH.ordinal()] != null)).setValue(EAST, Boolean.valueOf(connectable[Direction.EAST.ordinal()] != null))
            .setValue(SOUTH, Boolean.valueOf(connectable[Direction.SOUTH.ordinal()] != null)).setValue(WEST, Boolean.valueOf(connectable[Direction.WEST.ordinal()] != null))
            .setValue(DOWN, Boolean.valueOf(connectable[Direction.DOWN.ordinal()] != null));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        return this.getStateFromMeta(Math.max(0, GCItemData.variant(context.getItemInHand())));
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        return this.defaultBlockState().setValue(WALKWAY_TYPE, EnumWalkwayType.byMetadata(meta));
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return ((EnumWalkwayType) state.getValue(WALKWAY_TYPE)).getMeta();
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        list.add(new ItemStack(this, 1));
        list.add(GCItemData.fromLegacyMetadata(this, 1, 1));
        list.add(GCItemData.fromLegacyMetadata(this, 1, 2));
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.GENERAL;
    }
}
