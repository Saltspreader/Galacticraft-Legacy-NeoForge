/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.dimension.SpaceStationWorldData;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;

public class CommandSpaceStationChangeOwner extends GalacticraftCommand
{

    @Override
    public String getUsage(CommandSourceStack var1)
    {
        return "/" + this.getName() + " <dim#> <player>";
    }

    @Override
    public int getRequiredPermissionLevel()
    {
        return 2;
    }

    @Override
    public String getName()
    {
        return "ssnewowner";
    }

    @Override
    public void execute(MinecraftServer server, CommandSourceStack sender, String[] args) throws CommandSyntaxException
    {
        String oldOwner = null;
        String newOwner = "ERROR";
        int stationID = -1;

        if (args.length > 1)
        {
            newOwner = args[1];

            try
            {
                stationID = Integer.parseInt(args[0]);
            } catch (final Exception var6)
            {
                throw commandError(GCCoreUtil.translateWithFormat("commands.ssnewowner.wrong_usage", this.getUsage(sender)));
            }

            if (stationID < 2)
            {
                throw commandError(GCCoreUtil.translateWithFormat("commands.ssnewowner.wrong_usage", this.getUsage(sender)));
            }

            try
            {
                SpaceStationWorldData stationData = SpaceStationWorldData.getStationData(server.overworld(), stationID, null);
                if (stationData == null)
                {
                    throw commandError(GCCoreUtil.translateWithFormat("commands.ssnewowner.wrong_usage", this.getUsage(sender)));
                }

                oldOwner = stationData.getOwner();
                stationData.getAllowedPlayers().removeIf(oldOwner::equalsIgnoreCase);
                if (stationData.getSpaceStationName().equals("Station: " + oldOwner))
                {
                    stationData.setSpaceStationName("Station: " + newOwner);
                }
                if (!stationData.getAllowedPlayers().contains(newOwner))
                {
                    stationData.getAllowedPlayers().add(newOwner);
                }
                stationData.setOwner(newOwner);

                final ServerPlayer oldPlayer = PlayerUtil.getPlayerBaseServerFromPlayerUsername(oldOwner, true);
                final ServerPlayer newPlayer = PlayerUtil.getPlayerBaseServerFromPlayerUsername(newOwner, true);
                if (oldPlayer != null)
                {
                    GCPlayerStats stats = GCPlayerStats.get(oldPlayer);
                    SpaceStationWorldData.updateSSOwnership(oldPlayer, oldOwner, stats, stationID, stationData);
                    GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_UPDATE_SPACESTATION_CLIENT_ID, GCCoreUtil.getDimensionID(oldPlayer.level()), new Object[]
                    {WorldUtil.spaceStationDataToString(stats.getSpaceStationDimensionData())}), oldPlayer);
                }
                if (newPlayer != null)
                {
                    GCPlayerStats stats = GCPlayerStats.get(newPlayer);
                    SpaceStationWorldData.updateSSOwnership(newPlayer, newOwner.replace(".", ""), stats, stationID, stationData);
                    GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_UPDATE_SPACESTATION_CLIENT_ID, GCCoreUtil.getDimensionID(newPlayer.level()), new Object[]
                    {WorldUtil.spaceStationDataToString(stats.getSpaceStationDimensionData())}), newPlayer);
                }
            } catch (final Exception var6)
            {
                throw commandError(var6.getMessage());
            }
        } else
        {
            throw commandError(GCCoreUtil.translateWithFormat("commands.ssinvite.wrong_usage", this.getUsage(sender)));
        }

        notifyCommandListener(sender, "gui.spacestation.changesuccess", oldOwner, newOwner);
    }
}
