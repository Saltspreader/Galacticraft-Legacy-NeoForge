/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.fx;

import micdoodle8.mods.galacticraft.api.vector.Vector3;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.LightCoordsUtil;

public class ParticleLaunchFlame extends AnimatedParticle
{
    private final boolean launched;

    public ParticleLaunchFlame(ClientLevel level, Vector3 position, Vector3 motion, boolean launched)
    {
        super(level, position.x, position.y, position.z, SMOKE_FRAMES);
        this.setParticleSpeed(motion.x, motion.y, motion.z);
        this.setColor(1.0F, 120F / 255F + this.random.nextFloat() / 3.0F, 55F / 255F);
        this.quadSize *= launched ? 4.0F : 0.1F;
        this.hasPhysics = true;
        this.launched = launched;
    }

    @Override
    public void tick()
    {
        if (!this.startTick())
        {
            this.spawnSmoke(1.0F);
            this.spawnSmoke(2.5F);
            if (!this.launched)
            {
                this.spawnSmoke(1.0F);
                this.spawnSmoke(2.5F);
            }
            return;
        }

        this.yd += 0.001D;
        this.move(this.xd, this.yd, this.zd);
        this.gCol = Math.min(1.0F, this.gCol + 0.01F);
        if (this.y == this.yo)
        {
            this.xd *= 1.1D;
            this.zd *= 1.1D;
        }
        this.xd *= 0.96D;
        this.yd *= 0.96D;
        this.zd *= 0.96D;
    }

    private void spawnSmoke(float size)
    {
        var position = new Vector3(this.x, this.y + this.random.nextDouble() * 2.0D, this.z);
        var velocity = new Vector3(this.xd, this.yd, this.zd);
        net.minecraft.client.Minecraft.getInstance().particleEngine.add(
            new ParticleLaunchSmoke(this.level, position, velocity, size, this.launched));
    }

    @Override
    protected int getLightCoords(float partialTick)
    {
        return LightCoordsUtil.FULL_BRIGHT;
    }
}
