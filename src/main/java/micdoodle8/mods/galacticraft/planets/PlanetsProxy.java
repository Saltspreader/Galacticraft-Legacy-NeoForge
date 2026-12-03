/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets;

import net.neoforged.fml.LogicalSide;
import java.util.ArrayList;
import java.util.List;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.venus.tick.VenusTickHandlerServer;
import micdoodle8.mods.galacticraft.planets.venus.tile.SolarModuleNetwork;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

public class PlanetsProxy
{

    public void preInit()
    {
        for (IPlanetsModule module : GalacticraftPlanets.commonModules)
        {
            module.preInit();
        }
    }

    public void init()
    {
        for (IPlanetsModule module : GalacticraftPlanets.commonModules)
        {
            module.init();
        }
    }

    public void postInit()
    {
        for (IPlanetsModule module : GalacticraftPlanets.commonModules)
        {
            module.postInit();
        }
    }

    public void serverStarting(ServerStartingEvent event)
    {
        for (IPlanetsModule module : GalacticraftPlanets.commonModules)
        {
            module.serverStarting(event);
        }
    }

    public void serverInit(ServerStartedEvent event)
    {
        for (IPlanetsModule module : GalacticraftPlanets.commonModules)
        {
            module.serverInit(event);
        }
    }

    public Object getServerGuiElement(int ID, Player player, Level world, int x, int y, int z)
    {
        for (IPlanetsModule module : GalacticraftPlanets.commonModules)
        {
            List<Integer> guiIDs = new ArrayList<Integer>();
            module.getGuiIDs(guiIDs);
            if (guiIDs.contains(ID))
            {
                return module.getGuiElement(LogicalSide.SERVER, ID, player, world, x, y, z);
            }
        }

        return null;
    }

    public Object getClientGuiElement(int ID, Player player, Level world, int x, int y, int z)
    {
        for (IPlanetsModuleClient module : GalacticraftPlanets.clientModules)
        {
            List<Integer> guiIDs = new ArrayList<Integer>();
            module.getGuiIDs(guiIDs);
            if (guiIDs.contains(ID))
            {
                return module.getGuiElement(LogicalSide.CLIENT, ID, player, world, x, y, z);
            }
        }

        return null;
    }

    public void postRegisterItem(Item item)
    {
    }

    public void unregisterNetwork(SolarModuleNetwork solarNetwork)
    {
        if (GCCoreUtil.getEffectiveSide().isServer())
        {
            VenusTickHandlerServer.removeSolarNetwork(solarNetwork);
        }
    }

    public void registerNetwork(SolarModuleNetwork solarNetwork)
    {
        if (GCCoreUtil.getEffectiveSide().isServer())
        {
            VenusTickHandlerServer.addSolarNetwork(solarNetwork);
        }
    }
}
