/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.bus.api.ICancellableEvent;

/**
 * Entity Living zero gravity events. <p> Cancel the event to disable zero
 * gravity effects on this entity If Zero Gravity is disabled, the entity will
 * fall under dimension-set gravity (probably very low!)
 */
public abstract sealed class ZeroGravityEvent extends LivingEvent
{
    private ZeroGravityEvent(LivingEntity entity)
    {
        super(entity);
    }

    public Level getLevel()
    {
        return this.getEntity().level();
    }

    /**
     * Cancel this to return false on all freefall tests "Freefall" = feet not
     * on a block in a Zero G Dimension
     */
    public static final class InFreefall extends ZeroGravityEvent implements ICancellableEvent
    {
        public InFreefall(LivingEntity entity)
        {
            super(entity);
        }
    }

    /**
     * Cancel this to block special Zero G dimension motion (moving on walls,
     * and jumping and landing on blocks)
     */
    public static final class Motion extends ZeroGravityEvent implements ICancellableEvent
    {
        public Motion(LivingEntity entity)
        {
            super(entity);
        }
    }

    /**
     * Cancel this to block the sneak override on Zero G dimensions when
     * descending (no sneak) or landing (sneak during impact)
     * 
     * (This sneaking will mostly be cancelled anyhow if the Motion event is
     * cancelled)
     */
    public static final class SneakOverride extends ZeroGravityEvent implements ICancellableEvent
    {
        public SneakOverride(LivingEntity entity)
        {
            super(entity);
        }
    }
}
