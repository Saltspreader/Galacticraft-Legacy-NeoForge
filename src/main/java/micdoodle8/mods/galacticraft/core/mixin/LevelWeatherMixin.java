/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.mixin;

import micdoodle8.mods.galacticraft.core.dimension.GCDimensions;
import micdoodle8.mods.galacticraft.core.dimension.GCOrbit;
import micdoodle8.mods.galacticraft.planets.GCPlanetDimensions;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
abstract class LevelWeatherMixin
{
    @Inject(method = "canHaveWeather", at = @At("HEAD"), cancellable = true)
    private void galacticraft$skipWeatherOnDryWorlds(CallbackInfoReturnable<Boolean> callback)
    {
        Level level = (Level) (Object) this;
        if (level.dimension().equals(GCDimensions.MOON) || level.dimension().equals(GCPlanetDimensions.MARS)
            || level.dimension().equals(GCPlanetDimensions.ASTEROIDS) || GCOrbit.isOrbit(level))
        {
            callback.setReturnValue(false);
        }
    }
}
