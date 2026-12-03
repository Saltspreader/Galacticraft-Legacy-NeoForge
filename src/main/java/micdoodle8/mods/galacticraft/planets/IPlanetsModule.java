/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets;

import net.neoforged.fml.LogicalSide;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

public interface IPlanetsModule
{

    public void preInit();

    public void init();

    default void initializeItemData()
    {
    }

    public void postInit();

    public void serverInit(ServerStartedEvent event);

    public void serverStarting(ServerStartingEvent event);

    public void getGuiIDs(List<Integer> idList);

    public Object getGuiElement(LogicalSide side, int ID, Player player, Level world, int x, int y, int z);
}
