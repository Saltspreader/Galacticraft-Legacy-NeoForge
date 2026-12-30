/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.blocks;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.Block;
import micdoodle8.mods.galacticraft.api.block.IPartialSealableBlock;
import micdoodle8.mods.galacticraft.core.blocks.BlockMulti;
import micdoodle8.mods.galacticraft.core.blocks.BlockTileGC;
import micdoodle8.mods.galacticraft.core.blocks.ISortableBlock;
import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityLaserTurret;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

public class BlockLaserTurret extends BlockTileGC implements EntityBlock, IShiftDescription, IPartialSealableBlock, ISortableBlock, LegacyBlockMetadata
{

    public static final EnumProperty<Direction> FACING = EnumProperty.create("facing", Direction.class, direction -> direction.getAxis() != Direction.Axis.Y);

    public BlockLaserTurret(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_PLANETS, assetName)
            .mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(2.5F, 2.5F).sound(SoundType.METAL).noOcclusion());
    }

    @Override
    public RenderShape getRenderShape(BlockState state)
    {
        return RenderShape.MODEL;
    }

    @Override
    public boolean onMachineActivated(Level world, BlockPos pos, BlockState state, Player playerIn, InteractionHand hand, ItemStack heldItem, Direction side, float hitX, float hitY, float hitZ)
    {
        if (!(world.getBlockEntity(pos) instanceof TileEntityLaserTurret turret))
        {
            return false;
        }
        if (playerIn instanceof ServerPlayer player)
        {
            GCMachineMenus.openLaserTurret(player, turret);
        }
        return true;
    }

    @Override
    public void setPlacedBy(Level worldIn, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack)
    {
        BlockEntity tile = worldIn.getBlockEntity(pos);
        if (tile instanceof TileEntityLaserTurret && placer != null)
        {
            ((TileEntityLaserTurret) tile).setOwnerUUID(placer.getUUID());
            ((TileEntityLaserTurret) tile).addPlayer(placer.getName().getString());
        }
        int angle = Mth.floor((placer == null ? 0.0F : placer.getYRot()) * 4.0F / 360.0F + 0.5D) & 3;
        int change = Direction.from2DDataValue(angle).getOpposite().get2DDataValue();
        worldIn.setBlock(pos, getStateFromMeta(change), 3);
        BlockMulti.onPlacement(worldIn, pos, placer, this);
    }

    @Override
    public boolean onUseWrench(Level world, BlockPos pos, Player entityPlayer, InteractionHand hand, ItemStack heldItem, Direction side, float hitX, float hitY, float hitZ)
    {
        int change = world.getBlockState(pos).getValue(FACING).getClockWise().get2DDataValue();
        world.setBlock(pos, this.getStateFromMeta(change), 3);
        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new TileEntityLaserTurret(pos, state);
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
    public boolean isSealed(Level worldIn, BlockPos pos, Direction direction)
    {
        return true;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
    {
        return type == GCBlockEntities.LASER_TURRET.get()
            ? (world, pos, blockState, tile) -> ((TileEntityLaserTurret) tile).update() : null;
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.MACHINE;
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        Direction enumfacing = Direction.from2DDataValue(meta % 4);
        return this.defaultBlockState().setValue(FACING, enumfacing);
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return state.getValue(FACING).get2DDataValue();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(FACING);
    }
}
