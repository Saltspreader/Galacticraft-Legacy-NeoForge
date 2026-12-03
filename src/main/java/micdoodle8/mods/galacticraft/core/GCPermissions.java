/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.server.permission.PermissionAPI;
import net.minecraftforge.server.permission.events.PermissionGatherEvent;
import net.minecraftforge.server.permission.nodes.PermissionNode;
import net.minecraftforge.server.permission.nodes.PermissionTypes;

public final class GCPermissions
{
    private static final PermissionNode<Boolean> CREATE_STATION = new PermissionNode<>(
        "galacticraft", "station.create", PermissionTypes.BOOLEAN, (player, uuid, context) -> true)
        .setInformation(Component.literal("Create space stations"), Component.literal("Allows players to create space stations"));

    private GCPermissions()
    {
    }

    public static void register()
    {
        PermissionGatherEvent.Nodes.BUS.addListener(event -> event.addNodes(CREATE_STATION));
    }

    public static boolean canCreateStation(ServerPlayer player)
    {
        return PermissionAPI.getPermission(player, CREATE_STATION);
    }
}
