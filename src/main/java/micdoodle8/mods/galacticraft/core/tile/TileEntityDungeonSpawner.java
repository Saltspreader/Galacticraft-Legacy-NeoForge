/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import net.minecraft.util.ExtraCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import java.util.List;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Util;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;

import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedCreeper;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedSkeleton;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedSpider;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedZombie;
import micdoodle8.mods.galacticraft.core.entities.IBoss;

public class TileEntityDungeonSpawner<E extends Mob & IBoss> extends BlockEntity
{
    private static final long RESPAWN_DELAY_MILLIS = 900_000L;
    private final EntityType<E> bossType;
    private E boss;
    private boolean isBossDefeated;
    private boolean lastPlayerInRange;
    private Vector3 roomCoords;
    private Vector3 roomSize;
    private long lastKillTime;
    private BlockPos chestPos;
    private AABB rangeBounds;
    private AABB rangeBoundsPlus3;
    private AABB rangeBoundsPlus11;

    public TileEntityDungeonSpawner(BlockEntityType<?> type, BlockPos pos, BlockState state, EntityType<E> bossType)
    {
        super(type, pos, state);
        this.bossType = bossType;
    }

    public void tick(ServerLevel level)
    {
        if (this.roomCoords == null)
        {
            return;
        }

        if (this.isBossDefeated && Util.getMillis() - this.lastKillTime >= RESPAWN_DELAY_MILLIS)
        {
            this.lastKillTime = 0;
            this.isBossDefeated = false;
            this.setChanged();
        }

        if (this.boss != null && this.boss.isRemoved())
        {
            this.boss = null;
        }
        if (this.boss == null && !this.isBossDefeated)
        {
            for (E existing : level.getEntities(this.bossType, new AABB(this.worldPosition).inflate(15), entity -> !entity.isRemoved()))
            {
                this.trackBoss(existing);
                break;
            }
        }

        AABB room = this.getRangeBounds();
        if (this.rangeBoundsPlus3 == null)
        {
            this.rangeBoundsPlus3 = room.inflate(3);
        }
        List<Class<? extends Mob>> disabled = this.getDisabledCreatures();
        for (Monster mob : level.getEntitiesOfClass(Monster.class, this.rangeBoundsPlus3))
        {
            if (disabled.contains(mob.getClass()))
            {
                mob.discard();
            }
        }

        boolean playerInRange = !level.getEntitiesOfClass(Player.class, room).isEmpty();
        if (playerInRange && !this.lastPlayerInRange && this.boss == null && !this.isBossDefeated)
        {
            E entity = this.bossType.create(level, EntitySpawnReason.SPAWNER);
            if (entity != null)
            {
                BlockPos spawn = this.worldPosition.above();
                entity.setPos(spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5);
                ForgeEventFactory.onFinalizeSpawn(entity, level, level.getCurrentDifficultyAt(spawn), EntitySpawnReason.SPAWNER, null);
                if (!entity.isSpawnCancelled() && level.addFreshEntity(entity))
                {
                    this.trackBoss(entity);
                    this.playSpawnSound(entity);
                }
            }
        }
        this.lastPlayerInRange = playerInRange;
    }

    private void trackBoss(E entity)
    {
        this.boss = entity;
        entity.onBossSpawned(this);
    }

    public void onBossDiscarded(IBoss entity)
    {
        if (this.boss == entity)
        {
            this.boss = null;
        }
    }

    public void onBossDefeated()
    {
        this.isBossDefeated = true;
        this.boss = null;
        this.lastKillTime = Util.getMillis();
        this.setChanged();
    }

    public void playSpawnSound(Entity entity)
    {

    }

    public List<Class<? extends Mob>> getDisabledCreatures()
    {
        return List.of(EntityEvolvedSkeleton.class, EntityEvolvedCreeper.class, EntityEvolvedZombie.class, EntityEvolvedSpider.class);
    }

    public void setRoom(Vector3 coords, Vector3 size)
    {
        this.roomCoords = coords;
        this.roomSize = size;
        this.rangeBounds = null;
        this.rangeBoundsPlus3 = null;
        this.rangeBoundsPlus11 = null;
        this.setChanged();
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);

        this.lastPlayerInRange = false;
        this.chestPos = null;
        this.isBossDefeated = nbt.getBooleanOr("defeated", false);
        if (nbt.read("roomCoordsX", ExtraCodecs.NBT).isPresent())
        {
            this.roomCoords = new Vector3(nbt.getDoubleOr("roomCoordsX", 0), nbt.getDoubleOr("roomCoordsY", 0),
                    nbt.getDoubleOr("roomCoordsZ", 0));
            this.roomSize = new Vector3(nbt.getDoubleOr("roomSizeX", 0), nbt.getDoubleOr("roomSizeY", 0),
                    nbt.getDoubleOr("roomSizeZ", 0));
        }
        this.rangeBounds = null;
        this.rangeBoundsPlus3 = null;
        this.rangeBoundsPlus11 = null;

        long savedOffset = nbt.getLongOr("lastKillTimeNew", 0L);
        this.lastKillTime = nbt.getLongOr("lastKillTime", Util.getMillis() + savedOffset);

        if (nbt.read("chestPosNull", ExtraCodecs.NBT).isPresent() && !nbt.getBooleanOr("chestPosNull", false))
        {
            this.chestPos = new BlockPos(nbt.getIntOr("chestX", 0), nbt.getIntOr("chestY", 0), nbt.getIntOr("chestZ", 0));
        }
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);

        nbt.putBoolean("defeated", this.isBossDefeated);

        if (this.roomCoords != null)
        {
            nbt.putDouble("roomCoordsX", this.roomCoords.x);
            nbt.putDouble("roomCoordsY", this.roomCoords.y);
            nbt.putDouble("roomCoordsZ", this.roomCoords.z);
            nbt.putDouble("roomSizeX", this.roomSize.x);
            nbt.putDouble("roomSizeY", this.roomSize.y);
            nbt.putDouble("roomSizeZ", this.roomSize.z);
        }

        nbt.putLong("lastKillTimeNew", this.isBossDefeated ? this.lastKillTime - Util.getMillis() : 0L);

        nbt.putBoolean("chestPosNull", this.chestPos == null);
        if (this.chestPos != null)
        {
            nbt.putInt("chestX", this.chestPos.getX());
            nbt.putInt("chestY", this.chestPos.getY());
            nbt.putInt("chestZ", this.chestPos.getZ());
        }
    }

    public BlockPos getChestPos()
    {
        return chestPos;
    }

    public void setChestPos(BlockPos chestPos)
    {
        this.chestPos = chestPos;
        this.setChanged();
    }

    public AABB getRangeBounds()
    {
        if (this.rangeBounds == null)
            this.rangeBounds = new AABB(this.roomCoords.intX(), this.roomCoords.intY(), this.roomCoords.intZ(), this.roomCoords.intX() + this.roomSize.intX(),
                this.roomCoords.intY() + this.roomSize.intY(), this.roomCoords.intZ() + this.roomSize.intZ());

        return this.rangeBounds;
    }

    public AABB getRangeBoundsPlus11()
    {
        if (this.rangeBoundsPlus11 == null)
            this.rangeBoundsPlus11 = this.getRangeBounds().inflate(11, 11, 11);

        return this.rangeBoundsPlus11;
    }
}
