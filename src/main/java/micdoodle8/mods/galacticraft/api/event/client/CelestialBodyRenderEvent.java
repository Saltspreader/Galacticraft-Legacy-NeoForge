/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.event.client;

import micdoodle8.mods.galacticraft.api.galaxies.CelestialBody;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.bus.api.Event;
import org.joml.Vector3f;

public abstract class CelestialBodyRenderEvent extends Event
{

    public final CelestialBody celestialBody;

    public CelestialBodyRenderEvent(CelestialBody celestialBody)
    {
        this.celestialBody = celestialBody;
    }

    public static class CelestialRingRenderEvent extends CelestialBodyRenderEvent
    {

        public CelestialRingRenderEvent(CelestialBody celestialBody)
        {
            super(celestialBody);
        }

        public static final class Pre extends CelestialBodyRenderEvent implements ICancellableEvent
        {

            public final Vector3f parentOffset;

            public Pre(CelestialBody celestialBody, Vector3f parentOffset)
            {
                super(celestialBody);
                this.parentOffset = parentOffset;
            }
        }

        public static final class Post extends CelestialBodyRenderEvent
        {

            public Post(CelestialBody celestialBody)
            {
                super(celestialBody);
            }
        }
    }

    public static final class Pre extends CelestialBodyRenderEvent implements ICancellableEvent
    {

        public Identifier celestialBodyTexture;
        public int textureSize;

        public Pre(CelestialBody celestialBody, Identifier celestialBodyTexture, int textureSize)
        {
            super(celestialBody);
            this.celestialBodyTexture = celestialBodyTexture;
            this.textureSize = textureSize;
        }
    }

    public static final class Post extends CelestialBodyRenderEvent
    {

        public Post(CelestialBody celestialBody)
        {
            super(celestialBody);
        }
    }
}
