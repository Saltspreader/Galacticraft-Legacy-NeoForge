/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import net.minecraft.util.RandomSource;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.StringRepresentable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;


import micdoodle8.mods.galacticraft.core.tile.TileEntityCoalGenerator;
import micdoodle8.mods.galacticraft.core.tile.TileEntityIngotCompressor;

public class BlockMachine extends BlockMachineBase implements EntityBlock, LegacyBlockMetadata
{

    public static final EnumProperty<EnumMachineType> TYPE = EnumProperty.create("type", EnumMachineType.class);

    public enum EnumMachineType implements EnumMachineBase, StringRepresentable
    {

        COAL_GENERATOR(0, "coal_generator", "tile.coal_generator.description", "tile.machine.0"),
        COMPRESSOR(12, "ingot_compressor", "tile.compressor.description", "tile.machine.3"); // 3
                                                                                                                             // for
                                                                                                                             // backwards
                                                                                                                             // compatibility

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
            switch (meta / 4)
            {
                case 3:
                    return COMPRESSOR;
                default:
                    return COAL_GENERATOR;
            }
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

    public BlockMachine(String assetName)
    {
        super(assetName);
    }

    @Override
    protected void initialiseTypes()
    {
        this.types = EnumMachineType.values;
        this.typeBase = EnumMachineType.values[0];
    }

    @Override
    public void animateTick(BlockState stateIn, Level worldIn, BlockPos pos, RandomSource rand)
    {
        BlockEntity tile = worldIn.getBlockEntity(pos);

        if (tile instanceof TileEntityCoalGenerator)
        {
            TileEntityCoalGenerator tileEntity = (TileEntityCoalGenerator) tile;
            if (tileEntity.heatGJperTick > 0)
            {
                float particlePosX = pos.getX() + 0.5F;
                float particlePosY = pos.getY() + 0.0F + rand.nextFloat() * 6.0F / 16.0F;
                float particlePosZ = pos.getZ() + 0.5F;
                float particleSize0 = 0.52F;
                float particleSize1 = rand.nextFloat() * 0.6F - 0.3F;

                switch (stateIn.getValue(FACING))
                {
                    case NORTH:
                        worldIn.addParticle(ParticleTypes.SMOKE, particlePosX + particleSize1, particlePosY, particlePosZ - particleSize0, 0.0D, 0.0D, 0.0D);
                        worldIn.addParticle(ParticleTypes.FLAME, particlePosX + particleSize1, particlePosY, particlePosZ - particleSize0, 0.0D, 0.0D, 0.0D);
                        break;
                    case EAST:
                        worldIn.addParticle(ParticleTypes.SMOKE, particlePosX + particleSize0, particlePosY, particlePosZ + particleSize1, 0.0D, 0.0D, 0.0D);
                        worldIn.addParticle(ParticleTypes.FLAME, particlePosX + particleSize0, particlePosY, particlePosZ + particleSize1, 0.0D, 0.0D, 0.0D);
                        break;
                    case SOUTH:
                        worldIn.addParticle(ParticleTypes.SMOKE, particlePosX + particleSize1, particlePosY, particlePosZ + particleSize0, 0.0D, 0.0D, 0.0D);
                        worldIn.addParticle(ParticleTypes.FLAME, particlePosX + particleSize1, particlePosY, particlePosZ + particleSize0, 0.0D, 0.0D, 0.0D);
                        break;
                    case WEST:
                        worldIn.addParticle(ParticleTypes.SMOKE, particlePosX - particleSize0, particlePosY, particlePosZ + particleSize1, 0.0D, 0.0D, 0.0D);
                        worldIn.addParticle(ParticleTypes.FLAME, particlePosX - particleSize0, particlePosY, particlePosZ + particleSize1, 0.0D, 0.0D, 0.0D);
                        break;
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

    @Override
    public boolean onMachineActivated(Level level, BlockPos pos, BlockState state, Player player, InteractionHand hand,
        ItemStack heldItem, Direction side, float hitX, float hitY, float hitZ)
    {
        if (state.getValue(TYPE) == EnumMachineType.COAL_GENERATOR)
        {
            if (!(level.getBlockEntity(pos) instanceof TileEntityCoalGenerator generator))
            {
                return false;
            }
            if (player instanceof ServerPlayer serverPlayer)
            {
                GCMachineMenus.openCoalGenerator(serverPlayer, generator);
            }
            return true;
        }
        if (!(level.getBlockEntity(pos) instanceof TileEntityIngotCompressor compressor))
        {
            return false;
        }
        if (player instanceof ServerPlayer serverPlayer)
        {
            GCMachineMenus.openIngotCompressor(serverPlayer, compressor);
        }
        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return state.getValue(TYPE) == EnumMachineType.COMPRESSOR
            ? new TileEntityIngotCompressor(pos, state) : new TileEntityCoalGenerator(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
    {
        if (type == GCBlockEntities.COAL_GENERATOR.get())
        {
            return (world, pos, blockState, tile) -> ((TileEntityCoalGenerator) tile).update();
        }
        return type == GCBlockEntities.INGOT_COMPRESSOR.get()
            ? (world, pos, blockState, tile) -> ((TileEntityIngotCompressor) tile).update() : null;
    }
}
