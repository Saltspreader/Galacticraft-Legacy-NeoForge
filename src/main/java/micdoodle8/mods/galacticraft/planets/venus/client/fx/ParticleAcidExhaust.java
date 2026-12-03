/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.client.fx;

import net.minecraft.client.multiplayer.ClientLevel;

public class ParticleAcidExhaust extends AcidSmokeParticle
{
    public ParticleAcidExhaust(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, float size)
    {
        super(level, x, y, z, dx, dy, dz, size, 5.0F);
    }

    @Override
    public void tick()
    {
        if (!this.startTick())
        {
            return;
        }

        this.yd += 0.004D;
        this.move(this.xd, this.yd, this.zd);
        if (this.y == this.yo)
        {
            this.xd *= 1.1D;
            this.zd *= 1.1D;
        }
        this.xd *= 0.96D;
        this.yd *= 0.96D;
        this.zd *= 0.96D;
        this.applyGroundDrag();
    }
}
