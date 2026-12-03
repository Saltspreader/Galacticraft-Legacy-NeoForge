/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.tile;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import net.minecraft.server.level.ServerLevel;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.network.chat.Component;
import java.util.LinkedList;
import java.util.List;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockMulti;
import micdoodle8.mods.galacticraft.core.blocks.BlockMulti.EnumBlockMultiType;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.tile.IMultiBlock;
import micdoodle8.mods.galacticraft.core.tile.TileEntityMulti;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;

public class TileEntityCryogenicChamber extends TileEntityMulti implements IMultiBlock
{

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state)
    {
        BlockUtil.removeMultiblockFromPart(this, this);
        super.preRemoveSideEffects(pos, state);
    }


    public boolean isOccupied;
    private boolean initialised;

    public TileEntityCryogenicChamber(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.CRYOGENIC_CHAMBER.get(), pos, state);
    }

    public AABB getRenderBoundingBox()
    {
        return new AABB(getBlockPos().getX() - 1, getBlockPos().getY(), getBlockPos().getZ() - 1, getBlockPos().getX() + 2, getBlockPos().getY() + 3, getBlockPos().getZ() + 2);
    }

    @Override
    public boolean onActivated(Player entityPlayer)
    {
        if (!(entityPlayer instanceof ServerPlayer player) || !(this.getLevel() instanceof ServerLevel level)
            || player.isSleeping() || !player.isAlive() || level.dimension().equals(Level.NETHER))
        {
            return false;
        }
        if (this.isOccupied && level.players().stream().anyMatch(sleeper ->
            sleeper.getSleepingPos().filter(this.getBlockPos()::equals).isPresent()))
        {
            return false;
        }
        int cooldown = GCPlayerStats.get(player).getCryogenicChamberCooldown();
        if (cooldown > 0)
        {
            player.sendSystemMessage(Component.literal(GCCoreUtil.translateWithFormat("gui.cryogenic.chat.cant_use", cooldown / 20)));
            return false;
        }
        // Vanilla 26.3 only starts sleep on AbstractBedBlock. The chamber is a multiblock machine.
        player.stopRiding();
        player.setPose(net.minecraft.world.entity.Pose.SLEEPING);
        player.setSleepingPos(this.getBlockPos());
        player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        this.setOccupied(true);
        BlockPos pos = this.getBlockPos();
        player.connection.teleport(pos.getX() + 0.5, pos.getY() + 1.9, pos.getZ() + 0.5, player.getYRot(), player.getXRot());
        level.updateSleepingPlayerList();
        return true;
    }

    public void setOccupied(boolean occupied)
    {
        this.isOccupied = occupied;
        this.setChanged();
    }

    public void update()
    {
        if (!this.initialised)
        {
            this.initialised = this.initialiseMultiTiles(this.getBlockPos(), this.getLevel());
        }
    }

    @Override
    public void onCreate(Level world, BlockPos placedPosition)
    {
        this.mainBlockPosition = placedPosition;
        this.setChanged();

        List<BlockPos> positions = new LinkedList<>();
        this.getPositions(placedPosition, positions);
        ((BlockMulti) GCBlocks.fakeBlock).makeFakeBlock(world, positions, placedPosition, this.getMultiType());
    }

    @Override
    public BlockMulti.EnumBlockMultiType getMultiType()
    {
        return EnumBlockMultiType.CRYO_CHAMBER;
    }

    @Override
    public void getPositions(BlockPos placedPosition, List<BlockPos> positions)
    {
        this.getPositions(this.getLevel(), placedPosition, positions);
    }

    @Override
    public void getPositions(LevelHeightAccessor height, BlockPos placedPosition, List<BlockPos> positions)
    {
        int buildHeight = height.getMaxY();

        for (int y = 1; y < 3; y++)
        {
            if (placedPosition.getY() + y > buildHeight)
            {
                return;
            }
            positions.add(new BlockPos(placedPosition.getX(), placedPosition.getY() + y, placedPosition.getZ()));
        }
    }

    @Override
    public void onDestroy(BlockEntity callingBlock)
    {
        final BlockPos thisBlock = getBlockPos();
        List<BlockPos> positions = new LinkedList<>();
        this.getPositions(thisBlock, positions);

        for (BlockPos pos : positions)
        {
            BlockState stateAt = this.getLevel().getBlockState(pos);

            if (stateAt.getBlock() == GCBlocks.fakeBlock && (EnumBlockMultiType) stateAt.getValue(BlockMulti.MULTI_TYPE) == EnumBlockMultiType.CRYO_CHAMBER)
            {
                this.getLevel().destroyBlock(pos, false);
            }
        }
        if (callingBlock != this)
        {
            BlockUtil.destroyIfStillPlaced(this, true);
        }
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);
        this.isOccupied = nbt.getBooleanOr("IsChamberOccupied", false);
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        nbt.putBoolean("IsChamberOccupied", this.isOccupied);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries)
    {
        return this.saveWithoutMetadata(registries);
    }
}
