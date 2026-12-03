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
import micdoodle8.mods.galacticraft.core.dimension.SpaceRaceManager;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;

public class CommandJoinSpaceRace extends GalacticraftCommand
{

    @Override
    public int getRequiredPermissionLevel()
    {
        return 0;
    }

    @Override
    public String getUsage(CommandSourceStack var1)
    {
        return "/" + this.getName();
    }

    @Override
    public boolean checkPermission(MinecraftServer server, CommandSourceStack sender)
    {
        return true;
    }

    @Override
    public String getName()
    {
        return "joinrace";
    }

    @Override
    public void execute(MinecraftServer server, CommandSourceStack sender, String[] args) throws CommandSyntaxException
    {
        ServerPlayer playerBase = PlayerUtil.getPlayerBaseServerFromPlayerUsername(server, sender.getTextName(), true);

        if (args.length == 0)
        {
            try
            {
                if (playerBase != null)
                {
                    GCPlayerStats stats = GCPlayerStats.get(playerBase);

                    if (stats.getSpaceRaceInviteTeamID() > 0)
                    {
                        SpaceRaceManager.sendSpaceRaceData(server, playerBase, SpaceRaceManager.getSpaceRaceFromID(stats.getSpaceRaceInviteTeamID()));
                        GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_OPEN_JOIN_RACE_GUI, GCCoreUtil.getDimensionID(playerBase.level()), new Object[]
                        {stats.getSpaceRaceInviteTeamID()}), playerBase);
                    } else
                    {
                        throw new Exception("You haven't been invited to a space race team!");
                    }
                } else
                {
                    throw new Exception("Could not find player with name: " + args[0]);
                }
            } catch (final Exception var6)
            {
                throw commandError(var6.getMessage());
            }
        } else
        {
            throw commandError(GCCoreUtil.translateWithFormat("commands.joinrace.no_team", this.getUsage(sender)));
        }
    }
}
