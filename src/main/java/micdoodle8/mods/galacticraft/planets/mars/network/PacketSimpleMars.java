/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.network;

import net.minecraftforge.fml.LogicalSide;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntityAutoRocket.EnumAutoLaunch;
import micdoodle8.mods.galacticraft.core.network.NetworkUtil;
import micdoodle8.mods.galacticraft.core.network.PacketBase;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import micdoodle8.mods.galacticraft.planets.mars.inventory.ContainerLaunchController;
import micdoodle8.mods.galacticraft.core.inventory.ContainerRocketInventory;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityCargoRocket;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntitySlimeling;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityCryogenicChamber;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityLaunchController;
import micdoodle8.mods.galacticraft.planets.mars.util.MarsUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;

public class PacketSimpleMars extends PacketBase
{

    public static enum EnumSimplePacketMars
    {

        // SERVER
        S_UPDATE_SLIMELING_DATA(LogicalSide.SERVER, Integer.class, Integer.class, String.class),
        S_WAKE_PLAYER(LogicalSide.SERVER),
        S_UPDATE_ADVANCED_GUI(LogicalSide.SERVER, Integer.class, BlockPos.class, Integer.class),
        S_UPDATE_CARGO_ROCKET_STATUS(LogicalSide.SERVER, Integer.class, Integer.class),
        S_SWITCH_LAUNCH_CONTROLLER_GUI(LogicalSide.SERVER, BlockPos.class, Integer.class),
        // CLIENT
        C_OPEN_CUSTOM_GUI(LogicalSide.CLIENT, Integer.class, Integer.class, Integer.class),
        C_OPEN_CUSTOM_GUI_TILE(LogicalSide.CLIENT, Integer.class, Integer.class, BlockPos.class),
        C_BEGIN_CRYOGENIC_SLEEP(LogicalSide.CLIENT, BlockPos.class);

        private LogicalSide targetSide;
        private Class<?>[] decodeAs;

        private EnumSimplePacketMars(LogicalSide targetSide, Class<?>... decodeAs)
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

    private EnumSimplePacketMars type;
    private List<Object> data;

    public PacketSimpleMars()
    {
        super();
    }

    public PacketSimpleMars(EnumSimplePacketMars packetType, int dimID, Object[] data)
    {
        this(packetType, dimID, Arrays.asList(data));
    }

    public PacketSimpleMars(EnumSimplePacketMars packetType, int dimID, List<Object> data)
    {
        super(dimID);

        if (packetType.getDecodeClasses().length != data.size())
        {
            GalacticraftPlanets.logger.info("Mars Simple Packet found data length different than packet type: " + packetType.name());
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
        this.type = EnumSimplePacketMars.values()[buffer.readInt()];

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
            case C_OPEN_CUSTOM_GUI, C_OPEN_CUSTOM_GUI_TILE, C_BEGIN_CRYOGENIC_SLEEP:
                // Retain the packet ordinals for the Mars packet codec.
                break;
            default:
                break;
        }
    }

