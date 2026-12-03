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
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

import micdoodle8.mods.galacticraft.api.entity.IRocketType;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;

public class CommandPlanetTeleport extends GalacticraftCommand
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
        return "dimensiontp";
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
                    ServerLevel worldserver = server.overworld();
                    BlockPos spawnPoint = worldserver.getRespawnData().pos();
                    GCPlayerStats stats = GCPlayerStats.get(playerBase);
                    stats.setRocketStacks(NonNullList.withSize(2, ItemStack.EMPTY));
                    stats.setRocketType(IRocketType.EnumRocketType.DEFAULT.ordinal());
                    stats.setRocketItem(GCItems.rocketTier1);
                    stats.setFuelLevel(1000);
                    stats.setCoordsTeleportedFromX(spawnPoint.getX());
                    stats.setCoordsTeleportedFromZ(spawnPoint.getZ());

                    try
                    {
                        WorldUtil.toCelestialSelection(playerBase, stats, Integer.MAX_VALUE);
                    } catch (Exception e)
                    {
                        e.printStackTrace();
                        throw e;
                    }

                    notifyCommandListener(sender, "commands.dimensionteleport", new Object[]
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
