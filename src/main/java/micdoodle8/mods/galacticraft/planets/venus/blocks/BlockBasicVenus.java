/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.blocks;

import net.minecraft.world.item.context.BlockPlaceContext;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import net.minecraft.world.level.storage.loot.LootParams;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.level.block.state.StateDefinition;
import com.google.common.base.Predicate;
import micdoodle8.mods.galacticraft.api.block.IDetectableResource;
import micdoodle8.mods.galacticraft.api.block.IPlantableBlock;
import micdoodle8.mods.galacticraft.api.block.ITerraformableBlock;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.blocks.ISortableBlock;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.planets.venus.VenusBlocks;
import micdoodle8.mods.galacticraft.planets.venus.VenusItems;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.util.TriState;


public class BlockBasicVenus extends Block implements IDetectableResource, IPlantableBlock, ITerraformableBlock, ISortableBlock, LegacyBlockMetadata, CreativeVariants
{

    @Override
    public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player)
    {
        return BlockUtil.canHarvestWithPickaxe(player, this.pickaxeTier(state));
    }

    private int pickaxeTier(BlockState state)
    {
        return this.getMetaFromState(state) <= 3 ? 1 : 0;
    }


    public static final EnumProperty<EnumBlockBasicVenus> BASIC_TYPE_VENUS = EnumProperty.create("basictypevenus", EnumBlockBasicVenus.class);

    public enum EnumBlockBasicVenus implements StringRepresentable
    {

        ROCK_SOFT(0, "venus_rock_0"),
        ROCK_HARD(1, "venus_rock_1"),
        ROCK_MAGMA(2, "venus_rock_2"),
        ROCK_VOLCANIC_DEPOSIT(3, "venus_rock_3"),
        DUNGEON_BRICK_1(4, "dungeon_brick_venus_1"),
        DUNGEON_BRICK_2(5, "dungeon_brick_venus_2"),
        ORE_ALUMINUM(6, "venus_ore_aluminum"),
        ORE_COPPER(7, "venus_ore_copper"),
        ORE_GALENA(8, "venus_ore_galena"),
        ORE_QUARTZ(9, "venus_ore_quartz"),
        ORE_SILICON(10, "venus_ore_silicon"),
        ORE_TIN(11, "venus_ore_tin"),
        LEAD_BLOCK(12, "lead_block"),
        ORE_SOLAR_DUST(13, "venus_ore_solar");

        private final int meta;
        private final String name;

        EnumBlockBasicVenus(int meta, String name)
        {
            this.meta = meta;
            this.name = name;
        }

        public int getMeta()
        {
            return this.meta;
        }

        private final static EnumBlockBasicVenus[] values = values();

        public static EnumBlockBasicVenus byMetadata(int meta)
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

        public ItemStack getItemStack()
        {
            return GCItemData.fromLegacyMetadata(VenusBlocks.venusBlock, 1, this.meta);
        }
    }

    public BlockBasicVenus(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_PLANETS, assetName).mapColor(MapColor.STONE).strength(2.2F, 0.5F));
        this.registerDefaultState(this.stateDefinition.any().setValue(BASIC_TYPE_VENUS, EnumBlockBasicVenus.ROCK_SOFT));
    }

    @Override
    public void playerDestroy(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state, BlockEntity blockEntity, ItemStack tool)
    {
        super.playerDestroy(level, player, pos, state, blockEntity, tool);
        if (state.getValue(BASIC_TYPE_VENUS) == EnumBlockBasicVenus.ROCK_MAGMA
            && BlockUtil.miningEnchantment(level, tool, Enchantments.SILK_TOUCH) == 0)
        {
            level.setBlockAndUpdate(pos, Blocks.LAVA.defaultBlockState().setValue(LiquidBlock.LEVEL, 1));
        }
    }

    @Override
    public float getExplosionResistance(BlockState state, BlockGetter world, BlockPos pos, Explosion explosion)
    {
        EnumBlockBasicVenus type = state.getValue(BASIC_TYPE_VENUS);

        if (type == EnumBlockBasicVenus.ROCK_HARD)
        {
            return 6.0F;
        } else if (type == EnumBlockBasicVenus.DUNGEON_BRICK_1 || type == EnumBlockBasicVenus.DUNGEON_BRICK_2)
        {
            return 40.0F;
        } else if (type == EnumBlockBasicVenus.ORE_ALUMINUM || type == EnumBlockBasicVenus.ORE_COPPER || type == EnumBlockBasicVenus.ORE_GALENA || type == EnumBlockBasicVenus.ORE_QUARTZ
            || type == EnumBlockBasicVenus.ORE_SILICON || type == EnumBlockBasicVenus.ORE_TIN || type == EnumBlockBasicVenus.ORE_SOLAR_DUST)
        {
            return 3.0F;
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
        EnumBlockBasicVenus type = blockState.getValue(BASIC_TYPE_VENUS);

        if (type == EnumBlockBasicVenus.ROCK_HARD)
        {
            return 1.5F;
        }

        if (type == EnumBlockBasicVenus.ROCK_SOFT)
        {
            return 0.9F;
        }

        if (type == EnumBlockBasicVenus.DUNGEON_BRICK_1 || type == EnumBlockBasicVenus.DUNGEON_BRICK_2)
        {
            return 4.0F;
        }

        if (type == EnumBlockBasicVenus.ORE_ALUMINUM || type == EnumBlockBasicVenus.ORE_COPPER || type == EnumBlockBasicVenus.ORE_GALENA || type == EnumBlockBasicVenus.ORE_QUARTZ
            || type == EnumBlockBasicVenus.ORE_SILICON || type == EnumBlockBasicVenus.ORE_TIN || type == EnumBlockBasicVenus.ORE_SOLAR_DUST)
        {
            return 5.0F;
        }

        return 2.2F;
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        int variant = this.getMetaFromState(state);
        if (BlockUtil.hasSilkTouch(loot))
        {
            return BlockUtil.miningDrops(loot, this, 1, variant);
        }

        return switch (state.getValue(BASIC_TYPE_VENUS))
        {
            case ORE_SILICON -> {
                int fortune = BlockUtil.fortune(loot);
                int count = fortune == 0 ? 1 : Math.max(1, loot.getLevel().getRandom().nextInt(fortune + 2));
                yield BlockUtil.miningDrops(loot, GCItems.basicItem, count, 2);
            }
            case ORE_QUARTZ -> BlockUtil.miningDrops(loot, Items.QUARTZ, 1, 0);
            case ORE_SOLAR_DUST -> BlockUtil.miningDrops(loot, VenusItems.basicItem, 1, 4);
            default -> BlockUtil.miningDrops(loot, this, 1, variant);
        };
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
        EnumBlockBasicVenus type = state.getValue(BASIC_TYPE_VENUS);
        return silkTouch == 0 && (type == EnumBlockBasicVenus.ORE_QUARTZ || type == EnumBlockBasicVenus.ORE_SILICON)
            ? random.nextIntBetweenInclusive(2, 5) : 0;
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader world, BlockPos pos, BlockState state, boolean includeData)
    {
        return GCItemData.fromLegacyMetadata(Item.byBlock(this), 1, this.getMetaFromState(state));
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        for (EnumBlockBasicVenus type : EnumBlockBasicVenus.values())
        {
            list.add(GCItemData.fromLegacyMetadata(this, 1, type.getMeta()));
        }
    }

    @Override
    public boolean isValueable(BlockState state)
    {
        EnumBlockBasicVenus type = ((EnumBlockBasicVenus) state.getValue(BASIC_TYPE_VENUS));
        switch (type)
        {
            case ORE_ALUMINUM:
            case ORE_COPPER:
            case ORE_GALENA:
            case ORE_QUARTZ:
            case ORE_SILICON:
            case ORE_TIN:
            case ORE_SOLAR_DUST:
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
        EnumBlockBasicVenus type = world.getBlockState(pos).getValue(BASIC_TYPE_VENUS);

        if (type == EnumBlockBasicVenus.ROCK_HARD || type == EnumBlockBasicVenus.ROCK_SOFT)
        {
            BlockPos above = pos.relative(Direction.UP);
            BlockState stateAbove = world.getBlockState(above);
            return stateAbove.isAir();
        }

        return false;
    }

    public boolean isReplaceableOreGen(BlockState state, BlockGetter world, BlockPos pos, Predicate<BlockState> target)
    {
        EnumBlockBasicVenus type = state.getValue(BASIC_TYPE_VENUS);
        return type == EnumBlockBasicVenus.ROCK_HARD;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        return this.getStateFromMeta(Math.max(0, GCItemData.variant(context.getItemInHand())));
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        return this.defaultBlockState().setValue(BASIC_TYPE_VENUS, EnumBlockBasicVenus.byMetadata(meta));
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return ((EnumBlockBasicVenus) state.getValue(BASIC_TYPE_VENUS)).getMeta();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(BASIC_TYPE_VENUS);
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        EnumBlockBasicVenus type = ((EnumBlockBasicVenus) getStateFromMeta(meta).getValue(BASIC_TYPE_VENUS));
        switch (type)
        {
            case ORE_ALUMINUM:
            case ORE_COPPER:
            case ORE_GALENA:
            case ORE_QUARTZ:
            case ORE_SILICON:
            case ORE_TIN:
            case ORE_SOLAR_DUST:
                return EnumSortCategoryBlock.ORE;
            case DUNGEON_BRICK_1:
            case DUNGEON_BRICK_2:
                return EnumSortCategoryBlock.BRICKS;
            case LEAD_BLOCK:
                return EnumSortCategoryBlock.INGOT_BLOCK;
            default:
                return EnumSortCategoryBlock.GENERAL;
        }
    }
}
