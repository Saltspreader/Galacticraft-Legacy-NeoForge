/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.render.entities;

import net.minecraft.client.player.AbstractClientPlayer;
import net.neoforged.bus.api.Event;

public final class RotatePlayerEvent extends Event
{

    private final AbstractClientPlayer player;
    public Boolean shouldRotate;
    public boolean vanillaOverride;

    public RotatePlayerEvent(AbstractClientPlayer player)
    {
        this.player = player;
    }

    public AbstractClientPlayer getEntity()
    {
        return this.player;
    }
}
