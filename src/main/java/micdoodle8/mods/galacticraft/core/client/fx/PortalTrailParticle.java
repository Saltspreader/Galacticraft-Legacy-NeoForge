/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.fx;

import micdoodle8.mods.galacticraft.api.vector.Vector3;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;

public abstract class PortalTrailParticle extends SingleQuadParticle
{
    private final double originX;
    private final double originY;
    private final double originZ;

    protected PortalTrailParticle(ClientLevel level, Vector3 position, Vector3 motion)
    {
        super(level, position.x, position.y, position.z, AnimatedParticle.sprite(AnimatedParticle.SMOKE_FRAMES.getFirst()));
        this.setSprite(AnimatedParticle.sprite(AnimatedParticle.SMOKE_FRAMES.get(this.random.nextInt(AnimatedParticle.SMOKE_FRAMES.size()))));
        this.originX = position.x;
        this.originY = position.y;
        this.originZ = position.z;
        this.setParticleSpeed(motion.x, motion.y, motion.z);
        this.lifetime = 40 + this.random.nextInt(10);
        this.hasPhysics = false;
    }

    @Override
    protected Layer getLayer()
    {
        return Layer.TRANSLUCENT;
    }

    @Override
    public float getQuadSize(float partialTick)
    {
        float remaining = 1.0F - Mth.clamp((this.age + partialTick) / this.lifetime, 0.0F, 1.0F);
        return this.quadSize * (1.0F - remaining * remaining);
    }

    @Override
    protected int getLightCoords(float partialTick)
    {
        int light = super.getLightCoords(partialTick);
        float progress = Math.min(1.0F, (float) this.age / this.lifetime);
        float squared = progress * progress;
        int sky = Math.min(15, LightCoordsUtil.sky(light) + (int) (squared * squared * 15.0F));
        return LightCoordsUtil.pack(LightCoordsUtil.block(light), sky);
    }

    @Override
    public void tick()
    {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age >= this.lifetime)
        {
            this.remove();
            return;
        }

        float progress = (float) this.age++ / this.lifetime;
        float travel = trailDistance(progress);
        this.setPos(this.originX + this.xd * travel, this.originY + this.yd * travel + (1.0F - progress),
            this.originZ + this.zd * travel);
    }

    static float trailDistance(float progress)
    {
        return 1.0F + progress - 2.0F * progress * progress;
    }
}
