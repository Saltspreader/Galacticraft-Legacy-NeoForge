/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.fx;

import net.minecraft.client.multiplayer.ClientLevel;

public class ParticleSparks extends AnimatedParticle
{
    public ParticleSparks(ClientLevel level, double x, double y, double z, double velocityX, double velocityZ)
    {
        super(level, x, y, z, SPARK_FRAMES);
        this.xd = this.xd * 0.1D + velocityX;
        this.yd = this.yd * 0.1D + 0.06D;
        this.zd = this.zd * 0.1D + velocityZ;
        this.setColor(1.0F, 1.0F, this.random.nextFloat() / 6.0F);
        this.quadSize *= 0.45F;
        this.lifetime = 50;
        this.hasPhysics = true;
    }

    @Override
    public void tick()
    {
        if (!this.startTick())
        {
            return;
        }

        this.move(this.xd, this.yd, this.zd);
        if (this.y == this.yo)
        {
            this.xd *= 1.1D;
            this.zd *= 1.1D;
        }

        this.yd -= 0.01D;
        this.move(this.xd, this.yd, this.zd);
        this.xd *= 0.91D;
        this.yd *= 0.91D;
        this.zd *= 0.91D;
    }
}
