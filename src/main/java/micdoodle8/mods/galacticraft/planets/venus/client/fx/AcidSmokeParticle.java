/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.client.fx;

import micdoodle8.mods.galacticraft.core.client.fx.AnimatedParticle;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.LightCoordsUtil;

abstract class AcidSmokeParticle extends AnimatedParticle
{
    protected AcidSmokeParticle(ClientLevel level, double x, double y, double z,
        double dx, double dy, double dz, float size, float lifetimeMultiplier)
    {
        super(level, x, y, z, SMOKE_FRAMES);
        this.xd = (this.xd + dx) * 0.1D;
        this.yd = this.yd * 0.1D + dy;
        this.zd = (this.zd + dz) * 0.1D;

        float yellow = 0.8F + this.random.nextFloat() * 0.1F;
        this.setColor(yellow, yellow, this.random.nextFloat() * 0.1F);
        this.quadSize *= size;
        int unscaledLifetime = (int) (8.0D / (this.random.nextDouble() * 0.8D + 0.2D));
        this.lifetime = Math.max(1, (int) (unscaledLifetime * size * lifetimeMultiplier));
        this.hasPhysics = true;
    }

    @Override
    protected int getLightCoords(float partialTick)
    {
        return LightCoordsUtil.FULL_BRIGHT;
    }

    protected final void applyGroundDrag()
    {
        if (this.onGround)
        {
            this.xd *= 0.7D;
            this.zd *= 0.7D;
        }
    }
}
