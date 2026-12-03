/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;

public final class EventLandingPadRemoval extends Event
{

    public boolean allow = true;
    public final BlockPos pos;
    public final Level world;

    public EventLandingPadRemoval(Level world, BlockPos pos)
    {
        this.world = world;
        this.pos = pos;
    }
}
