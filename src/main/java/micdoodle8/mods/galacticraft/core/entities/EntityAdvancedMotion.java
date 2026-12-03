/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities;

import micdoodle8.mods.galacticraft.core.util.EntityDrops;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.syncher.SynchedEntityData;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;

import micdoodle8.mods.galacticraft.core.network.GalacticraftChannelHandler.TargetPoint;

import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.network.PacketEntityUpdate;
import micdoodle8.mods.galacticraft.core.network.PacketEntityUpdate.IEntityFullSync;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

import io.netty.buffer.ByteBuf;

public abstract class EntityAdvancedMotion extends InventoryEntity implements IControllableEntity, IEntityFullSync
{

    protected long ticks = 0;

    public float currentDamage;
    public int timeSinceHit;
    public int rockDirection;

    public double advancedPositionX;
    public double advancedPositionY;
    public double advancedPositionZ;
    public double advancedYaw;
    public double advancedPitch;
    public int posRotIncrements;

    protected boolean lastOnGround;

    protected EntityAdvancedMotion(EntityType<?> type, Level world)
    {
        super(type, world);
        this.blocksBuilding = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
    }

    @Override
    protected MovementEmission getMovementEmission()
    {
        return MovementEmission.NONE;
    }

    @Override
    public boolean isPushable()
    {
        return false;
    }

    public double getMountedYOffset()
    {
        return this.getBbHeight() - 1.0D;
    }

    @Override
    public boolean isPickable()
    {
        return !this.isRemoved();
    }

    @Override
    public Vec3 getPassengerRidingPosition(Entity passenger)
    {
        final double offsetx = Math.cos(this.getYRot() / Constants.RADIANS_TO_DEGREES_D + 114.8) * -0.5D;
        final double offsetz = Math.sin(this.getYRot() / Constants.RADIANS_TO_DEGREES_D + 114.8) * -0.5D;
        return this.position().add(offsetx, this.getMountedYOffset(), offsetz);
    }

