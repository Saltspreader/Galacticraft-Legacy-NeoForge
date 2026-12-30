/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.item.ItemStack;
import java.util.List;
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.neoforged.api.distmarker.Dist;
import net.minecraft.world.level.block.state.StateDefinition;


import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

import net.neoforged.api.distmarker.OnlyIn;

import micdoodle8.mods.galacticraft.api.block.IPartialSealableBlock;
import micdoodle8.mods.galacticraft.core.util.SolarEnvironment;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.tile.TileEntityPlatform;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class BlockPlatform extends Block implements EntityBlock, IPartialSealableBlock, IShiftDescription, ISortableBlock, LegacyBlockMetadata
{

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        return BlockUtil.miningDrops(loot, this, 1, 0);
    }


    public static final EnumProperty<EnumCorner> CORNER = EnumProperty.create("type", EnumCorner.class);
    public static final float HEIGHT = 0.875F;
    protected static final AABB BOUNDING_BOX = new AABB(0.0D, 6 / 16.0D, 0.0D, 1.0D, HEIGHT, 1.0D);
    protected static final AABB BOUNDING_BOX_ZEROG = new AABB(0.0D, 6 / 16.0D, 0.0D, 1.0D, 1.0D, 1.0D);;

    public enum EnumCorner implements StringRepresentable
    {

        NONE(0, "none"), NW(1, "sw"), SW(2, "nw"), NE(3, "se"), SE(4, "ne");
        // Yes these labels are the wrong way round, n should be s! But the
        // BlockState model is hard-coded to work with this as it is.

        private final int meta;
        private final String name;

        EnumCorner(int meta, String name)
        {
            this.meta = meta;
            this.name = name;
        }

        public int getMeta()
        {
            return this.meta;
        }

        private final static EnumCorner[] values = values();

        public static EnumCorner byMetadata(int meta)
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

    public BlockPlatform(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_CORE, assetName)
            .mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(1.0F, 10.0F).sound(SoundType.METAL).noOcclusion().dynamicShape());
        this.registerDefaultState(this.stateDefinition.any().setValue(CORNER, EnumCorner.NONE));
    }

    private boolean checkAxis(Level worldIn, BlockPos pos, Block block, Direction facing)
    {
        int sameCount = 0;
        for (int i = 1; i <= 2; i++)
        {
            BlockState bs = worldIn.getBlockState(pos.relative(facing, i));
            if (bs.getBlock() == block && bs.getValue(BlockPlatform.CORNER) == BlockPlatform.EnumCorner.NONE)
            {
                sameCount++;
            }
        }

        return sameCount > 1;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        Level worldIn = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction side = context.getClickedFace();
        final Block id = GCBlocks.platform;

        if (checkAxis(worldIn, pos, id, Direction.EAST) || checkAxis(worldIn, pos, id, Direction.WEST) || checkAxis(worldIn, pos, id, Direction.NORTH)
            || checkAxis(worldIn, pos, id, Direction.SOUTH))
        {
            return null;
        }

        if (worldIn.getBlockState(pos.relative(Direction.DOWN)).getBlock() == GCBlocks.platform && side == Direction.UP)
        {
            return null;
        } else
        {
            return super.getStateForPlacement(context);
        }
    }

    @Override
    public VoxelShape getBlockSupportShape(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        return Shapes.empty();
    }

    @Override
    public RenderShape getRenderShape(BlockState state)
    {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new TileEntityPlatform(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
    {
        return (world, pos, blockState, blockEntity) -> {
            if (blockEntity instanceof TileEntityPlatform platform)
            {
                platform.update();
            }
        };
    }

    @Override
    public boolean isSealed(Level worldIn, BlockPos pos, Direction direction)
    {
        return direction == Direction.UP;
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
        return this.defaultBlockState().setValue(CORNER, EnumCorner.byMetadata(meta));
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return ((EnumCorner) state.getValue(CORNER)).getMeta();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(CORNER);
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.DECORATION;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context)
    {
        if (context instanceof EntityCollisionContext entityContext
            && world.getBlockEntity(pos) instanceof TileEntityPlatform platform
            && platform.allowsRiderThrough(entityContext.getEntity()))
        {
            return Shapes.empty();
        }
        return Shapes.create(world instanceof Level level && SolarEnvironment.isOrbitLevel(level)
            ? BOUNDING_BOX_ZEROG : BOUNDING_BOX);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context)
    {
        if (world.getBlockEntity(pos) instanceof TileEntityPlatform platform && platform.noCollide())
        {
            return state.getValue(CORNER) == EnumCorner.SE
                ? Shapes.box(9 / 16D, 0, 9 / 16D, 1, HEIGHT, 1)
                : Shapes.box(0, 0, 0, 7 / 16D, HEIGHT, 7 / 16D);
        }
        if (world instanceof Level level && SolarEnvironment.isOrbitLevel(level))
        {
            return Shapes.create(BOUNDING_BOX_ZEROG);
        }
        return Shapes.create(BOUNDING_BOX);
    }

}
