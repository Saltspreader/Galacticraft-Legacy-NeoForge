/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.command;

import java.util.LinkedList;
import java.util.List;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

import micdoodle8.mods.galacticraft.api.entity.IRocketType;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerServer;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;

import net.minecraft.server.players.NameAndId;

public class CommandGCHouston extends GalacticraftCommand
{

    private static List<ServerPlayer> timerList = new LinkedList<>();

    public static void reset()
    {
        timerList.clear();
    }

    @Override
    public String getUsage(CommandSourceStack var1)
    {
        return "/" + this.getName() + " [<player>]";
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
        return "gchouston";
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, CommandSourceStack sender, String[] args, BlockPos pos)
    {
        if (args.length == 1 && this.isOp(server, sender))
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

    private boolean isOp(MinecraftServer server, CommandSourceStack sender)
    {
        Entity entitySender = sender.getEntity();
        if (entitySender == null)
        {
            return true;
        } else if (entitySender instanceof Player)
        {
            return server.getPlayerList().isOp(new NameAndId(((Player) entitySender).getGameProfile()));
        }
        return false;
    }

    @Override
    public void execute(MinecraftServer server, CommandSourceStack sender, String[] args) throws CommandSyntaxException
    {
        ServerPlayer playerBase = null;
        boolean isOp = this.isOp(server, sender);

        if (args.length < 2)
        {
            try
            {
                if (args.length == 0)
                {
                    playerBase = PlayerUtil.getPlayerBaseServerFromPlayerUsername(sender.getTextName(), true);
                    if (playerBase == null)
                    {
                        return;
                    }
                    if (!playerBase.isCreative())
                    {
                        if (ConfigManagerCore.challengeMode || (playerBase.level().dimension().equals(Level.OVERWORLD)
                            || GalaxyRegistry.getCelestialBodyFromDimensionID(GCCoreUtil.getDimensionID(playerBase.level())) == null))
                        {
                            notifyCommandListener(sender, "commands.gchouston.fail");
                            return;
                        }
                    }

                    if (timerList.contains(playerBase))
                    {
                        timerList.remove(playerBase);
                    } else
                    {
                        timerList.add(playerBase);
                        TickHandlerServer.timerHoustonCommand = 250;
                        String msg = EnumColor.YELLOW + GCCoreUtil.translate("commands.gchouston.confirm.1") + " " + EnumColor.WHITE + GCCoreUtil.translate("commands.gchouston.confirm.2");
                        notifyCommandListener(sender, msg);
                        return;
                    }
                } else
                {
                    if (!isOp)
                    {
                        notifyCommandListener(sender, "commands.gchouston.noop");
                        return;
                    }

                    playerBase = PlayerUtil.getPlayerBaseServerFromPlayerUsername(args[0], true);
                }

                if (playerBase != null)
                {
                    int dimID = ConfigManagerCore.idDimensionOverworld;
                    ServerLevel worldserver = WorldUtil.getWorldForDimensionServer(server, dimID);
                    if (worldserver == null)
                    {
                        worldserver = server.overworld();
                        if (worldserver == null)
                        {
                            throw new Exception("/gchouston could not find Overworld.");
                        }
                        dimID = 0;
                    }
                    BlockPos spawnPoint = null;
                    var respawn = playerBase.getRespawnConfig();
                    if (respawn != null && respawn.respawnData().dimension().equals(worldserver.dimension()))
                    {
                        var transition = playerBase.findRespawnPositionAndUseSpawnBlock(true, TeleportTransition.DO_NOTHING);
                        if (!transition.missingRespawnBlock())
                        {
                            spawnPoint = BlockPos.containing(transition.position());
                        }
                    }
                    if (spawnPoint == null)
                    {
                        spawnPoint = worldserver.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                            worldserver.getRespawnData().pos());
                    }
                    GCPlayerStats stats = GCPlayerStats.get(playerBase);
                    stats.setRocketStacks(NonNullList.withSize(0, ItemStack.EMPTY));
                    stats.setRocketType(IRocketType.EnumRocketType.DEFAULT.ordinal());
                    stats.setRocketItem(null);
                    stats.setFuelLevel(0);
                    stats.setCoordsTeleportedFromX(spawnPoint.getX());
                    stats.setCoordsTeleportedFromZ(spawnPoint.getZ());
                    stats.setUsingPlanetSelectionGui(false);
                    playerBase.closeContainer();
                    Vector3 spawnPos = new Vector3(spawnPoint.getX() + 0.5D, spawnPoint.getY() + 0.25D, spawnPoint.getZ() + 0.5D);

                    try
                    {
                        WorldUtil.teleportEntitySimple(worldserver, dimID, playerBase, spawnPos);
                    } catch (Exception e)
                    {
                        e.printStackTrace();
                        throw e;
                    }

                    notifyCommandListener(sender, "commands.gchouston.success", new Object[]
                    {String.valueOf(EnumColor.GREY + "" + PlayerUtil.getName(playerBase))});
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
