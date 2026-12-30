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
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.network.chat.Component;
import java.util.UUID;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;

import net.minecraft.world.level.Level;

import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.tile.TileEntityTelemetry;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class BlockTelemetry extends BlockAdvanced implements EntityBlock, IShiftDescription, ISortableBlock
{

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    public BlockTelemetry(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_CORE, assetName)
            .mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(1.0F, 2.5F).sound(SoundType.METAL));
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public boolean onUseWrench(Level world, BlockPos pos, Player player, InteractionHand hand,
        ItemStack heldItem, Direction side, float hitX, float hitY, float hitZ)
    {
        BlockState state = world.getBlockState(pos);
        world.setBlock(pos, state.setValue(FACING, state.getValue(FACING).getClockWise()), Block.UPDATE_CLIENTS);
        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new TileEntityTelemetry(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
    {
        return level.isClientSide() ? null : (world, pos, blockState, entity) -> {
            if (entity instanceof TileEntityTelemetry telemetry)
            {
                telemetry.update();
            }
        };
    }

    @Override
    public boolean onMachineActivated(Level world, BlockPos pos, BlockState state, Player entityPlayer, InteractionHand hand, ItemStack heldItem, Direction side, float hitX, float hitY, float hitZ)
    {
        if (!world.isClientSide())
        {
            BlockEntity tile = world.getBlockEntity(pos);
            if (tile instanceof TileEntityTelemetry)
            {
                ItemStack held = heldItem;
                // Look for Frequency Module
                if (!held.isEmpty() && held.getItem() == GCItems.basicItem && GCItemData.variant(held) == 19)
                {
                    CompoundTag fmData = GCItemData.read(held);
                    if (fmData.contains("linkedUUIDMost") && fmData.contains("linkedUUIDLeast"))
                    {
                        UUID uuid = new UUID(fmData.getLongOr("linkedUUIDMost", 0L), fmData.getLongOr("linkedUUIDLeast", 0L));
                        ((TileEntityTelemetry) tile).addTrackedEntity(uuid);
                        entityPlayer.sendSystemMessage(Component.literal(GCCoreUtil.translate("gui.telemetry_succeed.message")));
                    } else
                    {
                        entityPlayer.sendSystemMessage(Component.literal(GCCoreUtil.translate("gui.telemetry_fail.message")));

                    }
                    fmData.putInt("teCoordX", pos.getX());
                    fmData.putInt("teCoordY", pos.getY());
                    fmData.putInt("teCoordZ", pos.getZ());
                    fmData.putInt("teDim", GCCoreUtil.getDimensionID(world));
                    GCItemData.setData(held, fmData);
                    return true;
                }

                ItemStack wearing = GCPlayerStats.get(entityPlayer).getFrequencyModuleInSlot();
                if (wearing != null && !wearing.isEmpty())
                {
                    if (GCItemData.read(wearing).contains("teDim"))
                    {
                        return false;
                    }
                    entityPlayer.sendSystemMessage(Component.literal(GCCoreUtil.translate("gui.telemetry_fail_wearing_it.message")));
                } else
                {
                    entityPlayer.sendSystemMessage(Component.literal(GCCoreUtil.translate("gui.telemetry_fail_no_frequency_module.message")));
                }
            }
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
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.MACHINE;
    }
}
