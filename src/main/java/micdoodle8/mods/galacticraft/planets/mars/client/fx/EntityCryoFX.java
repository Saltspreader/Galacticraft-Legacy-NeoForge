/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.client.fx;

import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.client.fx.AnimatedParticle;
import net.minecraft.client.multiplayer.ClientLevel;

public class EntityCryoFX extends AnimatedParticle
{
    public EntityCryoFX(ClientLevel level, Vector3 position, Vector3 motion)
    {
        super(level, position.x, position.y, position.z, SMOKE_FRAMES);
        this.xd = motion.x;
        this.yd = this.yd * 0.1D + motion.y;
        this.zd = motion.z;
        float brightness = 1.0F - this.random.nextFloat() * 0.3F;
        this.setColor(brightness * 0.8F, brightness * 0.8F, brightness);
        this.quadSize *= 0.625F;
        int unscaledLifetime = (int) (8.0D / (this.random.nextDouble() * 0.8D + 0.3D));
        this.lifetime = (int) (unscaledLifetime * 2.5F);
        this.hasPhysics = false;
    }

    @Override
    public void tick()
    {
        if (!this.startTick())
        {
            return;
        }

        this.move(this.xd, this.yd, this.zd);
        this.xd *= 0.96D;
        this.yd *= 0.96D;
        this.zd *= 0.96D;
        var player = this.level.getNearestPlayer(this.x, this.y, this.z, 2.0D, false);
        if (player != null)
        {
            double playerFeet = player.getBoundingBox().minY;
            if (this.y > playerFeet)
            {
                this.yd += (player.getDeltaMovement().y - this.yd) * 0.2D;
                this.setPos(this.x, this.y + (playerFeet - this.y) * 0.2D, this.z);
            }
        }
    }
}
