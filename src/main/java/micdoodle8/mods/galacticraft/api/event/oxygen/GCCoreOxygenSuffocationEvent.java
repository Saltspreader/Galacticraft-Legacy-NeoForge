/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.event.oxygen;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.bus.CancellableEventBus;
import net.minecraftforge.eventbus.api.bus.EventBus;
import net.minecraftforge.eventbus.api.event.RecordEvent;
import net.minecraftforge.eventbus.api.event.characteristic.Cancellable;

/**
 * Entity Living suffocation events. <p> Be sure to make the proper checks
 * before cancelling oxygen events... world providers, armor equipped, etc.
 */
public sealed interface GCCoreOxygenSuffocationEvent extends LivingEvent
{
    default Level getLevel()
    {
        return this.getEntity().level();
    }

    /**
     * This event is posted just before the living entity suffocates <p> Set
     * the event as cancelled to stop the living entity from suffocating <p> IF
     * THE Pre EVENT IS CANCELLED, THE "WARNING: OXYGEN SETUP INVALID!" HUD
     * MESSAGE WILL NOT BE SHOWN
     */
    record Pre(LivingEntity getEntity) implements GCCoreOxygenSuffocationEvent, RecordEvent, Cancellable
    {
        public static final CancellableEventBus<Pre> BUS = CancellableEventBus.create(Pre.class);
    }

    /**
     * This event is called after the living entity takes damage from oxygen
     * suffocation <p> The event is not called if the pre event was canceled
     */
    record Post(LivingEntity getEntity) implements GCCoreOxygenSuffocationEvent, RecordEvent
    {
        public static final EventBus<Post> BUS = EventBus.create(Post.class);
    }
}
