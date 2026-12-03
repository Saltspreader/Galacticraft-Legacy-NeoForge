/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.fx;

import micdoodle8.mods.galacticraft.api.vector.Vector3;
import net.minecraft.client.multiplayer.ClientLevel;

public class ParticleLaunchSmoke extends EntityFXLaunchParticle
{
    public ParticleLaunchSmoke(ClientLevel level, Vector3 position, Vector3 motion, float size, boolean launched)
    {
        super(level, position.x, position.y, position.z);
        this.setSize(0.2F, 0.2F);
        this.setParticleSpeed(this.xd * 0.1D + motion.x, this.yd * 0.1D + motion.y, this.zd * 0.1D + motion.z);
        float brightness = 0.6F + this.random.nextFloat() * 0.3F;
        this.setColor(brightness, brightness, brightness);
        this.quadSize *= 2.25F * size;
        if (launched)
        {
            this.lifetime = (int) (this.lifetime * size) + 10;
        }
        else
        {
            this.xd += this.random.nextDouble() / 2.0D - 0.25D;
            this.yd += this.random.nextDouble() / 20.0D;
            this.zd += this.random.nextDouble() / 2.0D - 0.25D;
            this.lifetime += 30;
        }
        this.hasPhysics = true;
    }

    @Override
    public void tick()
    {
        if (this.startTick())
        {
            this.move(this.xd, this.yd, this.zd);
        }
    }
}
