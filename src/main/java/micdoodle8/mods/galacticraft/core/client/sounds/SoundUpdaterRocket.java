/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.sounds;

import micdoodle8.mods.galacticraft.api.prefab.entity.EntityAutoRocket;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase.EnumLaunchPhase;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.util.RandomSource;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;

/**
 * This file is part of the Galacticraft project
 *
 * @author micdoodle8
 */
public class SoundUpdaterRocket extends AbstractTickableSoundInstance
{

    private final LocalPlayer thePlayer;
    private final EntityAutoRocket theRocket;
    private boolean ignition = false;

    public SoundUpdaterRocket(LocalPlayer entityPlayerSP, EntityAutoRocket par2Entity)
    {
        super(GCSounds.shuttle, SoundSource.NEUTRAL, RandomSource.create());
        this.theRocket = par2Entity;
        this.thePlayer = entityPlayerSP;
        this.attenuation = SoundInstance.Attenuation.NONE;
        this.volume = 0.00001F; // If it's zero it won't start playing
        this.pitch = 0.0F; // pitch
        this.looping = true;
        this.updateSoundLocation(par2Entity);
    }

    @Override
    public void tick()
    {
        if (!this.theRocket.isRemoved() && !this.thePlayer.isRemoved() && this.theRocket.level() == this.thePlayer.level())
        {
            if (this.theRocket.launchPhase == EnumLaunchPhase.IGNITED.ordinal())
            {
                if (!ignition)
                {
                    this.pitch = 0.0F;
                    ignition = true;
                }
                if (this.theRocket.timeUntilLaunch < this.theRocket.getPreLaunchWait())
                {
                    if (this.pitch < 1.0F)
                    {
                        this.pitch += 0.0025F;
                    }

                    if (this.pitch > 1.0F)
                    {
                        this.pitch = 1.0F;
                    }
                }
            } else
            {
                this.pitch = 1.0F;
            }

            if (this.theRocket.launchPhase >= EnumLaunchPhase.IGNITED.ordinal())
            {
                if (this.theRocket.getY() > 1000)
                {
                    this.volume = 0F;
                    if (this.theRocket.launchPhase != EnumLaunchPhase.LANDING.ordinal())
                    {
                        this.stop();
                    }
                } else if (this.theRocket.getY() > Constants.OVERWORLD_SKYPROVIDER_STARTHEIGHT)
                {
                    this.volume = 1.0F - (float) ((this.theRocket.getY() - Constants.OVERWORLD_SKYPROVIDER_STARTHEIGHT) / (1000.0 - Constants.OVERWORLD_SKYPROVIDER_STARTHEIGHT));
                } else
                {
                    this.volume = 1.0F;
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
