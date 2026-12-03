/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import net.minecraft.world.level.storage.loot.LootParams;
import java.util.List;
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
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.redstone.Orientation;

import net.minecraftforge.api.distmarker.OnlyIn;

import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class BlockCheese extends Block implements IShiftDescription, ISortableBlock, LegacyBlockMetadata
{

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        return List.of();
    }


    public static final IntegerProperty BITES = IntegerProperty.create("bites", 0, 6);
    protected static final AABB[] CHEESE_AABB = new AABB[]
    {new AABB(0.0625, 0.0, 0.0625, 0.9375, 0.5, 0.9375), new AABB(0.1875, 0.0, 0.0625, 0.9375, 0.5, 0.9375), new AABB(0.3125, 0.0, 0.0625, 0.9375, 0.5, 0.9375),
            new AABB(0.4375, 0.0, 0.0625, 0.9375, 0.5, 0.9375), new AABB(0.5625, 0.0, 0.0625, 0.9375, 0.5, 0.9375), new AABB(0.6875, 0.0, 0.0625, 0.9375, 0.5, 0.9375),
            new AABB(0.8125, 0.0, 0.0625, 0.9375, 0.5, 0.9375)};

    public BlockCheese(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_CORE, assetName)
            .mapColor(MapColor.NONE).strength(0.5F).sound(SoundType.WOOL).randomTicks().noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(BITES, Integer.valueOf(0)));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter source, BlockPos pos, CollisionContext context)
    {
        int bites = 0;
        if (state.getBlock() instanceof BlockCheese)
        {
            bites = ((Integer) state.getValue(BITES)).intValue();
        }
        return Shapes.create(CHEESE_AABB[bites]);
    }

    @Override
    public VoxelShape getBlockSupportShape(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        return Shapes.empty();
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit)
    {
        if (!player.canEat(false))
        {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide())
        {
            this.eatCheeseSlice(level, pos, state, player);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void attack(BlockState state, Level level, BlockPos pos, Player player)
    {
        if (!level.isClientSide() && player.canEat(false))
        {
            this.eatCheeseSlice(level, pos, state, player);
        }
    }

    private void eatCheeseSlice(Level level, BlockPos pos, BlockState state, Player player)
    {
        player.getFoodData().eat(2, 0.1F);
        int bites = state.getValue(BITES);
        if (bites < 6)
        {
            level.setBlock(pos, state.setValue(BITES, bites + 1), Block.UPDATE_ALL);
        }
        else
        {
            level.removeBlock(pos, false);
        }
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos)
    {
        return level.getBlockState(pos.below()).isSolid();
    }

    @Override
    public void neighborChanged(BlockState state, Level worldIn, BlockPos pos, Block blockIn, Orientation orientation, boolean movedByPiston)
    {
        if (!this.canSurvive(state, worldIn, pos))
        {
            worldIn.removeBlock(pos, false);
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
        return this.defaultBlockState().setValue(BITES, Integer.valueOf(meta));
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData)
    {
        return new ItemStack(Items.CAKE, 1);
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return ((Integer) state.getValue(BITES)).intValue();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(BITES);
    }

    @Override
    public int getAnalogOutputSignal(BlockState blockState, Level worldIn, BlockPos pos, Direction direction)
    {
        return (7 - ((Integer) worldIn.getBlockState(pos).getValue(BITES)).intValue()) * 2;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state)
    {
        return true;
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.GENERAL;
    }
}
