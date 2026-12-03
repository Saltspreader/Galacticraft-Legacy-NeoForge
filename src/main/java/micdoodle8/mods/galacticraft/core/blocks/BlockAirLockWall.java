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
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.item.ItemStack;
import java.util.List;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraft.world.level.block.state.StateDefinition;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.OnlyIn;

import micdoodle8.mods.galacticraft.api.block.IPartialSealableBlock;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;

public class BlockAirLockWall extends Block implements IPartialSealableBlock, ISortableBlock, LegacyBlockMetadata
{

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        return List.of();
    }


    public static final EnumProperty<EnumAirLockSealConnection> CONNECTION_TYPE = EnumProperty.create("connection", EnumAirLockSealConnection.class);
    protected static final AABB AABB_X = new AABB(0.25, 0.0, 0.0, 0.75, 1.0, 1.0);
    protected static final AABB AABB_Z = new AABB(0.0, 0.0, 0.25, 1.0, 1.0, 0.75);
    protected static final AABB AABB_FLAT = new AABB(0.0, 0.25, 0.0, 1.0, 0.75, 1.0);

    public enum EnumAirLockSealConnection implements StringRepresentable
    {

        X("x"), Z("z"), FLAT("flat");

        private final String name;

        EnumAirLockSealConnection(String name)
        {
            this.name = name;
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

    public BlockAirLockWall(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_CORE, assetName)
            .mapColor(MapColor.METAL).strength(1000.0F).sound(SoundType.METAL).noOcclusion().dynamicShape());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter source, BlockPos pos, CollisionContext context)
    {
        switch (getConnection(source, pos))
        {
            case X:
                return Shapes.create(AABB_X);
            case Z:
                return Shapes.create(AABB_Z);
            default:
            case FLAT:
                return Shapes.create(AABB_FLAT);
        }
    }

    @Override
    public VoxelShape getBlockSupportShape(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        return Shapes.empty();
    }

    @Override
    public boolean isSealed(Level worldIn, BlockPos pos, Direction direction)
    {
        return true;
    }

//    @Override
//    public Item getItem(World world, BlockPos pos)
//    {
//        return null;
//    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.MACHINE;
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
        builder.add(CONNECTION_TYPE);
    }

    private BlockState connectedState(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        return state.setValue(CONNECTION_TYPE, getConnection(worldIn, pos));
    }

    private EnumAirLockSealConnection getConnection(BlockGetter worldIn, BlockPos pos)
    {
        EnumAirLockSealConnection connection;

        Block frameID = GCBlocks.airLockFrame;
        Block sealID = GCBlocks.airLockSeal;

        Block idXMin = worldIn.getBlockState(pos.relative(Direction.WEST)).getBlock();
        Block idXMax = worldIn.getBlockState(pos.relative(Direction.EAST)).getBlock();

        if (idXMin != frameID && idXMax != frameID && idXMin != sealID && idXMax != sealID)
        {
            connection = EnumAirLockSealConnection.X;
        } else
        {
            int adjacentCount = 0;

            for (Direction dir : java.util.List.of(Direction.SOUTH, Direction.WEST, Direction.NORTH, Direction.EAST))
            {
                Block blockID = worldIn.getBlockState(pos.relative(dir)).getBlock();

                if (blockID == GCBlocks.airLockFrame || blockID == GCBlocks.airLockSeal)
                {
                    adjacentCount++;
                }
            }

            if (adjacentCount == 4)
            {
                connection = EnumAirLockSealConnection.FLAT;
            } else
            {
                connection = EnumAirLockSealConnection.Z;
            }
        }

        return connection;
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return 0;
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        return this.defaultBlockState();
    }
}
