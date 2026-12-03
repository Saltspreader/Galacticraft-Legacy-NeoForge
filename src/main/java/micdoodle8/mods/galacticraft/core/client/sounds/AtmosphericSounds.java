/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.sounds;

import net.neoforged.neoforge.common.NeoForge;

import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.OxygenUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

public final class AtmosphericSounds
{
    public static void register()
    {
        NeoForge.EVENT_BUS.addListener(PlaySoundEvent.class, AtmosphericSounds::onSoundPlayed);
    }

    private static void onSoundPlayed(PlaySoundEvent event)
    {
        var player = Minecraft.getInstance().player;
        SoundInstance original = event.getSound();
        if (player == null || original == null || original instanceof TickableSoundInstance || original.isRelative()
            || original.getSource() == SoundSource.MUSIC || original.getAttenuation() == SoundInstance.Attenuation.NONE
            || player.level().dimension().equals(Level.OVERWORLD))
        {
            return;
        }

        Level level = player.level();
        var body = WorldUtil.getReachableCelestialBodiesForDimensionID(GCCoreUtil.getDimensionID(level));
        if (body == null)
        {
            return;
        }

        var gear = ClientProxyCore.playerItemData.get(PlayerUtil.getName(player));
        if (gear != null && gear.getFrequencyModule() != -1)
        {
            return;
        }

        float density = body.atmosphere.relativeDensity();
        float multiplier = density <= 0.0F ? 0.05F : Mth.clamp(density, 0.01F, 5.0F);
        if (multiplier == 1.0F)
        {
            return;
        }

        double x = original.getX();
        double y = original.getY();
        double z = original.getZ();
        AABB source = new AABB(x - 0.0015, y - 0.0015, z - 0.0015, x + 0.0015, y + 0.0015, z + 0.0015);
        if (OxygenUtil.isAABBInBreathableAirBlock(player) && OxygenUtil.isAABBInBreathableAirBlock(level, source))
        {
            return;
        }

        // Forge fires this event before the sound engine resolves the sound file.
        event.setSound(new SimpleSoundInstance(original.getIdentifier(), original.getSource(), 1.0F,
                1.0F, RandomSource.create(), original.isLooping(), original.getDelay(), original.getAttenuation(),
                x, y, z, false)
        {
            @Override
            public WeighedSoundEvents getOrResolve(SoundManager manager)
            {
                this.soundEvent = original.getOrResolve(manager);
                this.sound = original.getSound();
                return this.soundEvent;
            }

            @Override
            public float getVolume()
            {
                return original.getVolume() * multiplier;
            }

            @Override
            public float getPitch()
            {
                return original.getPitch();
            }

            @Override
            public boolean canStartSilent()
            {
                return original.canStartSilent();
            }

            @Override
            public boolean canPlaySound()
            {
                return original.canPlaySound();
            }
        });
    }
}
