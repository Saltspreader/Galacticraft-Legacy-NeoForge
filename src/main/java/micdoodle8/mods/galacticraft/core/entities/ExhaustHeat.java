/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class ExhaustHeat
{
    private static final double RADIUS = 1.0D;

    private ExhaustHeat()
    {
    }

    public static void igniteRocket(Entity rocket, double reach)
    {
        if (!(rocket.level() instanceof ServerLevel level) || rocket.isRemoved() || rocket.tickCount % 5 != 0)
        {
            return;
        }

        Vec3 origin = rocket.position().add(0, 1.0D, 0);
        Vec3 direction = rocketDirection(rocket.getXRot(), rocket.getYRot());
        igniteAlong(level, rocket, origin, origin.add(direction.scale(reach)));
    }

    static Vec3 rocketDirection(float pitchDegrees, float yawDegrees)
    {
        double pitch = Math.toRadians(pitchDegrees);
        double yaw = Math.toRadians(yawDegrees);
        return new Vec3(Math.cos(yaw) * Math.sin(pitch), -Math.cos(pitch), Math.sin(yaw) * Math.sin(pitch));
    }

    public static void igniteAlong(ServerLevel level, Entity vehicle, Vec3 origin, Vec3 end)
    {
        if (origin.distanceToSqr(end) < 1.0E-6D)
        {
            return;
        }

        AABB bounds = new AABB(origin, end).inflate(RADIUS);
        if (!level.hasChunksAt(BlockPos.containing(bounds.minX, bounds.minY, bounds.minZ),
            BlockPos.containing(bounds.maxX, bounds.maxY, bounds.maxZ)))
        {
            return;
        }

        var directHit = level.clip(new ClipContext(origin, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, vehicle));
        Vec3 visibleEnd = directHit.getLocation();
        if (origin.distanceToSqr(visibleEnd) < 1.0E-6D)
        {
            return;
        }

        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, bounds, entity ->
            entity.isAlive() && !entity.isOnFire() && !entity.fireImmune() && !vehicle.hasIndirectPassenger(entity)))
        {
            AABB hitBox = target.getBoundingBox();
            if (intersectsPlume(origin, visibleEnd, hitBox)
                && level.clip(new ClipContext(origin, hitBox.getCenter(), ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, vehicle)).getType() == HitResult.Type.MISS)
            {
                target.igniteForSeconds(3.0F);
            }
        }
    }

    static boolean intersectsPlume(Vec3 origin, Vec3 end, AABB target)
    {
        AABB expanded = target.inflate(RADIUS, RADIUS * 0.5D, RADIUS);
        return expanded.contains(origin) || expanded.clip(origin, end).isPresent();
    }
}
