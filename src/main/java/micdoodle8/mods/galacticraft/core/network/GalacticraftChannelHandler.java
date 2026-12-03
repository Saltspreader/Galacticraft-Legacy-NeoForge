/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.network;

import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import java.util.List;
import java.util.function.Supplier;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.asteroids.network.PacketSimpleAsteroids;
import micdoodle8.mods.galacticraft.planets.mars.network.PacketSimpleMars;
import micdoodle8.mods.galacticraft.planets.venus.network.PacketSimpleVenus;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class GalacticraftChannelHandler
{
    private static final List<PacketType<?>> PACKET_TYPES = List.of(
            new PacketType<>(PacketSimple.class, PacketSimple::new),
            new PacketType<>(PacketRotateRocket.class, PacketRotateRocket::new),
            new PacketType<>(PacketDynamic.class, PacketDynamic::new),
            new PacketType<>(PacketFluidNetworkUpdate.class, PacketFluidNetworkUpdate::new),
            new PacketType<>(PacketEntityUpdate.class, PacketEntityUpdate::new),
            new PacketType<>(PacketDynamicInventory.class, PacketDynamicInventory::new),
            new PacketType<>(PacketSimpleMars.class, PacketSimpleMars::new),
            new PacketType<>(PacketSimpleAsteroids.class, PacketSimpleAsteroids::new),
            new PacketType<>(PacketSimpleVenus.class, PacketSimpleVenus::new));

    private final GalacticraftPacketHandler handler = new GalacticraftPacketHandler();

    private GalacticraftChannelHandler(IEventBus modBus)
    {
        modBus.addListener(RegisterPayloadHandlersEvent.class, this::registerPayload);
    }

    public static GalacticraftChannelHandler init(IEventBus modBus)
    {
        return new GalacticraftChannelHandler(modBus);
    }

    private void registerPayload(RegisterPayloadHandlersEvent event)
    {
        event.registrar("2").playBidirectional(Payload.TYPE, Payload.CODEC, this::receive, this::receive);
    }

    private void receive(Payload payload, IPayloadContext context)
    {
        this.handler.receive(payload.packet(), context);
    }

    public void sendToAll(IPacket message)
    {
        PacketDistributor.sendToAllPlayers(new Payload(message));
    }

    public void sendTo(IPacket message, ServerPlayer player)
    {
        if (player.connection != null && player.connection.getConnection().isConnected())
        {
            PacketDistributor.sendToPlayer(player, new Payload(message));
        }
    }

    public void sendToAllAround(IPacket message, TargetPoint point)
    {
        for (ServerLevel level : GCCoreUtil.getWorldServerList())
        {
            if (GCCoreUtil.getDimensionID(level) == point.dimensionId())
            {
                PacketDistributor.sendToPlayersNear(level, null, point.x(), point.y(), point.z(),
                        point.radius(), new Payload(message));
                return;
            }
        }
    }

    public void sendToDimension(IPacket message, int dimensionId)
    {
        for (ServerLevel level : GCCoreUtil.getWorldServerList())
        {
            if (GCCoreUtil.getDimensionID(level) == dimensionId)
            {
                PacketDistributor.sendToPlayersInDimension(level, new Payload(message));
                return;
            }
        }
    }

    public void sendToServer(IPacket message)
    {
        if (FMLEnvironment.getDist() == Dist.CLIENT)
        {
            ClientPackets.send(new Payload(message));
        }
    }

    private static final class ClientPackets
    {
        private static void send(Payload payload)
        {
            var listener = net.minecraft.client.Minecraft.getInstance().getConnection();
            if (listener != null && listener.getConnection().isConnected())
            {
                net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(payload);
            }
        }
    }

    private record PacketType<T extends IPacket>(Class<T> type, Supplier<T> factory) { }

    private record Payload(IPacket packet) implements CustomPacketPayload
    {
        private static final Type<Payload> TYPE =
                new Type<>(Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "main"));
        private static final StreamCodec<RegistryFriendlyByteBuf, Payload> CODEC =
                StreamCodec.of((buffer, payload) -> payload.write(buffer), Payload::read);

        @Override
        public Type<Payload> type()
        {
            return TYPE;
        }

        private void write(RegistryFriendlyByteBuf buffer)
        {
            for (int id = 0; id < PACKET_TYPES.size(); id++)
            {
                if (PACKET_TYPES.get(id).type() == this.packet.getClass())
                {
                    buffer.writeVarInt(id);
                    this.packet.encodeInto(buffer);
                    return;
                }
            }
            throw new EncoderException("Unregistered Galacticraft packet: " + this.packet.getClass().getName());
        }

        private static Payload read(RegistryFriendlyByteBuf buffer)
        {
            int id = buffer.readVarInt();
            if (id < 0 || id >= PACKET_TYPES.size())
            {
                throw new DecoderException("Unknown Galacticraft packet ID: " + id);
            }
            IPacket packet = PACKET_TYPES.get(id).factory().get();
            packet.decodeInto(buffer);
            return new Payload(packet);
        }
    }

    public record TargetPoint(int dimensionId, double x, double y, double z, double radius) { }
}
