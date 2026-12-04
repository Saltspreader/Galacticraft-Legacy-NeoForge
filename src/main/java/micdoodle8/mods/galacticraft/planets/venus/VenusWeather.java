/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus;

import net.neoforged.neoforge.common.NeoForge;

import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.Map;
import java.util.WeakHashMap;
import micdoodle8.mods.galacticraft.planets.GCPlanetDimensions;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.gamerules.GameRules;

final class VenusWeather
{
    private static final Map<ServerLevel, Storm> STORMS = new WeakHashMap<>();

    private VenusWeather()
    {
    }

    static void register()
    {
        NeoForge.EVENT_BUS.addListener(LevelTickEvent.Post.class, event -> {
            if (event.getLevel() instanceof ServerLevel level && level.dimension().equals(GCPlanetDimensions.VENUS)
                && level.tickRateManager().runsNormally())
            {
                STORMS.computeIfAbsent(level, Storm::new).tick(level);
            }
        });
    }

    static float approach(float intensity, float target)
    {
        return intensity + Mth.clamp(target - intensity, -0.004F, 0.004F);
    }

    private static final class Storm
    {
        private int intensityTime;
        private float target;
        private float intensity;

        Storm(ServerLevel level)
        {
            this.intensity = level.getWeatherData().isRaining() ? 0.25F : 0F;
        }

        void tick(ServerLevel level)
        {
            var weather = level.getWeatherData();
            var random = level.getRandom();
            boolean wet = weather.isRaining();
            if (level.getGameRules().get(GameRules.ADVANCE_WEATHER) && weather.getClearWeatherTime() == 0
                && (weather.getRainTime() == 0 || weather.getRainTime() > (wet ? 4599 : 2999)))
            {
                weather.setRainTime(1000 + random.nextInt(wet ? 3600 : 2000));
            }
            if (--this.intensityTime <= 0)
            {
                this.target = 0.25F + random.nextFloat() * 0.35F;
                this.intensityTime = 100 + random.nextInt(200);
            }

            float previous = this.intensity;
            this.intensity = approach(previous, wet ? this.target : 0F);
            if (level.getRainLevel(1F) != this.intensity)
            {
                level.setRainLevel(this.intensity);
                level.oRainLevel = previous;
                level.getServer().getPlayerList().broadcastAll(
                    new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, this.intensity), level.dimension());
            }
        }
    }
}
