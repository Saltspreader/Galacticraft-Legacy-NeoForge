/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.item;

import net.minecraftforge.fml.LogicalSide;
import net.minecraft.world.entity.player.Player;

public interface IPaintable
{

    int setColor(int color, Player player, LogicalSide side);
}
