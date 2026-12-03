/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.network;

import net.minecraftforge.fml.LogicalSide;
import java.io.IOException;
import java.util.ArrayList;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;


import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

/**
 * PacketDynamic is used for updating data for regularly updating Entities and
 * TileEntities Two types of PacketDynamic: Type 0: the identifier is an Entity
 * ID Type 1: the identifier is a TileEntity's BlockPos
 */
public class PacketDynamic extends PacketBase
{

    private int type;
    private Object identifier;
    private ArrayList<Object> sendData;
    private ByteBuf payloadData;

    public PacketDynamic()
    {
        super();
    }

    public PacketDynamic(Entity entity)
    {
        super(GCCoreUtil.getDimensionID(entity.level()));
        assert entity instanceof IPacketReceiver : "Entity does not implement " + IPacketReceiver.class.getSimpleName();
        this.type = 0;
        this.identifier = new Integer(entity.getId());
        this.sendData = new ArrayList<Object>();
        ((IPacketReceiver) entity).getNetworkedData(this.sendData);
    }

    public PacketDynamic(BlockEntity tile)
    {
        super(GCCoreUtil.getDimensionID(tile.getLevel()));
        assert tile instanceof IPacketReceiver : "TileEntity does not implement " + IPacketReceiver.class.getSimpleName();
        this.type = 1;
        this.identifier = tile.getBlockPos();
        this.sendData = new ArrayList<Object>();
        ((IPacketReceiver) tile).getNetworkedData(this.sendData);
    }

    public boolean isEmpty()
    {
        return sendData.isEmpty();
    }

    @Override
    public void encodeInto(ByteBuf buffer)
    {
        super.encodeInto(buffer);
        buffer.writeInt(this.type);

        switch (this.type)
        {
            case 0:
                buffer.writeInt((Integer) this.identifier);
                break;
            case 1:
                BlockPos bp = (BlockPos) this.identifier;
                buffer.writeInt(bp.getX());
                buffer.writeInt(bp.getY());
                buffer.writeInt(bp.getZ());
                break;
        }

        ByteBuf payloadData = Unpooled.buffer();

        try
        {
            NetworkUtil.encodeData(payloadData, this.sendData);
        } catch (IOException e)
        {
            e.printStackTrace();
        }

        int readableBytes = payloadData.readableBytes();
        buffer.writeInt(readableBytes);
        buffer.writeBytes(payloadData);
    }

    @Override
    public void decodeInto(ByteBuf buffer) throws IndexOutOfBoundsException
    {
        super.decodeInto(buffer);
        this.type = buffer.readInt();
//        World world = GalacticraftCore.proxy.getWorldForID(this.getDimensionID());
//
//        if (world == null)
//        {
//            GalacticraftCore.logger.error("Failed to get world for dimension ID: " + this.getDimensionID());
//        }
//
        switch (this.type)
        {
            case 0:
                this.identifier = new Integer(buffer.readInt());

                int length = buffer.readInt();
                payloadData = Unpooled.copiedBuffer(buffer.readBytes(length));
//                if (entity instanceof IPacketReceiver && buffer.readableBytes() > 0)
                break;
            case 1:
                this.identifier = new BlockPos(buffer.readInt(), buffer.readInt(), buffer.readInt());

                length = buffer.readInt();
                payloadData = Unpooled.copiedBuffer(buffer.readBytes(length));

                break;
        }
    }

    @Override
    public void handleClientSide(Player player)
    {
        this.handleData(LogicalSide.CLIENT, player);
    }

    @Override
    public void handleServerSide(Player player)
    {
        this.handleData(LogicalSide.SERVER, player);
    }

    private void handleData(LogicalSide side, Player player)
    {
        switch (this.type)
        {
            case 0:
                Entity entity = player.level().getEntity((Integer) this.identifier);

                if (entity instanceof IPacketReceiver)
                {
                    if (this.payloadData.readableBytes() > 0)
                    {
                        ((IPacketReceiver) entity).decodePacketdata(payloadData);
                    }

                    // Treat any packet received by a server from a client as an
                    // update request specifically to that client
                    if (side == LogicalSide.SERVER && player instanceof ServerPlayer && entity != null)
                    {
                        GalacticraftCore.packetPipeline.sendTo(new PacketDynamic(entity), (ServerPlayer) player);
                    }
                }
                break;

            case 1:
                BlockPos bp = (BlockPos) this.identifier;
                if (player.level().hasChunkAt(bp))
                {
                    BlockEntity tile = player.level().getBlockEntity(bp);

                    if (tile instanceof IPacketReceiver)
                    {
                        if (this.payloadData.readableBytes() > 0)
                        {
                            ((IPacketReceiver) tile).decodePacketdata(payloadData);
                        }

                        // Treat any packet received by a server from a client
                        // as an update request specifically to that client
                        if (side == LogicalSide.SERVER && player instanceof ServerPlayer && tile != null)
                        {
                            GalacticraftCore.packetPipeline.sendTo(new PacketDynamic(tile), (ServerPlayer) player);
                        }
                    }
                }
                break;
        }
    }
}
