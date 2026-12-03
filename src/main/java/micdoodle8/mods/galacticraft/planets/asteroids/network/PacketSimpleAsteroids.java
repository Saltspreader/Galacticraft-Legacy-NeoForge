/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.network;

import net.minecraftforge.fml.LogicalSide;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.network.NetworkUtil;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntityGrapple;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityShortRangeTelepad;
import micdoodle8.mods.galacticraft.planets.asteroids.inventory.ContainerShortRangeTelepad;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;

public class PacketSimpleAsteroids extends PacketBase
{

    public static enum EnumSimplePacketAsteroids
    {

        // SERVER
        S_UPDATE_ADVANCED_GUI(LogicalSide.SERVER, Integer.class, BlockPos.class, Integer.class),
        // CLIENT
        C_TELEPAD_SEND(LogicalSide.CLIENT, BlockVec3.class, Integer.class),
        C_UPDATE_GRAPPLE_POS(LogicalSide.CLIENT, Integer.class, Vector3.class);

        private LogicalSide targetSide;
        private Class<?>[] decodeAs;

        private EnumSimplePacketAsteroids(LogicalSide targetSide, Class<?>... decodeAs)
        {
            this.targetSide = targetSide;
            this.decodeAs = decodeAs;
        }

        public LogicalSide getTargetSide()
        {
            return this.targetSide;
        }

        public Class<?>[] getDecodeClasses()
        {
            return this.decodeAs;
        }
    }

    private EnumSimplePacketAsteroids type;
    private List<Object> data;

    public PacketSimpleAsteroids()
    {
        super();
    }

    public PacketSimpleAsteroids(EnumSimplePacketAsteroids packetType, int dimID, Object[] data)
    {
        this(packetType, dimID, Arrays.asList(data));
    }

    public PacketSimpleAsteroids(EnumSimplePacketAsteroids packetType, int dimID, List<Object> data)
    {
        super(dimID);

        if (packetType.getDecodeClasses().length != data.size())
        {
            GalacticraftPlanets.logger.info("Asteroids Simple Packet found data length different than packet type: " + packetType.name());
        }

        this.type = packetType;
        this.data = data;
    }

    @Override
    public void encodeInto(ByteBuf buffer)
    {
        super.encodeInto(buffer);
        buffer.writeInt(this.type.ordinal());

        try
        {
            NetworkUtil.encodeData(buffer, this.data);
        } catch (IOException e)
        {
            e.printStackTrace();
        }
    }

    @Override
    public void decodeInto(ByteBuf buffer)
    {
        super.decodeInto(buffer);
        this.type = EnumSimplePacketAsteroids.values()[buffer.readInt()];

        if (this.type.getDecodeClasses().length > 0)
        {
            this.data = NetworkUtil.decodeData(this.type.getDecodeClasses(), buffer);
        }
    }

    public LogicalSide getTargetSide()
    {
        return this.type.getTargetSide();
    }

    @Override
    public void handleClientSide(Player player)
    {
        switch (this.type)
        {
            case C_TELEPAD_SEND:
                Entity entity = player.level().getEntity((Integer) this.data.get(1));

                if (entity != null && entity instanceof LivingEntity)
                {
                    BlockVec3 pos = (BlockVec3) this.data.get(0);
                    entity.setPos(pos.x + 0.5, pos.y + 2.2, pos.z + 0.5);
                }
                break;
            case C_UPDATE_GRAPPLE_POS:
                entity = player.level().getEntity((Integer) this.data.get(0));
                if (entity != null && entity instanceof EntityGrapple)
                {
                    Vector3 vec = (Vector3) this.data.get(1);
                    entity.setPos(vec.x, vec.y, vec.z);
                }
                break;
            default:
                break;
        }
    }

    @Override
    public void handleServerSide(Player player)
    {
        if (this.type != EnumSimplePacketAsteroids.S_UPDATE_ADVANCED_GUI
            || !(player instanceof ServerPlayer serverPlayer)
            || !(serverPlayer.containerMenu instanceof ContainerShortRangeTelepad menu)
            || !menu.stillValid(serverPlayer))
        {
            return;
        }

        TileEntityShortRangeTelepad telepad = menu.getTile();
        if (!telepad.getBlockPos().equals(this.data.get(1)) || !PlayerUtil.getName(player).equals(telepad.getOwner()))
        {
            return;
        }

        int address = (Integer) this.data.get(2);
        switch ((Integer) this.data.get(0))
        {
            case 0 -> telepad.setAddress(address);
            case 1 -> telepad.setTargetAddress(address);
            default ->
            {
                return;
            }
        }
        telepad.setChanged();
    }
}