    @Override
    public void setPositionRotationAndMotion(double x, double y, double z, float yaw, float pitch, double motX, double motY, double motZ, boolean onGround)
    {
        if (this.level().isClientSide())
        {
            this.advancedPositionX = x;
            this.advancedPositionY = y;
            this.advancedPositionZ = z;
            this.advancedYaw = yaw;
            this.advancedPitch = pitch;
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, motX));
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, motY));
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, motZ));
            this.posRotIncrements = 5;
        } else
        {
            this.setPos(x, y, z);
            this.setRot(yaw, pitch);
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, motX));
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, motY));
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, motZ));
            if (onGround || this.forceGroundUpdate())
            {
                this.setOnGround(onGround);
            }
        }
    }

    protected boolean forceGroundUpdate()
    {
        return true;
    }

    @Override
    public void animateHurt(float yaw)
    {
        this.rockDirection = -this.rockDirection;
        this.timeSinceHit = 10;
        this.currentDamage *= 5;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource var1, float var2)
    {
        if (this.isRemoved() || var1.is(DamageTypes.CACTUS) || !this.allowDamageSource(var1))
        {
            return true;
        } else
        {
            Entity e = var1.getEntity();
            if (this.isInvulnerableToBase(var1) || this.getY() > 300 || (e instanceof LivingEntity && !(e instanceof Player)))
            {
                return false;
            } else
            {
                this.rockDirection = -this.rockDirection;
                this.timeSinceHit = 10;
                this.currentDamage = this.currentDamage + var2 * 10;
                this.syncVelocity = true;

                if (e instanceof Player && ((Player) e).isCreative())
                {
                    this.currentDamage = 100;
                }

                if (this.currentDamage > 70)
                {
                    if (!this.getPassengers().isEmpty())
                    {
                        this.ejectPassengers();

                        return false;
                    }

                    if (!this.level().isClientSide())
                    {
                        this.dropItems();

                        this.discard();
                    }
                }

                return true;
            }
        }
    }

    public abstract List<ItemStack> getItemsDropped();

    public abstract boolean shouldMove();

    public abstract boolean shouldSpawnParticles();

    /**
     * @return map of the particle vectors. Map key is the position and map
     *         value is the motion of the particles. Each entry will be spawned
     *         as a separate particle
     */
    public abstract Map<Vector3, Vector3> getParticleMap();

    protected String getParticleId()
    {
        return null;
    }

    public abstract void tickInAir();

    public abstract void tickOnGround();

    public abstract void onGroundHit();

    public abstract Vector3 getMotionVec();

    /**
     * Can be called in the superclass init method before the subclass fields
     * have been initialised! Therefore include null checks!!!
     */
    public abstract ArrayList<Object> getNetworkedData();

    /**
     * @return ticks between packets being sent to client
     */
    public abstract int getPacketTickSpacing();

    /**
     * @return players within this distance will recieve packets from this
     *         entity
     */
    public abstract double getPacketSendDistance();

    public abstract void readNetworkedData(ByteBuf buffer);

    public abstract boolean allowDamageSource(DamageSource damageSource);

    public void dropItems()
    {
        if (this.getItemsDropped() == null)
        {
            return;
        }

        for (final ItemStack item : this.getItemsDropped())
        {
            if (item != null && !item.isEmpty())
            {
                EntityDrops.spawn(this, item, 0);
            }
        }
    }

    @Override
    public void onInterpolationStart(InterpolationHandler interpolation)
    {
        var player = GalacticraftCore.proxy.getLocalPlayer();
        if (!this.usesServerMovement() && player != null && this.hasPassenger(player))
        {
            interpolation.cancel();
        }
    }

    @Override
    public void move(MoverType type, Vec3 movement)
    {
        if (this.shouldMove())
        {
            super.move(type, movement);
        }
    }

    protected boolean usesServerMovement()
    {
        return false;
    }

    public abstract boolean canSetPositionClient();

    public abstract boolean shouldSendAdvancedMotionPacket();

    @Override
    public void tick()
    {
        this.ticks++;

        super.tick();

        if (this.usesServerMovement() && this.level().isClientSide())
        {
            this.getInterpolation().interpolate();
        }

        if (this.canSetPositionClient() && this.level().isClientSide() && (this.getPassengers().isEmpty() || !this.getPassengers().contains(GalacticraftCore.proxy.getLocalPlayer())))
        {
            double x;
            double y;
            double var12;
            double z;
            if (this.posRotIncrements > 0)
            {
                x = this.getX() + (this.advancedPositionX - this.getX()) / this.posRotIncrements;
                y = this.getY() + (this.advancedPositionY - this.getY()) / this.posRotIncrements;
                z = this.getZ() + (this.advancedPositionZ - this.getZ()) / this.posRotIncrements;
                var12 = Mth.wrapDegrees(this.advancedYaw - this.getYRot());
                this.setYRot((float) (this.getYRot() + var12 / this.posRotIncrements));
                this.setXRot((float) (this.getXRot() + (this.advancedPitch - this.getXRot()) / this.posRotIncrements));
                --this.posRotIncrements;
                this.setPos(x, y, z);
                this.setRot(this.getYRot(), this.getXRot());
            } else
            {
//                x = this.posX + this.motionX;
//                y = this.posY + this.motionY;
//                z = this.posZ + this.motionZ;
//                this.setPos(x, y, z);
            }
        }

        if (this.timeSinceHit > 0)
        {
            this.timeSinceHit--;
        }

        if (this.currentDamage > 0)
        {
            this.currentDamage--;
        }

        if (this.shouldSpawnParticles() && this.level().isClientSide())
        {
            this.spawnParticles(this.getParticleMap());
        }

        if (!this.usesServerMovement() || !this.level().isClientSide())
        {
            if (this.onGround())
            {
                this.tickOnGround();
            } else
            {
                this.tickInAir();
            }

            if (this.usesServerMovement() || this.level().isClientSide())
            {
                Vector3 mot = this.getMotionVec();
                this.setDeltaMovement(mot.x, mot.y, mot.z);
            }
            this.move(MoverType.SELF, this.getDeltaMovement());

            if (this.onGround() && !this.lastOnGround)
            {
                this.onGroundHit();
            }
        }

        if (shouldSendAdvancedMotionPacket())
        {
            if (this.level().isClientSide())
            {
                GalacticraftCore.packetPipeline.sendToServer(new PacketEntityUpdate(this));
            }

            if (!this.level().isClientSide() && this.ticks % 5 == 0)
            {
                GalacticraftCore.packetPipeline.sendToAllAround(new PacketEntityUpdate(this), new TargetPoint(GCCoreUtil.getDimensionID(this.level()), this.getX(), this.getY(), this.getZ(), 50.0D));
            }
        }

        if (!this.usesServerMovement())
        {
            this.xo = this.getX();
            this.yo = this.getY();
            this.zo = this.getZ();
        }
        this.lastOnGround = this.onGround();
    }

    @Override
    public void getNetworkedData(ArrayList<Object> sendData)
    {
        sendData.addAll(this.getNetworkedData());
    }

    @Override
    public void decodePacketdata(ByteBuf buffer)
    {
        this.readNetworkedData(buffer);
    }

    public void spawnParticles(Map<Vector3, Vector3> points)
    {
        String particleId = this.getParticleId();
        if (particleId != null)
        {
            points.forEach((position, motion) -> GalacticraftCore.proxy.spawnParticle(particleId, position, motion, new Object[0]));
        }
    }
}
