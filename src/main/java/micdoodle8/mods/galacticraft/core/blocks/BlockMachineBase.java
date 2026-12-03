/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import net.minecraft.world.level.storage.loot.LootParams;
import java.util.List;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.StringRepresentable;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;


import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.tile.IMachineSides;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public abstract class BlockMachineBase extends BlockTileGC implements IShiftDescription, ISortableBlock, LegacyBlockMetadata, CreativeVariants
{

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        return BlockUtil.miningDrops(loot, this, 1, this.getMetaFromState(state) & METADATA_MASK);
    }


    public static final int METADATA_MASK = 0x0c; // Used to select the machine
                                                  // type from metadata
    public static final EnumProperty<Direction> FACING = EnumProperty.create("facing", Direction.class, direction -> direction.getAxis() != Direction.Axis.Y);
    protected EnumMachineBase[] types;
    protected EnumMachineBase typeBase;

    public BlockMachineBase(String assetName)
    {
        this(Constants.MOD_ID_CORE, assetName, 1.0F);
    }

    protected BlockMachineBase(String namespace, String assetName, float hardness)
    {
        super(BlockUtil.properties(namespace, assetName)
            .mapColor(MapColor.METAL).strength(hardness, 2.5F).sound(SoundType.METAL));
        this.initialiseTypes();
    }

    protected abstract void initialiseTypes();

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        int variant = GCItemData.variant(context.getItemInHand()) & METADATA_MASK;
        return this.getStateFromMeta(variant | context.getHorizontalDirection().getOpposite().get2DDataValue());
    }

    @Override
    public boolean onSneakUseWrench(Level world, BlockPos pos, Player entityPlayer, InteractionHand hand, ItemStack heldItem, Direction side, float hitX, float hitY, float hitZ)
    {
        BlockEntity tile = world.getBlockEntity(pos);
        if (tile instanceof IMachineSides)
        {
            ((IMachineSides) tile).nextSideConfiguration(tile);
            return true;
        }
        return false;
    }

    public String getTranslationKey(int meta)
    {
        EnumMachineBase type = typeBase.fromMetadata(meta);
        return type.getTranslationKey();
    }

    @Override
    public String getShiftDescription(int meta)
    {
        EnumMachineBase type = typeBase.fromMetadata(meta);
        return GCCoreUtil.translate(type.getShiftDescriptionKey());
    }

    @Override
    public boolean showDescription(int meta)
    {
        return true;
    }

    public static Direction byIndex(BlockState state)
    {
        if (state.getBlock() instanceof BlockMachineBase)
        {
            return (state.getValue(BlockMachineBase.FACING));
        }
        return Direction.NORTH;
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.MACHINE;
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        for (EnumMachineBase type : types)
            list.add(GCItemData.fromLegacyMetadata(this, 1, type.getMetadata()));
    }

    public interface EnumMachineBase<T extends Enum<T> & StringRepresentable>
    {

        int getMetadata();

        EnumMachineBase fromMetadata(int meta);

        String getShiftDescriptionKey();

        String getTranslationKey();

    }
}
