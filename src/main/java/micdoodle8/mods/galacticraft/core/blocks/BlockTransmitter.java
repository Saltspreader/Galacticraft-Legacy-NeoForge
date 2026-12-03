/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.redstone.Orientation;


import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.api.transmission.tile.INetworkConnection;
import micdoodle8.mods.galacticraft.api.transmission.tile.ITransmitter;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import micdoodle8.mods.galacticraft.core.util.OxygenUtil;

public abstract class BlockTransmitter extends BlockAdvanced
{

    public static final BooleanProperty UP = BooleanProperty.create("up");
    public static final BooleanProperty DOWN = BooleanProperty.create("down");
    public static final BooleanProperty NORTH = BooleanProperty.create("north");
    public static final BooleanProperty EAST = BooleanProperty.create("east");
    public static final BooleanProperty SOUTH = BooleanProperty.create("south");
    public static final BooleanProperty WEST = BooleanProperty.create("west");

    public BlockTransmitter(Properties properties)
    {
        super(properties);
    }

    protected static BlockState disconnectedState(BlockState state)
    {
        return state.setValue(DOWN, false).setValue(UP, false).setValue(NORTH, false)
            .setValue(SOUTH, false).setValue(WEST, false).setValue(EAST, false);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston)
    {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (level instanceof ServerLevel server && !oldState.is(this))
        {
            // Block entities are attached after onPlace.
            server.scheduleTick(pos, this, 1);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random)
    {
        updateConnections(level, pos);
        for (Direction direction : Direction.values())
        {
            updateConnections(level, pos.relative(direction));
        }
    }

    public static void updateConnections(ServerLevel level, BlockPos pos)
    {
        var chunk = level.getChunkSource().getChunkNow(SectionPos.blockToSectionCoord(pos.getX()),
            SectionPos.blockToSectionCoord(pos.getZ()));
        if (chunk == null)
        {
            return;
        }
        BlockState state = chunk.getBlockState(pos);
        if (state.getBlock() instanceof BlockTransmitter transmitter)
        {
            BlockState connected = transmitter.connectedState(state, level, pos);
            if (connected != state)
            {
                level.setBlock(pos, connected, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    @Override
    public void neighborChanged(BlockState state, Level worldIn, BlockPos pos, Block blockIn, Orientation orientation, boolean movedByPiston)
    {
        super.neighborChanged(state, worldIn, pos, blockIn, orientation, movedByPiston);

        if (worldIn instanceof ServerLevel server)
        {
            server.scheduleTick(pos, this, 1);
        }

        if (worldIn.getBlockEntity(pos) instanceof INetworkConnection connection)
        {
            connection.refresh();
        }
    }

    public abstract NetworkType getNetworkType(BlockState state);

    public BlockState connectedState(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        BlockEntity tile = worldIn.getBlockEntity(pos);
        if (!(tile instanceof ITransmitter transmitter) || tile.isRemoved() || tile.getLevel() == null)
        {
            return state;
        }

        NetworkType type = this.getNetworkType(state);
        BlockEntity[] neighbors = switch (type)
        {
            case FLUID -> OxygenUtil.getAdjacentFluidConnections(tile);
            case POWER -> EnergyUtil.getAdjacentPowerConnections(tile);
            default -> new BlockEntity[Direction.values().length];
        };
        return state.setValue(DOWN, connects(transmitter, neighbors, Direction.DOWN, type))
            .setValue(UP, connects(transmitter, neighbors, Direction.UP, type))
            .setValue(NORTH, connects(transmitter, neighbors, Direction.NORTH, type))
            .setValue(SOUTH, connects(transmitter, neighbors, Direction.SOUTH, type))
            .setValue(WEST, connects(transmitter, neighbors, Direction.WEST, type))
            .setValue(EAST, connects(transmitter, neighbors, Direction.EAST, type));
    }

    private static boolean connects(ITransmitter transmitter, BlockEntity[] neighbors, Direction side, NetworkType type)
    {
        return neighbors[side.ordinal()] != null && transmitter.canConnect(side, type);
    }
}
