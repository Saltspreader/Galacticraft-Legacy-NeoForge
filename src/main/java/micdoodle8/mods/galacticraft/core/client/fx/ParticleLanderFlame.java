/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.fx;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.LightCoordsUtil;

public class ParticleLanderFlame extends AnimatedParticle
{
    public ParticleLanderFlame(ClientLevel level, double x, double y, double z, double dx, double dy, double dz)
    {
        super(level, x, y, z, SMOKE_FRAMES);
        this.setParticleSpeed(this.xd * 0.1D + dx, dy, this.zd * 0.1D + dz);
        float brightness = 200F / 255F;
        this.setColor(brightness, brightness, Math.min(1.0F, brightness + this.random.nextFloat() / 3.0F));
        this.quadSize *= 8.0F;
        this.lifetime = 5;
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
        this.rCol -= 0.09F;
        this.gCol -= 0.09F;
        if (this.y == this.yo)
        {
            this.xd *= 1.1D;
            this.zd *= 1.1D;
        }
        this.quadSize *= 0.96F;
        this.xd *= 0.96D;
        this.yd *= 0.96D;
        this.zd *= 0.96D;
    }

    @Override
    protected int getLightCoords(float partialTick)
    {
        return LightCoordsUtil.FULL_BRIGHT;
    }
}
