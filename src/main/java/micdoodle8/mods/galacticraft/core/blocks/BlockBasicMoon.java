/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.context.BlockPlaceContext;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import net.minecraft.world.level.block.Blocks;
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
import java.util.Map;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

import net.minecraft.util.TriState;

import micdoodle8.mods.galacticraft.api.block.IDetectableResource;
import micdoodle8.mods.galacticraft.api.block.IPlantableBlock;
import micdoodle8.mods.galacticraft.api.block.ITerraformableBlock;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3Dim;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerServer;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.wrappers.Footprint;


public class BlockBasicMoon extends Block implements IDetectableResource, IPlantableBlock, ITerraformableBlock, ISortableBlock, LegacyBlockMetadata, CreativeVariants
{

    @Override
    public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player)
    {
        if (this.isLunarSoil(state))
        {
            return true;
        }
        return BlockUtil.canHarvestWithPickaxe(player, this.pickaxeTier(state));
    }

    private boolean isLunarSoil(BlockState state)
    {
        EnumBlockBasicMoon type = state.getValue(BASIC_TYPE_MOON);
        return type == EnumBlockBasicMoon.MOON_DIRT || type == EnumBlockBasicMoon.MOON_TURF;
    }

    private int pickaxeTier(BlockState state)
    {
        return switch (state.getValue(BASIC_TYPE_MOON))
        {
            case ORE_COPPER_MOON, ORE_TIN_MOON, ORE_CHEESE_MOON -> 1;
            case MOON_DUNGEON_BRICK -> 3;
            default -> 0;
        };
    }


    public static final EnumProperty<EnumBlockBasicMoon> BASIC_TYPE_MOON = EnumProperty.create("basictypemoon", EnumBlockBasicMoon.class);

    public enum EnumBlockBasicMoon implements StringRepresentable
    {

        ORE_COPPER_MOON(0, "ore_copper_moon"),
        ORE_TIN_MOON(1, "ore_tin_moon"),
        ORE_CHEESE_MOON(2, "ore_cheese_moon"),
        MOON_DIRT(3, "moon_dirt_moon"),
        MOON_STONE(4, "moon_stone"),
        MOON_TURF(5, "moon_turf"),
        ORE_SAPPHIRE(6, "ore_sapphire_moon"),
        MOON_DUNGEON_BRICK(14, "moon_dungeon_brick");

        private final int meta;
        private final String name;

        EnumBlockBasicMoon(int meta, String name)
        {
            this.meta = meta;
            this.name = name;
        }

        public int getMeta()
        {
            return this.meta;
        }

        private final static EnumBlockBasicMoon[] values = values();

        public static EnumBlockBasicMoon byMetadata(int meta)
        {
            if (meta < 7)
            {
                return values[meta];
            }

            return MOON_DUNGEON_BRICK;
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

    public BlockBasicMoon(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_CORE, assetName).mapColor(MapColor.STONE).strength(1.5F, 0.5F));
        this.registerDefaultState(this.stateDefinition.any().setValue(BASIC_TYPE_MOON, EnumBlockBasicMoon.ORE_COPPER_MOON));
    }

    @Override
    public float getExplosionResistance(BlockState state, BlockGetter world, BlockPos pos, Explosion explosion)
    {
        EnumBlockBasicMoon type = state.getValue(BASIC_TYPE_MOON);

        if (type == EnumBlockBasicMoon.MOON_DUNGEON_BRICK)
        {
            return 40.0F;
        } else if (type == EnumBlockBasicMoon.MOON_STONE)
        {
            return 6.0F;
        } else if (type == EnumBlockBasicMoon.ORE_COPPER_MOON || type == EnumBlockBasicMoon.ORE_TIN_MOON || type == EnumBlockBasicMoon.ORE_SAPPHIRE || type == EnumBlockBasicMoon.ORE_CHEESE_MOON)
        {
            return 3.0F;
        }

        return this.getExplosionResistance();
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos)
    {
        return BlockUtil.destroyProgress(state, level, player, pos, this.variantHardness(state),
            this.isLunarSoil(state)
            ? Blocks.DIRT.defaultBlockState() : BlockUtil.pickaxeReference(this.pickaxeTier(state)));
    }

    private float variantHardness(BlockState blockState)
    {
        EnumBlockBasicMoon type = blockState.getValue(BASIC_TYPE_MOON);

        if (type == EnumBlockBasicMoon.MOON_DIRT || type == EnumBlockBasicMoon.MOON_TURF)
        {
            return 0.5F;
        }

        if (type == EnumBlockBasicMoon.MOON_DUNGEON_BRICK)
        {
            return 4.0F;
        }

        if (type == EnumBlockBasicMoon.ORE_COPPER_MOON || type == EnumBlockBasicMoon.ORE_TIN_MOON || type == EnumBlockBasicMoon.ORE_SAPPHIRE)
        {
            return 5.0F;
        }

        if (type == EnumBlockBasicMoon.ORE_CHEESE_MOON)
        {
            return 3.0F;
        }

        return 1.5F;
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        int variant = this.getMetaFromState(state);
        if (BlockUtil.hasSilkTouch(loot))
        {
            return BlockUtil.miningDrops(loot, this, 1, variant);
        }

        return switch (state.getValue(BASIC_TYPE_MOON))
        {
            case ORE_CHEESE_MOON -> BlockUtil.miningDrops(loot, GCItems.cheeseCurd, BlockUtil.fortuneBonusOreCount(loot), 0);
            case ORE_SAPPHIRE -> BlockUtil.miningDrops(loot, GCItems.itemBasicMoon, 1, 2);
            default -> BlockUtil.miningDrops(loot, this, 1, variant);
        };
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        for (EnumBlockBasicMoon type : EnumBlockBasicMoon.values())
        {
            list.add(GCItemData.fromLegacyMetadata(this, 1, type.getMeta()));
        }
    }

    @Override
    public boolean isValueable(BlockState state)
    {
        EnumBlockBasicMoon type = ((EnumBlockBasicMoon) state.getValue(BASIC_TYPE_MOON));
        switch (type)
        {
            case ORE_CHEESE_MOON:
            case ORE_COPPER_MOON:
            case ORE_SAPPHIRE:
            case ORE_TIN_MOON:
                return true;
            default:
                return false;
        }
    }

    @Override
    public TriState canSustainPlant(BlockState state, BlockGetter world, BlockPos pos, Direction direction, BlockState plant)
    {
        EnumBlockBasicMoon type = state.getValue(BASIC_TYPE_MOON);

        if (type != EnumBlockBasicMoon.MOON_TURF)
        {
            return TriState.FALSE;
        }

        return plant.getBlock() instanceof FlowerBlock ? TriState.TRUE : TriState.FALSE;
    }

    @Override
    public int requiredLiquidBlocksNearby()
    {
        return 4;
    }

    @Override
    public boolean isPlantable(BlockState state)
    {
        return state.getValue(BASIC_TYPE_MOON) == EnumBlockBasicMoon.MOON_TURF;

    }

    @Override
    public boolean isTerraformable(Level world, BlockPos pos)
    {
        EnumBlockBasicMoon type = world.getBlockState(pos).getValue(BASIC_TYPE_MOON);

        if (type == EnumBlockBasicMoon.MOON_TURF)
        {
            BlockPos above = pos.relative(Direction.UP);
            BlockState stateAbove = world.getBlockState(above);
            return stateAbove.isAir();
        }

        return false;
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader world, BlockPos pos, BlockState state, boolean includeData)
    {
        return GCItemData.fromLegacyMetadata(Item.byBlock(this), 1, this.getMetaFromState(state));
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel worldIn, BlockPos pos, boolean movedByPiston)
    {
        super.affectNeighborsAfterRemoval(state, worldIn, pos, movedByPiston);
        EnumBlockBasicMoon type = ((EnumBlockBasicMoon) state.getValue(BASIC_TYPE_MOON));

        if (type == EnumBlockBasicMoon.MOON_TURF)
        {
            Map<Long, List<Footprint>> footprintChunkMap = TickHandlerServer.serverFootprintMap.get(GCCoreUtil.getDimensionID(worldIn));

            if (footprintChunkMap != null)
            {
                long chunkKey = ChunkPos.pack(pos.getX() >> 4, pos.getZ() >> 4);
                List<Footprint> footprintList = footprintChunkMap.get(chunkKey);

                if (footprintList != null && !footprintList.isEmpty())
                {
                    List<Footprint> toRemove = new ArrayList<Footprint>();

                    for (Footprint footprint : footprintList)
                    {
                        if (footprint.position.x > pos.getX() && footprint.position.x < pos.getX() + 1 && footprint.position.z > pos.getZ() && footprint.position.z < pos.getZ() + 1)
                        {
                            toRemove.add(footprint);
                        }
                    }

                    if (!toRemove.isEmpty())
                    {
                        footprintList.removeAll(toRemove);
                    }
                }
            }

            TickHandlerServer.footprintBlockChanges.add(new BlockVec3Dim(pos, GCCoreUtil.getDimensionID(worldIn)));
        }
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        return this.getStateFromMeta(Math.max(0, GCItemData.variant(context.getItemInHand())));
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        return this.defaultBlockState().setValue(BASIC_TYPE_MOON, EnumBlockBasicMoon.byMetadata(meta));
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return ((EnumBlockBasicMoon) state.getValue(BASIC_TYPE_MOON)).getMeta();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(BASIC_TYPE_MOON);
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        EnumBlockBasicMoon type = ((EnumBlockBasicMoon) getStateFromMeta(meta).getValue(BASIC_TYPE_MOON));
        switch (type)
        {
            case ORE_CHEESE_MOON:
            case ORE_COPPER_MOON:
            case ORE_SAPPHIRE:
            case ORE_TIN_MOON:
                return EnumSortCategoryBlock.ORE;
            case MOON_DUNGEON_BRICK:
                return EnumSortCategoryBlock.BRICKS;
            default:
                return EnumSortCategoryBlock.GENERAL;
        }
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

        EnumBlockBasicMoon type = state.getValue(BASIC_TYPE_MOON);
        if (type == EnumBlockBasicMoon.ORE_CHEESE_MOON || type == EnumBlockBasicMoon.ORE_SAPPHIRE)
        {
            return random.nextIntBetweenInclusive(2, 5) + (type == EnumBlockBasicMoon.ORE_SAPPHIRE ? 1 : 0);
        }
        return 0;
    }
}
