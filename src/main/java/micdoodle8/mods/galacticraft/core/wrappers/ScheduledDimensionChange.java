/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.wrappers;

import net.minecraft.server.level.ServerPlayer;

public class ScheduledDimensionChange
{

    private ServerPlayer player;
    private int dimensionName;

    public ScheduledDimensionChange(ServerPlayer player, int dimensionName)
    {
        this.player = player;
        this.dimensionName = dimensionName;
    }

    public ServerPlayer getPlayer()
    {
        return player;
    }

    public int getDimensionId()
    {
        return dimensionName;
    }

    public void setPlayer(ServerPlayer player)
    {
        this.player = player;
    }

    public void setDimensionName(int dimensionName)
    {
        this.dimensionName = dimensionName;
    }
}
