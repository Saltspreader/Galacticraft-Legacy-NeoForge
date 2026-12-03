/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.fx;

import net.minecraft.client.multiplayer.ClientLevel;

public class ParticleOilDrip extends HangingDripParticle
{
    public ParticleOilDrip(ClientLevel level, double x, double y, double z)
    {
        super(level, x, y, z, 0.1F, 0.1F, 0.1F, false);
    }
}
