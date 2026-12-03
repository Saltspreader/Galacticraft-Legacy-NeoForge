/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.client.fx;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

public final class VenusParticles
{
    private VenusParticles()
    {
    }

    public static void vapor(double x, double y, double z, double dx, double dy, double dz)
    {
        Minecraft client = Minecraft.getInstance();
        if (client.level != null && client.getCameraEntity() != null)
        {
            client.particleEngine.add(new ParticleAcidVapor(client.level, x, y, z, dx, dy, dz, 2.5F));
        }
    }

    public static void exhaust(double x, double y, double z, double dx, double dy, double dz)
    {
        Minecraft client = Minecraft.getInstance();
        Entity camera = client.getCameraEntity();
        if (client.level != null && camera != null && camera.distanceToSqr(x, y, z) < 64 * 64)
        {
            client.particleEngine.add(new ParticleAcidExhaust(client.level, x, y, z, dx, dy, dz, 0.5F));
        }
    }
}
