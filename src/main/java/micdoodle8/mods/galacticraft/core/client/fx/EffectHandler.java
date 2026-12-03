/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.fx;

import micdoodle8.mods.galacticraft.api.vector.Vector3;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;

public class EffectHandler
{

    public static void spawnParticle(String particleID, Vector3 position, Vector3 motion, Object... otherInfo)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc.level != null && mc.getCameraEntity() != null && mc.particleEngine != null)
        {
            double dX = mc.getCameraEntity().getX() - position.x;
            double dY = mc.getCameraEntity().getY() - position.y;
            double dZ = mc.getCameraEntity().getZ() - position.z;
            Particle particle = null;
            double viewDistance = 64.0D;

            if (particleID.equals("whiteSmokeIdle"))
            {
                particle = new ParticleLaunchSmoke(mc.level, position, motion, 1.0F, false);
            } else if (particleID.equals("whiteSmokeLaunched"))
            {
                particle = new ParticleLaunchSmoke(mc.level, position, motion, 1.0F, true);
            } else if (particleID.equals("whiteSmokeLargeIdle"))
            {
                particle = new ParticleLaunchSmoke(mc.level, position, motion, 2.5F, false);
            } else if (particleID.equals("whiteSmokeLargeLaunched"))
            {
                particle = new ParticleLaunchSmoke(mc.level, position, motion, 2.5F, true);
            } else if (particleID.equals("launchFlameIdle"))
            {
                particle = new ParticleLaunchFlame(mc.level, position, motion, false);
            } else if (particleID.equals("launchFlameLaunched"))
            {
                particle = new ParticleLaunchFlame(mc.level, position, motion, true);
            } else if (particleID.equals("whiteSmokeTiny"))
            {
                particle = new ParticleSmokeSmall(mc.level, position, motion);
            } else if (particleID.equals("landerFlame"))
            {
                particle = new ParticleLanderFlame(mc.level, position.x, position.y, position.z, motion.x, motion.y, motion.z);
            } else if (particleID.equals("oilDrip"))
            {
                particle = new ParticleOilDrip(mc.level, position.x, position.y, position.z);
            }

            if (dX * dX + dY * dY + dZ * dZ < viewDistance * viewDistance)
            {
                if (particleID.equals("oxygen"))
                {
                    particle = new ParticleOxygen(mc.level, position, motion, (Vector3) otherInfo[0]);
                }
            }

            if (particle != null)
            {
                mc.particleEngine.add(particle);
            }
        }
    }
}
