/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.event.oxygen;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.bus.api.ICancellableEvent;

/**
 * Entity Living suffocation events. <p> Be sure to make the proper checks
 * before cancelling oxygen events... world providers, armor equipped, etc.
 */
public abstract sealed class GCCoreOxygenSuffocationEvent extends LivingEvent
{
    private GCCoreOxygenSuffocationEvent(LivingEntity entity)
    {
        super(entity);
    }

    public Level getLevel()
    {
        return this.getEntity().level();
    }

    /**
     * This event is posted just before the living entity suffocates <p> Set
     * the event as cancelled to stop the living entity from suffocating <p> IF
     * THE Pre EVENT IS CANCELLED, THE "WARNING: OXYGEN SETUP INVALID!" HUD
     * MESSAGE WILL NOT BE SHOWN
     */
    public static final class Pre extends GCCoreOxygenSuffocationEvent implements ICancellableEvent
    {
        public Pre(LivingEntity entity)
        {
            super(entity);
        }
    }

    /**
     * This event is called after the living entity takes damage from oxygen
     * suffocation <p> The event is not called if the pre event was canceled
     */
    public static final class Post extends GCCoreOxygenSuffocationEvent
    {
        public Post(LivingEntity entity)
        {
            super(entity);
        }
    }
}
