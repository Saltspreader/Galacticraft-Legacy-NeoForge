/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.network;

import micdoodle8.mods.galacticraft.planets.venus.network.PacketSimpleVenus;
import java.util.function.Supplier;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.asteroids.network.PacketSimpleAsteroids;
import micdoodle8.mods.galacticraft.planets.mars.network.PacketSimpleMars;
import net.minecraft.network.Connection;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkProtocol;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

public final class GalacticraftChannelHandler
{
    private final SimpleChannel channel;
    private final GalacticraftPacketHandler handler = new GalacticraftPacketHandler();

    private GalacticraftChannelHandler()
    {
        this.channel = ChannelBuilder.named(Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "main"))
                .networkProtocolVersion(2)
                .simpleChannel();
        this.register(0, PacketSimple.class, PacketSimple::new);
        this.register(1, PacketRotateRocket.class, PacketRotateRocket::new);
        this.register(2, PacketDynamic.class, PacketDynamic::new);
        this.register(3, PacketFluidNetworkUpdate.class, PacketFluidNetworkUpdate::new);
        this.register(4, PacketEntityUpdate.class, PacketEntityUpdate::new);
        this.register(5, PacketDynamicInventory.class, PacketDynamicInventory::new);
        this.register(6, PacketSimpleMars.class, PacketSimpleMars::new);
        this.register(7, PacketSimpleAsteroids.class, PacketSimpleAsteroids::new);
        this.register(8, PacketSimpleVenus.class, PacketSimpleVenus::new);
        this.channel.build();
    }

    private <T extends IPacket> void register(int id, Class<T> type, Supplier<T> factory)
    {
        this.channel.messageBuilder(type, id, NetworkProtocol.PLAY)
                .encoder(IPacket::encodeInto)
                .decoder(buffer -> {
                    T packet = factory.get();
                    packet.decodeInto(buffer);
                    return packet;
                })
                .consumerMainThread(this.handler::receive)
                .add();
    }

    public static GalacticraftChannelHandler init()
    {
        return new GalacticraftChannelHandler();
    }

    public void sendToAll(IPacket message)
    {
        this.channel.send(message, PacketDistributor.ALL.noArg());
    }

    public void sendTo(IPacket message, ServerPlayer player)
    {
        if (player.connection != null)
        {
            Connection connection = player.connection.getConnection();
            if (connection.isConnected())
            {
                this.channel.send(message, connection);
            }
        }
    }

    public void sendToAllAround(IPacket message, TargetPoint point)
    {
        for (ServerLevel level : GCCoreUtil.getWorldServerList())
        {
            if (GCCoreUtil.getDimensionID(level) == point.dimensionId())
            {
                this.channel.send(message, PacketDistributor.NEAR.with(new PacketDistributor.TargetPoint(
                        point.x(), point.y(), point.z(), point.radius(), level.dimension())));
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
                this.channel.send(message, PacketDistributor.DIMENSION.with(level.dimension()));
                return;
            }
        }
    }

    public void sendToServer(IPacket message)
    {
        if (FMLEnvironment.dist == Dist.CLIENT)
        {
            ClientPackets.send(this.channel, message);
        }
    }

    private static final class ClientPackets
    {
        private static void send(SimpleChannel channel, IPacket message)
        {
            var listener = net.minecraft.client.Minecraft.getInstance().getConnection();
            if (listener != null)
            {
                Connection connection = listener.getConnection();
                if (connection.isConnected())
                {
                    channel.send(message, connection);
                }
            }
        }
    }

    public record TargetPoint(int dimensionId, double x, double y, double z, double radius) { }
}
