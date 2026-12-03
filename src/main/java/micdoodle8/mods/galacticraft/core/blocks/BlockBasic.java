/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import net.minecraft.world.item.context.BlockPlaceContext;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import net.minecraft.world.level.storage.loot.LootParams;
import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.level.block.state.StateDefinition;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.StringRepresentable;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.BlockGetter;


import micdoodle8.mods.galacticraft.api.block.IDetectableResource;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;

/**
 * Metadata: 3 = Tin Decoration Block 1; 4 = Tin Decoration Block 2; 5 = Copper
 * Ore; 6 = Tin Ore; 7 = Aluminium Ore; 8 = Silicon Ore; 9 = Copper Block; 10 =
 * Tin Block; 11 = Aluminium Block; 12 = Meteoric Iron Block; 13 = Silicon
 * Block;
 */
public class BlockBasic extends Block implements IDetectableResource, ISortableBlock, LegacyBlockMetadata, CreativeVariants
{

    @Override
    public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player)
    {
        return BlockUtil.canHarvestWithPickaxe(player, this.pickaxeTier(state));
    }

    private int pickaxeTier(BlockState state)
    {
        return switch (this.getMetaFromState(state))
        {
            case 5, 6, 7 -> 1;
            case 8 -> 2;
            default -> 0;
        };
    }


    public static final EnumProperty<EnumBlockBasic> BASIC_TYPE = EnumProperty.create("basictype", EnumBlockBasic.class);

    public enum EnumBlockBasic implements StringRepresentable
    {

        ALUMINUM_DECORATION_BLOCK_0(3, "deco_block_0"),
        ALUMINUM_DECORATION_BLOCK_1(4, "deco_block_1"),
        ORE_COPPER(5, "ore_copper_gc"),
        ORE_TIN(6, "ore_tin_gc"),
        ORE_ALUMINUM(7, "ore_aluminum_gc"),
        ORE_SILICON(8, "ore_silicon"),
        DECO_BLOCK_COPPER(9, "block_copper_gc"),
        DECO_BLOCK_TIN(10, "block_tin_gc"),
        DECO_BLOCK_ALUMINUM(11, "block_aluminum_gc"),
        DECO_BLOCK_METEOR_IRON(12, "block_meteoric_iron_gc"),
        DECO_BLOCK_SILICON(13, "block_silicon_gc");

        private final int meta;
        private final String name;

        EnumBlockBasic(int meta, String name)
        {
            this.meta = meta;
            this.name = name;
        }

        public int getMeta()
        {
            return this.meta;
        }

        public static EnumBlockBasic byMetadata(int meta)
        {
            int val = meta - 3;
            if (val < 0 || val >= values().length)
            {
                return ALUMINUM_DECORATION_BLOCK_0;
            }
            return values()[val];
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

    public BlockBasic(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_CORE, assetName).mapColor(MapColor.STONE).strength(1.0F, 3.0F));
        this.registerDefaultState(this.stateDefinition.any().setValue(BASIC_TYPE, EnumBlockBasic.ALUMINUM_DECORATION_BLOCK_0));
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        int variant = this.getMetaFromState(state);
        if (variant != 8 || BlockUtil.hasSilkTouch(loot))
        {
            return BlockUtil.miningDrops(loot, this, 1, variant);
        }

        int fortune = BlockUtil.fortune(loot);
        int count = fortune == 0 ? 1 : Math.max(1, loot.getLevel().getRandom().nextInt(fortune + 2));
        return BlockUtil.miningDrops(loot, GCItems.basicItem, count + (ConfigManagerCore.quickMode ? 1 : 0), 2);
    }

    @Override
    public float getExplosionResistance(BlockState state, BlockGetter world, BlockPos pos, Explosion explosion)
    {
        int metadata = getMetaFromState(state);

        if (metadata < 5)
        {
            return 2.0F;
            // Decoration blocks are soft, like cauldrons or wood
        } else if (metadata == 12)
        {
            return 8.0F;
            // Meteoric Iron is tougher than diamond
        } else if (metadata > 8)
        {
            return 6.0F;
            // Blocks of metal are tough - like diamond blocks in vanilla
        }

        return this.getExplosionResistance();
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos)
    {
        return BlockUtil.destroyProgress(state, level, player, pos, this.variantHardness(state),
            BlockUtil.pickaxeReference(this.pickaxeTier(state)));
    }

    private float variantHardness(BlockState blockState)
    {
        int metadata = getMetaFromState(blockState);

        if (metadata == 5 || metadata == 6)
        {
            return 5.0F;
        }

        if (metadata == 7)
        {
            return 6.0F;
        }

        if (metadata == 8)
        {
            return 3.0F;
        }

        return 1.0F;
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        for (int var4 = 3; var4 <= 13; ++var4)
        {
            list.add(GCItemData.fromLegacyMetadata(this, 1, var4));
        }
    }

    @Override
    public boolean isValueable(BlockState state)
    {
        EnumBlockBasic type = state.getValue(BASIC_TYPE);
        switch (type)
        {
            case ORE_COPPER:
            case ORE_TIN:
            case ORE_ALUMINUM:
            case ORE_SILICON:
                return true;
            default:
                return false;
        }
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader world, BlockPos pos, BlockState state, boolean includeData)
    {
        return GCItemData.fromLegacyMetadata(Item.byBlock(this), 1, this.getMetaFromState(state));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        return this.getStateFromMeta(Math.max(0, GCItemData.variant(context.getItemInHand())));
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        return this.defaultBlockState().setValue(BASIC_TYPE, EnumBlockBasic.byMetadata(meta));
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return ((EnumBlockBasic) state.getValue(BASIC_TYPE)).getMeta();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(BASIC_TYPE);
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        switch (meta)
        {
            case 3:
            case 4:
                return EnumSortCategoryBlock.DECORATION;
            case 5:
            case 6:
            case 7:
            case 8:
                return EnumSortCategoryBlock.ORE;
            case 9:
            case 10:
            case 11:
            case 12:
            case 13:
                return EnumSortCategoryBlock.INGOT_BLOCK;
        }
        return EnumSortCategoryBlock.GENERAL;
    }

    @Override
    public int getExpDrop(BlockState state, net.minecraft.world.level.LevelAccessor level, BlockPos pos,
            net.minecraft.world.level.block.entity.BlockEntity blockEntity, net.minecraft.world.entity.Entity breaker, ItemStack tool)
    {
        var random = level.getRandom();
        int silkTouch = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                .get(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH)
                .map(enchantment -> net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(enchantment, tool))
                .orElse(0);
        if (silkTouch > 0 || !state.is(this))
            return 0;

        int meta = this.getMetaFromState(state);
        if (meta == 8)
        {
            return random.nextIntBetweenInclusive(2, 5);
        }
        return 0;
    }
}
