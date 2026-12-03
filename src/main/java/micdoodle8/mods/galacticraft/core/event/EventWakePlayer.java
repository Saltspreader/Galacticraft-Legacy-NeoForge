/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

public final class EventWakePlayer extends Event implements ICancellableEvent
{


    private final Player player;
    public final BlockPos pos;
    public final boolean immediately;
    public final boolean updateWorld;
    public final boolean setSpawn;
    public final boolean bypassed;

    public EventWakePlayer(Player player, BlockPos pos, boolean immediately, boolean updateWorld, boolean setSpawn, boolean bypassed)
    {
        this.player = player;
        this.pos = pos;
        this.immediately = immediately;
        this.updateWorld = updateWorld;
        this.setSpawn = setSpawn;
        this.bypassed = bypassed;
    }

    public Player getEntity()
    {
        return this.player;
    }
}
