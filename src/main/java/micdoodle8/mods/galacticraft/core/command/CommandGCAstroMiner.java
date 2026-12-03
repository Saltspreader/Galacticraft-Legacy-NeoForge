/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.command;

import net.minecraft.network.chat.Component;
import java.util.List;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.core.BlockPos;

import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;

public class CommandGCAstroMiner extends GalacticraftCommand
{

    @Override
    public String getName()
    {
        return "gcastrominer";
    }

    @Override
    public String getUsage(CommandSourceStack sender)
    {
        return "/" + this.getName() + " [show|reset|set<number>] <playername>";
    }

    @Override
    public int getRequiredPermissionLevel()
    {
        return 2;
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, CommandSourceStack sender, String[] args, BlockPos pos)
    {
        if (args.length == 1)
        {
            return getListOfStringsMatchingLastWord(args, "show", "set", "reset");
        }
        if (args.length == 2)
        {
            return getListOfStringsMatchingLastWord(args, sender.getOnlinePlayerNames());
        }
        return null;
    }

    @Override
    public boolean isUsernameIndex(String[] par1ArrayOfStr, int par2)
    {
        return par2 == 1;
    }

    @Override
    public void execute(MinecraftServer server, CommandSourceStack sender, String[] args) throws CommandSyntaxException
    {
        if (args.length > 2)
        {
            throw commandError(GCCoreUtil.translateWithFormat("commands.dimensiontp.too_many", this.getUsage(sender)));
        }
        if (args.length < 1)
        {
            throw commandError(GCCoreUtil.translateWithFormat("commands.ssinvite.wrong_usage", this.getUsage(sender)));
        }

        int type = 0;
        int newvalue = 0;
        if (args[0].equalsIgnoreCase("show"))
        {
            type = 1;
        } else if (args[0].equalsIgnoreCase("reset"))
        {
            type = 2;
        } else if (args[0].length() > 3 && args[0].substring(0, 3).equalsIgnoreCase("set"))
        {
            String number = args[0].substring(3);
            try
            {
                newvalue = Integer.parseInt(number);
                if (newvalue > 0)
                {
                    type = 3;
                }
            } catch (NumberFormatException ex)
            {
            }
        }

        // Proceed if syntax of show|reset|set<number> was correct
        if (type > 0)
        {
            ServerPlayer playerBase = null;
            try
            {
                if (args.length == 2)
                {
                    playerBase = PlayerUtil.getPlayerBaseServerFromPlayerUsername(args[1], true);
                } else
                {
                    playerBase = PlayerUtil.getPlayerBaseServerFromPlayerUsername(sender.getTextName(), true);
                }

                if (playerBase != null)
                {
                    GCPlayerStats stats = GCPlayerStats.get(playerBase);
                    switch (type)
                    {
                        case 1:
                            sender.sendSystemMessage(Component.literal(GCCoreUtil.translateWithFormat("command.gcastrominer.count", PlayerUtil.getName(playerBase), "" + stats.getAstroMinerCount())));
                            break;
                        case 2:
                            stats.setAstroMinerCount(0);
                            sender.sendSystemMessage(Component.literal(GCCoreUtil.translateWithFormat("command.gcastrominer.count", PlayerUtil.getName(playerBase), "" + 0)));
                            break;
                        case 3:
                            stats.setAstroMinerCount(newvalue);
                            sender.sendSystemMessage(Component.literal(GCCoreUtil.translateWithFormat("command.gcastrominer.count", PlayerUtil.getName(playerBase), "" + newvalue)));
                            break;
                    }
                } else
                {
                    throw new Exception("Could not find player with name: " + args[1]);
                }
            } catch (final Exception e)
            {
                throw commandError(e.getMessage());
            }
            return;
        }
    }
}
