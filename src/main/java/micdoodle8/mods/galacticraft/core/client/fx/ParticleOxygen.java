/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.fx;

import micdoodle8.mods.galacticraft.api.vector.Vector3;
import net.minecraft.client.multiplayer.ClientLevel;

public class ParticleOxygen extends PortalTrailParticle
{
    public ParticleOxygen(ClientLevel level, Vector3 position, Vector3 motion, Vector3 color)
    {
        super(level, position, motion);
        this.quadSize = 0.1F;
        this.setColor(color.floatX(), color.floatY(), color.floatZ());
    }
}
