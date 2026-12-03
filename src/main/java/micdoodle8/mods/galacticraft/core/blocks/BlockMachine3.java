/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;

import micdoodle8.mods.galacticraft.core.tile.TileEntityPainter;

/**
 * A block for several types of UNPOWERED Galacticraft machine with a base
 * building purpose - e.g. Painter
 * 
 * Note: does not implement IMachineSides
 *
 */
public class BlockMachine3 extends BlockMachineBase implements EntityBlock, LegacyBlockMetadata
{


    public enum EnumMachineBuildingType implements EnumMachineBase, StringRepresentable
    {

        PAINTER(0, "painter", "tile.painter.description", "tile.machine3.9");

        private final int meta;
        private final String name;
        private final String shiftDescriptionKey;
        private final String blockName;

        EnumMachineBuildingType(int meta, String name, String key, String blockName)
        {
            this.meta = meta;
            this.name = name;
            this.shiftDescriptionKey = key;
            this.blockName = blockName;
        }

        @Override
        public int getMetadata()
        {
            return this.meta;
        }

        private final static EnumMachineBuildingType[] values = values();

        @Override
        public EnumMachineBuildingType fromMetadata(int meta)
        {
            return values[(meta / 4) % values.length];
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

        @Override
        public String getShiftDescriptionKey()
        {
            return this.shiftDescriptionKey;
        }

        @Override
        public String getTranslationKey()
        {
            return this.blockName;
        }
    }

    public BlockMachine3(String assetName)
    {
        super(assetName);
    }

    @Override
    protected void initialiseTypes()
    {
        this.types = EnumMachineBuildingType.values;
        this.typeBase = EnumMachineBuildingType.values[0];
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        Direction enumfacing = Direction.from2DDataValue(meta % 4);
        return this.defaultBlockState().setValue(FACING, enumfacing);
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return (state.getValue(FACING)).get2DDataValue();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(FACING);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new TileEntityPainter(pos, state);
    }

    @Override
    public boolean onMachineActivated(Level level, BlockPos pos, BlockState state, Player player, InteractionHand hand,
        ItemStack heldItem, Direction side, float hitX, float hitY, float hitZ)
    {
        if (!(level.getBlockEntity(pos) instanceof TileEntityPainter painter))
        {
            return false;
        }
        if (player instanceof ServerPlayer serverPlayer)
        {
            GCMachineMenus.openPainter(serverPlayer, painter);
        }
        return true;
    }
}
