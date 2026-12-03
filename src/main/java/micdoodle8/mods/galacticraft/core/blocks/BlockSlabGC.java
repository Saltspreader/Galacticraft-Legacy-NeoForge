/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import java.util.List;

import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;

public class BlockSlabGC extends SlabBlock implements ISortableBlock, LegacyBlockMetadata, CreativeVariants
{
    public static final EnumProperty<BlockType> VARIANT = EnumProperty.create("variant", BlockType.class);

    public BlockSlabGC(String name)
    {
        super(BlockUtil.properties(Constants.MOD_ID_CORE, name).mapColor(MapColor.STONE).strength(2.0F));
        this.registerDefaultState(this.defaultBlockState().setValue(VARIANT, BlockType.TIN_SLAB_1));
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> stacks)
    {
        for (BlockType variant : BlockType.values())
        {
            stacks.add(GCItemData.fromLegacyMetadata(this, 1, variant.getMetadata()));
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        super.createBlockStateDefinition(builder);
        builder.add(VARIANT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        BlockState state = super.getStateForPlacement(context);
        if (state == null)
        {
            return null;
        }

        SlabType type = this.isDouble() ? SlabType.DOUBLE : state.getValue(TYPE);
        return state.setValue(VARIANT, variantFromStack(context.getItemInHand())).setValue(TYPE, type)
            .setValue(WATERLOGGED, type != SlabType.DOUBLE && state.getValue(WATERLOGGED));
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context)
    {
        return state.getValue(VARIANT) == variantFromStack(context.getItemInHand())
            && super.canBeReplaced(state, context);
    }

    private static BlockType variantFromStack(ItemStack stack)
    {
        return BlockType.byMetadata(GCItemData.variant(stack) & 7);
    }

    @Override
    public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player)
    {
        return BlockUtil.canHarvestWithPickaxe(player, pickaxeTier(state));
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos)
    {
        BlockType variant = state.getValue(VARIANT);
        float hardness = variant == BlockType.MOON_STONE_SLAB || variant == BlockType.MOON_DUNGEON_BRICK_SLAB ? 1.5F : 2.0F;
        return BlockUtil.destroyProgress(state, level, player, pos, hardness, BlockUtil.pickaxeReference(pickaxeTier(state)));
    }

    private static int pickaxeTier(BlockState state)
    {
        BlockType variant = state.getValue(VARIANT);
        return variant == BlockType.MOON_DUNGEON_BRICK_SLAB || variant == BlockType.MARS_DUNGEON_SLAB ? 3 : 1;
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        int count = state.getValue(TYPE) == SlabType.DOUBLE ? 2 : 1;
        return BlockUtil.miningDrops(loot, GCBlocks.slabGCHalf, count, state.getValue(VARIANT).getMetadata());
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader world, BlockPos pos, BlockState state, boolean includeData)
    {
        return GCItemData.fromLegacyMetadata(GCBlocks.slabGCHalf, 1, state.getValue(VARIANT).getMetadata());
    }

    public boolean isDouble()
    {
        return false;
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        SlabType type = this.isDouble() ? SlabType.DOUBLE : (meta & 8) == 0 ? SlabType.BOTTOM : SlabType.TOP;
        return this.defaultBlockState().setValue(VARIANT, BlockType.byMetadata(meta & 7)).setValue(TYPE, type);
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        int variant = state.getValue(VARIANT).getMetadata();
        return state.getValue(TYPE) == SlabType.TOP ? variant | 8 : variant;
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.SLABS;
    }

    public enum BlockType implements StringRepresentable
    {

        TIN_SLAB_1(0, "tin_slab_1"), TIN_SLAB_2(1, "tin_slab_2"), MOON_STONE_SLAB(2, "moon_slab"), MOON_DUNGEON_BRICK_SLAB(3, "moon_bricks_slab"), MARS_COBBLESTONE_SLAB(4, "mars_slab"), MARS_DUNGEON_SLAB(5, "mars_bricks_slab"), ASTEROIDS_DECO(6, "asteroids_slab");

        private int                meta;
        private String             langName;
        private static BlockType[] META_LOOKUP = new BlockType[values().length];

        BlockType(int meta, String langName)
        {
            this.meta = meta;
            this.langName = langName;
        }

        @Override
        public String toString()
        {
            return this.getName();
        }

        @Override
        public String getSerializedName()
        {
            return this.getName();
        }

        public String getName()
        {
            return this.langName;
        }

        public int getMetadata()
        {
            return this.meta;
        }

        public static BlockType byMetadata(int meta)
        {
            if (meta < 0 || meta >= META_LOOKUP.length)
            {
                meta = 0;
            }
            return META_LOOKUP[meta];
        }

        public String getLangName()
        {
            return langName;
        }

        static
        {
            BlockType[] var0 = values();

            for (BlockType var3 : var0)
            {
                META_LOOKUP[var3.getMetadata()] = var3;
            }
        }
    }
}
