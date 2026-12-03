/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public interface IChunkLoader
{

    void refreshChunkTickets();

    Level getLevel();

    BlockPos getCoords();

    String getOwnerName();

    void setOwnerName(String ownerName);
}
