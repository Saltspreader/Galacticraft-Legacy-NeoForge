/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import net.minecraft.world.level.storage.loot.LootParams;
import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.redstone.Orientation;

import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFallenMeteor;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class BlockFallenMeteor extends Block implements EntityBlock, IShiftDescription, ISortableBlock
{

    public static final IntegerProperty HEAT = IntegerProperty.create("heat", 0, 10);

    private static final TagKey<Item> TIER_4_PICKAXES = TagKey.create(Registries.ITEM,
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "meteor_pickaxes_tier_4"));
    private static final TagKey<Item> TIER_5_PICKAXES = TagKey.create(Registries.ITEM,
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "meteor_pickaxes_tier_5"));

    private static final AABB BOUNDS = new AABB(0.15, 0.05, 0.15, 0.85, 0.75, 0.85);

    public BlockFallenMeteor(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_CORE, assetName)
            .mapColor(MapColor.STONE).strength(40.0F).sound(SoundType.STONE).noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(HEAT, 10));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(HEAT);
    }

    @Override
    public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player)
    {
        return BlockUtil.canHarvestWithPickaxe(player, 3);
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos)
    {
        float progress = BlockUtil.destroyProgress(state, level, player, pos, state.getDestroySpeed(level, pos),
            BlockUtil.pickaxeReference(3));
        ItemStack stack = player.getMainHandItem();
        if (stack.is(TIER_5_PICKAXES))
        {
            return progress * 3.0F;
        }
        if (stack.is(TIER_4_PICKAXES))
        {
            return progress * 2.0F;
        }
        return progress;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter source, BlockPos pos, CollisionContext context)
    {
        return Shapes.create(BOUNDS);
    }

    @Override
    public VoxelShape getBlockSupportShape(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        return Shapes.empty();
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        if (BlockUtil.hasSilkTouch(loot))
        {
            return BlockUtil.miningDrops(loot, this, 1, 0);
        }
        int count = 1 + (int) (loot.getLevel().getRandom().nextFloat() + 0.75F);
        return BlockUtil.miningDrops(loot, GCItems.METEORIC_IRON_RAW.get(), count, 0);
    }

    @Override
    protected void entityInside(BlockState state, Level world, BlockPos pos, Entity entity,
        InsideBlockEffectApplier effects, boolean intersects)
    {
        if (!(world instanceof ServerLevel level) || !(entity instanceof LivingEntity living)
            || !(level.getBlockEntity(pos) instanceof TileEntityFallenMeteor meteor) || meteor.getHeatLevel() <= 0)
        {
            return;
        }

        float pitch = 2.6F + (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.8F;
        level.playSound(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
            SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.NEUTRAL, 0.5F, pitch);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5D, pos.getY() + 0.7D,
            pos.getZ() + 0.5D, 8, 0.25D, 0.25D, 0.25D, 0);
        if (!living.isOnFire())
        {
            living.igniteForSeconds(2.0F);
        }

        double x = pos.getX() + 0.5D - living.getX();
        double z = pos.getZ() + 0.5D - living.getZ();
        if (x * x + z * z < 1.0E-4D)
        {
            x = 0.01D;
            z = 0;
        }
        living.knockback(1.0D, x, z, level.damageSources().hotFloor(), 0.0F);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        return this.defaultBlockState().setValue(HEAT, 0);
    }

    private static final int FALL_DELAY = 10;

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston)
    {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide() && !oldState.is(this))
        {
            level.scheduleTick(pos, this, FALL_DELAY);
        }
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, Orientation orientation, boolean movedByPiston)
    {
        if (!level.isClientSide())
        {
            level.scheduleTick(pos, this, FALL_DELAY);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random)
    {
        BlockPos destination = pos;
        while (destination.getY() > level.getMinY() && this.canFallBelow(level, destination.below()))
        {
            destination = destination.below();
        }

        if (destination.equals(pos))
        {
            return;
        }
        int heat = level.getBlockEntity(pos) instanceof TileEntityFallenMeteor meteor ? meteor.getHeatLevel() : 0;
        if (level.setBlock(destination, state, Block.UPDATE_ALL))
        {
            level.removeBlock(pos, false);
            if (level.getBlockEntity(destination) instanceof TileEntityFallenMeteor meteor)
            {
                meteor.setHeatLevel(heat);
            }
        }
    }

    private boolean canFallBelow(Level world, BlockPos pos)
    {
        BlockState state = world.getBlockState(pos);

        return state.isAir() || state.is(Blocks.FIRE) || state.is(Blocks.WATER) || state.is(Blocks.LAVA);
    }

    public static int colorMultiplier(BlockState state)
    {
        int cooling = 200 - state.getValue(HEAT) * 20;
        int red = Math.min(255, 198 + cooling);
        int green = Math.min(255, 108 + cooling);
        int blue = Math.min(255, 58 + cooling);
        return 0xFF000000 | red << 16 | green << 8 | blue;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new TileEntityFallenMeteor(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
    {
        return level.isClientSide() ? null : (world, pos, current, entity) -> {
            if (entity instanceof TileEntityFallenMeteor meteor)
            {
                meteor.cool();
            }
        };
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
    public EnumSortCategoryBlock getCategory(int meta)
    {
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

        return random.nextIntBetweenInclusive(3, 7);
    }
}
