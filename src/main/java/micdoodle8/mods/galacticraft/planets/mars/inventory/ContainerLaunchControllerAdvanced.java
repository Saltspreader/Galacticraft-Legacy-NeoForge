/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.inventory;

import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityLaunchController;
import net.minecraft.world.entity.player.Inventory;

public class ContainerLaunchControllerAdvanced extends ContainerLaunchController
{
    public ContainerLaunchControllerAdvanced(int containerId, Inventory inventory, TileEntityLaunchController controller)
    {
        super(GCMachineMenus.ADVANCED_LAUNCH_CONTROLLER.get(), containerId, inventory, controller);
    }
}
