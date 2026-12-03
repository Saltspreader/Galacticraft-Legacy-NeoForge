/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.command;

import net.minecraft.network.chat.Component;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;

import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class CommandKeepDim extends GalacticraftCommand
{

    @Override
    public String getUsage(CommandSourceStack var1)
    {
        return "/" + this.getName() + " <dimension id>";
    }

    @Override
    public int getRequiredPermissionLevel()
    {
        return 4;
    }

    @Override
    public String getName()
    {
        return "gckeeploaded";
    }

    @Override
    public void execute(MinecraftServer server, CommandSourceStack sender, String[] args) throws CommandSyntaxException
    {
        ServerPlayer playerBase;

        if (args.length > 1)
        {
            throw commandError("Too many command arguments! Usage: " + this.getUsage(sender));
        } else
        {
            try
            {
                playerBase = PlayerUtil.getPlayerBaseServerFromPlayerUsername(sender.getTextName(), true);

                if (playerBase != null)
                {
                    int dimID;

                    if (args.length == 0)
                    {
                        dimID = GCCoreUtil.getDimensionID(playerBase.level());
                    } else
                    {
                        try
                        {
                            dimID = Integer.parseInt(args[0]);
                        } catch (Exception e)
                        {
                            throw commandError("Needs a dimension number! Usage: " + this.getUsage(sender));
                        }
                    }

                    if (ConfigManagerCore.setLoaded(dimID))
                    {
                        playerBase.sendSystemMessage(Component.literal("[GCKeepLoaded] Successfully set dimension " + dimID + " to load staticly"));
                    } else
                    {
                        if (ConfigManagerCore.setUnloaded(dimID))
                        {
                            playerBase.sendSystemMessage(Component.literal("[GCKeepLoaded] Successfully set dimension " + dimID + " to not load staticly"));
                        } else
                        {
                            playerBase.sendSystemMessage(Component.literal("[GCKeepLoaded] Failed to set dimension as not static"));
                        }
                    }
                }
            } catch (final Exception var6)
            {
                throw commandError(var6.getMessage());
            }
        }
    }
}
