/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.client.fx;

import micdoodle8.mods.galacticraft.core.client.fx.HangingDripParticle;
import net.minecraft.client.multiplayer.ClientLevel;

public class ParticleDrip extends HangingDripParticle
{
    public ParticleDrip(ClientLevel level, double x, double y, double z)
    {
        super(level, x, y, z, 0.0F, 0.2F, 0.1F, true);
    }
}
