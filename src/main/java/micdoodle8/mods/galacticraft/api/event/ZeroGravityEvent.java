/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.bus.CancellableEventBus;
import net.minecraftforge.eventbus.api.event.RecordEvent;
import net.minecraftforge.eventbus.api.event.characteristic.Cancellable;

/**
 * Entity Living zero gravity events. <p> Cancel the event to disable zero
 * gravity effects on this entity If Zero Gravity is disabled, the entity will
 * fall under dimension-set gravity (probably very low!)
 */
public sealed interface ZeroGravityEvent extends LivingEvent
{
    default Level getLevel()
    {
        return this.getEntity().level();
    }

    /**
     * Cancel this to return false on all freefall tests "Freefall" = feet not
     * on a block in a Zero G Dimension
     */
    record InFreefall(LivingEntity getEntity) implements ZeroGravityEvent, RecordEvent, Cancellable
    {
        public static final CancellableEventBus<InFreefall> BUS = CancellableEventBus.create(InFreefall.class);
    }

    /**
     * Cancel this to block special Zero G dimension motion (moving on walls,
     * and jumping and landing on blocks)
     */
    record Motion(LivingEntity getEntity) implements ZeroGravityEvent, RecordEvent, Cancellable
    {
        public static final CancellableEventBus<Motion> BUS = CancellableEventBus.create(Motion.class);
    }

    /**
     * Cancel this to block the sneak override on Zero G dimensions when
     * descending (no sneak) or landing (sneak during impact)
     * 
     * (This sneaking will mostly be cancelled anyhow if the Motion event is
     * cancelled)
     */
    record SneakOverride(LivingEntity getEntity) implements ZeroGravityEvent, RecordEvent, Cancellable
    {
        public static final CancellableEventBus<SneakOverride> BUS = CancellableEventBus.create(SneakOverride.class);
    }
}
