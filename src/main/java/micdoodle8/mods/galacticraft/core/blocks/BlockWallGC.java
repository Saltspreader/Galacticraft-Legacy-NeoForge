/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.storage.loot.LootParams;
import java.util.List;
import net.minecraft.world.item.context.BlockPlaceContext;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.core.NonNullList;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;


import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;

public class BlockWallGC extends Block implements ISortableBlock, LegacyBlockMetadata, CreativeVariants
{

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        return BlockUtil.miningDrops(loot, this, 1, this.getMetaFromState(state));
    }

    //@noformat
    protected static final AABB[] AABB_BY_INDEX = new AABB[]
    {
        new AABB(0.25D, 0.0D, 0.25D, 0.75D, 1.0D, 0.75D), new AABB(0.25D, 0.0D, 0.25D, 0.75D, 1.0D, 1.0D),
        new AABB(0.0D, 0.0D, 0.25D, 0.75D, 1.0D, 0.75D), new AABB(0.0D, 0.0D, 0.25D, 0.75D, 1.0D, 1.0D),
        new AABB(0.25D, 0.0D, 0.0D, 0.75D, 1.0D, 0.75D), new AABB(0.3125D, 0.0D, 0.0D, 0.6875D, 0.875D, 1.0D),
        new AABB(0.0D, 0.0D, 0.0D, 0.75D, 1.0D, 0.75D), new AABB(0.0D, 0.0D, 0.0D, 0.75D, 1.0D, 1.0D),
        new AABB(0.25D, 0.0D, 0.25D, 1.0D, 1.0D, 0.75D), new AABB(0.25D, 0.0D, 0.25D, 1.0D, 1.0D, 1.0D),
        new AABB(0.0D, 0.0D, 0.3125D, 1.0D, 0.875D, 0.6875D), new AABB(0.0D, 0.0D, 0.25D, 1.0D, 1.0D, 1.0D),
        new AABB(0.25D, 0.0D, 0.0D, 1.0D, 1.0D, 0.75D), new AABB(0.25D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D),
        new AABB(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 0.75D), new AABB(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D)
    };
    
    protected static final AABB[] CLIP_AABB_BY_INDEX = new AABB[]
    {
    	AABB_BY_INDEX[0].setMaxY(1.5D), AABB_BY_INDEX[1].setMaxY(1.5D), AABB_BY_INDEX[2].setMaxY(1.5D), 
    	AABB_BY_INDEX[3].setMaxY(1.5D), AABB_BY_INDEX[4].setMaxY(1.5D), AABB_BY_INDEX[5].setMaxY(1.5D),
        AABB_BY_INDEX[6].setMaxY(1.5D), AABB_BY_INDEX[7].setMaxY(1.5D), AABB_BY_INDEX[8].setMaxY(1.5D), 
        AABB_BY_INDEX[9].setMaxY(1.5D), AABB_BY_INDEX[10].setMaxY(1.5D), AABB_BY_INDEX[11].setMaxY(1.5D), 
        AABB_BY_INDEX[12].setMaxY(1.5D), AABB_BY_INDEX[13].setMaxY(1.5D), AABB_BY_INDEX[14].setMaxY(1.5D), 
        AABB_BY_INDEX[15].setMaxY(1.5D)
    };
    
    //@format
    public final static BooleanProperty            UP      = BooleanProperty.create("up");
    public final static BooleanProperty            NORTH   = BooleanProperty.create("north");
    public final static BooleanProperty            EAST    = BooleanProperty.create("east");
    public final static BooleanProperty            SOUTH   = BooleanProperty.create("south");
    public final static BooleanProperty            WEST    = BooleanProperty.create("west");
    public final static EnumProperty<BlockType> VARIANT = EnumProperty.create("variant", BlockType.class);

    public BlockWallGC(String name)
    {
        super(BlockUtil.properties(Constants.MOD_ID_CORE, name)
            .mapColor(MapColor.STONE).strength(1.5F).noOcclusion().dynamicShape());
        this.registerDefaultState(this.defaultBlockState().setValue(UP, Boolean.FALSE).setValue(NORTH, Boolean.FALSE).setValue(EAST, Boolean.FALSE).setValue(SOUTH, Boolean.FALSE).setValue(WEST, Boolean.FALSE).setValue(VARIANT, BlockType.TIN_1_WALL));
    }

    @Override
    public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player)
    {
        if (this.getMetaFromState(state) == 5)
        {
            return true;
        }
        return BlockUtil.canHarvestWithPickaxe(player, this.pickaxeTier(state));
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos)
    {
        BlockState speedReference = this.getMetaFromState(state) == 5
            ? Blocks.DIRT.defaultBlockState() : BlockUtil.pickaxeReference(this.pickaxeTier(state));
        return BlockUtil.destroyProgress(state, level, player, pos, state.getDestroySpeed(level, pos), speedReference);
    }

    private int pickaxeTier(BlockState state)
    {
        return switch (this.getMetaFromState(state))
        {
            case 3 -> 3;
            case 4 -> 0;
            default -> 1;
        };
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter source, BlockPos pos, CollisionContext context)
    {
        state = this.connectedState(state, source, pos);
        return Shapes.create(AABB_BY_INDEX[getAABBIndex(state)]);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, BlockGetter worldIn, BlockPos pos, CollisionContext context)
    {
        blockState = this.connectedState(blockState, worldIn, pos);
        return Shapes.create(CLIP_AABB_BY_INDEX[getAABBIndex(blockState)]);
    }

    private static int getAABBIndex(BlockState state)
    {
        int i = 0;

        if (state.getValue(NORTH))
        {
            i |= 1 << Direction.NORTH.get2DDataValue();
        }

        if (state.getValue(EAST))
        {
            i |= 1 << Direction.EAST.get2DDataValue();
        }

        if (state.getValue(SOUTH))
        {
            i |= 1 << Direction.SOUTH.get2DDataValue();
        }

        if (state.getValue(WEST))
        {
            i |= 1 << Direction.WEST.get2DDataValue();
        }

        return i;
    }

    private boolean canConnectTo(BlockGetter world, BlockPos pos)
    {
        BlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        if (state.is(Blocks.BARRIER))
        {
            return false;
        }
        if (block == this || block instanceof FenceGateBlock)
        {
            return true;
        }
        return state.isSolidRender() && state.isCollisionShapeFullBlock(world, pos)
            && !state.is(Blocks.PUMPKIN) && !state.is(Blocks.CARVED_PUMPKIN)
            && !state.is(Blocks.JACK_O_LANTERN) && !state.is(Blocks.MELON);
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        for (int i = 0; i < 6; ++i)
        {
            list.add(GCItemData.fromLegacyMetadata(this, 1, i));
        }
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        BlockState state = this.getStateFromMeta(Math.max(0, GCItemData.variant(context.getItemInHand())));
        return this.connectedState(state, context.getLevel(), context.getClickedPos());
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        return this.defaultBlockState().setValue(VARIANT, BlockType.values()[meta % 6]);
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return state.getValue(VARIANT).ordinal();
    }

    private BlockState connectedState(BlockState state, BlockGetter world, BlockPos pos)
    {
        boolean flag = this.canConnectTo(world, pos.north());
        boolean flag1 = this.canConnectTo(world, pos.east());
        boolean flag2 = this.canConnectTo(world, pos.south());
        boolean flag3 = this.canConnectTo(world, pos.west());
        boolean flag4 = flag && !flag1 && flag2 && !flag3 || !flag && flag1 && !flag2 && flag3;
        return state.setValue(UP, !flag4 || !world.getBlockState(pos.above()).isAir()).setValue(NORTH, flag).setValue(EAST, flag1).setValue(SOUTH, flag2).setValue(WEST, flag3);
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
        builder.add(UP, NORTH, EAST, WEST, SOUTH, VARIANT);
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.WALLS;
    }

    public enum BlockType implements StringRepresentable
    {

        TIN_1_WALL("tin_1_wall"), TIN_2_WALL("tin_2_wall"), MOON_STONE_WALL("moon_stone_wall"), MOON_DUNGEON_BRICK_WALL("moon_dungeon_brick_wall"), MARS_COBBLESTONE_WALL("mars_cobblestone_wall"), MARS_DUNGEON_BRICK_WALL("mars_dungeon_brick_wall");

        private String name;

        BlockType(String name)
        {
            this.name = name;
        }

        @Override
        public String toString()
        {
            return this.getName();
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
}
