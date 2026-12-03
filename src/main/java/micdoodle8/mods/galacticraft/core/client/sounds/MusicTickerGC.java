/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.sounds;

import net.neoforged.neoforge.common.NeoForge;

import net.neoforged.neoforge.client.event.ClientTickEvent;

import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

public final class MusicTickerGC
{
    private static final int MIN_DELAY = 12000;
    private static final int MAX_DELAY = 24000;

    private final RandomSource random = RandomSource.create();
    private SoundInstance current;
    private boolean inSpace;
    private int delay;

    public static void register()
    {
        MusicTickerGC music = new MusicTickerGC();
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> music.tick());
        NeoForge.EVENT_BUS.addListener(PlaySoundEvent.class, music::filterVanillaMusic);
    }

    private void filterVanillaMusic(PlaySoundEvent event)
    {
        SoundInstance sound = event.getSound();
        if (this.inSpace && sound != null && sound.getSource() == SoundSource.MUSIC
            && event.getOriginalSound() != this.current)
        {
            event.setSound(null);
        }
    }

    private void tick()
    {
        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;
        boolean space = false;
        if (level != null && !level.dimension().equals(Level.OVERWORLD))
        {
            int dimension = GCCoreUtil.getDimensionID(level);
            space = WorldUtil.getReachableCelestialBodiesForDimensionID(dimension) != null
                    || (WorldUtil.registeredSpaceStations != null && WorldUtil.registeredSpaceStations.containsKey(dimension));
        }

        if (space != this.inSpace)
        {
            this.inSpace = space;
            if (space)
            {
                minecraft.getMusicManager().stopPlaying();
                this.delay = this.random.nextInt(MIN_DELAY / 2 + 1);
            }
            else if (this.current != null)
            {
                minecraft.getSoundManager().stop(this.current);
                this.current = null;
            }
        }

        if (!this.inSpace || minecraft.isPaused())
        {
            return;
        }

        var sounds = minecraft.getSoundManager();
        if (this.current != null)
        {
            if (sounds.isActive(this.current))
            {
                return;
            }
            this.current = null;
            this.delay = MIN_DELAY + this.random.nextInt(MAX_DELAY - MIN_DELAY + 1);
        }

        if (this.delay-- <= 0 && minecraft.getMusicVolume() > 0.0F)
        {
            this.current = SimpleSoundInstance.forMusic(GCSounds.music);
            if (sounds.play(this.current) == SoundEngine.PlayResult.NOT_STARTED)
            {
                this.current = null;
                this.delay = 20;
            }
        }
    }
}
