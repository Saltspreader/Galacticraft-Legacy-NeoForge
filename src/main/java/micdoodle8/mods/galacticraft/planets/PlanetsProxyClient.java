/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets;

import micdoodle8.mods.galacticraft.planets.asteroids.AsteroidsModuleClient;
import micdoodle8.mods.galacticraft.planets.mars.MarsModuleClient;
import micdoodle8.mods.galacticraft.planets.venus.VenusModuleClient;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

public class PlanetsProxyClient extends PlanetsProxy
{


    @Override
    public void preInit()
    {
        GalacticraftPlanets.clientModules.add(new MarsModuleClient());
        GalacticraftPlanets.clientModules.add(new AsteroidsModuleClient());
        GalacticraftPlanets.clientModules.add(new VenusModuleClient());

        super.preInit();

        for (IPlanetsModuleClient module : GalacticraftPlanets.clientModules)
        {
            module.preInit();
        }
    }

    @Override
    public void init()
    {
        super.init();

        for (IPlanetsModuleClient module : GalacticraftPlanets.clientModules)
        {
            module.init();
        }

    }

    @Override
    public void postInit()
    {
        super.postInit();

        for (IPlanetsModuleClient module : GalacticraftPlanets.clientModules)
        {
            module.postInit();
        }
    }

    @Override
    public void serverStarting(ServerStartingEvent event)
    {
        super.serverStarting(event);
    }

}
