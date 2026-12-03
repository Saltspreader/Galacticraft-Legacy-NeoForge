/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities.player;

import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.resources.Identifier;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;

public final class GCCapabilities
{
    public static final Capability<GCPlayerStats> GC_STATS_CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {});
    public static final Capability<GCPlayerStatsClient> GC_STATS_CLIENT_CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {});

    public static final Identifier GC_PLAYER_PROP = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "player_stats");
    public static final Identifier GC_PLAYER_CLIENT_PROP = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "player_stats_client");

    private GCCapabilities()
    {
    }
}
