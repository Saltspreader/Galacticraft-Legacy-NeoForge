/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.entities;

import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;

public class EntityWebShot extends Projectile
{
    public EntityWebShot(EntityType<? extends EntityWebShot> type, Level level)
    {
        super(type, level);
    }

    public EntityWebShot(Level level, LivingEntity shooter, LivingEntity target, float velocity, float inaccuracy)
    {
        this(GCEntityTypes.WEB_SHOT.get(), level);
        this.setOwner(shooter);

        double x = target.getX() - shooter.getX();
        double z = target.getZ() - shooter.getZ();
        double distance = Math.hypot(x, z);
        double y = shooter.getEyeY() - 0.1;
        if (distance > 1.0E-7)
        {
            this.setPos(shooter.getX() + x / distance, y, shooter.getZ() + z / distance);
        }
        else
        {
            this.setPos(shooter.getX(), y, shooter.getZ());
        }
        double aimY = target.getBoundingBox().minY + target.getBbHeight() / 3F - y;
        this.shoot(x, aimY + distance * 0.2, z, velocity, inaccuracy);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
    }

    @Override
    public void tick()
    {
        super.tick();
        if (!this.level().isClientSide() && this.tickCount > 1000)
        {
            this.discard();
            return;
        }

        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hit.getType() != HitResult.Type.MISS && !ForgeEventFactory.onProjectileImpact(this, hit))
        {
            this.hitTargetOrDeflectSelf(hit);
            if (this.isRemoved())
            {
                return;
            }
        }

        Vec3 movement = this.getDeltaMovement();
        ProjectileUtil.rotateTowardsMovement(this, 0.2F);
        if (this.isInWater())
        {
            for (int i = 0; i < 4; i++)
            {
                this.level().addParticle(ParticleTypes.BUBBLE, this.getX() - movement.x * 0.25,
                        this.getY() - movement.y * 0.25, this.getZ() - movement.z * 0.25,
                        movement.x, movement.y, movement.z);
            }
        }
        this.setPos(this.position().add(movement));
    }

    @Override
    protected boolean canHitEntity(Entity entity)
    {
        if (entity == this.getOwner() || !super.canHitEntity(entity))
        {
            return false;
        }
        if (entity instanceof Player player)
        {
            return !player.getAbilities().invulnerable
                    && (!(this.getOwner() instanceof Player owner) || owner.canHarmPlayer(player));
        }
        return true;
    }

    @Override
    protected void onHitEntity(EntityHitResult hit)
    {
        if (!this.level().isClientSide())
        {
            if (hit.getEntity() instanceof LivingEntity target)
            {
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 180, 2, true, true), this.getOwner());
                this.discard();
            }
            else
            {
                this.setDeltaMovement(this.getDeltaMovement().scale(-0.1));
                this.needsSync = true;
            }
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult hit)
    {
        super.onHitBlock(hit);
        if (!this.level().isClientSide())
        {
            this.discard();
        }
    }

    @Override
    protected MovementEmission getMovementEmission()
    {
        return MovementEmission.NONE;
    }

    @Override
    public boolean isAttackable()
    {
        return false;
    }
}
