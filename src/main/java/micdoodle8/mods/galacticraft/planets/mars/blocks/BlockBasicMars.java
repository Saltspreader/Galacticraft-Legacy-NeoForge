/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.blocks;

import net.minecraft.world.item.context.BlockPlaceContext;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootParams;
import java.util.List;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.util.RandomSource;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.level.block.state.StateDefinition;
import com.google.common.base.Predicate;
import micdoodle8.mods.galacticraft.api.block.IDetectableResource;
import micdoodle8.mods.galacticraft.api.block.IPlantableBlock;
import micdoodle8.mods.galacticraft.api.block.ITerraformableBlock;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.blocks.ISortableBlock;
import micdoodle8.mods.galacticraft.core.client.sounds.GCSounds;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.mars.items.MarsItems;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.core.NonNullList;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.util.TriState;


public class BlockBasicMars extends Block implements IDetectableResource, IPlantableBlock, ITerraformableBlock, ISortableBlock, LegacyBlockMetadata, CreativeVariants
{

    @Override
    public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player)
    {
        if (this.isMartianSoil(state))
        {
            return true;
        }
        return BlockUtil.canHarvestWithPickaxe(player, this.pickaxeTier(state));
    }

    private boolean isMartianSoil(BlockState state)
    {
        int variant = this.getMetaFromState(state);
        return variant == 5 || variant == 6;
    }

    private int pickaxeTier(BlockState state)
    {
        return switch (this.getMetaFromState(state))
        {
            case 0, 1, 3, 9 -> 1;
            case 2, 7 -> 3;
            default -> 0;
        };
    }


    public static final EnumProperty<EnumBlockBasic> BASIC_TYPE = EnumProperty.create("basictypemars", EnumBlockBasic.class);

    public enum EnumBlockBasic implements StringRepresentable
    {

        ORE_COPPER(0, "ore_copper_mars"),
        ORE_TIN(1, "ore_tin_mars"),
        ORE_DESH(2, "ore_desh_mars"),
        ORE_IRON(3, "ore_iron_mars"),
        COBBLESTONE(4, "cobblestone"),
        SURFACE(5, "mars_surface"),
        MIDDLE(6, "mars_middle"),
        DUNGEON_BRICK(7, "dungeon_brick"),
        DESH_BLOCK(8, "desh_block"),
        MARS_STONE(9, "mars_stone");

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

    public BlockBasicMars(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_PLANETS, assetName).mapColor(BlockBasicMars::mapColor).strength(2.2F, 2.2F));
    }

    private static MapColor mapColor(BlockState state)
    {
        if (state.getValue(BASIC_TYPE) == EnumBlockBasic.DUNGEON_BRICK)
        {
            return MapColor.COLOR_GREEN;
        } else if (state.getValue(BASIC_TYPE) == EnumBlockBasic.SURFACE)
        {
            return MapColor.DIRT;
        }

        return MapColor.COLOR_RED;
    }

    @Override
    public float getExplosionResistance(BlockState state, BlockGetter world, BlockPos pos, Explosion explosion)
    {
        EnumBlockBasic type = state.getValue(BASIC_TYPE);

        if (type == EnumBlockBasic.DUNGEON_BRICK)
        {
            return 40.0F;
        } else if (type == EnumBlockBasic.DESH_BLOCK)
        {
            return 60.0F;
        }

        return this.getExplosionResistance();
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos)
    {
        return BlockUtil.destroyProgress(state, level, player, pos, this.variantHardness(state),
            this.isMartianSoil(state)
            ? Blocks.DIRT.defaultBlockState() : BlockUtil.pickaxeReference(this.pickaxeTier(state)));
    }

    private float variantHardness(BlockState blockState)
    {
		if (blockState.getValue(BASIC_TYPE) == EnumBlockBasic.DUNGEON_BRICK)
        {
            return 4.0F;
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

        return switch (state.getValue(BASIC_TYPE))
        {
            case ORE_DESH -> BlockUtil.miningDrops(loot, MarsItems.marsItemBasic, BlockUtil.fortuneBonusOreCount(loot), 0);
            case MARS_STONE -> BlockUtil.miningDrops(loot, this, 1, 4);
            default -> BlockUtil.miningDrops(loot, this, 1, variant);
        };
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        for (EnumBlockBasic blockBasic : EnumBlockBasic.values())
        {
            list.add(GCItemData.fromLegacyMetadata(this, 1, blockBasic.getMeta()));
        }
    }

    @Override
    public boolean isValueable(BlockState state)
    {
        switch (this.getMetaFromState(state))
        {
            case 0:
            case 1:
            case 2:
            case 3:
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
    public void animateTick(BlockState state, Level worldIn, BlockPos pos, RandomSource rand)
    {
        if (rand.nextInt(10) == 0)
        {
            if (state.getBlock() == this && state.getValue(BASIC_TYPE) == EnumBlockBasic.DUNGEON_BRICK)
            {
                GalacticraftPlanets.spawnParticle("sludgeDrip", new Vector3(pos.getX() + rand.nextDouble(), pos.getY(), pos.getZ() + rand.nextDouble()), new Vector3(0, 0, 0));

                if (rand.nextInt(100) == 0)
                {
                    worldIn.playSound(null, pos.getX(), pos.getY(), pos.getZ(), GCSounds.singleDrip, SoundSource.AMBIENT, 1, 0.8F + rand.nextFloat() / 5.0F);
                }
            }
        }
    }

    @Override
    public boolean isTerraformable(Level world, BlockPos pos)
    {
        BlockState state = world.getBlockState(pos);
        BlockState stateAbove = world.getBlockState(pos.above());
        return state.getValue(BASIC_TYPE) == EnumBlockBasic.SURFACE && !stateAbove.isCollisionShapeFullBlock(world, pos.above());
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader world, BlockPos pos, BlockState state, boolean includeData)
    {
        return GCItemData.fromLegacyMetadata(Item.byBlock(this), 1, this.getMetaFromState(state));
    }

    public boolean isReplaceableOreGen(BlockState state, BlockGetter world, BlockPos pos, Predicate<BlockState> target)
    {
        return (state.getValue(BASIC_TYPE) == EnumBlockBasic.MIDDLE || state.getValue(BASIC_TYPE) == EnumBlockBasic.MARS_STONE);
    }

    public boolean hasTileEntity(BlockState state)
    {
        return LegacyBlockMetadata.metadata(state.getBlock(), state) == 10;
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
            case 0:
            case 1:
            case 2:
            case 3:
                return EnumSortCategoryBlock.ORE;
            case 7:
                return EnumSortCategoryBlock.BRICKS;
            case 8:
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
        if (meta == 2)
        {
            return random.nextIntBetweenInclusive(2, 5);
        }
        return 0;
    }
}
