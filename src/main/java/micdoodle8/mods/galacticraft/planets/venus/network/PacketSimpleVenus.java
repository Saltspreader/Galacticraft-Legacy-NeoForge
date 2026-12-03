/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.network;

import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.LogicalSide;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import micdoodle8.mods.galacticraft.core.network.NetworkUtil;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityLaserTurret;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;

public class PacketSimpleVenus extends PacketBase
{

    public static enum EnumSimplePacketVenus
    {

        // SERVER
        S_UPDATE_ADVANCED_GUI(LogicalSide.SERVER, Integer.class, BlockPos.class, Integer.class),
        S_OPEN_LASER_TURRET_GUI(LogicalSide.SERVER, BlockPos.class),
        S_MODIFY_LASER_TARGET(LogicalSide.SERVER, Integer.class, BlockPos.class, String.class);
        // CLIENT

        private LogicalSide targetSide;
        private Class<?>[] decodeAs;

        private EnumSimplePacketVenus(LogicalSide targetSide, Class<?>... decodeAs)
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

    private EnumSimplePacketVenus type;
    private List<Object> data;

    public PacketSimpleVenus()
    {
        super();
    }

    public PacketSimpleVenus(EnumSimplePacketVenus packetType, int dimID, Object[] data)
    {
        this(packetType, dimID, Arrays.asList(data));
    }

    public PacketSimpleVenus(EnumSimplePacketVenus packetType, int dimID, List<Object> data)
    {
        super(dimID);

        if (packetType.getDecodeClasses().length != data.size())
        {
            GalacticraftPlanets.logger.info("Venus Simple Packet found data length different than packet type: " + packetType.name());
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
        this.type = EnumSimplePacketVenus.values()[buffer.readInt()];

        if (this.type.getDecodeClasses().length > 0)
        {
            this.data = NetworkUtil.decodeData(this.type.getDecodeClasses(), buffer);
        }
    }

    @Override
    public void handleClientSide(Player player)
    {

    }

    @Override
    public void handleServerSide(Player player)
    {
        switch (this.type)
        {
            case S_UPDATE_ADVANCED_GUI:
                BlockPos settingsPos = (BlockPos) this.data.get(1);
                if (player.distanceToSqr(Vec3.atCenterOf(settingsPos)) <= 64
                    && player.level().getBlockEntity(settingsPos) instanceof TileEntityLaserTurret turret
                    && player.getUUID().equals(turret.getOwnerUUID()))
                {
                    int value = (Integer) this.data.get(2);
                    switch ((Integer) this.data.get(0))
                    {
                        case 0 -> turret.blacklistMode = value != 0;
                        case 1 -> turret.targetMeteors = value != 0;
                        case 2 -> turret.alwaysIgnoreSpaceRace = value != 0;
                        case 3 -> turret.priorityClosest = Math.max(0, value);
                        case 4 -> turret.priorityLowestHealth = Math.max(0, value);
                        case 5 -> turret.priorityHighestHealth = Math.max(0, value);
                    }
                    turret.setChanged();
                }
                break;
            case S_OPEN_LASER_TURRET_GUI:
                BlockPos pos = (BlockPos) this.data.get(0);
                if (player instanceof ServerPlayer viewer && player.distanceToSqr(Vec3.atCenterOf(pos)) <= 64
                    && player.level().getBlockEntity(pos) instanceof TileEntityLaserTurret turret)
                {
                    GCMachineMenus.openLaserTurret(viewer, turret);
                }
                break;
            case S_MODIFY_LASER_TARGET:
                BlockEntity tile1 = player.level().getBlockEntity((BlockPos) this.data.get(1));

                switch ((Integer) this.data.get(0))
                {
                    case 0:
                        if (tile1 instanceof TileEntityLaserTurret)
                        {
                            ((TileEntityLaserTurret) tile1).addPlayer((String) this.data.get(2));
                        }
                        break;
                    case 1:
                        if (tile1 instanceof TileEntityLaserTurret)
                        {
                            ((TileEntityLaserTurret) tile1).addEntity(Identifier.parse((String) this.data.get(2)));
                        }
                        break;
                    case 2:
                        if (tile1 instanceof TileEntityLaserTurret)
                        {
                            ((TileEntityLaserTurret) tile1).removePlayer((String) this.data.get(2));
                        }
                        break;
                    case 3:
                        if (tile1 instanceof TileEntityLaserTurret)
                        {
                            ((TileEntityLaserTurret) tile1).removeEntity(Identifier.parse((String) this.data.get(2)));
                        }
                        break;
                }
                break;
            default:
                break;
        }
    }
}
