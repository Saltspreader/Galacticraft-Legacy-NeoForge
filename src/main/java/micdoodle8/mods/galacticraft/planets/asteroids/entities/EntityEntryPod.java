/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.entities;

import net.minecraft.network.chat.Component;
import java.util.Map;
import micdoodle8.mods.galacticraft.api.entity.ICameraZoomEntity;
import micdoodle8.mods.galacticraft.api.entity.IIgnoreShift;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.GCBlocks;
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

public class EntityEntryPod extends EntityLanderBase implements IScaleableFuelLevel, ICameraZoomEntity, IIgnoreShift
{

    public EntityEntryPod(EntityType<? extends EntityEntryPod> type, Level level)
    {
        super(type, level);
    }

    public EntityEntryPod(ServerPlayer player)
    {
        this(GCEntityTypes.ENTRY_POD.get(), player.level());
        this.loadPlayerCargo(player);
    }

    @Override
    public double getInitialMotionY()
    {
        return -0.5F;
    }

    @Override
    public double getMountedYOffset()
    {
        return this.getBbHeight() - 2.0D;
    }

    @Override
    public float getRotateOffset()
    {
        // Signal no rotate
        return -20.0F;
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
        }
    }

    @Override
    public void onGroundHit()
    {
        BlockPos pos = this.blockPosition().above(2);
        this.level().setBlock(pos, GCBlocks.brightAir.defaultBlockState(), 2);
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
}
