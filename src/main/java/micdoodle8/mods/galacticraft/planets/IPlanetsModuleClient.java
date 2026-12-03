/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets;

import net.minecraftforge.fml.LogicalSide;
import java.util.List;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public interface IPlanetsModuleClient
{

    public void preInit();


    public void init();

    public void postInit();

    public void getGuiIDs(List<Integer> idList);

    public Object getGuiElement(LogicalSide side, int ID, Player player, Level world, int x, int y, int z);

    public void spawnParticle(String particleID, Vector3 position, Vector3 motion, Object... extraData);
}