    @Override
    public void handleServerSide(Player player)
    {
        ServerPlayer playerBase = PlayerUtil.getPlayerBaseServerFromPlayer(player, false);

        switch (this.type)
        {
            case S_UPDATE_SLIMELING_DATA:
                Entity entity = player.level().getEntity((Integer) this.data.get(0));

                if (entity instanceof EntitySlimeling)
                {
                    EntitySlimeling slimeling = (EntitySlimeling) entity;

                    int subType = (Integer) this.data.get(1);

                    switch (subType)
                    {
                        case 0:
                            if (player == slimeling.getOwner() && !slimeling.level().isClientSide())
                            {
                                slimeling.setSittingAI(!slimeling.isInSittingPose());
                                slimeling.setJumping(false);
                                slimeling.getNavigation().stop();
                                slimeling.setTarget(null);
                            }
                            break;
                        case 1:
                            if (player == slimeling.getOwner() && !slimeling.level().isClientSide())
                            {
                                slimeling.slimelingName = (String) this.data.get(2);
                                slimeling.setSlimelingName(slimeling.slimelingName);
                            }
                            break;
                        case 2:
                            if (player == slimeling.getOwner() && !slimeling.level().isClientSide())
                            {
                                slimeling.age += 5000;
                            }
                            break;
                        case 3:
                            if (!slimeling.isInLove() && player == slimeling.getOwner() && !slimeling.level().isClientSide())
                            {
                                slimeling.setInLove(playerBase);
                            }
                            break;
                        case 4:
                            if (player == slimeling.getOwner() && !slimeling.level().isClientSide())
                            {
                                slimeling.attackDamage = Math.min(slimeling.attackDamage + 0.1F, 1.0F);
                            }
                            break;
                        case 5:
                            if (player == slimeling.getOwner() && !slimeling.level().isClientSide())
                            {
                                slimeling.setHealth(slimeling.getHealth() + 5.0F);
                            }
                            break;
                        case 6:
                            if (playerBase != null && slimeling.isOwnedBy(playerBase))
                            {
                                MarsUtil.openSlimelingInventory(playerBase, slimeling);
                            }
                            break;
                    }
                }
                break;
            case S_WAKE_PLAYER:
                if (playerBase != null && playerBase.getSleepingPos()
                    .map(pos -> playerBase.level().getBlockEntity(pos) instanceof TileEntityCryogenicChamber).orElse(false))
                {
                    playerBase.stopSleepInBed(true, true);
                }
                break;
            case S_UPDATE_ADVANCED_GUI:
                BlockPos controllerPos = (BlockPos) this.data.get(1);
                int operation = (Integer) this.data.get(0);
                if (operation == 5)
                {
                    if (player.level().getBlockEntity(controllerPos) instanceof TileEntityLaunchController controller)
                    {
                        controller.requiresClientUpdate = true;
                    }
                    break;
                }
                if (playerBase == null || !(playerBase.containerMenu instanceof ContainerLaunchController controllerMenu)
                    || !controllerMenu.getTile().getBlockPos().equals(controllerPos) || !controllerMenu.stillValid(playerBase))
                {
                    break;
                }
                TileEntityLaunchController controller = controllerMenu.getTile();
                if (!PlayerUtil.getName(playerBase).equals(controller.getOwnerName()))
                {
                    break;
                }
                int value = (Integer) this.data.get(2);
                switch (operation)
                {
                    case 0 -> controller.setFrequency(value);
                    case 1 ->
                    {
                        if (value >= 0 && value < EnumAutoLaunch.values().length)
                        {
                            controller.setLaunchDropdownSelection(value);
                        }
                    }
                    case 2 -> controller.setDestinationFrequency(value);
                    case 3 ->
                    {
                        if (controller.disableCooldown <= 0)
                        {
                            controller.launchPadRemovalDisabled = value == 1;
                        }
                    }
                    case 4 -> controller.setLaunchSchedulingEnabled(value == 1);
                }
                controller.setChanged();
                break;
            case S_UPDATE_CARGO_ROCKET_STATUS:
                if (playerBase != null && playerBase.containerMenu instanceof ContainerRocketInventory rocketMenu
                    && rocketMenu.stillValid(playerBase) && rocketMenu.getCargoRocket() != null
                    && rocketMenu.getCargoRocket().getId() == (Integer) this.data.get(0) && (Integer) this.data.get(1) == 0)
                {
                    EntityCargoRocket rocket = rocketMenu.getCargoRocket();
                    rocket.statusValid = rocket.checkLaunchValidity();
                }
                break;
            case S_SWITCH_LAUNCH_CONTROLLER_GUI:
                BlockPos pos = (BlockPos) this.data.get(0);
                if (playerBase != null && playerBase.containerMenu instanceof ContainerLaunchController menu
                    && menu.getTile().getBlockPos().equals(pos) && menu.stillValid(playerBase)
                    && PlayerUtil.getName(playerBase).equals(menu.getTile().getOwnerName()))
                {
                    switch ((Integer) this.data.get(1))
                    {
                        case 0 -> GCMachineMenus.openAdvancedLaunchController(playerBase, menu.getTile());
                        case 1 -> GCMachineMenus.openLaunchController(playerBase, menu.getTile());
                    }
                }
                break;
            default:
                break;
        }
    }
}
