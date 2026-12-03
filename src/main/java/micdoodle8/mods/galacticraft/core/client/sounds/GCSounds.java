/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.sounds;

import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class GCSounds
{
    private static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, Constants.ASSET_PREFIX);

    public static final SoundEvent bossDeath = sound("entity.bossdeath");
    public static final SoundEvent bossLaugh = sound("entity.bosslaugh");
    public static final SoundEvent bossOoh = sound("entity.ooh");
    public static final SoundEvent bossOuch = sound("entity.ouch");
    public static final SoundEvent slimeDeath = sound("entity.slime_death");
    public static final SoundEvent astroMiner = sound("entity.astrominer");
    public static final SoundEvent shuttle = sound("shuttle.shuttle");
    public static final SoundEvent parachute = sound("player.parachute");
    public static final SoundEvent openAirLock = sound("player.openairlock");
    public static final SoundEvent closeAirLock = sound("player.closeairlock");
    public static final SoundEvent singleDrip = sound("ambience.singledrip");
    public static final SoundEvent scaryScape = sound("ambience.scaryscape");
    public static final SoundEvent music = sound("galacticraft.music_space");
    public static final SoundEvent deconstructor = sound("block.deconstructor");
    public static final SoundEvent advanced_compressor = sound("player.unlockchest");
    public static final SoundEvent laserCharge = sound("laser.charge");
    public static final SoundEvent laserShoot = sound("laser.shoot");

    private static SoundEvent sound(String name)
    {
        SoundEvent sound = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, name));
        SOUNDS.register(name, () -> sound);
        return sound;
    }

    public static void register(FMLJavaModLoadingContext context)
    {
        SOUNDS.register(context.getModBusGroup());
    }
}
