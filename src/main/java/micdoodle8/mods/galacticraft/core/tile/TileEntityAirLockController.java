/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraftforge.fml.LogicalSide;
import java.util.List;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;


import micdoodle8.mods.miccore.Annotations.NetworkedField;

import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.client.sounds.GCSounds;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;

public class TileEntityAirLockController extends TileEntityAirLock
{

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state)
    {
        this.unsealAirLock();
        super.preRemoveSideEffects(pos, state);
    }


    @NetworkedField(targetSide = LogicalSide.CLIENT) public boolean redstoneActivation;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public boolean playerDistanceActivation = true;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public int playerDistanceSelection;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public boolean playerNameMatches;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public String playerToOpenFor = "";
    @NetworkedField(targetSide = LogicalSide.CLIENT) public boolean invertSelection;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public boolean horizontalModeEnabled;
    public boolean lastHorizontalModeEnabled;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public String ownerName = "";

    @NetworkedField(targetSide = LogicalSide.CLIENT) public boolean active;
    public boolean lastActive;
    private int otherAirLocks;
    private int lastOtherAirLocks;
    private AirLockProtocol protocol;
    private AirLockProtocol lastProtocol;

    public TileEntityAirLockController(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.AIR_LOCK_CONTROLLER.get(), pos, state, "tile.air_lock_controller.name");
    }

    @Override
    public void update()
    {
        super.update();

        if (!this.getLevel().isClientSide())
        {
            this.active = false;

            if (this.redstoneActivation)
            {
                this.active = this.getLevel().getBestNeighborSignal(this.getBlockPos()) > 0;
            }

            if ((this.active || !this.redstoneActivation) && this.playerDistanceActivation)
            {
                double distance = 0D;

                switch (this.playerDistanceSelection)
                {
                    case 0:
                        distance = 1.0D;
                        break;
                    case 1:
                        distance = 2.0D;
                        break;
                    case 2:
                        distance = 5.0D;
                        break;
                    case 3:
                        distance = 10.0D;
                        break;
                }

                Vector3 minPos = new Vector3(this).translate(0.5D - distance);
                Vector3 maxPos = new Vector3(this).translate(0.5D + distance);
                AABB matchingRegion = new AABB(minPos.x, minPos.y, minPos.z, maxPos.x, maxPos.y, maxPos.z);
                List<Player> playersWithin = this.getLevel().getEntitiesOfClass(Player.class, matchingRegion);

                if (this.playerNameMatches)
                {
                    boolean foundPlayer = false;
                    for (Player p : playersWithin)
                    {
                        if (PlayerUtil.getName(p).equalsIgnoreCase(this.playerToOpenFor))
                        {
                            foundPlayer = true;
                            break;
                        }
                    }
                    this.active = foundPlayer;
                } else
                {
                    this.active = !playersWithin.isEmpty();
                }
            }

            if (!this.invertSelection)
            {
                this.active = !this.active;
            }

            if (this.protocol == null)
            {
                this.protocol = this.lastProtocol = new AirLockProtocol(this);
            }

            if (this.ticks % 5 == 0)
            {
                if (this.horizontalModeEnabled != this.lastHorizontalModeEnabled)
                {
                    this.unsealAirLock();
                } else if (this.active || this.lastActive)
                {
                    this.lastOtherAirLocks = this.otherAirLocks;
                    this.otherAirLocks = this.protocol.calculate(this.horizontalModeEnabled);

                    if (this.active)
                    {
                        if (this.otherAirLocks != this.lastOtherAirLocks || !this.lastActive)
                        {
                            this.unsealAirLock();
                            if (this.otherAirLocks >= 0)
                            {
                                this.sealAirLock();
                            }
                        }
                    } else
                    {
                        if (this.lastActive)
                        {
                            this.unsealAirLock();
                        }
                    }
                }

                if (this.active != this.lastActive)
                {
                    BlockState state = this.getLevel().getBlockState(this.getBlockPos());
                    this.getLevel().sendBlockUpdated(this.getBlockPos(), state, state, 3);
                }

                this.lastActive = this.active;
                this.lastProtocol = this.protocol;
                this.lastHorizontalModeEnabled = this.horizontalModeEnabled;
            }
        }
    }

    private void sealAirLock()
    {
        int x = (this.lastProtocol.maxX + this.lastProtocol.minX) / 2;
        int y = (this.lastProtocol.maxY + this.lastProtocol.minY) / 2;
        int z = (this.lastProtocol.maxZ + this.lastProtocol.minZ) / 2;

        if (this.getLevel().getBlockState(new BlockPos(x, y, z)).getBlock() != GCBlocks.airLockSeal)
        {
            this.getLevel().playSound(null, x, y, z, GCSounds.openAirLock, SoundSource.BLOCKS, 1.0F, 1.0F);
        }

        if (this.horizontalModeEnabled)
        {
            if (this.protocol.minY == this.protocol.maxY && this.protocol.minX != this.protocol.maxX && this.protocol.minZ != this.protocol.maxZ)
            {
                for (x = this.protocol.minX + 1; x <= this.protocol.maxX - 1; x++)
                {
                    for (z = this.protocol.minZ + 1; z <= this.protocol.maxZ - 1; z++)
                    {
                        BlockPos pos = new BlockPos(x, y, z);
                        if (this.getLevel().getBlockState(pos).isAir())
                        {
                            this.getLevel().setBlock(pos, GCBlocks.airLockSeal.defaultBlockState(), 3);
                        }
                    }
                }
            }
        } else
        {
            if (this.protocol.minX != this.protocol.maxX)
            {
                for (x = this.protocol.minX + 1; x <= this.protocol.maxX - 1; x++)
                {
                    for (y = this.protocol.minY + 1; y <= this.protocol.maxY - 1; y++)
                    {
                        BlockPos pos = new BlockPos(x, y, z);
                        if (this.getLevel().getBlockState(pos).isAir())
                        {
                            this.getLevel().setBlock(pos, GCBlocks.airLockSeal.defaultBlockState(), 3);
                        }
                    }
                }
            } else if (this.protocol.minZ != this.protocol.maxZ)
            {
                for (z = this.protocol.minZ + 1; z <= this.protocol.maxZ - 1; z++)
                {
                    for (y = this.protocol.minY + 1; y <= this.protocol.maxY - 1; y++)
                    {
                        BlockPos pos = new BlockPos(x, y, z);
                        if (this.getLevel().getBlockState(pos).isAir())
                        {
                            this.getLevel().setBlock(pos, GCBlocks.airLockSeal.defaultBlockState(), 3);
                        }
                    }
                }
            }
        }
    }

    public void unsealAirLock()
    {
        if (this.lastProtocol == null)
        {
            return;
        }

        int x = this.lastProtocol.minX + (this.lastProtocol.maxX - this.lastProtocol.minX) / 2;
        int y = this.lastProtocol.minY + (this.lastProtocol.maxY - this.lastProtocol.minY) / 2;
        int z = this.lastProtocol.minZ + (this.lastProtocol.maxZ - this.lastProtocol.minZ) / 2;

        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = this.getLevel().getBlockState(pos);

        if (!state.isAir())
        {
            this.getLevel().playSound(null, x, y, z, GCSounds.closeAirLock, SoundSource.BLOCKS, 1.0F, 1.0F);
        }

        boolean sealedSide = false;
        Block b;
        if (this.lastHorizontalModeEnabled)
        {
            if (this.protocol.minY == this.protocol.maxY && this.protocol.minX != this.protocol.maxX && this.protocol.minZ != this.protocol.maxZ)
            {
                // First test if there is sealed air to either side
                for (x = this.protocol.minX + 1; x <= this.protocol.maxX - 1; x++)
                {
                    for (z = this.protocol.minZ + 1; z <= this.protocol.maxZ - 1; z++)
                    {
                        pos = new BlockPos(x, y, z);
                        b = this.getLevel().getBlockState(pos.above()).getBlock();
                        if (b == GCBlocks.breatheableAir || b == GCBlocks.brightBreatheableAir)
                        {
                            if (this.getLevel().getBlockState(pos).getBlock() == GCBlocks.airLockSeal)
                            {
                                sealedSide = true;
                                break;
                            }
                            continue;
                        }
                        b = this.getLevel().getBlockState(pos.below()).getBlock();
                        if (b == GCBlocks.breatheableAir || b == GCBlocks.brightBreatheableAir)
                        {
                            if (this.getLevel().getBlockState(pos).getBlock() == GCBlocks.airLockSeal)
                            {
                                sealedSide = true;
                                break;
                            }
                        }
                    }
                    if (sealedSide)
                        break;
                }
                // Now replace the airlock blocks with either air, or sealed air
                for (x = this.protocol.minX + 1; x <= this.protocol.maxX - 1; x++)
                {
                    for (z = this.protocol.minZ + 1; z <= this.protocol.maxZ - 1; z++)
                    {
                        pos = new BlockPos(x, y, z);
                        if (this.getLevel().getBlockState(pos).getBlock() == GCBlocks.airLockSeal)
                        {
                            if (sealedSide)
                                this.getLevel().setBlock(pos, GCBlocks.breatheableAir.defaultBlockState(), 3);
                            else
                                this.getLevel().removeBlock(pos, false);
                        }
                    }
                }
            }
        } else
        {
            if (this.lastProtocol.minX != this.lastProtocol.maxX)
            {
                // First test if there is sealed air to either side
                for (x = this.lastProtocol.minX + 1; x <= this.lastProtocol.maxX - 1; x++)
                {
                    for (y = this.lastProtocol.minY + 1; y <= this.lastProtocol.maxY - 1; y++)
                    {
                        pos = new BlockPos(x, y, z);
                        b = this.getLevel().getBlockState(pos.north()).getBlock();
                        if (b == GCBlocks.breatheableAir || b == GCBlocks.brightBreatheableAir)
                        {
                            if (this.getLevel().getBlockState(pos).getBlock() == GCBlocks.airLockSeal)
                            {
                                sealedSide = true;
                                break;
                            }
                            continue;
                        }
                        b = this.getLevel().getBlockState(pos.south()).getBlock();
                        if (b == GCBlocks.breatheableAir || b == GCBlocks.brightBreatheableAir)
                        {
                            if (this.getLevel().getBlockState(pos).getBlock() == GCBlocks.airLockSeal)
                            {
                                sealedSide = true;
                                break;
                            }
                        }
                    }
                    if (sealedSide)
                        break;
                }
                // Now replace the airlock blocks with either air, or sealed air
                for (x = this.lastProtocol.minX + 1; x <= this.lastProtocol.maxX - 1; x++)
                {
                    for (y = this.lastProtocol.minY + 1; y <= this.lastProtocol.maxY - 1; y++)
                    {
                        pos = new BlockPos(x, y, z);
                        if (this.getLevel().getBlockState(pos).getBlock() == GCBlocks.airLockSeal)
                        {
                            if (sealedSide)
                                this.getLevel().setBlock(pos, GCBlocks.breatheableAir.defaultBlockState(), 3);
                            else
                                this.getLevel().removeBlock(pos, false);
                        }
                    }
                }
            } else if (this.lastProtocol.minZ != this.lastProtocol.maxZ)
            {
                // First test if there is sealed air to either side
                for (z = this.lastProtocol.minZ + 1; z <= this.lastProtocol.maxZ - 1; z++)
                {
                    for (y = this.lastProtocol.minY + 1; y <= this.lastProtocol.maxY - 1; y++)
                    {
                        pos = new BlockPos(x, y, z);
                        b = this.getLevel().getBlockState(pos.west()).getBlock();
                        if (b == GCBlocks.breatheableAir || b == GCBlocks.brightBreatheableAir)
                        {
                            if (this.getLevel().getBlockState(pos).getBlock() == GCBlocks.airLockSeal)
                            {
                                sealedSide = true;
                                break;
                            }
                            continue;
                        }
                        b = this.getLevel().getBlockState(pos.east()).getBlock();
                        if (b == GCBlocks.breatheableAir || b == GCBlocks.brightBreatheableAir)
                        {
                            if (this.getLevel().getBlockState(pos).getBlock() == GCBlocks.airLockSeal)
                            {
                                sealedSide = true;
                                break;
                            }
                        }
                    }
                    if (sealedSide)
                        break;
                }
                // Now replace the airlock blocks with either air, or sealed air
                for (z = this.lastProtocol.minZ + 1; z <= this.lastProtocol.maxZ - 1; z++)
                {
                    for (y = this.lastProtocol.minY + 1; y <= this.lastProtocol.maxY - 1; y++)
                    {
                        pos = new BlockPos(x, y, z);
                        if (this.getLevel().getBlockState(pos).getBlock() == GCBlocks.airLockSeal)
                        {
                            if (sealedSide)
                                this.getLevel().setBlock(pos, GCBlocks.breatheableAir.defaultBlockState(), 3);
                            else
                                this.getLevel().removeBlock(pos, false);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);
        this.ownerName = nbt.getStringOr("OwnerName", "");
        this.redstoneActivation = nbt.getBooleanOr("RedstoneActivation", false);
        this.playerDistanceActivation = nbt.getBooleanOr("PlayerDistanceActivation", false);
        this.playerDistanceSelection = nbt.getIntOr("PlayerDistanceSelection", 0);
        this.playerNameMatches = nbt.getBooleanOr("PlayerNameMatches", false);
        this.playerToOpenFor = nbt.getStringOr("PlayerToOpenFor", "");
        this.invertSelection = nbt.getBooleanOr("InvertSelection", false);
        this.active = nbt.getBooleanOr("active", false);
        this.lastActive = nbt.getBooleanOr("lastActive", false);
        this.horizontalModeEnabled = nbt.getBooleanOr("HorizontalModeEnabled", false);
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        nbt.putString("OwnerName", this.ownerName);
        nbt.putBoolean("RedstoneActivation", this.redstoneActivation);
        nbt.putBoolean("PlayerDistanceActivation", this.playerDistanceActivation);
        nbt.putInt("PlayerDistanceSelection", this.playerDistanceSelection);
        nbt.putBoolean("PlayerNameMatches", this.playerNameMatches);
        nbt.putString("PlayerToOpenFor", this.playerToOpenFor);
        nbt.putBoolean("InvertSelection", this.invertSelection);
        nbt.putBoolean("active", this.active);
        nbt.putBoolean("lastActive", this.lastActive);
        nbt.putBoolean("HorizontalModeEnabled", this.horizontalModeEnabled);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries)
    {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public double getPacketRange()
    {
        return 20.0D;
    }

    @Override
    public int getPacketCooldown()
    {
        return 3;
    }

    @Override
    public boolean isNetworkedTile()
    {
        return true;
    }
}
