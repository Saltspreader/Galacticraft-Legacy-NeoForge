/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.blocks;

import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.util.RandomSource;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.Block;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachineBase;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityElectrolyzer;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityGasLiquefier;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityMethaneSynthesizer;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.StringRepresentable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Level;

public class BlockMachineMarsT2 extends BlockMachineBase implements EntityBlock, LegacyBlockMetadata
{

    public static final EnumProperty<EnumMachineType> TYPE = EnumProperty.create("type", EnumMachineType.class);

    public enum EnumMachineType implements EnumMachineBase, StringRepresentable
    {

        GAS_LIQUEFIER(0, "gas_liquefier", "tile.gas_liquefier.description", "tile.mars_machine.4"),
        METHANE_SYNTHESIZER(4, "methane_synthesizer", "tile.methane_synthesizer.description", "tile.mars_machine.5"),
        ELECTROLYZER(8, "electrolyzer", "tile.electrolyzer.description", "tile.mars_machine.6");

        private final int meta;
        private final String name;
        private final String shiftDescriptionKey;
        private final String blockName;

        EnumMachineType(int meta, String name, String key, String blockName)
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

        private final static EnumMachineType[] values = values();

        @Override
        public EnumMachineType fromMetadata(int meta)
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

    public BlockMachineMarsT2(String assetName)
    {
        super(Constants.MOD_ID_PLANETS, assetName, 1.8F);
    }

    @Override
    protected void initialiseTypes()
    {
        this.types = EnumMachineType.values;
        this.typeBase = EnumMachineType.values[0];
    }

    /**
     * Called when the block is right clicked by the player
     */
    @Override
    public boolean onMachineActivated(Level worldIn, BlockPos pos, BlockState state, Player playerIn, InteractionHand hand, ItemStack heldItem, Direction side, float hitX, float hitY, float hitZ)
    {
        BlockEntity machine = worldIn.getBlockEntity(pos);
        if (playerIn instanceof ServerPlayer serverPlayer)
        {
            switch (machine)
            {
                case TileEntityElectrolyzer tile -> GCMachineMenus.openElectrolyzer(serverPlayer, tile);
                case TileEntityGasLiquefier tile -> GCMachineMenus.openGasLiquefier(serverPlayer, tile);
                case TileEntityMethaneSynthesizer tile -> GCMachineMenus.openMethaneSynthesizer(serverPlayer, tile);
                case null, default ->
                {
                    return false;
                }
            }
        }
        return machine != null;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return switch (state.getValue(TYPE))
        {
            case ELECTROLYZER -> new TileEntityElectrolyzer(pos, state);
            case GAS_LIQUEFIER -> new TileEntityGasLiquefier(pos, state);
            case METHANE_SYNTHESIZER -> new TileEntityMethaneSynthesizer(pos, state);
        };
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
    {
        return (world, pos, blockState, tile) ->
        {
            switch (tile)
            {
                case TileEntityElectrolyzer machine -> machine.update();
                case TileEntityGasLiquefier machine -> machine.update();
                case TileEntityMethaneSynthesizer machine -> machine.update();
                default -> { }
            }
        };
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader world, BlockPos pos, BlockState state, boolean includeData)
    {
        int metadata = this.getMetaFromState(state) & BlockMachineBase.METADATA_MASK;
        return GCItemData.fromLegacyMetadata(this, 1, metadata);
    }

    @Override
    public void animateTick(BlockState stateIn, Level worldIn, BlockPos pos, RandomSource rand)
    {
        final BlockEntity te = worldIn.getBlockEntity(pos);

        if (te instanceof TileEntityGasLiquefier)
        {
            final TileEntityGasLiquefier tileEntity = (TileEntityGasLiquefier) te;

            if (tileEntity.processTicks > 0)
            {
                final float x = pos.getX() + 0.5F;
                final float y = pos.getY() + 0.8F + 0.05F * rand.nextInt(3);
                final float z = pos.getZ() + 0.5F;

                for (float i = -0.41F + 0.16F * rand.nextFloat(); i < 0.5F; i += 0.167F)
                {
                    if (rand.nextInt(3) == 0)
                    {
                        GalacticraftCore.proxy.spawnParticle("whiteSmokeTiny", new Vector3(x + i, y, z - 0.41F), new Vector3(0.0D, -0.015D, -0.0015D), new Object[]
                        {});
                    }
                    if (rand.nextInt(3) == 0)
                    {
                        GalacticraftCore.proxy.spawnParticle("whiteSmokeTiny", new Vector3(x + i, y, z + 0.537F), new Vector3(0.0D, -0.015D, 0.0015D), new Object[]
                        {});
                    }
                    if (rand.nextInt(3) == 0)
                    {
                        GalacticraftCore.proxy.spawnParticle("whiteSmokeTiny", new Vector3(x - 0.41F, y, z + i), new Vector3(-0.0015D, -0.015D, 0.0D), new Object[]
                        {});
                    }
                    if (rand.nextInt(3) == 0)
                    {
                        GalacticraftCore.proxy.spawnParticle("whiteSmokeTiny", new Vector3(x + 0.537F, y, z + i), new Vector3(0.0015D, -0.015D, 0.0D), new Object[]
                        {});
                    }
                }
            }
        }
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        Direction enumfacing = Direction.from2DDataValue(meta % 4);
        EnumMachineType type = (EnumMachineType) typeBase.fromMetadata(meta);
        return this.defaultBlockState().setValue(FACING, enumfacing).setValue(TYPE, type);
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return (state.getValue(FACING)).get2DDataValue() + ((EnumMachineType) state.getValue(TYPE)).getMetadata();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(FACING, TYPE);
    }
}
