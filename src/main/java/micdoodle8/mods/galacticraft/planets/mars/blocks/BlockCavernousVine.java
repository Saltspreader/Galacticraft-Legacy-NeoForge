/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.blocks;

import net.minecraft.world.level.storage.loot.LootParams;
import net.neoforged.neoforge.common.ItemAbilities;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.LevelReader;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.neoforged.api.distmarker.Dist;
import net.minecraft.world.level.block.state.StateDefinition;
import java.util.List;
import micdoodle8.mods.galacticraft.core.blocks.ISortableBlock;
import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.redstone.Orientation;
import net.neoforged.api.distmarker.OnlyIn;

public class BlockCavernousVine extends Block implements IShiftDescription, ISortableBlock, LegacyBlockMetadata
{

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        ItemInstance tool = loot.getOptionalParameter(LootContextParams.TOOL);
        if (tool != null && (tool.typeHolder().value() == Items.SHEARS
            || tool instanceof ItemStack stack && stack.canPerformAction(ItemAbilities.SHEARS_HARVEST)))
        {
            return BlockUtil.miningDrops(loot, this, 1, 0);
        }
        return List.of();
    }


    public static final EnumProperty<EnumVineType> VINE_TYPE = EnumProperty.create("vinetype", EnumVineType.class);

    public enum EnumVineType implements StringRepresentable
    {

        VINE_0(0, "vine_0"), VINE_1(1, "vine_1"), VINE_2(2, "vine_2");

        private final int meta;
        private final String name;

        private EnumVineType(int meta, String name)
        {
            this.meta = meta;
            this.name = name;
        }

        public int getMeta()
        {
            return this.meta;
        }

        private final static EnumVineType[] values = values();

        public static EnumVineType byMetadata(int meta)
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

    public BlockCavernousVine(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_PLANETS, assetName)
            .mapColor(MapColor.PLANT).strength(0.1F).sound(SoundType.GRASS).randomTicks().noCollision().lightLevel(state -> 15));
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level world, BlockPos pos, Player player, ItemStack toolStack, boolean willHarvest, FluidState fluid)
    {
        if (super.onDestroyedByPlayer(state, world, pos, player, toolStack, willHarvest, fluid))
        {
            int y2 = pos.getY() - 1;
            while (world.getBlockState(new BlockPos(pos.getX(), y2, pos.getZ())).getBlock() == this)
            {
                world.removeBlock(new BlockPos(pos.getX(), y2, pos.getZ()), false);
                y2--;
            }

            return true;
        }

        return false;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader worldIn, BlockPos pos)
    {
        BlockState stateAbove = worldIn.getBlockState(pos.above());
        return (stateAbove.getBlock() == this || stateAbove.isSolid());
    }

    @Override
    public void neighborChanged(BlockState state, Level worldIn, BlockPos pos, Block blockIn, Orientation orientation, boolean movedByPiston)
    {
        super.neighborChanged(state, worldIn, pos, blockIn, orientation, movedByPiston);

        if (!this.canSurvive(state, worldIn, pos))
        {
            worldIn.removeBlock(pos, false);
        }
    }

    @Override
    protected void entityInside(BlockState state, Level worldIn, BlockPos pos, Entity entityIn, InsideBlockEffectApplier effects, boolean intersecting)
    {
        if (entityIn instanceof LivingEntity)
        {
            if (entityIn instanceof Player && ((Player) entityIn).getAbilities().flying)
            {
                return;
            }

            entityIn.setDeltaMovement(entityIn.getDeltaMovement().with(Direction.Axis.Y, 0.06F));
            entityIn.setYRot(entityIn.getYRot() + 0.4F);

            ((LivingEntity) entityIn).addEffect(new MobEffectInstance(MobEffects.POISON, 5, 20, false, true));
        }
    }

    @Override
    public int getLightEmission(BlockState state, BlockGetter world, BlockPos pos)
    {
        return this.getVineLight(world, pos);
    }

    @Override
    public VoxelShape getBlockSupportShape(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        return Shapes.empty();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, BlockGetter worldIn, BlockPos pos, CollisionContext context)
    {
        return Shapes.empty();
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        BlockPos support = context.getClickedPos().above();
        Level level = context.getLevel();
        return context.getClickedFace() == Direction.DOWN && level.getBlockState(support).isFaceSturdy(level, support, Direction.DOWN)
            ? this.defaultBlockState() : null;
    }

    public int getVineLength(BlockGetter world, BlockPos pos)
    {
        int vineCount = 0;
        int y2 = pos.getY();

        while (world.getBlockState(new BlockPos(pos.getX(), y2, pos.getZ())).getBlock() == MarsBlocks.vine)
        {
            vineCount++;
            y2++;
        }

        return vineCount;
    }

    public int getVineLight(BlockGetter world, BlockPos pos)
    {
        // Lighting can run before the chunk is full. Read its lighting view without loading it.
        BlockGetter blocks = world instanceof ServerLevel level
            ? level.getChunkSource().getChunkForLighting(pos.getX() >> 4, pos.getZ() >> 4)
            : world;
        if (blocks == null)
        {
            return 15;
        }

        int light = 15;
        BlockPos.MutableBlockPos below = pos.mutable();
        while (light > 0 && blocks.getBlockState(below.move(Direction.DOWN)).is(this))
        {
            light -= 4;
        }
        return Math.max(light, 0);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random)
    {
        BlockPos below = pos.below();
        if (below.getY() > level.getMinY() && level.isEmptyBlock(below) && level.isEmptyBlock(below.below()))
        {
            level.setBlock(below, this.getStateFromMeta(this.getVineLength(level, pos) % 3), Block.UPDATE_CLIENTS);
            level.getLightEngine().checkBlock(pos);
        }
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
    public BlockState getStateFromMeta(int meta)
    {
        return this.defaultBlockState().setValue(VINE_TYPE, EnumVineType.byMetadata(meta));
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return ((EnumVineType) state.getValue(VINE_TYPE)).getMeta();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(VINE_TYPE);
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.GENERAL;
    }
}
