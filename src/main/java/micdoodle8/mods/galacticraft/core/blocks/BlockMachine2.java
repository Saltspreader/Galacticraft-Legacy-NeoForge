/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;

import micdoodle8.mods.galacticraft.core.tile.IMachineSides;
import micdoodle8.mods.galacticraft.core.tile.IMachineSidesProperties;
import micdoodle8.mods.galacticraft.core.tile.TileEntityCircuitFabricator;
import micdoodle8.mods.galacticraft.core.tile.TileEntityDeconstructor;
import micdoodle8.mods.galacticraft.core.tile.TileEntityElectricIngotCompressor;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenStorageModule;

public class BlockMachine2 extends BlockMachineBase implements EntityBlock, LegacyBlockMetadata
{

    public static final EnumProperty<EnumMachineExtendedType> TYPE = EnumProperty.create("type", EnumMachineExtendedType.class);
    public static IMachineSidesProperties MACHINESIDES_RENDERTYPE = IMachineSidesProperties.TWOFACES_HORIZ;
    public static final EnumProperty SIDES = MACHINESIDES_RENDERTYPE.asProperty;

    public enum EnumMachineExtendedType implements EnumMachineBase, StringRepresentable
    {

        ELECTRIC_COMPRESSOR(0, "electric_compressor", "tile.compressor_electric.description", "tile.machine2.4"),
        CIRCUIT_FABRICATOR(4, "circuit_fabricator", "tile.circuit_fabricator.description", "tile.machine2.5"),
        OXYGEN_STORAGE(8, "oxygen_storage", "tile.oxygen_storage_module.description", "tile.machine2.6"),
        DECONSTRUCTOR(12, "deconstructor", "tile.deconstructor.description", "tile.machine2.10");

        private final int meta;
        private final String name;
        private final String shiftDescriptionKey;
        private final String blockName;

        EnumMachineExtendedType(int meta, String name, String key, String blockName)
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

        private final static EnumMachineExtendedType[] values = values();

        @Override
        public EnumMachineExtendedType fromMetadata(int meta)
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

    public BlockMachine2(String assetName)
    {
        super(assetName);
    }

    @Override
    protected void initialiseTypes()
    {
        this.types = EnumMachineExtendedType.values;
        this.typeBase = EnumMachineExtendedType.values[0];
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        Direction enumfacing = Direction.from2DDataValue(meta % 4);
        EnumMachineExtendedType type = (EnumMachineExtendedType) typeBase.fromMetadata(meta);
        return this.defaultBlockState().setValue(FACING, enumfacing).setValue(TYPE, type);
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return (state.getValue(FACING)).get2DDataValue() + ((EnumMachineExtendedType) state.getValue(TYPE)).getMetadata();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(FACING, TYPE, SIDES);
    }

    @Override
    public boolean onMachineActivated(Level level, BlockPos pos, BlockState state, Player player, InteractionHand hand,
        ItemStack heldItem, Direction side, float hitX, float hitY, float hitZ)
    {
        if (state.getValue(TYPE) == EnumMachineExtendedType.ELECTRIC_COMPRESSOR)
        {
            if (!(level.getBlockEntity(pos) instanceof TileEntityElectricIngotCompressor compressor))
            {
                return false;
            }
            if (player instanceof ServerPlayer serverPlayer)
            {
                GCMachineMenus.openElectricCompressor(serverPlayer, compressor);
            }
            return true;
        }
        if (state.getValue(TYPE) == EnumMachineExtendedType.DECONSTRUCTOR)
        {
            if (!(level.getBlockEntity(pos) instanceof TileEntityDeconstructor deconstructor))
            {
                return false;
            }
            if (player instanceof ServerPlayer serverPlayer)
            {
                GCMachineMenus.openDeconstructor(serverPlayer, deconstructor);
            }
            return true;
        }
        if (state.getValue(TYPE) == EnumMachineExtendedType.CIRCUIT_FABRICATOR)
        {
            if (!(level.getBlockEntity(pos) instanceof TileEntityCircuitFabricator fabricator))
            {
                return false;
            }
            if (player instanceof ServerPlayer serverPlayer)
            {
                GCMachineMenus.openCircuitFabricator(serverPlayer, fabricator);
            }
            return true;
        }
        if (!(level.getBlockEntity(pos) instanceof TileEntityOxygenStorageModule storage))
        {
            return false;
        }
        if (player instanceof ServerPlayer serverPlayer)
        {
            GCMachineMenus.openOxygenStorage(serverPlayer, storage);
        }
        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return switch (state.getValue(TYPE))
        {
            case DECONSTRUCTOR -> new TileEntityDeconstructor(pos, state);
            case CIRCUIT_FABRICATOR -> new TileEntityCircuitFabricator(pos, state);
            case OXYGEN_STORAGE -> new TileEntityOxygenStorageModule(pos, state);
            case ELECTRIC_COMPRESSOR -> new TileEntityElectricIngotCompressor(pos, state);
        };
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
    {
        if (type == GCBlockEntities.DECONSTRUCTOR.get())
        {
            return (world, pos, blockState, tile) -> ((TileEntityDeconstructor) tile).update();
        }
        if (type == GCBlockEntities.CIRCUIT_FABRICATOR.get())
        {
            return (world, pos, blockState, tile) -> ((TileEntityCircuitFabricator) tile).update();
        }
        if (type == GCBlockEntities.OXYGEN_STORAGE.get())
        {
            return (world, pos, blockState, tile) -> ((TileEntityOxygenStorageModule) tile).update();
        }
        return type == GCBlockEntities.ELECTRIC_COMPRESSOR.get()
            ? (world, pos, blockState, tile) -> ((TileEntityElectricIngotCompressor) tile).update() : null;
    }
}
