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
import micdoodle8.mods.galacticraft.core.util.GCChat;


public class CommandGCHelp extends GalacticraftCommand
{

    @Override
    public String getUsage(CommandSourceStack var1)
    {
        return "/" + this.getName();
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
        return "gchelp";
    }

    @Override
    public void execute(MinecraftServer server, CommandSourceStack sender, String[] args) throws CommandSyntaxException
    {
        ServerPlayer playerBase = sender.getPlayer();
        if (playerBase == null)
        {
            return;
        }
        playerBase.sendSystemMessage(GCChat.wikiLink("gui.message.help1", "", false));
    }
}
