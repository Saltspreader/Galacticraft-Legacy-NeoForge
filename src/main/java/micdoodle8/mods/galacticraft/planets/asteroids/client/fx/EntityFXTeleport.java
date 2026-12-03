/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.client.fx;

import java.lang.ref.WeakReference;

import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.client.fx.PortalTrailParticle;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityShortRangeTelepad;
import net.minecraft.client.multiplayer.ClientLevel;

public class EntityFXTeleport extends PortalTrailParticle
{
    private final WeakReference<TileEntityShortRangeTelepad> telepad;
    private final boolean sending;

    public EntityFXTeleport(ClientLevel level, Vector3 position, Vector3 motion, TileEntityShortRangeTelepad telepad, boolean sending)
    {
        super(level, position, motion);
        this.quadSize = this.random.nextFloat() * 0.2F + 0.5F;
        this.telepad = new WeakReference<>(telepad);
        this.sending = sending;
    }

    @Override
    public void tick()
    {
        TileEntityShortRangeTelepad pad = this.telepad.get();
        if (pad != null)
        {
            Vector3 color = pad.getParticleColor(this.random, this.sending);
            this.setColor(color.floatX(), color.floatY(), color.floatZ());
        }
        super.tick();
    }
}
