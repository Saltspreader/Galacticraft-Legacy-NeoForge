/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.network;

import net.neoforged.neoforge.common.NeoForge;

import net.neoforged.neoforge.event.tick.LevelTickEvent;

import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.asteroids.network.PacketSimpleAsteroids;
import micdoodle8.mods.galacticraft.planets.mars.network.PacketSimpleMars;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.fml.LogicalSide;
import net.neoforged.fml.loading.FMLEnvironment;

final class GalacticraftPacketHandler
{
    private final Map<Level, Queue<PacketPlayerPair>> queues = new ConcurrentHashMap<>();

    GalacticraftPacketHandler()
    {
        NeoForge.EVENT_BUS.addListener(LevelTickEvent.Post.class, event -> {
            if (event.getLevel() instanceof ServerLevel level)
            {
                this.tick(level);
            }
        });
        NeoForge.EVENT_BUS.addListener(LevelEvent.Unload.class, event -> {
            if (event.getLevel() instanceof Level level)
            {
                this.queues.remove(level);
            }
        });
        if (FMLEnvironment.getDist() == Dist.CLIENT)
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

    void receive(IPacket packet, IPayloadContext context)
    {
        LogicalSide side = context.flow() == PacketFlow.CLIENTBOUND ? LogicalSide.CLIENT : LogicalSide.SERVER;
        Player player = context.player();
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
            NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> {
                if (Minecraft.getInstance().level != null)
                {
                    handler.tick(Minecraft.getInstance().level);
                }
            });
        }
    }

    private record PacketPlayerPair(IPacket packet, Player player) { }
}
