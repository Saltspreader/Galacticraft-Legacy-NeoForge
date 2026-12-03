/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraftforge.fml.LogicalSide;
import java.util.List;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.ClientUtil;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.venus.client.fx.VenusParticles;
import micdoodle8.mods.galacticraft.planets.IPlanetsModuleClient;
import micdoodle8.mods.galacticraft.planets.venus.client.TickHandlerClientVenus;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;

public class VenusModuleClient implements IPlanetsModuleClient
{


    @Override
    public void preInit()
    {
    }

    @Override
    public void init()
    {
        new TickHandlerClientVenus().register();
        micdoodle8.mods.galacticraft.planets.venus.client.WeatherRendererVenus.register();
    }


    @Override
    public void postInit()
    {
    }


    @Override
    public void spawnParticle(String particleID, Vector3 position, Vector3 motion, Object... extraData)
    {
        switch (particleID)
        {
            case "acidVapor" -> VenusParticles.vapor(position.x, position.y, position.z, motion.x, motion.y, motion.z);
            case "acidExhaust" -> VenusParticles.exhaust(position.x, position.y, position.z, motion.x, motion.y, motion.z);
        }
    }

    @Override
    public void getGuiIDs(List<Integer> idList)
    {
    }

    @Override
    public Object getGuiElement(LogicalSide side, int id, Player player, Level level, int x, int y, int z)
    {
        return null;
    }
}
