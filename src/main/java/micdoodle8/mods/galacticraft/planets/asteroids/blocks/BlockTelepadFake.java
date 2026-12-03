/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.blocks;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.storage.loot.LootParams;
import java.util.List;
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraft.world.level.block.state.StateDefinition;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityTelepadFake;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;


public class BlockTelepadFake extends Block implements EntityBlock, LegacyBlockMetadata
{

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        return List.of();
    }


    public static final BooleanProperty TOP = BooleanProperty.create("top");
    public static final BooleanProperty CONNECTABLE = BooleanProperty.create("connectable");
    protected static final AABB AABB_TOP = new AABB(0.0F, 0.55F, 0.0F, 1.0F, 1.0F, 1.0F);
    protected static final AABB AABB_BOTTOM = new AABB(0.0F, 0.0F, 0.0F, 1.0F, 0.2F, 1.0F);

    public BlockTelepadFake(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_PLANETS, assetName)
            .mapColor(MapColor.METAL).strength(0.6F, 1000000000000000.0F).sound(SoundType.METAL).noOcclusion());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter source, BlockPos pos, CollisionContext context)
    {
        return Shapes.create(state.getValue(TOP) ? AABB_TOP : AABB_BOTTOM);
    }

    public void makeFakeBlock(Level worldObj, BlockPos pos, BlockPos mainBlock, BlockState state)
    {
        worldObj.setBlock(pos, state, 3);
        if (worldObj.getBlockEntity(pos) instanceof TileEntityTelepadFake part)
        {
            part.setMainBlock(mainBlock);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit)
    {
        return world.getBlockEntity(pos) instanceof TileEntityTelepadFake part && part.onActivated(player)
            ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    @Override
    public RenderShape getRenderShape(BlockState state)
    {
        return RenderShape.INVISIBLE;
    }

    @Override
    public VoxelShape getBlockSupportShape(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        return Shapes.empty();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new TileEntityTelepadFake(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
    {
        return (world, pos, blockState, blockEntity) -> {
            if (blockEntity instanceof TileEntityTelepadFake part)
            {
                part.update();
            }
        };
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos)
    {
        if (level.getBlockEntity(pos) instanceof TileEntityTelepadFake part
            && part.mainBlockPosition != null && !part.mainBlockPosition.equals(pos))
        {
            BlockState center = level.getBlockState(part.mainBlockPosition);
            if (center.getBlock() instanceof BlockShortRangeTelepad)
            {
                return center.getDestroyProgress(player, level, part.mainBlockPosition);
            }
        }
        return super.getDestroyProgress(state, player, level, pos);
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader world, BlockPos pos, BlockState state, boolean includeData)
    {
        if (world.getBlockEntity(pos) instanceof TileEntityTelepadFake telepad)
        {
            BlockPos mainBlockPosition = telepad.mainBlockPosition;
            if (mainBlockPosition != null && !mainBlockPosition.equals(pos))
            {
                BlockState mainBlockState = world.getBlockState(mainBlockPosition);
                if (!mainBlockState.isAir())
                {
                    return mainBlockState.getCloneItemStack(world, mainBlockPosition, includeData);
                }
            }
        }

        return ItemStack.EMPTY;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(TOP, CONNECTABLE);
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        return this.defaultBlockState().setValue(TOP, meta % 2 == 1).setValue(CONNECTABLE, meta > 1);
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return (state.getValue(TOP) ? 1 : 0) + (state.getValue(CONNECTABLE) ? 2 : 0);
    }
}
