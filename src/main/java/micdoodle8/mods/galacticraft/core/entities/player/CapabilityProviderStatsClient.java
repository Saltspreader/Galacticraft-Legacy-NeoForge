/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities.player;

import net.minecraft.core.Direction;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;

public final class CapabilityProviderStatsClient implements ICapabilityProvider
{
    private final LazyOptional<GCPlayerStatsClient> capability = LazyOptional.of(StatsClientCapability::new);

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> requested, Direction side)
    {
        return requested == GCCapabilities.GC_STATS_CLIENT_CAPABILITY ? this.capability.cast() : LazyOptional.empty();
    }

    public void invalidate()
    {
        this.capability.invalidate();
    }
}
