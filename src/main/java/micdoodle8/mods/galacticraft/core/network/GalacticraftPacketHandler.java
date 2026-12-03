/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.network;

import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.asteroids.network.PacketSimpleAsteroids;
import micdoodle8.mods.galacticraft.planets.mars.network.PacketSimpleMars;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.loading.FMLEnvironment;

final class GalacticraftPacketHandler
{
    private final Map<Level, Queue<PacketPlayerPair>> queues = new ConcurrentHashMap<>();

    GalacticraftPacketHandler()
    {
        TickEvent.LevelTickEvent.Post.BUS.addListener(event -> {
            if (event.level() instanceof ServerLevel level)
            {
                this.tick(level);
            }
        });
        LevelEvent.Unload.BUS.addListener(event -> {
            if (event.getLevel() instanceof Level level)
            {
                this.queues.remove(level);
            }
        });
        if (FMLEnvironment.dist == Dist.CLIENT)
        {
            ClientEvents.register(this);
        }
    }

    private void tick(Level level)
    {
        Queue<PacketPlayerPair> queue = this.queues.get(level);
        if (queue == null)
        {
            return;
        }

        PacketPlayerPair pair;
        while ((pair = queue.poll()) != null)
        {
            Player player = pair.player();
            if (player.level() != level || player.isRemoved())
            {
                continue;
            }
            if (level.isClientSide())
            {
                pair.packet().handleClientSide(player);
            }
            else
            {
                pair.packet().handleServerSide(player);
            }
        }
    }

    void receive(IPacket packet, CustomPayloadEvent.Context context)
    {
        LogicalSide side = context.isClientSide() ? LogicalSide.CLIENT : LogicalSide.SERVER;
        Player player = side == LogicalSide.CLIENT ? ClientEvents.getPlayer() : context.getSender();
        if (player != null && packet.getDimensionID() == GCCoreUtil.getDimensionID(player.level())
            && isForSide(packet, side))
        {
            this.queues.computeIfAbsent(player.level(), level -> new ConcurrentLinkedQueue<>())
                    .add(new PacketPlayerPair(packet, player));
        }
    }

    private static boolean isForSide(IPacket packet, LogicalSide side)
    {
        return switch (packet)
        {
            case PacketSimple simple -> simple.getTargetSide() == side;
            case PacketSimpleMars mars -> mars.getTargetSide() == side;
            case PacketSimpleAsteroids asteroids -> asteroids.getTargetSide() == side;
            default -> true;
        };
    }

    private static final class ClientEvents
    {
        private static void register(GalacticraftPacketHandler handler)
        {
            TickEvent.ClientTickEvent.Post.BUS.addListener(event -> {
                if (Minecraft.getInstance().level != null)
                {
                    handler.tick(Minecraft.getInstance().level);
                }
            });
        }

        private static Player getPlayer()
        {
            return Minecraft.getInstance().player;
        }
    }

    private record PacketPlayerPair(IPacket packet, Player player) { }
}
