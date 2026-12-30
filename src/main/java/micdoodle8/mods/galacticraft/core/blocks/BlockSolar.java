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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.StringRepresentable;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;


import micdoodle8.mods.galacticraft.api.block.IPartialSealableBlock;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import net.minecraft.server.level.ServerPlayer;
import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.tile.TileEntitySolar;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class BlockSolar extends BlockTileGC implements net.minecraft.world.level.block.EntityBlock, IShiftDescription, IPartialSealableBlock, ISortableBlock, LegacyBlockMetadata, CreativeVariants
{

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        return BlockUtil.miningDrops(loot, this, 1, state.getValue(TYPE) == EnumSolarType.ADVANCED_SOLAR
            ? ADVANCED_METADATA : BASIC_METADATA);
    }


    public static final int BASIC_METADATA = 0;
    public static final int ADVANCED_METADATA = 4;

    public static final EnumProperty<Direction> FACING = EnumProperty.create("facing", Direction.class, direction -> direction.getAxis() != Direction.Axis.Y);
    public static final EnumProperty<EnumSolarType> TYPE = EnumProperty.create("type", EnumSolarType.class);

    public enum EnumSolarType implements StringRepresentable
    {

        BASIC_SOLAR(0, "basic_solar"), ADVANCED_SOLAR(1, "advanced_solar"); // 3
                                                                            // for
                                                                            // backwards
                                                                            // compatibility

        private final int meta;
        private final String name;

        EnumSolarType(int meta, String name)
        {
            this.meta = meta;
            this.name = name;
        }

        public int getMeta()
        {
            return this.meta;
        }

        private final static EnumSolarType[] values = values();

        public static EnumSolarType byMetadata(int meta)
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

    public BlockSolar(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_CORE, assetName)
            .mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(1.0F, 2.5F).sound(SoundType.METAL).noOcclusion());
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        list.add(GCItemData.fromLegacyMetadata(this, 1, BlockSolar.BASIC_METADATA));
        list.add(GCItemData.fromLegacyMetadata(this, 1, BlockSolar.ADVANCED_METADATA));
    }

    private boolean canFitPanel(Level worldIn, BlockPos pos)
    {
        if (pos.getY() + 2 > worldIn.getMaxY())
        {
            return false;
        }
        for (int y = 1; y <= 2; y++)
        {
            for (int x = -1; x <= 1; x++)
            {
                for (int z = -1; z <= 1; z++)
                {
                    BlockPos posAt = pos.offset(y == 2 ? x : 0, y, y == 2 ? z : 0);
                    BlockState bs = worldIn.getBlockState(posAt);

                    if (!bs.canBeReplaced())
                    {
                        return false;
                    }
                }
            }
        }

        for (int x = -2; x <= 2; x++)
        {
            for (int z = -2; z <= 2; z++)
            {
                BlockPos posAt = pos.offset(x, 0, z);
                Block block = worldIn.getBlockState(posAt).getBlock();

                if (block == this)
                {
                    return false;
                }
            }
        }

        return true;
        // return new BlockVec3(x1, y1, z1).newVecSide(side ^ 1).getBlock(world)
        // != GCBlocks.fakeBlock; TODO
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        if (!this.canFitPanel(context.getLevel(), context.getClickedPos()))
        {
            return null;
        }
        int variant = GCItemData.variant(context.getItemInHand());
        int type = variant >= ADVANCED_METADATA ? ADVANCED_METADATA : variant >= BASIC_METADATA ? BASIC_METADATA : 0;
        return this.getStateFromMeta(type | context.getHorizontalDirection().getOpposite().get2DDataValue());
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack)
    {
        BlockMulti.onPlacement(level, pos, placer, this);
    }

    @Override
    public boolean onMachineActivated(Level world, BlockPos pos, BlockState state, Player entityPlayer, InteractionHand hand, ItemStack heldItem, Direction side, float hitX, float hitY, float hitZ)
    {
        if (!(world.getBlockEntity(pos) instanceof TileEntitySolar solar))
        {
            return false;
        }
        if (entityPlayer instanceof ServerPlayer player)
        {
            GCMachineMenus.openSolar(player, solar);
        }
        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new TileEntitySolar(pos, state);
    }

    @Override
    public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(
        Level level, BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type)
    {
        return (world, pos, blockState, tile) ->
        {
            if (tile instanceof TileEntitySolar solar)
            {
                solar.update();
            }
        };
    }

    @Override
    public String getShiftDescription(int meta)
    {
        switch (meta)
        {
            case BASIC_METADATA:
                return GCCoreUtil.translate("tile.solar_basic.description");
            case ADVANCED_METADATA:
                return GCCoreUtil.translate("tile.solar_adv.description");
        }
        return "";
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
    public BlockState getStateFromMeta(int meta)
    {
        Direction enumfacing = Direction.from2DDataValue(meta % 4);
        EnumSolarType type = EnumSolarType.byMetadata((int) Math.floor(meta / 4.0));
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
