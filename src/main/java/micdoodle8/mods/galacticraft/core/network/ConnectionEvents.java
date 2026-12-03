/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.network;

import net.neoforged.neoforge.common.NeoForge;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRace;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRaceManager;
import micdoodle8.mods.galacticraft.core.dimension.SpaceStationWorldData;
import micdoodle8.mods.galacticraft.core.dimension.SpinManager;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerClient;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import micdoodle8.mods.galacticraft.core.world.ChunkLoadingCallback;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.fml.loading.FMLEnvironment;

public final class ConnectionEvents
{
    public static void register()
    {
        NeoForge.EVENT_BUS.addListener(PlayerLoggedInEvent.class, ConnectionEvents::onPlayerLogin);
        if (FMLEnvironment.getDist() == Dist.CLIENT)
        {
            ClientEvents.register();
        }
    }

    private static void onPlayerLogin(PlayerLoggedInEvent event)
    {
        if (!(event.getEntity() instanceof ServerPlayer player))
        {
            return;
        }

        int dimensionId = GCCoreUtil.getDimensionID(player.level());
        GalacticraftChannelHandler channel = GalacticraftCore.packetPipeline;
        channel.sendTo(new PacketSimple(EnumSimplePacket.C_UPDATE_PLANETS_LIST, dimensionId,
                new Object[] {WorldUtil.getPlanetListInts()}), player);
        channel.sendTo(new PacketSimple(EnumSimplePacket.C_UPDATE_SPACESTATION_LIST, dimensionId,
                new Object[] {WorldUtil.getSpaceStationListInts()}), player);
        channel.sendTo(new PacketSimple(EnumSimplePacket.C_UPDATE_CONFIGS, dimensionId,
                ConfigManagerCore.getServerConfigOverride()), player);

        ChunkLoadingCallback.onPlayerLogin(player);
        GCPlayerStats stats = GCPlayerStats.get(player);
        SpaceStationWorldData.checkAllStations(player, stats);
        channel.sendTo(new PacketSimple(EnumSimplePacket.C_UPDATE_SPACESTATION_CLIENT_ID, dimensionId,
                new Object[] {WorldUtil.spaceStationDataToString(stats.getSpaceStationDimensionData())}), player);
        SpaceRace race = SpaceRaceManager.getSpaceRaceFromPlayer(PlayerUtil.getName(player));
        if (race != null)
        {
            SpaceRaceManager.sendSpaceRaceData(player.level().getServer(), player, race);
        }

        SpinManager spin = SpinManager.get(player.level());
        if (spin != null)
        {
            spin.sendPackets(player);
        }
    }

    private static final class ClientEvents
    {
        private static void register()
        {
            NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, ClientEvents::onLogout);
        }

        private static void onLogout(ClientPlayerNetworkEvent.LoggingOut event)
        {
            TickHandlerClient.menuReset = true;
            micdoodle8.mods.galacticraft.core.client.FootprintRenderer.clear();
            Connection connection = event.getConnection();
            if (connection != null && !connection.isMemoryConnection())
            {
                WorldUtil.unregisterPlanets();
                WorldUtil.unregisterSpaceStations();
                ConfigManagerCore.restoreClientConfigOverrideable();
            }
        }
    }
}
