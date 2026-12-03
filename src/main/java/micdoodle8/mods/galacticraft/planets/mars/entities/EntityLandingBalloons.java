/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.entities;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Map;
import micdoodle8.mods.galacticraft.api.entity.ICameraZoomEntity;
import micdoodle8.mods.galacticraft.api.entity.IIgnoreShift;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.entities.EntityLanderBase;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.mars.util.MarsUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;

public class EntityLandingBalloons extends EntityLanderBase implements IIgnoreShift, ICameraZoomEntity
{

    private int groundHitCount;
    private float rotationPitchSpeed;
    private float rotationYawSpeed;

    public EntityLandingBalloons(EntityType<? extends EntityLandingBalloons> type, Level level)
    {
        super(type, level);
        this.rotationPitchSpeed = this.getRandom().nextFloat();
        this.rotationYawSpeed = this.getRandom().nextFloat();
    }

    public EntityLandingBalloons(ServerPlayer player)
    {
        this(GCEntityTypes.LANDING_BALLOONS.get(), player.level());
        this.loadPlayerCargo(player);
    }

    @Override
    public double getMountedYOffset()
    {
        return super.getMountedYOffset() - 0.9;
    }

    @Override
    public float getRotateOffset()
    {
        // Signal no rotate
        return -20.0F;
    }

    @Override
    public void tick()
    {
        if (!this.getPassengers().isEmpty())
        {
            for (Entity entity : this.getPassengers())
            {
                entity.setOnGround(false);
            }
        }

        super.tick();

        if (!this.getPassengers().isEmpty())
        {
            for (Entity entity : this.getPassengers())
            {
                entity.setOnGround(false);
            }
        }

        if (!this.level().isClientSide() && !this.onGround())
        {
            this.setXRot(this.getXRot() + this.rotationPitchSpeed);
            this.setYRot(this.getYRot() + this.rotationYawSpeed);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput nbt)
    {
        super.readAdditionalSaveData(nbt);
        this.groundHitCount = nbt.getIntOr("GroundHitCount", 0);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput nbt)
    {
        super.addAdditionalSaveData(nbt);
        nbt.putInt("GroundHitCount", this.groundHitCount);
    }

    @Override
    protected Component getTypeName()
    {
        return Component.translatable("container.mars_lander.name");
    }

    @Override
    protected boolean canOpenCargo()
    {
        return this.groundHitCount >= 14;
    }

    @Override
    protected void openCargo(ServerPlayer player)
    {
        MarsUtil.openParachestInventory(player, this);
    }

    @Override
    public boolean pressKey(int key)
    {
        if (this.onGround())
        {
            return false;
        }

//        switch (key)
//        {
//            case 0: // Accelerate
//            {
//                this.rotationPitchSpeed -= 0.5F * TURN_FACTOR;
//                return true;
//            }
//            case 1: // Deccelerate
//            {
//                this.rotationPitchSpeed += 0.5F * TURN_FACTOR;
//                return true;
//            }
//            case 2: // Left
//                this.rotationYawSpeed -= 0.5F * TURN_FACTOR;
//                return true;
//            case 3: // Right
//                this.rotationYawSpeed += 0.5F * TURN_FACTOR;
//                return true;
//        }

        return false;
    }

    @Override
    public boolean shouldMove()
    {
        if (this.ticks < 40)
        {
            return false;
        }

        return ((!this.getPassengers().isEmpty() && this.groundHitCount < 14) || !this.onGround());
    }

    @Override
    public boolean shouldSpawnParticles()
    {
        return false;
    }

    @Override
    public Map<Vector3, Vector3> getParticleMap()
    {
        return null;
    }

    @Override
    public void tickInAir()
    {
        if (this.groundHitCount == 0)
        {
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, -this.getY() / 50.0D));
        } else if (this.groundHitCount < 14 || this.shouldMove())
        {
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, this.getDeltaMovement().y * (0.95D)));
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, this.getDeltaMovement().y - (0.08D)));
        } else
        {
            if (!this.shouldMove())
            {
                this.setDeltaMovement(0, 0, 0);
                this.rotationPitchSpeed = this.rotationYawSpeed = 0.0F;
            }
        }
    }

    @Override
    public void tickOnGround()
    {
    }

    @Override
    public void onGroundHit()
    {
    }

    @Override
    public Vector3 getMotionVec()
    {
        if (this.onGround())
        {
            if (this.groundHitCount < 14)
            {
                this.groundHitCount++;
                double mag = (1.0D / this.groundHitCount) * 4.0D;
                double mX = this.getRandom().nextDouble() - 0.5;
                double mY = 1.0D;
                double mZ = this.getRandom().nextDouble() - 0.5;
                mX *= mag / 3.0D;
                mY *= mag;
                mZ *= mag / 3.0D;
                return new Vector3(mX, mY, mZ);
            }
        }

        if (this.ticks >= 40 && this.ticks < 45)
        {
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, this.getInitialMotionY()));
        }

        if (!this.shouldMove())
        {
            return new Vector3(0, 0, 0);
        }

        return new Vector3(this.getDeltaMovement().x, this.ticks < 40 ? 0 : this.getDeltaMovement().y, this.getDeltaMovement().z);
    }

    @Override
    public ArrayList<Object> getNetworkedData()
    {
        ArrayList<Object> objList = new ArrayList<Object>();
        objList.addAll(super.getNetworkedData());
        if (!this.level().isClientSide())
        {
            objList.add(this.groundHitCount);
        }
        return objList;
    }

    @Override
    public int getPacketTickSpacing()
    {
        return 5;
    }

    @Override
    public double getPacketSendDistance()
    {
        return 50.0D;
    }

    @Override
    public void readNetworkedData(ByteBuf buffer)
    {
        try
        {
            super.readNetworkedData(buffer);

            if (buffer.readableBytes() > 0)
            {
                this.groundHitCount = buffer.readInt();
            }
        } catch (final Exception e)
        {
            e.printStackTrace();
        }
    }

    @Override
    public boolean allowDamageSource(DamageSource damageSource)
    {
        return this.groundHitCount > 0 && super.allowDamageSource(damageSource);
    }

    @Override
    public double getInitialMotionY()
    {
        return 0;
    }

    @Override
    public float getCameraZoom()
    {
        return 15.0F;
    }

    @Override
    public boolean defaultThirdPerson()
    {
        return true;
    }

    @Override
    public boolean shouldIgnoreShiftExit()
    {
        return this.groundHitCount < 14 || !this.onGround();
    }
}
