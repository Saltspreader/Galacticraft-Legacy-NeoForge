/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.tick;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import micdoodle8.mods.galacticraft.planets.venus.tile.SolarModuleNetwork;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntitySolarTransmitter;

public class VenusTickHandlerServer
{

    private static List<SolarModuleNetwork> solarModuleNetworks = Lists.newArrayList();
    public static LinkedList<TileEntitySolarTransmitter> solarTransmitterUpdates = new LinkedList<>();

    public static void addSolarNetwork(SolarModuleNetwork network)
    {
        solarModuleNetworks.add(network);
    }

    public static void removeSolarNetwork(SolarModuleNetwork network)
    {
        solarModuleNetworks.remove(network);
    }

    public static void register()
    {
        TickEvent.ServerTickEvent.Post.BUS.addListener(event -> tickSolarNetworks());
        ServerStoppedEvent.BUS.addListener(event -> {
            solarModuleNetworks.clear();
            solarTransmitterUpdates.clear();
        });
    }

    private static void tickSolarNetworks()
    {
        for (SolarModuleNetwork network : new ArrayList<>(solarModuleNetworks))
        {
            if (network.getTransmitters().isEmpty())
            {
                solarModuleNetworks.remove(network);
            }
        }
        int maxPasses = 10;
        while (!solarTransmitterUpdates.isEmpty())
        {
            LinkedList<TileEntitySolarTransmitter> pass = new LinkedList<>();
            pass.addAll(solarTransmitterUpdates);
            solarTransmitterUpdates.clear();
            for (TileEntitySolarTransmitter newTile : pass)
            {
                if (!newTile.isRemoved())
                {
                    newTile.refresh();
                }
            }
            if (--maxPasses <= 0)
            {
                break;
            }
        }
    }
}
