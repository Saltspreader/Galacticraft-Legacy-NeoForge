/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.mixin;

import micdoodle8.mods.galacticraft.planets.GCPlanetDimensions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.WeatherData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
abstract class ServerLevelWeatherMixin
{
    @Inject(method = "getWeatherData", at = @At("HEAD"), cancellable = true)
    private void galacticraft$useVenusWeather(CallbackInfoReturnable<WeatherData> callback)
    {
        ServerLevel level = (ServerLevel) (Object) this;
        if (level.dimension().equals(GCPlanetDimensions.VENUS))
        {
            callback.setReturnValue(level.getDataStorage().computeIfAbsent(WeatherData.TYPE));
        }
    }
}
