/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.blocks;

import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.InteractionResult;
import net.minecraft.tags.ItemTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.loot.LootParams;
import java.util.List;
import net.minecraft.world.item.context.BlockPlaceContext;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.neoforged.api.distmarker.Dist;
import net.minecraft.world.level.block.state.StateDefinition;
import javax.annotation.Nullable;
import micdoodle8.mods.galacticraft.core.blocks.ISortableBlock;
import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.mars.items.MarsItems;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntitySlimelingEgg;
import net.minecraft.world.level.block.Block;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.StringRepresentable;
import net.minecraft.core.NonNullList;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.OnlyIn;

public class BlockSlimelingEgg extends Block implements EntityBlock, IShiftDescription, ISortableBlock, LegacyBlockMetadata, CreativeVariants
{

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        return BlockUtil.miningDrops(loot, this, 1, this.getMetaFromState(state));
    }


    @Override
    public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player)
    {
        return BlockUtil.canHarvestWithPickaxe(player, 3);
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos)
    {
        return BlockUtil.destroyProgress(state, level, player, pos, state.getDestroySpeed(level, pos),
            BlockUtil.pickaxeReference(3));
    }


    // private IIcon[] icons;
    public static final EnumProperty<EnumEggColor> EGG_COLOR = EnumProperty.create("eggcolor", EnumEggColor.class);
    public static final BooleanProperty BROKEN = BooleanProperty.create("broken");
    protected static final AABB AABB = new AABB(0.25, 0.0, 0.25, 0.75, 0.625, 0.75);

    public enum EnumEggColor implements StringRepresentable
    {

        RED(0, "red"), BLUE(1, "blue"), YELLOW(2, "yellow");

        private final int meta;
        private final String name;

        private EnumEggColor(int meta, String name)
        {
            this.meta = meta;
            this.name = name;
        }

        public int getMeta()
        {
            return this.meta;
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

    public BlockSlimelingEgg(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_PLANETS, assetName)
            .mapColor(MapColor.STONE).strength(0.75F).noOcclusion());
//        this.setBlockBounds(0.25F, 0.0F, 0.25F, 0.75F, 0.625F, 0.75F);
        this.registerDefaultState(this.stateDefinition.any().setValue(EGG_COLOR, EnumEggColor.RED).setValue(BROKEN, false));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter source, BlockPos pos, CollisionContext context)
    {
        return Shapes.create(AABB);
    }

    @Override
    public VoxelShape getBlockSupportShape(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        return Shapes.empty();
    }

    public boolean canPlaceBlockAt(Level worldIn, BlockPos pos)
    {
        return worldIn.getBlockState(pos).canBeReplaced();
    }

//    @Override
//    public boolean canBlockStay(World par1World, int par2, int par3, int par4)
//    {
//        Block block = par1World.getBlock(par2, par3 - 1, par4);
//        return block.isSideSolid(par1World, par2, par3, par4, ForgeDirection.UP);
//    }

    private boolean beginHatch(Level world, BlockPos pos, Player player, int time)
    {
        BlockState state = world.getBlockState(pos);
        if (state.getValue(BROKEN) || !(world.getBlockEntity(pos) instanceof TileEntitySlimelingEgg egg))
        {
            return false;
        }

        if (!world.isClientSide())
        {
            world.setBlock(pos, state.setValue(BROKEN, true), Block.UPDATE_CLIENTS);
            egg.timeToHatch = world.getRandom().nextInt(30 + time) + time;
            egg.lastTouchedPlayerUUID = player.getUUID().toString();
            egg.lastTouchedPlayerName = player.getName().getString();
            egg.setChanged();
        }
        return true;
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player,
        ItemStack toolStack, boolean willHarvest, FluidState fluid)
    {
        ItemStack tool = player.getMainHandItem();
        if (tool.is(ItemTags.PICKAXES) || tool.isCorrectToolForDrops(BlockUtil.pickaxeReference(0)) || player.isCreative())
        {
            return super.onDestroyedByPlayer(state, level, pos, player, toolStack, willHarvest, fluid);
        }
        this.beginHatch(level, pos, player, 0);
        return false;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit)
    {
        return this.beginHatch(level, pos, player, 20) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    @Override
    public void playerDestroy(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state,
        BlockEntity blockEntity, ItemStack tool)
    {
        super.playerDestroy(level, player, pos, this.getStateFromMeta(this.getMetaFromState(state) % 3), blockEntity, tool);
        ItemStack held = player.getMainHandItem();
        if (tool.getItem() == MarsItems.deshPickaxe && held.getItem() == MarsItems.deshPickaxe
            && BlockUtil.miningEnchantment(level, tool, Enchantments.SILK_TOUCH) > 0)
        {
            player.setItemInHand(InteractionHand.MAIN_HAND, held.transmuteCopy(MarsItems.deshPickSlime));
        }
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        for (int var4 = 0; var4 < EnumEggColor.values().length; ++var4)
        {
            list.add(GCItemData.fromLegacyMetadata(this, 1, var4));
        }
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new TileEntitySlimelingEgg(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
    {
        if (level.isClientSide() || type != GCBlockEntities.SLIMELING_EGG.get())
        {
            return null;
        }
        return (world, pos, blockState, tile) -> ((TileEntitySlimelingEgg) tile).update();
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader world, BlockPos pos, BlockState state, boolean includeData)
    {
        int metadata = LegacyBlockMetadata.metadata(state.getBlock(), state);

        if (metadata == 3)
        {
            return new ItemStack(Item.byBlock(this), 1);
        }
        if (metadata == 4)
        {
            return GCItemData.fromLegacyMetadata(Item.byBlock(this), 1, 1);
        }
        if (metadata == 5)
        {
            return GCItemData.fromLegacyMetadata(Item.byBlock(this), 1, 2);
        }
        return super.getCloneItemStack(world, pos, state, includeData);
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
        return this.defaultBlockState().setValue(EGG_COLOR, EnumEggColor.values()[meta % 3]).setValue(BROKEN, meta - 3 >= 0);
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return ((EnumEggColor) state.getValue(EGG_COLOR)).getMeta() + (state.getValue(BROKEN) ? 3 : 0);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(EGG_COLOR, BROKEN);
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.EGG;
    }
}
