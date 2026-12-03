/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities;

import micdoodle8.mods.galacticraft.core.util.DamageSourceGC;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;

import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.server.level.ServerLevel;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

import micdoodle8.mods.galacticraft.api.entity.ILaserTrackableFast;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;

public class EntityMeteor extends Entity implements ILaserTrackableFast
{

    private static final EntityDataAccessor<Integer> SIZE = SynchedEntityData.defineId(EntityMeteor.class, EntityDataSerializers.INT);
    public Mob shootingEntity;
    public int size;

    public EntityMeteor(EntityType<? extends EntityMeteor> type, Level world)
    {
        super(type, world);
        this.noPhysics = true;
    }

    public EntityMeteor(Level world, double x, double y, double z, double motX, double motY, double motZ, int size)
    {
        this(GCEntityTypes.METEOR.get(), world);
        this.snapTo(x, y, z, this.getYRot(), this.getXRot());
        this.setDeltaMovement(motX, motY, motZ);
        this.setSize(size);
    }

    @Override
    public void tick()
    {
        super.tick();
        this.setRot(this.getYRot() + 2F, this.getXRot() + 2F);
        this.setDeltaMovement(this.getDeltaMovement().add(0, -0.04D, 0));
        Vec3 currentPosition = this.position();
        Vec3 nextPosition = currentPosition.add(this.getDeltaMovement());
        BlockHitResult blockHit = this.level().clip(new ClipContext(currentPosition, nextPosition,
            ClipContext.Block.COLLIDER, ClipContext.Fluid.SOURCE_ONLY, this));
        HitResult collisionIntercept = blockHit.getType() == HitResult.Type.BLOCK ? blockHit : null;

        if (collisionIntercept != null)
        {
            nextPosition = blockHit.getLocation();
        }

        double nearestDistance = Double.POSITIVE_INFINITY;
        for (Entity nearby : this.level().getEntities(this, this.getBoundingBox().expandTowards(this.getDeltaMovement()).inflate(2)))
        {
            if (nearby.isPickable() && nearby != this.shootingEntity)
            {
                var intercept = nearby.getBoundingBox().inflate(0.01D).clip(currentPosition, nextPosition);
                if (intercept.isPresent())
                {
                    double distance = currentPosition.distanceToSqr(intercept.get());
                    if (distance < nearestDistance)
                    {
                        collisionIntercept = new EntityHitResult(nearby, intercept.get());
                        nearestDistance = distance;
                    }
                }
            }
        }

        if (collisionIntercept != null)
        {
            this.setPos(collisionIntercept.getLocation());
            this.onImpact(collisionIntercept);
            return;
        }

        this.move(MoverType.SELF, this.getDeltaMovement());
        if (this.level().isClientSide())
        {
            this.spawnParticles();
        }

        if (this.getY() <= -20 || this.getY() >= 400)
        {
            this.discard();
        }
    }

    protected void spawnParticles()
    {
        GalacticraftCore.proxy.spawnParticle("distanceSmoke", new Vector3(this.getX(), this.getY() + 1D + Math.random(), this.getZ()), new Vector3(0.0D, 0.0D, 0.0D), new Object[]
        {});
        GalacticraftCore.proxy.spawnParticle("distanceSmoke", new Vector3(this.getX() + Math.random() / 2, this.getY() + 1D + Math.random() / 2, this.getZ()), new Vector3(0.0D, 0.0D, 0.0D), new Object[]
        {});
        GalacticraftCore.proxy.spawnParticle("distanceSmoke", new Vector3(this.getX(), this.getY() + 1D + Math.random(), this.getZ() + Math.random()), new Vector3(0.0D, 0.0D, 0.0D), new Object[]
        {});
        GalacticraftCore.proxy.spawnParticle("distanceSmoke", new Vector3(this.getX() - Math.random() / 2, this.getY() + 1D + Math.random() / 2, this.getZ()), new Vector3(0.0D, 0.0D, 0.0D), new Object[]
        {});
        GalacticraftCore.proxy.spawnParticle("distanceSmoke", new Vector3(this.getX(), this.getY() + 1D + Math.random(), this.getZ() - Math.random()), new Vector3(0.0D, 0.0D, 0.0D), new Object[]
        {});
    }

    protected void onImpact(HitResult movingObjPos)
    {
        if (!this.level().isClientSide())
        {
            Level.ExplosionInteraction interaction = ConfigManagerCore.meteorBlockDamageEnabled
                    ? Level.ExplosionInteraction.BLOCK
                    : Level.ExplosionInteraction.NONE;
            this.level().explode(this, this.getX(), this.getY(), this.getZ(), this.getSize() / 3 + 2, interaction);

            if (movingObjPos != null)
            {
                Entity struckEntity = movingObjPos instanceof EntityHitResult entityHit ? entityHit.getEntity() : null;
                BlockPos pos = movingObjPos instanceof BlockHitResult blockHit
                        ? blockHit.getBlockPos()
                        : this.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, struckEntity == null ? this.blockPosition() : struckEntity.blockPosition());
                BlockPos above = pos.above();
                if (this.level().getBlockState(above).getBlock() instanceof AirBlock)
                {
                    this.level().setBlock(above, GCBlocks.FALLEN_METEOR.get().defaultBlockState(), 3);
                }

                if (struckEntity != null)
                {
                    struckEntity.hurtOrSimulate(EntityMeteor.causeMeteorDamage(this, this.shootingEntity), ConfigManagerCore.hardMode ? 12F : 6F);
                }
            }
        }

        this.discard();
    }

    public static DamageSource causeMeteorDamage(EntityMeteor par0EntityMeteor, Entity par1Entity)
    {
        return DamageSourceGC.source(par0EntityMeteor.level(), DamageSourceGC.METEOR, par0EntityMeteor, par1Entity);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
        builder.define(SIZE, 1);
    }

    public int getSize()
    {
        return this.getEntityData().get(SIZE);
    }

    public void setSize(int size)
    {
        this.size = size;
        this.getEntityData().set(SIZE, size);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount)
    {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput compound)
    {
        this.setSize(compound.getIntOr("MeteorSize", 1));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput compound)
    {
        compound.putInt("MeteorSize", this.getSize());
    }
}
