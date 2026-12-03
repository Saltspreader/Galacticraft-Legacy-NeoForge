/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;

import micdoodle8.mods.galacticraft.core.tile.IMachineSides;
import micdoodle8.mods.galacticraft.core.tile.IMachineSidesProperties;
import micdoodle8.mods.galacticraft.core.tile.TileEntityElectricFurnace;
import micdoodle8.mods.galacticraft.core.tile.TileEntityEnergyStorageModule;

public class BlockMachineTiered extends BlockMachineBase implements EntityBlock, LegacyBlockMetadata
{

    public static final EnumProperty<EnumTieredMachineType> TYPE = EnumProperty.create("type", EnumTieredMachineType.class);
    public static IMachineSidesProperties MACHINESIDES_RENDERTYPE = IMachineSidesProperties.TWOFACES_HORIZ;
    public static final EnumProperty<IMachineSidesProperties.MachineSidesModel> SIDES = MACHINESIDES_RENDERTYPE.asProperty;
    public static final IntegerProperty FILL_VALUE = IntegerProperty.create("fill_value", 0, 33);

    public enum EnumTieredMachineType implements EnumMachineBase, StringRepresentable
    {

        STORAGE_MODULE(0, "energy_storage", "tile.energy_storage_module_tier1.description", "tile.machine.1"),
        ELECTRIC_FURNACE(4, "electric_furnace", "tile.electric_furnace_tier1.description", "tile.machine.2"),
        STORAGE_CLUSTER(8, "cluster_storage", "tile.energy_storage_module_tier2.description", "tile.machine.8"),
        ARC_FURNACE(12, "arc_furnace", "tile.electric_furnace_tier2.description", "tile.machine.7");

        private final int meta;
        private final String name;
        private final String shiftDescriptionKey;
        private final String blockName;

        EnumTieredMachineType(int meta, String name, String key, String blockName)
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

        private final static EnumTieredMachineType[] values = values();

        @Override
        public EnumMachineBase fromMetadata(int meta)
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

    public BlockMachineTiered(String assetName)
    {
        super(assetName);
    }

    @Override
    protected void initialiseTypes()
    {
        this.types = EnumTieredMachineType.values;
        this.typeBase = EnumTieredMachineType.values[0];
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        Direction enumfacing = Direction.from2DDataValue(meta % 4);
        EnumTieredMachineType type = (EnumTieredMachineType) typeBase.fromMetadata(meta);
        return this.defaultBlockState().setValue(FACING, enumfacing).setValue(TYPE, type);
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return ((Direction) state.getValue(FACING)).get2DDataValue() + ((EnumTieredMachineType) state.getValue(TYPE)).getMetadata();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(FACING, TYPE, FILL_VALUE, SIDES);
    }

    @Override
    public boolean onMachineActivated(Level level, BlockPos pos, BlockState state, Player player, InteractionHand hand,
        ItemStack heldItem, Direction side, float hitX, float hitY, float hitZ)
    {
        return switch (level.getBlockEntity(pos))
        {
            case TileEntityElectricFurnace furnace ->
            {
                if (player instanceof ServerPlayer serverPlayer)
                {
                    GCMachineMenus.openElectricFurnace(serverPlayer, furnace);
                }
                yield true;
            }
            case TileEntityEnergyStorageModule storage ->
            {
                if (player instanceof ServerPlayer serverPlayer)
                {
                    GCMachineMenus.openEnergyStorageModule(serverPlayer, storage);
                }
                yield true;
            }
            case null, default -> false;
        };
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return switch (state.getValue(TYPE))
        {
            case ELECTRIC_FURNACE, ARC_FURNACE -> new TileEntityElectricFurnace(pos, state);
            case STORAGE_MODULE, STORAGE_CLUSTER -> new TileEntityEnergyStorageModule(pos, state);
        };
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
    {
        if (type == GCBlockEntities.ELECTRIC_FURNACE.get())
        {
            return (world, pos, blockState, tile) ->
            {
                ((TileEntityElectricFurnace) tile).update();
                refreshAppearance(world, pos, blockState, tile, 0);
            };
        }
        if (type == GCBlockEntities.ENERGY_STORAGE_MODULE.get())
        {
            return (world, pos, blockState, tile) ->
            {
                TileEntityEnergyStorageModule storage = (TileEntityEnergyStorageModule) tile;
                storage.update();
                int fill = Mth.clamp(storage.scaledEnergyLevel, 0, 16);
                if (blockState.getValue(TYPE) == EnumTieredMachineType.STORAGE_CLUSTER)
                {
                    fill += 17;
                }
                refreshAppearance(world, pos, blockState, tile, fill);
            };
        }
        return null;
    }

    private static void refreshAppearance(Level level, BlockPos pos, BlockState state, BlockEntity tile, int fill)
    {
        if (!level.isClientSide())
        {
            BlockState updated = IMachineSides.addPropertyForTile(state, tile, MACHINESIDES_RENDERTYPE, SIDES)
                .setValue(FILL_VALUE, fill);
            if (updated != state)
            {
                level.setBlock(pos, updated, Block.UPDATE_CLIENTS);
            }
        }
    }
}
