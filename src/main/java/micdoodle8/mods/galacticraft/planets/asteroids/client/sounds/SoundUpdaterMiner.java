/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.client.sounds;

import micdoodle8.mods.galacticraft.core.client.sounds.GCSounds;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntityAstroMiner;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.util.RandomSource;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;

/**
 * This file is part of the Galacticraft project
 *
 * @author micdoodle8, radfast
 */
public class SoundUpdaterMiner extends AbstractTickableSoundInstance
{

    private final LocalPlayer thePlayer;
    private final EntityAstroMiner theRocket;
    private float targetVolume;
    private float targetPitch;

    public SoundUpdaterMiner(LocalPlayer entityPlayerSP, EntityAstroMiner par2Entity)
    {
        super(GCSounds.astroMiner, SoundSource.AMBIENT, RandomSource.create());
        this.theRocket = par2Entity;
        this.thePlayer = entityPlayerSP;
        this.volume = 0.00001F; // If it's zero it won't start playing
        this.targetVolume = 0.6F;
        this.targetPitch = 1.0F;
        this.pitch = 1.0F; // pitch
        this.looping = true;
        this.updateSoundLocation(par2Entity);
    }

    @Override
    public void tick()
    {
        if (!this.theRocket.isRemoved() && !this.thePlayer.isRemoved() && this.theRocket.level() == this.thePlayer.level())
        {
            if (this.theRocket.AIstate == EntityAstroMiner.AISTATE_ATBASE || this.theRocket.AIstate == EntityAstroMiner.AISTATE_DOCKING)
            {
                this.targetVolume = 0.6F;
                this.targetPitch = 0.1F;
            } else
            {
                this.targetVolume = 1.0F;
                this.targetPitch = 1.0F;
            }
            if (this.volume < this.targetVolume)
            {
                this.volume += 0.1F;
                if (this.volume > this.targetVolume)
                {
                    this.volume = this.targetVolume;
                }
            } else if (this.volume > this.targetVolume)
            {
                this.volume -= 0.1F;
                if (this.volume < this.targetVolume)
                {
                    this.volume = this.targetVolume;
                }
            }
            if (this.pitch < this.targetPitch)
            {
                this.pitch += 0.05F;
                if (this.pitch > this.targetPitch)
                {
                    this.pitch = this.targetPitch;
                }
            } else if (this.pitch > this.targetPitch)
            {
                this.pitch -= 0.05F;
                if (this.pitch < this.targetPitch)
                {
                    this.pitch = this.targetPitch;
                }
            }
            this.updateSoundLocation(this.theRocket);
        } else
        {
            this.stop();
        }
    }

    public void stopRocketSound()
    {
        this.stop();
    }

    public void updateSoundLocation(Entity e)
    {
        this.x = e.getX();
        this.y = e.getY();
        this.z = e.getZ();
    }
}
