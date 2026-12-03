/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.network;

import net.minecraft.world.entity.player.Player;

import io.netty.buffer.ByteBuf;

public interface IPacket
{

    void encodeInto(ByteBuf buffer);

    void decodeInto(ByteBuf buffer);

    void handleClientSide(Player player);

    void handleServerSide(Player player);

    int getDimensionID();
}
