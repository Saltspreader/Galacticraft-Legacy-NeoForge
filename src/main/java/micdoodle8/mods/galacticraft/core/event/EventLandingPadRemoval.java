/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.bus.EventBus;
import net.minecraftforge.eventbus.api.event.MutableEvent;

public final class EventLandingPadRemoval extends MutableEvent
{
    public static final EventBus<EventLandingPadRemoval> BUS = EventBus.create(EventLandingPadRemoval.class);

    public boolean allow = true;
    public final BlockPos pos;
    public final Level world;

    public EventLandingPadRemoval(Level world, BlockPos pos)
    {
        this.world = world;
        this.pos = pos;
    }
}
