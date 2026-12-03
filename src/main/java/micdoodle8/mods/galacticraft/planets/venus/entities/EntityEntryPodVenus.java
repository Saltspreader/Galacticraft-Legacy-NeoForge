/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.entities;

import net.minecraft.network.chat.Component;
import java.util.Map;
import micdoodle8.mods.galacticraft.api.entity.ICameraZoomEntity;
import micdoodle8.mods.galacticraft.api.entity.IIgnoreShift;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.entities.EntityLanderBase;
import micdoodle8.mods.galacticraft.core.entities.IScaleableFuelLevel;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import net.minecraft.world.level.levelgen.Heightmap;

public class EntityEntryPodVenus extends EntityLanderBase implements IScaleableFuelLevel, ICameraZoomEntity, IIgnoreShift
{

    private Integer groundPosY = null;

    public EntityEntryPodVenus(EntityType<? extends EntityEntryPodVenus> type, Level level)
    {
        super(type, level);
    }

    public EntityEntryPodVenus(ServerPlayer player)
    {
        this(GCEntityTypes.ENTRY_POD_VENUS.get(), player.level());
        this.loadPlayerCargo(player);
    }

    @Override
    public double getInitialMotionY()
    {
        return -2.5F;
    }

    @Override
    public double getMountedYOffset()
    {
        return this.getBbHeight() - 2.0D;
    }

    @Override
    public float getRotateOffset()
    {
        // flag no rotate
        return -20F;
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
    public void tickOnGround()
    {

    }

    @Override
    public void tickInAir()
    {
        if (!this.onGround())
        {
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, this.getDeltaMovement().y - (0.002D)));

            if (this.getDeltaMovement().y < -0.7F)
            {
                this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, this.getDeltaMovement().y * (0.994F)));
            }

            if (this.getY() <= 242.0F)
            {
                if (groundPosY == null)
                {
                    this.groundPosY = this.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.blockPosition()).getY();
                }

                if (this.getY() - this.groundPosY > 5.0F)
                {
                    this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, this.getDeltaMovement().y * (0.995F)));
                } else
                    this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, this.getDeltaMovement().y * (0.9995F)));
            }
        }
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
            return new Vector3(0, 0, 0);
        }

        if (this.ticks >= 40 && this.ticks < 45)
        {
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, this.getInitialMotionY()));
        }

        if (!this.shouldMove())
        {
            return new Vector3(0, 0, 0);
        }

        return new Vector3(this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z);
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
    public boolean pressKey(int key)
    {
        return false;
    }

    @Override
    protected Component getTypeName()
    {
        return Component.translatable("container.entry_pod.name");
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

    @Override
    public boolean shouldIgnoreShiftExit()
    {
        return !this.onGround();
    }

    public Integer getGroundPosY()
    {
        if (this.groundPosY == null && this.getY() <= 242.0F && this.level().hasChunkAt(this.blockPosition()))
        {
            this.groundPosY = this.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.blockPosition()).getY();
        }
        return this.groundPosY;
    }
}
