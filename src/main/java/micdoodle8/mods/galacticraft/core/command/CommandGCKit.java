/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.command;

import java.util.List;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.core.BlockPos;

import micdoodle8.mods.galacticraft.core.compat.transfer.items.ItemHandlerHelper;

import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;

public class CommandGCKit extends GalacticraftCommand
{

    @Override
    public String getUsage(CommandSourceStack var1)
    {
        return "/" + this.getName() + " [<player>]";
    }

    @Override
    public int getRequiredPermissionLevel()
    {
        return 2;
    }

    @Override
    public String getName()
    {
        return "gckit";
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, CommandSourceStack sender, String[] args, BlockPos pos)
    {
        if (args.length == 1)
        {
            return getListOfStringsMatchingLastWord(args, sender.getOnlinePlayerNames());
        }
        return null;
    }

    @Override
    public void execute(MinecraftServer server, CommandSourceStack sender, String[] args) throws CommandSyntaxException
    {
        ServerPlayer playerBase = null;

        if (args.length < 2)
        {
            try
            {
                if (args.length == 1)
                {
                    playerBase = PlayerUtil.getPlayerBaseServerFromPlayerUsername(args[0], true);
                } else
                {
                    playerBase = PlayerUtil.getPlayerBaseServerFromPlayerUsername(sender.getTextName(), true);
                }

                if (playerBase != null)
                {
                    ItemHandlerHelper.giveItemToPlayer(playerBase, new ItemStack(GCItems.emergencyKit), 0);
                    notifyCommandListener(sender, "commands.emergencykit", new Object[]
                    {String.valueOf(EnumColor.GREY + "[" + PlayerUtil.getName(playerBase)), "]"});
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
            throw commandError(GCCoreUtil.translateWithFormat("commands.dimensiontp.too_many", this.getUsage(sender)));
        }
    }
}
