/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.entities;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.Level;

public class EntitySmallAsteroid extends Entity
{

    private static final EntityDataAccessor<Float> SPIN_PITCH = SynchedEntityData.defineId(EntitySmallAsteroid.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> SPIN_YAW = SynchedEntityData.defineId(EntitySmallAsteroid.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> ASTEROID_TYPE = SynchedEntityData.defineId(EntitySmallAsteroid.class, EntityDataSerializers.INT);
    public float spinPitch;
    public float spinYaw;
    public int type;
    private boolean firstUpdate = true;

    public EntitySmallAsteroid(Level world)
    {
        this(GCEntityTypes.SMALL_ASTEROID.get(), world);
    }

    public EntitySmallAsteroid(EntityType<? extends EntitySmallAsteroid> type, Level level)
    {
        super(type, level);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount)
    {
        return false;
    }

    @Override
    public void baseTick()
    {
        if (!this.level().isClientSide() && !this.firstUpdate)
        {
            // Kill non-moving entities
            if (Math.abs(this.getX() - this.xo) + Math.abs(this.getZ() - this.zo) <= 0)
            {
                this.discard();
            }

            // Remove entities far outside the build range, or too old (to stop
            // accumulations)
            else if (this.getY() > 288D || this.getY() < -32D || this.tickCount > 3000)
            {
                this.discard();
            }
        }

        super.baseTick();

        if (!this.level().isClientSide())
        {
            this.setSpinPitch(this.spinPitch);
            this.setSpinYaw(this.spinYaw);
            this.setAsteroidType(this.type);
            this.setXRot(this.getXRot() + this.spinPitch);
            this.setYRot(this.getYRot() + this.spinYaw);
        } else
        {
            this.setXRot(this.getXRot() + this.getSpinPitch());
            this.setYRot(this.getYRot() + this.getSpinYaw());
        }

        double sqrdMotion = this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().y * this.getDeltaMovement().y + this.getDeltaMovement().z * this.getDeltaMovement().z;

        if (sqrdMotion < 0.05)
        {
            // If the motion is too low (for some odd reason), speed it back up
            // slowly.
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, this.getDeltaMovement().x * (1.001D)));
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, this.getDeltaMovement().y * (1.001D)));
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, this.getDeltaMovement().z * (1.001D)));
        }

        this.move(MoverType.SELF, this.getDeltaMovement());
        this.firstUpdate = false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
        builder.define(SPIN_PITCH, 0.0F);
        builder.define(SPIN_YAW, 0.0F);
        builder.define(ASTEROID_TYPE, 0);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput nbt)
    {
        this.spinPitch = nbt.getFloatOr("SpinPitch", 0F);
        this.spinYaw = nbt.getFloatOr("SpinYaw", 0F);
        this.type = nbt.getIntOr("AsteroidType", 0);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput nbt)
    {
        nbt.putFloat("SpinPitch", this.spinPitch);
        nbt.putFloat("SpinYaw", this.spinYaw);
        nbt.putInt("AsteroidType", this.type);
    }

    public float getSpinPitch()
    {
        return this.getEntityData().get(SPIN_PITCH);
    }

    public float getSpinYaw()
    {
        return this.getEntityData().get(SPIN_YAW);
    }

    public void setSpinPitch(float pitch)
    {
        this.getEntityData().set(SPIN_PITCH, pitch);
    }

    public void setSpinYaw(float yaw)
    {
        this.getEntityData().set(SPIN_YAW, yaw);
    }

    public int getAsteroidType()
    {
        return this.getEntityData().get(ASTEROID_TYPE);
    }

    public void setAsteroidType(int type)
    {
        this.getEntityData().set(ASTEROID_TYPE, type);
    }
}
