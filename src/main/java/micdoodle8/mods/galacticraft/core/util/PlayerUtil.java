/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.util;

import net.minecraft.client.Minecraft;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import net.minecraft.world.item.ItemStack;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;


import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;

import com.google.common.collect.ImmutableMultimap;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;

public class PlayerUtil
{
    public static List<ItemStack> getEquippedArmor(Player player)
    {
        return List.of(
            player.getItemBySlot(EquipmentSlot.FEET),
            player.getItemBySlot(EquipmentSlot.LEGS),
            player.getItemBySlot(EquipmentSlot.CHEST),
            player.getItemBySlot(EquipmentSlot.HEAD)
        );
    }


    public static HashMap<String, GameProfile> knownSkins = new HashMap<>();

    public static ServerPlayer getPlayerForUsernameVanilla(MinecraftServer server, String username)
    {
        return server.getPlayerList().getPlayerByName(username);
    }

    public static ServerPlayer getPlayerBaseServerFromPlayerUsername(String username, boolean ignoreCase)
    {
        MinecraftServer server = GCCoreUtil.getServer();
        return getPlayerBaseServerFromPlayerUsername(server, username, ignoreCase);
    }

    public static ServerPlayer getPlayerBaseServerFromPlayerUsername(MinecraftServer server, String username, boolean ignoreCase)
    {
        if (server != null)
        {
            if (ignoreCase)
            {
                return getPlayerForUsernameVanilla(server, username);
            } else
            {
                return server.getPlayerList().getPlayers().stream()
                    .filter(candidate -> getName(candidate).equalsIgnoreCase(username))
                    .findFirst().orElse(null);
            }
        }

        GalacticraftCore.logger.error("Warning: Could not find player base server instance for player " + username);

        return null;
    }

    public static ServerPlayer getPlayerBaseServerFromPlayer(Player player, boolean ignoreCase)
    {
        if (player == null)
        {
            return null;
        }

        if (player instanceof ServerPlayer)
        {
            return (ServerPlayer) player;
        }

        return PlayerUtil.getPlayerBaseServerFromPlayerUsername(getName(player), ignoreCase);
    }

    public static LocalPlayer getPlayerBaseClientFromPlayer(Player player, boolean ignoreCase)
    {
        LocalPlayer clientPlayer = Minecraft.getInstance().player;

        if (clientPlayer == null && player != null)
        {
            GalacticraftCore.logger.error("Warning: Could not find player base client instance for player " + PlayerUtil.getName(player));
        }

        return clientPlayer;
    }

    public static GameProfile getOtherPlayerProfile(String name)
    {
        return knownSkins.get(name);
    }

    public static GameProfile makeOtherPlayerProfile(String strName, String strUUID)
    {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        PlayerInfo info = connection == null ? null : connection.getPlayerInfo(strName);
        UUID uuid = strUUID.isEmpty() ? UUID.randomUUID() : UUID.fromString(strUUID);
        GameProfile profile = info == null ? new GameProfile(uuid, strName) : info.getProfile();
        PlayerUtil.knownSkins.put(strName, profile);
        return profile;
    }

    public static void receiveOtherPlayerSkin(String name, String uuid, Property texture)
    {
        GameProfile profile = getOtherPlayerProfile(name);
        if (profile == null)
        {
            profile = makeOtherPlayerProfile(name, uuid);
        }
        ImmutableMultimap.Builder<String, Property> properties = ImmutableMultimap.builder();
        profile.properties().entries().stream()
            .filter(entry -> !entry.getKey().equals("textures"))
            .forEach(properties::put);
        properties.put("textures", texture);
        knownSkins.put(name, new GameProfile(profile.id(), profile.name(), new PropertyMap(properties.build())));
    }

    public static GameProfile getSkinForName(String strName, String strUUID, int dimID)
    {
        GameProfile profile = Minecraft.getInstance().player.getGameProfile();
        if (!strName.equals(profile.name()))
        {
            profile = PlayerUtil.getOtherPlayerProfile(strName);
            if (profile == null)
            {
                profile = PlayerUtil.makeOtherPlayerProfile(strName, strUUID);
            }
            if (!profile.properties().containsKey("textures"))
            {
                GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(EnumSimplePacket.S_REQUEST_PLAYERSKIN, dimID, new Object[]
                {strName}));
            }
        }
        return profile;
    }

    public static ServerPlayer getPlayerByUUID(UUID theUUID)
    {
        List<ServerPlayer> players = PlayerUtil.getPlayersOnline();
        ServerPlayer entityplayermp;
        for (int i = players.size() - 1; i >= 0; --i)
        {
            entityplayermp = (ServerPlayer) players.get(i);

            if (entityplayermp.getUUID().equals(theUUID))
            {
                return entityplayermp;
            }
        }
        return null;
    }

    public static List<ServerPlayer> getPlayersOnline()
    {
        return GCCoreUtil.getServer().getPlayerList().getPlayers();
    }

    public static boolean isPlayerOnline(ServerPlayer player)
    {
        return player.level().getServer().getPlayerList().getPlayers().contains(player);
    }

    public static String getName(Player player)
    {
        if (player == null)
            return null;

        if (player.getGameProfile() == null)
            return null;

        return player.getGameProfile().name();
    }
}
