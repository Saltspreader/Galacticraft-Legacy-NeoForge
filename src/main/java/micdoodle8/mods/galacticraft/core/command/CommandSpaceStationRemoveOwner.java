/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.command;

import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.core.BlockPos;

import micdoodle8.mods.galacticraft.core.dimension.SpaceStationWorldData;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;

import com.google.common.collect.Sets;

public class CommandSpaceStationRemoveOwner extends GalacticraftCommand
{

    @Override
    public String getUsage(CommandSourceStack var1)
    {
        return "/" + this.getName() + " <player>";
    }

    @Override
    public int getRequiredPermissionLevel()
    {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, CommandSourceStack sender)
    {
        return true;
    }

    @Override
    public String getName()
    {
        return "ssuninvite";
    }

    @Override
    public void execute(MinecraftServer server, CommandSourceStack sender, String[] args) throws CommandSyntaxException
    {
        String var3 = null;
        ServerPlayer playerBase = null;

        if (args.length > 0)
        {
            var3 = args[0];

            try
            {
                playerBase = PlayerUtil.getPlayerBaseServerFromPlayerUsername(sender.getTextName(), false);

                if (playerBase != null)
                {
                    GCPlayerStats stats = GCPlayerStats.get(playerBase);

                    if (stats.getSpaceStationDimensionData().isEmpty())
                    {
                        throw commandError(GCCoreUtil.translate("commands.ssinvite.not_found"));
                    } else
                    {
                        for (Map.Entry<Integer, Integer> e : stats.getSpaceStationDimensionData().entrySet())
                        {
                            final SpaceStationWorldData data = SpaceStationWorldData.getStationData(playerBase.level(), e.getValue(), playerBase);

                            String str = null;
                            for (String name : data.getAllowedPlayers())
                            {
                                if (name.equalsIgnoreCase(var3))
                                {
                                    str = name;
                                    break;
                                }
                            }

                            if (str != null)
                            {
                                data.getAllowedPlayers().remove(str);
                                data.setDirty();
                            } else
                            {
                                throw commandError(GCCoreUtil.translateWithFormat("commands.ssuninvite.no_player", "\"" + var3 + "\""));
                            }
                        }
                    }
                }
            } catch (final Exception var6)
            {
                throw commandError(var6.getMessage());
            }

        } else
        {
            throw commandError(GCCoreUtil.translateWithFormat("commands.ssinvite.wrong_usage", this.getUsage(sender)));
        }

        if (playerBase != null)
        {
            playerBase.sendSystemMessage(Component.literal(GCCoreUtil.translateWithFormat("gui.spacestation.removesuccess", var3)));
        }
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, CommandSourceStack sender, String[] args, BlockPos pos)
    {
        return args.length == 1 ? getListOfStringsMatchingLastWord(args, this.getPlayers(server, sender)) : null;
    }

    protected String[] getPlayers(MinecraftServer server, CommandSourceStack sender)
    {
        ServerPlayer playerBase = PlayerUtil.getPlayerBaseServerFromPlayerUsername(sender.getTextName(), false);

        if (playerBase != null)
        {
            GCPlayerStats stats = GCPlayerStats.get(playerBase);
            if (!stats.getSpaceStationDimensionData().isEmpty())
            {
                String[] allNames = sender.getOnlinePlayerNames().toArray(String[]::new);
                // data.getAllowedPlayers may include some in lowercase
                // Convert to correct case at least for those players who are
                // online
                HashSet<String> allowedNames = Sets.newHashSet();

                for (Map.Entry<Integer, Integer> e : stats.getSpaceStationDimensionData().entrySet())
                {
                    final SpaceStationWorldData data = SpaceStationWorldData.getStationData(playerBase.level(), e.getValue(), playerBase);
                    allowedNames.addAll(data.getAllowedPlayers());
                }

                Iterator<String> itName = allowedNames.iterator();
                ArrayList<String> replaceNames = new ArrayList<String>();
                while (itName.hasNext())
                {
                    String name = itName.next();
                    for (String allEntry : allNames)
                    {
                        if (name.equalsIgnoreCase(allEntry))
                        {
                            itName.remove();
                            replaceNames.add(allEntry);
                        }
                    }
                }
                // This does the conversion to correct case
                allowedNames.addAll(replaceNames);
                String[] rvsize = new String[allowedNames.size()];
                return allowedNames.toArray(rvsize);
            }
        }

        String[] returnvalue =
        {""};
        return returnvalue;
    }

    @Override
    public boolean isUsernameIndex(String[] par1ArrayOfStr, int par2)
    {
        return par2 == 0;
    }
}
