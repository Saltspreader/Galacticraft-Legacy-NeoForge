/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.client.fx;

import net.minecraft.client.multiplayer.ClientLevel;

public class ParticleAcidVapor extends AcidSmokeParticle
{
    public ParticleAcidVapor(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, float size)
    {
        super(level, x, y, z, dx, dy, dz, size, 1.0F);
    }

    @Override
    public float getQuadSize(float partialTick)
    {
        float growth = (this.age + partialTick) / 11.0F;
        return this.quadSize * Math.max(growth * growth, 0.1F);
    }

    @Override
    public void tick()
    {
        if (!this.startTick())
        {
            return;
        }

        this.setAlpha(this.alpha * 0.994F);
        this.yd += 0.004D;
        this.move(this.xd, this.yd, this.zd);
        this.xd *= 1.001D;
        this.yd *= 0.99D;
        this.zd *= 1.001D;
        this.applyGroundDrag();
    }
}
