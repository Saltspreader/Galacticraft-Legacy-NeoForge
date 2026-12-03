/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.render.entities;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.bus.EventBus;
import net.minecraftforge.eventbus.api.event.MutableEvent;

public final class RotatePlayerEvent extends MutableEvent implements PlayerEvent
{
    public static final EventBus<RotatePlayerEvent> BUS = EventBus.create(RotatePlayerEvent.class);

    private final AbstractClientPlayer player;
    public Boolean shouldRotate;
    public boolean vanillaOverride;

    public RotatePlayerEvent(AbstractClientPlayer player)
    {
        this.player = player;
    }

    @Override
    public AbstractClientPlayer getEntity()
    {
        return this.player;
    }
}
