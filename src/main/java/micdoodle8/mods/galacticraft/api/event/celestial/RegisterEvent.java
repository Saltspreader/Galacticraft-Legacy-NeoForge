/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.event.celestial;

import micdoodle8.mods.galacticraft.api.galaxies.ICelestial;
import net.minecraftforge.eventbus.api.bus.EventBus;
import net.minecraftforge.eventbus.api.event.MutableEvent;
import net.minecraftforge.fml.ModContainer;

public final class RegisterEvent extends MutableEvent
{
    public static final EventBus<RegisterEvent> BUS = EventBus.create(RegisterEvent.class);

    public ICelestial celestialObject;

    public RegisterEvent(ICelestial celestialObject, ModContainer mod)
    {
        this.celestialObject = celestialObject;
        celestialObject.setOwnerId(mod.getModId());
    }
}
