/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.world.entity.Entity;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;


import micdoodle8.mods.galacticraft.api.entity.ICameraZoomEntity;
import micdoodle8.mods.galacticraft.api.entity.IIgnoreShift;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class EntityLander extends EntityLanderBase implements IIgnoreShift, ICameraZoomEntity
{

    private double lastMotionY;
    private int pendingControls;

    public EntityLander(EntityType<? extends EntityLander> type, Level world)
    {
        super(type, world);
    }

    public EntityLander(ServerPlayer player)
    {
        this(GCEntityTypes.LANDER.get(), player.level());
        this.loadPlayerCargo(player);
    }

    @Override
    public double getMountedYOffset()
    {
        return 2.25;
    }

    @Override
    public float getRotateOffset()
    {
        return +0.0F;
    }

    @Override
    public void tick()
    {
        super.tick();

        this.lastMotionY = this.getDeltaMovement().y;
        if (this.level() instanceof ServerLevel level && this.isAlive() && !this.onGround()
            && this.shouldSpawnParticles() && this.tickCount % 5 == 0)
        {
            for (var entry : this.getParticleMap().entrySet())
            {
                Vector3 position = entry.getKey();
                Vector3 motion = entry.getValue();
                Vec3 origin = new Vec3(position.x, position.y, position.z);
                Vec3 direction = new Vec3(motion.x, motion.y, motion.z).normalize();
                ExhaustHeat.igniteAlong(level, this, origin, origin.add(direction.scale(5.0D)));
            }
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput nbt)
    {
        super.readAdditionalSaveData(nbt);

        this.lastMotionY = this.getDeltaMovement().y;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput nbt)
    {
        super.addAdditionalSaveData(nbt);
    }

    @Override
    protected Component getTypeName()
    {
        return Component.translatable("container.lander.name");
    }

    @Override
    public boolean pressKey(int key)
    {
        if (this.level().isClientSide() || this.onGround() || key < 0 || key > 5)
        {
            return false;
        }
        this.pendingControls |= 1 << key;
        return true;
    }

    private void applyControl(int key)
    {
        float angle = 45;
        switch (key)
        {
            case 0 -> this.setXRot(Mth.clamp(this.getXRot() - 1.0F, -angle, angle));
            case 1 -> this.setXRot(Mth.clamp(this.getXRot() + 1.0F, -angle, angle));
            case 2 -> this.setYRot(this.getYRot() - 1.0F);
            case 3 -> this.setYRot(this.getYRot() + 1.0F);
            case 4 -> this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y,
                Math.min(this.getDeltaMovement().y + 0.03F, this.getY() < 90 ? -0.15 : -1.0)));
            case 5 -> this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y,
                Math.min(this.getDeltaMovement().y - 0.022F, -1.0)));
        }
    }

    @Override
    public boolean shouldSpawnParticles()
    {
        return this.ticks > 40 && this.getXRot() != 0.0000001F;
    }

    @Override
    public Map<Vector3, Vector3> getParticleMap()
    {
        double sinPitch = Math.sin(this.getXRot() / Constants.RADIANS_TO_DEGREES_D);
        final double x1 = 4 * Math.cos(this.getYRot() / Constants.RADIANS_TO_DEGREES_D) * sinPitch;
        final double z1 = 4 * Math.sin(this.getYRot() / Constants.RADIANS_TO_DEGREES_D) * sinPitch;
        final double y1 = -4 * Math.abs(Math.cos(this.getXRot() / Constants.RADIANS_TO_DEGREES_D));

        new Vector3(this);

        final Map<Vector3, Vector3> particleMap = new HashMap<Vector3, Vector3>();
        particleMap.put(new Vector3(this.getX(), this.getY() + 1D + this.getDeltaMovement().y / 2, this.getZ()), new Vector3(x1, y1 + this.getDeltaMovement().y / 2, z1));
        return particleMap;
    }

    @Override
    protected String getParticleId()
    {
        return "landerFlame";
    }

    @Override
    public void tickInAir()
    {
        int controls = this.pendingControls;
        this.pendingControls = 0;
        for (int key = 0; controls != 0; key++, controls >>>= 1)
        {
            if ((controls & 1) != 0)
            {
                this.applyControl(key);
            }
        }
        if (!this.onGround())
        {
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, this.getDeltaMovement().y - (0.008D)));
        }

        double motY = -1 * Math.sin(this.getXRot() / Constants.RADIANS_TO_DEGREES_D);
        double motX = Math.cos(this.getYRot() / Constants.RADIANS_TO_DEGREES_D) * motY;
        double motZ = Math.sin(this.getYRot() / Constants.RADIANS_TO_DEGREES_D) * motY;
        this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, motX / 2.0F));
        this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, motZ / 2.0F));
    }

    @Override
    public void tickOnGround()
    {
        // Signal switch off flames
        this.setXRot(0.0000001F);
    }

    @Override
    public void onGroundHit()
    {
        if (!this.level().isClientSide())
        {
            if (Math.abs(this.lastMotionY) > 2.0D)
            {
                for (Entity entity : this.getPassengers())
                {
                    entity.stopRiding();
                    if (entity instanceof ServerPlayer)
                    {
                        GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_RESET_THIRD_PERSON, GCCoreUtil.getDimensionID(this.level()), new Object[]
                        {}), (ServerPlayer) entity);
                    }
                    entity.setDeltaMovement(entity.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, 0));
                    entity.setDeltaMovement(entity.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, 0));
                    entity.setDeltaMovement(entity.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, 0));
                    entity.setPos(entity.getX(), this.getY() + this.getMountedYOffset(), entity.getZ());
                }
                this.level().explode(this, this.getX(), this.getY(), this.getZ(), 12, Level.ExplosionInteraction.BLOCK);

                this.discard();
            }
        }
    }

    @Override
    public Vector3 getMotionVec()
    {
        if (this.onGround())
        {
            return new Vector3(0, 0, 0);
        }

        if (this.ticks >= 40 && this.ticks < 45)
        {
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, this.getInitialMotionY()));
        }

        return new Vector3(this.getDeltaMovement().x, this.ticks < 40 ? 0 : this.getDeltaMovement().y, this.getDeltaMovement().z);
    }

    @Override
    public float getCameraZoom()
    {
        return 15;
    }

    @Override
    public boolean defaultThirdPerson()
    {
        return true;
    }

    @Override
    public boolean shouldIgnoreShiftExit()
    {
        return !this.onGround();
    }

    @Override
    public double getInitialMotionY()
    {
        return -2.5D;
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

    @Override
    public boolean isPickable()
    {
        return !this.isRemoved();
    }
}
