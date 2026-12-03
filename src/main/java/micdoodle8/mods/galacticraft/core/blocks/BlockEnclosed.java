/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import net.minecraft.world.level.storage.loot.LootParams;
import java.util.List;
import net.minecraft.world.item.context.BlockPlaceContext;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.level.block.state.StateDefinition;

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
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.redstone.Orientation;


import micdoodle8.mods.galacticraft.api.block.IPartialSealableBlock;
import micdoodle8.mods.galacticraft.api.transmission.tile.INetworkConnection;
import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.tile.TileEntityAluminumWire;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFluidPipe;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;


public class BlockEnclosed extends Block implements IPartialSealableBlock, EntityBlock, IShiftDescription, ISortableBlock, LegacyBlockMetadata, CreativeVariants
{

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        return BlockUtil.miningDrops(loot, this, 1, this.getMetaFromState(state));
    }


    public static final EnumProperty<EnumEnclosedBlockType> TYPE = EnumProperty.create("type", EnumEnclosedBlockType.class);

    public enum EnumEnclosedBlockType implements StringRepresentable
    {

        IC2_HV_CABLE(0, "enclosed_hv_cable"),
        OXYGEN_PIPE(1, "enclosed_fluid_pipe"),
        IC2_COPPER_CABLE(2, "enclosed_copper_cable"),
        IC2_GOLD_CABLE(3, "enclosed_gold_cable"),
        TE_CONDUIT(4, "enclosed_te_conduit"), // CURRENTLY UNUSED
        IC2_GLASS_FIBRE_CABLE(5, "enclosed_glass_fibre_cable"),
        IC2_LV_CABLE(6, "enclosed_lv_cable"),
        BC_ITEM_STONEPIPE(7, "enclosed_pipe_items_stone"),
        BC_ITEM_COBBLESTONEPIPE(8, "enclosed_pipe_items_cobblestone"),
        BC_FLUIDS_STONEPIPE(9, "enclosed_pipe_fluids_stone"),
        BC_FLUIDS_COBBLESTONEPIPE(10, "enclosed_pipe_fluids_cobblestone"),
        BC_POWER_STONEPIPE(11, "enclosed_pipe_power_stone"),
        BC_POWER_GOLDPIPE(12, "enclosed_pipe_power_gold"),
        ME_CABLE(13, "enclosed_me_cable"),
        ALUMINUM_WIRE(14, "enclosed_aluminum_wire"),
        ALUMINUM_WIRE_HEAVY(15, "enclosed_heavy_aluminum_wire");

        private final int meta;
        private final String name;

        EnumEnclosedBlockType(int meta, String name)
        {
            this.meta = meta;
            this.name = name;
        }

        public int getMeta()
        {
            return this.meta;
        }

        private final static EnumEnclosedBlockType[] values = values();

        public static EnumEnclosedBlockType byMetadata(int meta)
        {
            return values[Math.floorMod(meta, values.length)];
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

    public BlockEnclosed(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_CORE, assetName)
            .mapColor(MapColor.CLAY).strength(0.4F).sound(SoundType.STONE));
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        list.add(GCItemData.fromLegacyMetadata(this, 1, EnumEnclosedBlockType.ALUMINUM_WIRE.getMeta()));
        list.add(GCItemData.fromLegacyMetadata(this, 1, EnumEnclosedBlockType.ALUMINUM_WIRE_HEAVY.getMeta()));
        list.add(GCItemData.fromLegacyMetadata(this, 1, EnumEnclosedBlockType.OXYGEN_PIPE.getMeta()));
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor,
        Orientation orientation, boolean movedByPiston)
    {
        super.neighborChanged(state, level, pos, neighbor, orientation, movedByPiston);
        if (level.getBlockEntity(pos) instanceof INetworkConnection connection)
        {
            connection.refresh();
        }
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
        return switch (state.getValue(TYPE))
        {
            case OXYGEN_PIPE -> new TileEntityFluidPipe(pos, state);
            case ALUMINUM_WIRE, ALUMINUM_WIRE_HEAVY -> new TileEntityAluminumWire(pos, state);
            default -> null;
        };
    }

    @Override
    public boolean isSealed(Level world, BlockPos pos, Direction direction)
    {
        return true;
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
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        return this.getStateFromMeta(Math.max(0, GCItemData.variant(context.getItemInHand())));
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        EnumEnclosedBlockType type = EnumEnclosedBlockType.byMetadata(meta);
        return this.defaultBlockState().setValue(TYPE, type);
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return state.getValue(TYPE).getMeta();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(TYPE);
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.TRANSMITTER;
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader world, BlockPos pos, BlockState state, boolean includeData)
    {
        return GCItemData.fromLegacyMetadata(this.asItem(), 1, this.getMetaFromState(state));
    }
}
