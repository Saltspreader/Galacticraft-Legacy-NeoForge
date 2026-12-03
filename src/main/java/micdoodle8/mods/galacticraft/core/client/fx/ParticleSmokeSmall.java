/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.fx;

import micdoodle8.mods.galacticraft.api.vector.Vector3;
import net.minecraft.client.multiplayer.ClientLevel;

public class ParticleSmokeSmall extends AnimatedParticle
{
    public ParticleSmokeSmall(ClientLevel level, Vector3 position, Vector3 motion)
    {
        super(level, position.x, position.y, position.z, SMOKE_FRAMES);
        this.setSize(0.05F, 0.05F);
        this.xd = this.xd * 0.01D + motion.x;
        this.yd = this.yd * 0.01D + motion.y;
        this.zd = this.zd * 0.01D + motion.z;
        this.setAlpha(0.8F);
        float brightness = this.random.nextFloat() * 0.2F + 0.7F;
        this.setColor(brightness, brightness, brightness);
        this.quadSize *= 0.3F;
        this.lifetime = 110;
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
            this.xd *= 1.03D;
            this.zd *= 1.03D;
        }

        this.xd *= 0.99D;
        this.yd *= 0.99D;
        this.zd *= 0.99D;
    }
}
