/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.blocks;

import net.minecraft.world.item.context.BlockPlaceContext;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.level.block.state.StateDefinition;
import java.util.ArrayList;
import java.util.List;
import micdoodle8.mods.galacticraft.api.block.IDetectableResource;
import micdoodle8.mods.galacticraft.api.block.IPlantableBlock;
import micdoodle8.mods.galacticraft.api.block.ITerraformableBlock;
import micdoodle8.mods.galacticraft.core.blocks.ISortableBlock;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.util.TriState;

public class BlockBasicAsteroids extends Block implements IDetectableResource, IPlantableBlock, ITerraformableBlock, ISortableBlock, LegacyBlockMetadata, CreativeVariants
{

    @Override
    public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player)
    {
        return BlockUtil.canHarvestWithPickaxe(player, this.pickaxeTier(state));
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos)
    {
        return BlockUtil.destroyProgress(state, level, player, pos, state.getDestroySpeed(level, pos),
            BlockUtil.pickaxeReference(this.pickaxeTier(state)));
    }

    private int pickaxeTier(BlockState state)
    {
        return switch (this.getMetaFromState(state))
        {
            case 3, 5 -> 2;
            case 4 -> 3;
            default -> 0;
        };
    }


    public static final EnumProperty<EnumBlockBasic> BASIC_TYPE = EnumProperty.create("basictypeasteroids", EnumBlockBasic.class);

    public enum EnumBlockBasic implements StringRepresentable
    {

        ASTEROID_0(0, "asteroid_rock_0"),
        ASTEROID_1(1, "asteroid_rock_1"),
        ASTEROID_2(2, "asteroid_rock_2"),
        ORE_ALUMINUM(3, "ore_aluminum_asteroids"),
        ORE_ILMENITE(4, "ore_ilmenite_asteroids"),
        ORE_IRON(5, "ore_iron_asteroids"),
        DECO(6, "asteroid_deco"),
        TITANIUM_BLOCK(7, "titanium_block");

        private final int meta;
        private final String name;

        private EnumBlockBasic(int meta, String name)
        {
            this.meta = meta;
            this.name = name;
        }

        public int getMeta()
        {
            return this.meta;
        }

        private final static EnumBlockBasic[] values = values();

        public static EnumBlockBasic byMetadata(int meta)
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

    public BlockBasicAsteroids(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_PLANETS, assetName).mapColor(MapColor.STONE).strength(3.0F, 0.0F));
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        if (state.getValue(BASIC_TYPE) != EnumBlockBasic.ORE_ILMENITE || BlockUtil.hasSilkTouch(loot))
        {
            return BlockUtil.miningDrops(loot, this, 1, this.getMetaFromState(state));
        }

        int titanium = BlockUtil.fortuneBonusOreCount(loot);
        int iron = BlockUtil.fortuneBonusOreCount(loot);
        List<ItemStack> drops = new ArrayList<>();
        drops.addAll(BlockUtil.miningDrops(loot, AsteroidsItems.basicItem, titanium, 3));
        drops.addAll(BlockUtil.miningDrops(loot, AsteroidsItems.basicItem, iron, 4));
        return drops;
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        int var4;

        for (var4 = 0; var4 < EnumBlockBasic.values().length; ++var4)
        {
            list.add(GCItemData.fromLegacyMetadata(this, 1, var4));
        }
    }

    @Override
    public boolean isValueable(BlockState state)
    {
        switch (this.getMetaFromState(state))
        {
            case 3:
            case 4:
            case 5:
                return true;
            default:
                return false;
        }
    }

    @Override
    public TriState canSustainPlant(BlockState state, BlockGetter world, BlockPos pos, Direction direction, BlockState plant)
    {
        return TriState.FALSE;
    }

    @Override
    public int requiredLiquidBlocksNearby()
    {
        return 4;
    }

    @Override
    public boolean isPlantable(BlockState state)
    {
        return false;
    }

    @Override
    public boolean isTerraformable(Level world, BlockPos pos)
    {
        return false;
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
            case 5:
                return EnumSortCategoryBlock.ORE;
            case 6:
                return EnumSortCategoryBlock.DECORATION;
            case 7:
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
        if (meta == 4)
        {
            return random.nextIntBetweenInclusive(2, 3);
        }
        return 0;
    }
}
