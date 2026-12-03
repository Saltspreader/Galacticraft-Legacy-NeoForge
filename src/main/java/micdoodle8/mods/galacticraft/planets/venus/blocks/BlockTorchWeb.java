/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.blocks;

import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraftforge.common.ToolActions;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemInstance;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraft.world.level.block.state.StateDefinition;
import java.util.List;
import micdoodle8.mods.galacticraft.core.blocks.ISortableBlock;
import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.StringRepresentable;
import net.minecraft.core.NonNullList;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockTorchWeb extends Block implements IShiftDescription, ISortableBlock, LegacyBlockMetadata, CreativeVariants
{

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        ItemInstance tool = loot.getOptionalParameter(LootContextParams.TOOL);
        if (tool != null && (tool.typeHolder().is(Items.SHEARS.builtInRegistryHolder())
            || tool instanceof ItemStack stack && stack.canPerformAction(ToolActions.SHEARS_HARVEST)))
        {
            return BlockUtil.miningDrops(loot, this, 1, this.getMetaFromState(state));
        }
        return List.of();
    }


    public static final EnumProperty<EnumWebType> WEB_TYPE = EnumProperty.create("webtype", EnumWebType.class);
    protected static final AABB AABB_WEB = new AABB(0.35, 0.0, 0.35, 0.65, 1.0, 0.65);
    protected static final AABB AABB_WEB_TORCH = new AABB(0.35, 0.25, 0.35, 0.65, 1.0, 0.65);

    public enum EnumWebType implements StringRepresentable
    {

        WEB_0(0, "web_torch_0"), WEB_1(1, "web_torch_1");

        private final int meta;
        private final String name;

        EnumWebType(int meta, String name)
        {
            this.meta = meta;
            this.name = name;
        }

        public int getMeta()
        {
            return this.meta;
        }

        private final static EnumWebType[] values = values();

        public static EnumWebType byMetadata(int meta)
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

    public BlockTorchWeb(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_PLANETS, assetName)
            .mapColor(MapColor.NONE).noCollision().lightLevel(state -> state.getValue(WEB_TYPE) == EnumWebType.WEB_1 ? 15 : 0));
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        list.add(new ItemStack(this, 1));
        list.add(GCItemData.fromLegacyMetadata(this, 1, 1));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter source, BlockPos pos, CollisionContext context)
    {
        if (state.getValue(WEB_TYPE) == EnumWebType.WEB_1)
        {
            return Shapes.create(AABB_WEB_TORCH);
        }

        return Shapes.create(AABB_WEB);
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
        BlockState state = this.getStateFromMeta(GCItemData.variant(context.getItemInHand()));
        return state.canSurvive(context.getLevel(), context.getClickedPos()) ? state : null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos)
    {
        BlockState above = level.getBlockState(pos.above());
        return above.isSolid() || above.is(this) && above.getValue(WEB_TYPE) == EnumWebType.WEB_0;
    }

    @Override
    public void neighborChanged(BlockState state, Level world, BlockPos pos, Block blockIn, Orientation orientation, boolean movedByPiston)
    {
        this.checkAndDropBlock(world, pos, state);
    }

    @Override
    protected void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random)
    {
        this.checkAndDropBlock(world, pos, state);
    }

    protected void checkAndDropBlock(Level world, BlockPos pos, BlockState state)
    {
        if (!this.canSurvive(state, world, pos))
        {
            world.removeBlock(pos, false);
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
        return this.defaultBlockState().setValue(WEB_TYPE, EnumWebType.byMetadata(meta));
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return ((EnumWebType) state.getValue(WEB_TYPE)).getMeta();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(WEB_TYPE);
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.GENERAL;
    }
}
