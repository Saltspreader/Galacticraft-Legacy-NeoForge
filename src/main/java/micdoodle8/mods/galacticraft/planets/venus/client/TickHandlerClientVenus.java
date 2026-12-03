/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.client;

import net.neoforged.neoforge.common.NeoForge;

import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import micdoodle8.mods.galacticraft.planets.venus.client.fx.ParticleAcidVapor;


import micdoodle8.mods.galacticraft.planets.venus.ConfigManagerVenus;
import micdoodle8.mods.galacticraft.planets.GCPlanetDimensions;

import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.phys.Vec3;

public class TickHandlerClientVenus
{

    private static final Map<BlockPos, Integer> lightning = new ConcurrentHashMap<>();
    private int rainSoundCounter;

    public static void submitLightning(SubmitNodeCollector collector, Vec3 camera)
    {
        var level = Minecraft.getInstance().level;
        if (level == null || !level.dimension().equals(GCPlanetDimensions.VENUS) || ConfigManagerVenus.disableAmbientLightning)
        {
            return;
        }

        lightning.forEach((pos, remaining) ->
        {
            long seed = remaining / 10L + pos.getX() + pos.getZ();
            FakeLightningBoltRenderer.submit(collector, seed, pos.getX() - camera.x,
                pos.getY() - camera.y, pos.getZ() - camera.z);
        });
    }

    public void register()
    {
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> this.tick());
    }

    private void tick()
    {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || !player.level().dimension().equals(GCPlanetDimensions.VENUS))
        {
            lightning.clear();
            this.rainSoundCounter = 0;
            return;
        }

        float rain = player.level().getRainLevel(1F);
        this.rainEffects(minecraft, player, rain);
        if (ConfigManagerVenus.disableAmbientLightning)
        {
            lightning.clear();
            return;
        }
        lightning.replaceAll((pos, remaining) -> remaining - 1);
        lightning.values().removeIf(remaining -> remaining <= 0);
        var level = player.level();
        var random = player.getRandom();
        if (random.nextInt(300 + (int) (800F * rain)) == 0)
        {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double x = player.getX() + 180.0 * Math.cos(angle);
            double z = player.getZ() + 180.0 * Math.sin(angle);
            level.playSound(player, x, 70.0, z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER,
                500F + random.nextFloat() * 500F, 1F + random.nextFloat() * 0.2F);
            lightning.put(BlockPos.containing(x, 70.0, z), 20);
        }
    }

    private void rainEffects(Minecraft minecraft, LocalPlayer player, float strength)
    {
        if (strength <= 0F || minecraft.level == null)
        {
            this.rainSoundCounter = 0;
            return;
        }

        var level = minecraft.level;
        var random = level.getRandom();
        ParticleStatus particleStatus = minecraft.options.particles().get();
        int attempts = (int) (100F * strength * strength);
        if (particleStatus == ParticleStatus.DECREASED)
        {
            attempts /= 2;
        }
        if (particleStatus == ParticleStatus.MINIMAL)
        {
            attempts = 1;
        }

        BlockPos camera = player.blockPosition();
        BlockPos audible = null;
        int found = 0;
        for (int i = 0; i < attempts; i++)
        {
            BlockPos column = camera.offset(random.nextInt(10) - random.nextInt(10), 0,
                random.nextInt(10) - random.nextInt(10));
            if (!level.hasChunkAt(column))
            {
                continue;
            }
            BlockPos surface = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column).below();
            if (Math.abs(surface.getY() - camera.getY()) > 10)
            {
                continue;
            }
            var state = level.getBlockState(surface);
            if (state.isAir() || state.is(Blocks.MAGMA_BLOCK) || state.getFluidState().is(FluidTags.LAVA))
            {
                continue;
            }
            if (random.nextInt(++found) == 0)
            {
                audible = surface;
            }
            if (particleStatus != ParticleStatus.MINIMAL)
            {
                minecraft.particleEngine.add(new ParticleAcidVapor(level, surface.getX() + random.nextDouble(),
                    surface.getY() + 1.05D, surface.getZ() + random.nextDouble(), 0D, 0D, 0D, 0.95F));
            }
        }

        if (audible != null && random.nextInt(Math.max(80 - (int) (strength * 88F), 1)) < this.rainSoundCounter++)
        {
            this.rainSoundCounter = 0;
            boolean sheltered = audible.getY() >= camera.getY()
                && level.getHeight(Heightmap.Types.MOTION_BLOCKING, camera) > camera.getY();
            float pitch = sheltered ? 0.6F + random.nextFloat() * 0.2F
                : 0.8F + (random.nextFloat() + random.nextFloat()) * 0.06F;
            level.playLocalSound(audible.getX() + 0.5D, audible.getY(), audible.getZ() + 0.5D,
                SoundEvents.LAVA_EXTINGUISH, SoundSource.WEATHER, sheltered ? 0.025F : 0.04F, pitch, false);
        }
    }
}
