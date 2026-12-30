/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.storage.loot.LootParams;
import java.util.List;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.StringRepresentable;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenCompressor;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenDecompressor;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class BlockOxygenCompressor extends BlockAdvanced implements EntityBlock, IShiftDescription, ISortableBlock, LegacyBlockMetadata, CreativeVariants
{

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        return BlockUtil.miningDrops(loot, this, 1, this.getMetaFromState(state) & 12);
    }


    public static final int OXYGEN_COMPRESSOR_METADATA = 0;
    public static final int OXYGEN_DECOMPRESSOR_METADATA = 4;

    public static final EnumProperty<Direction> FACING = EnumProperty.create("facing", Direction.class, direction -> direction.getAxis() != Direction.Axis.Y);
    public static final EnumProperty<EnumCompressorType> TYPE = EnumProperty.create("type", EnumCompressorType.class);

    public enum EnumCompressorType implements StringRepresentable
    {

        COMPRESSOR(0, "compressor"), DECOMPRESSOR(1, "decompressor");

        private final int meta;
        private final String name;

        EnumCompressorType(int meta, String name)
        {
            this.meta = meta;
            this.name = name;
        }

        public int getMeta()
        {
            return this.meta;
        }

        private final static EnumCompressorType[] values = values();

        public static EnumCompressorType byMetadata(int meta)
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

    public BlockOxygenCompressor(boolean isActive, String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_CORE, assetName)
            .mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(1.0F, 2.5F).sound(SoundType.METAL));
    }

    @Override
    public boolean onMachineActivated(Level world, BlockPos pos, BlockState state, Player entityPlayer, InteractionHand hand, ItemStack heldItem, Direction side, float hitX, float hitY, float hitZ)
    {
        BlockEntity machine = world.getBlockEntity(pos);
        if (entityPlayer instanceof ServerPlayer player)
        {
            switch (machine)
            {
                case TileEntityOxygenCompressor compressor -> GCMachineMenus.openOxygenCompressor(player, compressor);
                case TileEntityOxygenDecompressor decompressor -> GCMachineMenus.openOxygenDecompressor(player, decompressor);
                case null, default ->
                {
                    return false;
                }
            }
        }
        return machine != null;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return switch (state.getValue(TYPE))
        {
            case COMPRESSOR -> new TileEntityOxygenCompressor(pos, state);
            case DECOMPRESSOR -> new TileEntityOxygenDecompressor(pos, state);
        };
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
    {
        return (world, pos, blockState, tile) ->
        {
            switch (tile)
            {
                case TileEntityOxygenCompressor compressor -> compressor.update();
                case TileEntityOxygenDecompressor decompressor -> decompressor.update();
                default -> { }
            }
        };
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        int variant = GCItemData.variant(context.getItemInHand());
        int type = variant >= OXYGEN_DECOMPRESSOR_METADATA ? OXYGEN_DECOMPRESSOR_METADATA : variant >= OXYGEN_COMPRESSOR_METADATA ? OXYGEN_COMPRESSOR_METADATA : 0;
        return this.getStateFromMeta(type | context.getHorizontalDirection().getOpposite().get2DDataValue());
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        list.add(GCItemData.fromLegacyMetadata(this, 1, BlockOxygenCompressor.OXYGEN_COMPRESSOR_METADATA));
        list.add(GCItemData.fromLegacyMetadata(this, 1, BlockOxygenCompressor.OXYGEN_DECOMPRESSOR_METADATA));
    }

    @Override
    public String getShiftDescription(int meta)
    {
        switch (meta)
        {
            case OXYGEN_COMPRESSOR_METADATA:
                return GCCoreUtil.translate("tile.oxygen_compressor.description");
            case OXYGEN_DECOMPRESSOR_METADATA:
                return GCCoreUtil.translate("tile.oxygen_decompressor.description");
        }
        return "";
    }

    @Override
    public boolean showDescription(int meta)
    {
        return true;
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        Direction enumfacing = Direction.from2DDataValue(meta % 4);
        EnumCompressorType type = EnumCompressorType.byMetadata((int) Math.floor(meta / 4.0));
        return this.defaultBlockState().setValue(FACING, enumfacing).setValue(TYPE, type);
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return state.getValue(FACING).get2DDataValue() + state.getValue(TYPE).getMeta() * 4;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(FACING, TYPE);
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.MACHINE;
    }
}
