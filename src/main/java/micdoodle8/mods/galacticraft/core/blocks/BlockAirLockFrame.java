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
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.tile.TileEntityAirLock;
import micdoodle8.mods.galacticraft.core.tile.TileEntityAirLockController;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;

public class BlockAirLockFrame extends BlockAdvancedTile implements EntityBlock, IShiftDescription, ISortableBlock, LegacyBlockMetadata, CreativeVariants
{

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        return BlockUtil.miningDrops(loot, this, 1, this.getMetaFromState(state));
    }


    private enum EnumAirLockType implements StringRepresentable
    {

        AIR_LOCK_FRAME(0, "air_lock_frame"), AIR_LOCK_CONTROLLER(1, "air_lock_controller");

        private final int meta;
        private final String name;

        EnumAirLockType(int meta, String name)
        {
            this.meta = meta;
            this.name = name;
        }

        public int getMeta()
        {
            return this.meta;
        }

        private final static EnumAirLockType[] values = values();

        public static EnumAirLockType byMetadata(int meta)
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

    public static final EnumProperty<EnumAirLockType> AIR_LOCK_TYPE = EnumProperty.create("airlocktype", EnumAirLockType.class);

    public BlockAirLockFrame(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_CORE, assetName)
            .mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(1.0F, 2.5F).sound(SoundType.METAL));
        this.registerDefaultState(this.stateDefinition.any().setValue(AIR_LOCK_TYPE, EnumAirLockType.AIR_LOCK_FRAME));
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        list.add(GCItemData.fromLegacyMetadata(this, 1, EnumAirLockType.AIR_LOCK_FRAME.getMeta()));
        list.add(GCItemData.fromLegacyMetadata(this, 1, EnumAirLockType.AIR_LOCK_CONTROLLER.getMeta()));
    }

    @Override
    public void setPlacedBy(Level worldIn, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack)
    {
        super.setPlacedBy(worldIn, pos, state, placer, stack);

        BlockEntity tile = worldIn.getBlockEntity(pos);

        if (!worldIn.isClientSide() && tile instanceof TileEntityAirLockController controller && placer instanceof Player player)
        {
            controller.ownerName = PlayerUtil.getName(player);
            controller.setChanged();
        }
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        if (state.getValue(AIR_LOCK_TYPE).getMeta() == EnumAirLockType.AIR_LOCK_FRAME.getMeta())
        {
            return new TileEntityAirLock(pos, state);
        } else
        {
            return new TileEntityAirLockController(pos, state);
        }
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
    {
        return type == GCBlockEntities.AIR_LOCK_CONTROLLER.get()
            ? (world, pos, blockState, tile) -> ((TileEntityAirLockController) tile).update() : null;
    }

    public boolean canConnectRedstone(BlockState state, BlockGetter world, BlockPos pos, Direction side)
    {
        return true;
    }

    @Override
    public boolean onMachineActivated(Level world, BlockPos pos, BlockState state, Player entityPlayer, InteractionHand hand, ItemStack heldItem, Direction side, float hitX, float hitY, float hitZ)
    {
        BlockEntity tile = world.getBlockEntity(pos);

        if (state.getValue(AIR_LOCK_TYPE).getMeta() == EnumAirLockType.AIR_LOCK_CONTROLLER.getMeta() && tile instanceof TileEntityAirLockController controller)
        {
            if (entityPlayer instanceof ServerPlayer player)
            {
                GCMachineMenus.openAirLockController(player, controller);
            }
            return true;
        }

        return false;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        return this.getStateFromMeta(Math.max(0, GCItemData.variant(context.getItemInHand())));
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        return this.defaultBlockState().setValue(AIR_LOCK_TYPE, EnumAirLockType.byMetadata(meta));
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return state.getValue(AIR_LOCK_TYPE).getMeta();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(AIR_LOCK_TYPE);
    }

    @Override
    public String getShiftDescription(int itemDamage)
    {
        return GCCoreUtil.translate(GCItemData.legacyBlockKey(this) + ".description");
    }

    @Override
    public boolean showDescription(int itemDamage)
    {
        return true;
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.MACHINE;
    }
}
