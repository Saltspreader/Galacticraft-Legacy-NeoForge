/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.network;

import micdoodle8.mods.galacticraft.core.dimension.SpinManager;
import micdoodle8.mods.galacticraft.core.GCPermissions;
import micdoodle8.mods.galacticraft.core.client.gui.screen.GuiJoinSpaceRace;
import micdoodle8.mods.galacticraft.core.client.gui.screen.GuiNewSpaceRace;
import net.minecraft.client.CameraType;
import net.minecraft.world.SimpleMenuProvider;
import micdoodle8.mods.galacticraft.core.inventory.ContainerExtendedInventory;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.neoforged.fml.LogicalSide;
import net.minecraft.network.chat.Component;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Style;
import net.minecraft.ChatFormatting;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;


import micdoodle8.mods.galacticraft.api.galaxies.CelestialBody;
import micdoodle8.mods.galacticraft.api.galaxies.CelestialObject;
import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.galaxies.Satellite;
import micdoodle8.mods.galacticraft.api.item.EnumExtendedInventorySlot;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntityAutoRocket;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase.EnumLaunchPhase;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntityTieredRocket;
import micdoodle8.mods.galacticraft.api.recipe.ISchematicPage;
import micdoodle8.mods.galacticraft.api.recipe.SchematicRegistry;
import micdoodle8.mods.galacticraft.api.tile.IDisableableMachine;
import micdoodle8.mods.galacticraft.api.tile.ITileClientUpdates;
import micdoodle8.mods.galacticraft.api.transmission.tile.INetworkProvider;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.advancement.GCTriggers;
import micdoodle8.mods.galacticraft.core.blocks.BlockPanelLighting;
import micdoodle8.mods.galacticraft.core.blocks.BlockSpaceGlass;
import micdoodle8.mods.galacticraft.core.client.FootprintRenderer;
import micdoodle8.mods.galacticraft.core.client.fx.ParticleSparks;
import micdoodle8.mods.galacticraft.core.client.gui.screen.GuiCelestialSelection;
import micdoodle8.mods.galacticraft.core.client.sounds.GCSounds;
import micdoodle8.mods.galacticraft.core.command.CommandGCEnergyUnits;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRace;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRaceManager;
import micdoodle8.mods.galacticraft.core.dimension.SpaceStationWorldData;
import micdoodle8.mods.galacticraft.core.dimension.StationLevels;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseConductor;
import micdoodle8.mods.galacticraft.core.entities.EntityBuggy;
import micdoodle8.mods.galacticraft.core.entities.IBubbleProvider;
import micdoodle8.mods.galacticraft.core.entities.IControllableEntity;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerHandler;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStatsClient;
import micdoodle8.mods.galacticraft.core.fluid.FluidNetwork;
import micdoodle8.mods.galacticraft.core.inventory.ContainerSchematic;
import micdoodle8.mods.galacticraft.core.items.ItemParaChute;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.tick.KeyHandlerClient;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerClient;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerServer;
import micdoodle8.mods.galacticraft.core.tile.TileEntityAirLockController;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFluidPipe;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenSealer;
import micdoodle8.mods.galacticraft.core.tile.TileEntityTelemetry;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.MapUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import micdoodle8.mods.galacticraft.core.wrappers.FlagData;
import micdoodle8.mods.galacticraft.core.wrappers.Footprint;
import micdoodle8.mods.galacticraft.core.wrappers.PlayerGearData;
import micdoodle8.mods.galacticraft.core.wrappers.ScheduledDimensionChange;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import io.netty.buffer.ByteBuf;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;

public class PacketSimple extends PacketBase
{

    public enum EnumSimplePacket
    {

        // SERVER
        S_RESPAWN_PLAYER(LogicalSide.SERVER, String.class),
        S_TELEPORT_ENTITY(LogicalSide.SERVER, Integer.class),
        S_IGNITE_ROCKET(LogicalSide.SERVER),
        S_OPEN_SCHEMATIC_PAGE(LogicalSide.SERVER, Integer.class, Integer.class, Integer.class, Integer.class),
        S_OPEN_FUEL_GUI(LogicalSide.SERVER, String.class),
        S_UPDATE_SHIP_YAW(LogicalSide.SERVER, Float.class),
        S_UPDATE_SHIP_PITCH(LogicalSide.SERVER, Float.class),
        S_SET_ENTITY_FIRE(LogicalSide.SERVER, Integer.class),
        S_BIND_SPACE_STATION_ID(LogicalSide.SERVER, Integer.class),
        S_UNLOCK_NEW_SCHEMATIC(LogicalSide.SERVER),
        S_UPDATE_DISABLEABLE_BUTTON(LogicalSide.SERVER, BlockPos.class, Integer.class),
        S_ON_FAILED_CHEST_UNLOCK(LogicalSide.SERVER, Integer.class),
        S_RENAME_SPACE_STATION(LogicalSide.SERVER, String.class, Integer.class),
        S_OPEN_EXTENDED_INVENTORY(LogicalSide.SERVER),
        S_ON_ADVANCED_GUI_CLICKED_INT(LogicalSide.SERVER, Integer.class, BlockPos.class, Integer.class),
        S_ON_ADVANCED_GUI_CLICKED_STRING(LogicalSide.SERVER, Integer.class, BlockPos.class, String.class),
        S_UPDATE_SHIP_MOTION_Y(LogicalSide.SERVER, Integer.class, Boolean.class),
        S_START_NEW_SPACE_RACE(LogicalSide.SERVER, Integer.class, String.class, FlagData.class, Vector3.class, String[].class),
        S_REQUEST_FLAG_DATA(LogicalSide.SERVER, String.class),
        S_INVITE_RACE_PLAYER(LogicalSide.SERVER, String.class, Integer.class),
        S_REMOVE_RACE_PLAYER(LogicalSide.SERVER, String.class, Integer.class),
        S_ADD_RACE_PLAYER(LogicalSide.SERVER, String.class, Integer.class),
        S_COMPLETE_CBODY_HANDSHAKE(LogicalSide.SERVER, String[].class),
        S_REQUEST_GEAR_DATA1(LogicalSide.SERVER, UUID.class),
        S_REQUEST_GEAR_DATA2(LogicalSide.SERVER, UUID.class),
        S_REQUEST_OVERWORLD_IMAGE(LogicalSide.SERVER),
        S_REQUEST_MAP_IMAGE(LogicalSide.SERVER, Integer.class, Integer.class, Integer.class),
        S_REQUEST_PLAYERSKIN(LogicalSide.SERVER, String.class),
        S_BUILDFLAGS_UPDATE(LogicalSide.SERVER, Integer.class),
        S_CONTROL_ENTITY(LogicalSide.SERVER, Integer.class),
        S_NOCLIP_PLAYER(LogicalSide.SERVER, Boolean.class),
        S_REQUEST_DATA(LogicalSide.SERVER, Integer.class, BlockPos.class),
        S_UPDATE_CHECKLIST(LogicalSide.SERVER, CompoundTag.class),
        S_REQUEST_MACHINE_DATA(LogicalSide.SERVER, BlockPos.class),
        S_REQUEST_CONTAINER_SLOT_REFRESH(LogicalSide.SERVER, Integer.class),
        // CLIENT
        C_AIR_REMAINING(LogicalSide.CLIENT, Integer.class, Integer.class, String.class),
        C_UPDATE_DIMENSION_LIST(LogicalSide.CLIENT, String.class, String.class, Boolean.class),
        C_SPAWN_SPARK_PARTICLES(LogicalSide.CLIENT, BlockPos.class),
        C_UPDATE_GEAR_SLOT(LogicalSide.CLIENT, String.class, Integer.class, Integer.class, Integer.class),
        C_CLOSE_GUI(LogicalSide.CLIENT),
        C_RESET_THIRD_PERSON(LogicalSide.CLIENT),
        C_UPDATE_SPACESTATION_LIST(LogicalSide.CLIENT, Integer[].class),
        C_UPDATE_SPACESTATION_DATA(LogicalSide.CLIENT, Integer.class, CompoundTag.class),
        C_UPDATE_SPACESTATION_CLIENT_ID(LogicalSide.CLIENT, String.class),
        C_UPDATE_PLANETS_LIST(LogicalSide.CLIENT, Integer[].class),
        C_UPDATE_CONFIGS(
            LogicalSide.CLIENT,
            Integer.class,
            Double.class,
            Integer.class,
            Integer.class,
            Integer.class,
            String.class,
            Float.class,
            Float.class,
            Float.class,
            Float.class,
            Integer.class,
            String[].class),
        C_UPDATE_STATS(
            LogicalSide.CLIENT,
            Integer.class,
            String.class,
            Integer.class,
            String.class,
            Integer.class,
            String.class,
            Integer.class,
            String.class,
            Integer.class,
            String.class,
            Integer.class,
            Integer.class), // Note:
                            // Integer,
                            // PANELTYPES_LENGTH
                            // *
                            // <String,
                            // Integer>,
                            // Integer
                            // -
                            // see
                            // StatsCapability.getMiscNetworkedStats()
        C_ADD_NEW_SCHEMATIC(LogicalSide.CLIENT, Integer.class),
        C_UPDATE_SCHEMATIC_LIST(LogicalSide.CLIENT, Integer[].class),
        C_PLAY_SOUND_BOSS_DEATH(LogicalSide.CLIENT, Float.class),
        C_PLAY_SOUND_EXPLODE(LogicalSide.CLIENT),
        C_PLAY_SOUND_BOSS_LAUGH(LogicalSide.CLIENT),
        C_PLAY_SOUND_BOW(LogicalSide.CLIENT),
        C_UPDATE_OXYGEN_VALIDITY(LogicalSide.CLIENT, Boolean.class),
        C_OPEN_PARACHEST_GUI(LogicalSide.CLIENT, Integer.class, Integer.class, Integer.class),
        C_UPDATE_WIRE_BOUNDS(LogicalSide.CLIENT, BlockPos.class),
        C_OPEN_SPACE_RACE_GUI(LogicalSide.CLIENT),
        C_UPDATE_SPACE_RACE_DATA(LogicalSide.CLIENT, Integer.class, String.class, FlagData.class, Vector3.class, String[].class),
        C_OPEN_JOIN_RACE_GUI(LogicalSide.CLIENT, Integer.class),
        C_UPDATE_FOOTPRINT_LIST(LogicalSide.CLIENT, Long.class, Footprint[].class),
        C_UPDATE_DUNGEON_DIRECTION(LogicalSide.CLIENT, Float.class),
        C_FOOTPRINTS_REMOVED(LogicalSide.CLIENT, Long.class, BlockVec3.class),
        C_UPDATE_STATION_SPIN(LogicalSide.CLIENT, Float.class, Boolean.class),
        C_UPDATE_STATION_DATA(LogicalSide.CLIENT, Double.class, Double.class),
        C_UPDATE_STATION_BOX(LogicalSide.CLIENT, Integer.class, Integer.class, Integer.class, Integer.class, Integer.class, Integer.class),
        C_UPDATE_THERMAL_LEVEL(LogicalSide.CLIENT, Integer.class, Boolean.class),
        C_DISPLAY_ROCKET_CONTROLS(LogicalSide.CLIENT),
        C_GET_CELESTIAL_BODY_LIST(LogicalSide.CLIENT),
        C_UPDATE_ENERGYUNITS(LogicalSide.CLIENT, Integer.class),
        C_RESPAWN_PLAYER(LogicalSide.CLIENT, String.class, Integer.class, String.class, Integer.class),
        C_UPDATE_TELEMETRY(LogicalSide.CLIENT, BlockPos.class, String.class, Integer.class, Integer.class, Integer.class, Integer.class, Integer.class, String.class),
        C_SEND_PLAYERSKIN(LogicalSide.CLIENT, String.class, String.class, String.class, String.class),
        C_SEND_OVERWORLD_IMAGE(LogicalSide.CLIENT, Integer.class, Integer.class, byte[].class),
        C_RECOLOR_PIPE(LogicalSide.CLIENT, BlockPos.class),
        C_RECOLOR_ALL_GLASS(LogicalSide.CLIENT, Integer.class, Integer.class, Integer.class), // Number
                                                                                       // of
                                                                                       // integers
                                                                                       // to
                                                                                       // match
                                                                                       // number
                                                                                       // of
                                                                                       // different
                                                                                       // blocks
                                                                                       // of
                                                                                       // PLAIN
                                                                                       // glass
                                                                                       // individually
                                                                                       // instanced
                                                                                       // and
                                                                                       // registered
                                                                                       // in
                                                                                       // GCBlocks
        C_UPDATE_MACHINE_DATA(LogicalSide.CLIENT, BlockPos.class, Integer.class, Integer.class, Integer.class, Integer.class),
        C_SPAWN_HANGING_SCHEMATIC(LogicalSide.CLIENT, BlockPos.class, Integer.class, Integer.class, Integer.class),
        C_LEAK_DATA(LogicalSide.CLIENT, BlockPos.class, Integer[].class);

        private LogicalSide targetSide;
        private Class<?>[] decodeAs;

        EnumSimplePacket(LogicalSide targetSide, Class<?>... decodeAs)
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

    private EnumSimplePacket type;
    private List<Object> data;
    static private String spamCheckString;

    public PacketSimple()
    {
        super();
    }

    public PacketSimple(EnumSimplePacket packetType, int dimID, Object[] data)
    {
        this(packetType, dimID, Arrays.asList(data));
    }

    public PacketSimple(EnumSimplePacket packetType, Level world, Object[] data)
    {
        this(packetType, GCCoreUtil.getDimensionID(world), Arrays.asList(data));
    }

    public PacketSimple(EnumSimplePacket packetType, int dimID, List<Object> data)
    {
        super(dimID);
        if (packetType.getDecodeClasses().length != data.size())
        {
            GalacticraftCore.logger.info("Simple Packet Core found data length different than packet type");
            new RuntimeException().printStackTrace();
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
        this.type = EnumSimplePacket.values()[buffer.readInt()];

        try
        {
            if (this.type.getDecodeClasses().length > 0)
            {
                this.data = NetworkUtil.decodeData(this.type.getDecodeClasses(), buffer);
            }
            if (buffer.readableBytes() > 0 && buffer.writerIndex() < 0xfff00)
            {
                GalacticraftCore.logger.error("Galacticraft packet length problem for packet type " + this.type.toString());
            }
        } catch (Exception e)
        {
            System.err.println("[Galacticraft] Error handling simple packet type: " + this.type.toString() + " " + buffer.toString());
            e.printStackTrace();
            throw e;
        }
    }

    public LogicalSide getTargetSide()
    {
        return this.type.getTargetSide();
    }

    @Override
    public void handleClientSide(Player player)
    {
        ClientHandler.handle(this, player);
    }

    private static final class ClientHandler
    {
        private static void handle(PacketSimple packet, Player player)
        {
            LocalPlayer playerBaseClient = null;
            GCPlayerStatsClient stats = null;

            if (player instanceof LocalPlayer)
            {
                playerBaseClient = (LocalPlayer) player;
                stats = GCPlayerStatsClient.get(playerBaseClient);
            } else
            {
                if (packet.type != EnumSimplePacket.C_UPDATE_SPACESTATION_LIST && packet.type != EnumSimplePacket.C_UPDATE_PLANETS_LIST && packet.type != EnumSimplePacket.C_UPDATE_CONFIGS)
                {
                    return;
                }
            }

            switch (packet.type)
            {
                case C_AIR_REMAINING:
                    if (String.valueOf(packet.data.get(2)).equals(String.valueOf(PlayerUtil.getName(player))))
                    {
                        TickHandlerClient.airRemaining = (Integer) packet.data.get(0);
                        TickHandlerClient.airRemaining2 = (Integer) packet.data.get(1);
                    }
                    break;
                case C_UPDATE_DIMENSION_LIST:
                    if (String.valueOf(packet.data.get(0)).equals(PlayerUtil.getName(player)))
                    {
                        String dimensionList = (String) packet.data.get(1);
                        if (ConfigManagerCore.enableDebug)
                        {
                            if (!dimensionList.equals(PacketSimple.spamCheckString))
                            {
                                GalacticraftCore.logger.info("DEBUG info: " + dimensionList);
                                PacketSimple.spamCheckString = dimensionList;
                            }
                        }
                        final String[] destinations = dimensionList.split("\\?");
                        List<CelestialBody> possibleCelestialBodies = Lists.newArrayList();
                        Map<Integer, Map<String, GuiCelestialSelection.StationDataGUI>> spaceStationData = Maps.newHashMap();
    //                Map<String, String> spaceStationNames = Maps.newHashMap();
    //                Map<String, Integer> spaceStationIDs = Maps.newHashMap();
    //                Map<String, Integer> spaceStationHomes = Maps.newHashMap();

                        for (String str : destinations)
                        {
                            CelestialBody celestialBody = WorldUtil.getReachableCelestialBodiesForName(str);

                            if (celestialBody == null && str.contains("$"))
                            {
                                String[] values = str.split("\\$");

                                int homePlanetID = Integer.parseInt(values[4]);

                                for (Satellite satellite : GalaxyRegistry.getRegisteredSatellites().values())
                                {
                                    if (satellite.getParentPlanet().getDimensionID() == homePlanetID)
                                    {
                                        celestialBody = satellite;
                                        break;
                                    }
                                }

                                if (!spaceStationData.containsKey(homePlanetID))
                                {
                                    spaceStationData.put(homePlanetID, new HashMap<String, GuiCelestialSelection.StationDataGUI>());
                                }

                                spaceStationData.get(homePlanetID).put(values[1], new GuiCelestialSelection.StationDataGUI(values[2], Integer.parseInt(values[3])));

    //                        spaceStationNames.put(values[1], values[2]);
    //                        spaceStationIDs.put(values[1], Integer.parseInt(values[3]));
    //                        spaceStationHomes.put(values[1], Integer.parseInt(values[4]));
                            }

                            if (celestialBody != null)
                            {
                                possibleCelestialBodies.add(celestialBody);
                            }
                        }

                        if (Minecraft.getInstance().level != null)
                        {
                            if (!(Minecraft.getInstance().gui.screen() instanceof GuiCelestialSelection selection)
                                || selection.shouldCloseOnEsc())
                            {
                                GuiCelestialSelection gui = new GuiCelestialSelection(false, possibleCelestialBodies, (Boolean) packet.data.get(2));
                                gui.spaceStationMap = spaceStationData;
    //                        gui.spaceStationNames = spaceStationNames;
    //                        gui.spaceStationIDs = spaceStationIDs;
                                Minecraft.getInstance().gui.setScreen(gui);
                            } else
                            {
                                ((GuiCelestialSelection) Minecraft.getInstance().gui.screen()).possibleBodies = possibleCelestialBodies;
                                ((GuiCelestialSelection) Minecraft.getInstance().gui.screen()).spaceStationMap = spaceStationData;
    //                        ((GuiCelestialSelection) Minecraft.getInstance().gui.screen()).spaceStationNames = spaceStationNames;
    //                        ((GuiCelestialSelection) Minecraft.getInstance().gui.screen()).spaceStationIDs = spaceStationIDs;
                            }
                        }
                    }
                    break;
                case C_SPAWN_SPARK_PARTICLES:
                    BlockPos pos = (BlockPos) packet.data.get(0);
                    Minecraft mc = Minecraft.getInstance();

                    for (int i = 0; i < 4; i++)
                    {
                        if (mc.getCameraEntity() != null && mc.particleEngine != null && mc.level != null)
                        {
                            final ParticleSparks fx = new ParticleSparks(mc.level, pos.getX() - 0.15 + 0.5, pos.getY() + 1.2, pos.getZ() + 0.15 + 0.5,
                                mc.level.getRandom().nextDouble() / 20 - mc.level.getRandom().nextDouble() / 20, mc.level.getRandom().nextDouble() / 20 - mc.level.getRandom().nextDouble() / 20);

                            mc.particleEngine.add(fx);
                        }
                    }
                    break;
                case C_UPDATE_GEAR_SLOT:
                    int subtype = (Integer) packet.data.get(3);
                    String gearName = (String) packet.data.get(0);

                    Player gearDataPlayer = player.level().players().stream()
                        .filter(candidate -> PlayerUtil.getName(candidate).equals(gearName))
                        .findFirst().orElse(null);

                    if (gearDataPlayer != null)
                    {
                        PlayerGearData gearData = ClientProxyCore.playerItemData.get(PlayerUtil.getName(gearDataPlayer));
                        UUID gearDataPlayerID = gearDataPlayer.getUUID();

                        if (gearData == null)
                        {
                            gearData = new PlayerGearData(gearDataPlayer);
                            if (!ClientProxyCore.gearDataRequests.contains(gearDataPlayerID))
                            {
                                GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(PacketSimple.EnumSimplePacket.S_REQUEST_GEAR_DATA1, packet.getDimensionID(), new Object[]
                                {gearDataPlayerID}));
                                ClientProxyCore.gearDataRequests.add(gearDataPlayerID);
                            }
                        } else
                        {
                            ClientProxyCore.gearDataRequests.remove(gearDataPlayerID);
                        }

                        EnumExtendedInventorySlot type = EnumExtendedInventorySlot.values()[(Integer) packet.data.get(2)];
                        GCPlayerHandler.EnumModelPacketType typeChange = GCPlayerHandler.EnumModelPacketType.values()[(Integer) packet.data.get(1)];

                        switch (type)
                        {
                            case MASK:
                                gearData.setMask(subtype);
                                break;
                            case GEAR:
                                gearData.setGear(subtype);
                                break;
                            case LEFT_TANK:
                                gearData.setLeftTank(subtype);
                                break;
                            case RIGHT_TANK:
                                gearData.setRightTank(subtype);
                                break;
                            case PARACHUTE:
                                if (typeChange == GCPlayerHandler.EnumModelPacketType.ADD)
                                {
                                    String name;

                                    if (subtype != -1)
                                    {
                                        name = ItemParaChute.names[subtype];
                                        gearData.setParachute(Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/model/parachute/" + name + ".png"));
                                    }
                                } else
                                {
                                    gearData.setParachute(null);
                                }
                                break;
                            case FREQUENCY_MODULE:
                                gearData.setFrequencyModule(subtype);
                                break;
                            case THERMAL_HELMET:
                                gearData.setThermalPadding(0, subtype);
                                break;
                            case THERMAL_CHESTPLATE:
                                gearData.setThermalPadding(1, subtype);
                                break;
                            case THERMAL_LEGGINGS:
                                gearData.setThermalPadding(2, subtype);
                                break;
                            case THERMAL_BOOTS:
                                gearData.setThermalPadding(3, subtype);
                                break;
                            case SHIELD_CONTROLLER:
                                gearData.setShieldController(subtype);
                                break;
                            default:
                                break;
                        }

                        ClientProxyCore.playerItemData.put(gearName, gearData);
                    }

                    break;
                case C_CLOSE_GUI:
                    Minecraft.getInstance().gui.setScreen(null);
                    break;
                case C_RESET_THIRD_PERSON:
                    CameraType[] cameras = CameraType.values();
                    int previousCamera = stats.getThirdPersonView();
                    if (previousCamera >= 0 && previousCamera < cameras.length)
                    {
                        Minecraft.getInstance().options.setCameraType(cameras[previousCamera]);
                    }
                    break;
                case C_UPDATE_SPACESTATION_LIST:
                    WorldUtil.decodeSpaceStationListClient(packet.data);
                    break;
                case C_UPDATE_SPACESTATION_DATA:
                    SpaceStationWorldData var4 = SpaceStationWorldData.getMPSpaceStationData(player.level(), (Integer) packet.data.get(0), player);
                    if (var4 != null)
                    {
                        var4.readFromNBT((CompoundTag) packet.data.get(1));
                    }
                    break;
                case C_UPDATE_SPACESTATION_CLIENT_ID:
                    ClientProxyCore.clientSpaceStationID = WorldUtil.stringToSpaceStationData((String) packet.data.get(0));
                    break;
                case C_UPDATE_PLANETS_LIST:
                    WorldUtil.decodePlanetsListClient(packet.data);
                    break;
                case C_UPDATE_CONFIGS:
                    ConfigManagerCore.saveClientConfigOverrideable();
                    ConfigManagerCore.setConfigOverride(packet.data);
                    break;
                case C_ADD_NEW_SCHEMATIC:
                    final ISchematicPage page = SchematicRegistry.getMatchingRecipeForID((Integer) packet.data.get(0));
                    if (!stats.getUnlockedSchematics().contains(page))
                    {
                        stats.getUnlockedSchematics().add(page);
                    }
                    break;
                case C_UPDATE_SCHEMATIC_LIST:
                    for (Object o : packet.data)
                    {
                        Integer schematicID = (Integer) o;

                        if (schematicID != -2)
                        {
                            Collections.sort(stats.getUnlockedSchematics());

                            if (!stats.getUnlockedSchematics().contains(SchematicRegistry.getMatchingRecipeForID(schematicID)))
                            {
                                stats.getUnlockedSchematics().add(SchematicRegistry.getMatchingRecipeForID(schematicID));
                            }
                        }
                    }
                    break;
                case C_PLAY_SOUND_BOSS_DEATH:
                    player.playSound(GCSounds.bossDeath, 10.0F, (Float) packet.data.get(0));
                    break;
                case C_PLAY_SOUND_EXPLODE:
                    player.playSound(SoundEvents.GENERIC_EXPLODE.value(), 10.0F, 0.7F);
                    break;
                case C_PLAY_SOUND_BOSS_LAUGH:
                    player.playSound(GCSounds.bossLaugh, 10.0F, 0.2F);
                    break;
                case C_PLAY_SOUND_BOW:
                    player.playSound(SoundEvents.ARROW_SHOOT, 10.0F, 0.2F);
                    break;
                case C_UPDATE_OXYGEN_VALIDITY:
                    stats.setOxygenSetupValid((Boolean) packet.data.get(0));
                    break;
                case C_OPEN_PARACHEST_GUI:
                    // Retain the packet ordinal for the core packet codec.
                    break;
                case C_UPDATE_WIRE_BOUNDS:
                    BlockEntity tile = player.level().getBlockEntity((BlockPos) packet.data.get(0));

                    if (tile instanceof TileBaseConductor)
                    {
                        ((TileBaseConductor) tile).adjacentConnections = null;
                    }
                    break;
                case C_OPEN_SPACE_RACE_GUI:
                    if (Minecraft.getInstance().gui.screen() == null)
                    {
                        TickHandlerClient.spaceRaceGuiScheduled = false;
                        Minecraft.getInstance().gui.setScreen(new GuiNewSpaceRace(player));
                    } else
                    {
                        TickHandlerClient.spaceRaceGuiScheduled = true;
                    }
                    break;
                case C_UPDATE_SPACE_RACE_DATA:
                    Integer teamID = (Integer) packet.data.get(0);
                    String teamName = (String) packet.data.get(1);
                    FlagData flagData = (FlagData) packet.data.get(2);
                    Vector3 teamColor = (Vector3) packet.data.get(3);
                    List<String> playerList = new ArrayList<>();

                    for (int i = 4; i < packet.data.size(); i++)
                    {
                        String playerName = (String) packet.data.get(i);
                        ClientProxyCore.flagRequestsSent.remove(playerName);
                        playerList.add(playerName);
                    }

                    SpaceRace race = new SpaceRace(playerList, teamName, flagData, teamColor);
                    race.setSpaceRaceID(teamID);
                    SpaceRaceManager.addSpaceRace(race);
                    break;
                case C_OPEN_JOIN_RACE_GUI:
                    stats.setSpaceRaceInviteTeamID((Integer) packet.data.get(0));
                    if (player instanceof LocalPlayer localPlayer)
                    {
                        Minecraft.getInstance().gui.setScreen(new GuiJoinSpaceRace(localPlayer));
                    }
                    break;
                case C_UPDATE_DUNGEON_DIRECTION:
                    stats.setDungeonDirection((Float) packet.data.get(0));
                    break;
                case C_UPDATE_FOOTPRINT_LIST:
                    List<Footprint> printList = new ArrayList<>();
                    long chunkKey = (Long) packet.data.get(0);
                    for (int i = 1; i < packet.data.size(); i++)
                    {
                        Footprint print = (Footprint) packet.data.get(i);
                        if (!print.owner.equals(PlayerUtil.getName(player)))
                        {
                            printList.add(print);
                        }
                    }
                    FootprintRenderer.setFootprints(chunkKey, printList);
                    break;
                case C_FOOTPRINTS_REMOVED:
                    long chunkKey0 = (Long) packet.data.get(0);
                    BlockVec3 position = (BlockVec3) packet.data.get(1);
                    FootprintRenderer.removeAt(chunkKey0, GCCoreUtil.getDimensionID(playerBaseClient.level()), position.x, position.z);
                    break;
                case C_UPDATE_STATION_SPIN: {
                    SpinManager spin = SpinManager.get(playerBaseClient.level());
                    if (spin != null)
                    {
                        spin.setSpinRate((Float) packet.data.get(0), (Boolean) packet.data.get(1));
                    }
                    break;
                }
                case C_UPDATE_STATION_DATA: {
                    SpinManager spin = SpinManager.get(playerBaseClient.level());
                    if (spin != null)
                    {
                        spin.setSpinCentre((Double) packet.data.get(0), (Double) packet.data.get(1));
                    }
                    break;
                }
                case C_UPDATE_STATION_BOX: {
                    SpinManager spin = SpinManager.get(playerBaseClient.level());
                    if (spin != null)
                    {
                        spin.setSpinBox((Integer) packet.data.get(0), (Integer) packet.data.get(1), (Integer) packet.data.get(2),
                            (Integer) packet.data.get(3), (Integer) packet.data.get(4), (Integer) packet.data.get(5));
                    }
                    break;
                }
                case C_UPDATE_THERMAL_LEVEL:
                    stats.setThermalLevel((Integer) packet.data.get(0));
                    stats.setThermalLevelNormalising((Boolean) packet.data.get(1));
                    break;
                case C_DISPLAY_ROCKET_CONTROLS:
                    player.sendSystemMessage(Component.literal(Minecraft.getInstance().options.keyJump.getTranslatedKeyMessage().getString() + "  - " + GCCoreUtil.translate("gui.rocket.launch.name")));
                    player.sendSystemMessage(Component.literal(Minecraft.getInstance().options.keyLeft.getTranslatedKeyMessage().getString() + " / "
                        + Minecraft.getInstance().options.keyRight.getTranslatedKeyMessage().getString() + "  - " + GCCoreUtil.translate("gui.rocket.turn.name")));
                    player.sendSystemMessage(Component.literal(Minecraft.getInstance().options.keyUp.getTranslatedKeyMessage().getString() + " / "
                        + Minecraft.getInstance().options.keyDown.getTranslatedKeyMessage().getString() + "  - " + GCCoreUtil.translate("gui.rocket.updown.name")));
                    player.sendSystemMessage(Component.literal(KeyHandlerClient.openFuelGui.getTranslatedKeyMessage().getString() + "       - " + GCCoreUtil.translate("gui.rocket.inv.name")));
                    break;
                case C_GET_CELESTIAL_BODY_LIST:
                    String[] objKeys = GalaxyRegistry.getAllTransltionKeys();
                    GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(EnumSimplePacket.S_COMPLETE_CBODY_HANDSHAKE, packet.getDimensionID(), new Object[] {objKeys}));
                    break;
                case C_UPDATE_ENERGYUNITS:
                    CommandGCEnergyUnits.handleParamClientside((Integer) packet.data.get(0));
                    break;
                case C_RESPAWN_PLAYER:
                    // Legacy discriminator retained; Minecraft sends the respawn packet during server teleportation.
                    break;
                case C_UPDATE_STATS:
                    stats.setBuildFlags((Integer) packet.data.get(0));
                    BlockPanelLighting.updateClient(packet.data);
                    break;
                case C_UPDATE_TELEMETRY:
                    tile = player.level().getBlockEntity((BlockPos) packet.data.get(0));
                    if (tile instanceof TileEntityTelemetry)
                    {
                        ((TileEntityTelemetry) tile).receiveUpdate(packet.data, packet.getDimensionID());
                    }
                    break;
                case C_SEND_PLAYERSKIN:
                    String strName = (String) packet.data.get(0);
                    String s1 = (String) packet.data.get(1);
                    String s2 = (String) packet.data.get(2);
                    String strUUID = (String) packet.data.get(3);
                    PlayerUtil.receiveOtherPlayerSkin(strName, strUUID, new Property("textures", s1, s2));
                    break;
                case C_SEND_OVERWORLD_IMAGE:
                    try
                    {
                        int cx = (Integer) packet.data.get(0);
                        int cz = (Integer) packet.data.get(1);
                        byte[] bytes = (byte[]) packet.data.get(2);
                        MapUtil.receiveOverworldImageCompressed(cx, cz, bytes);
                    } catch (Exception e)
                    {
                        e.printStackTrace();
                    }
                    break;
                case C_RECOLOR_PIPE:
                    BlockEntity tileEntity = player.level().getBlockEntity((BlockPos) packet.data.get(0));
                    if (tileEntity instanceof TileEntityFluidPipe)
                    {
                        TileEntityFluidPipe pipe = (TileEntityFluidPipe) tileEntity;
                        pipe.getNetwork().split(pipe);
                        pipe.setNetwork(null);
                    }
                    break;
                case C_RECOLOR_ALL_GLASS:
                    BlockSpaceGlass.updateGlassColors((Integer) packet.data.get(0), (Integer) packet.data.get(1), (Integer) packet.data.get(2));
                    break;
                case C_UPDATE_MACHINE_DATA:
                    BlockEntity tile3 = player.level().getBlockEntity((BlockPos) packet.data.get(0));
                    if (tile3 instanceof ITileClientUpdates)
                    {
                        ((ITileClientUpdates) tile3).updateClient(packet.data);
                    }
                    break;
                case C_LEAK_DATA:
                    BlockEntity tile4 = player.level().getBlockEntity((BlockPos) packet.data.get(0));
                    if (tile4 instanceof TileEntityOxygenSealer)
                    {
                        ((ITileClientUpdates) tile4).updateClient(packet.data);
                    }
                    break;
                case C_SPAWN_HANGING_SCHEMATIC:
                    // Hanging schematics are now spawned by vanilla entity tracking.
                    break;
                default:
                    break;
            }
        }
    }

    @Override
    public void handleServerSide(Player player)
    {
        final ServerPlayer playerBase = PlayerUtil.getPlayerBaseServerFromPlayer(player, false);

        if (playerBase == null)
        {
            return;
        }

        final MinecraftServer server = playerBase.level().getServer();
        final GCPlayerStats stats = GCPlayerStats.get(playerBase);

        switch (this.type)
        {
            case S_RESPAWN_PLAYER:
                playerBase.connection.send(new ClientboundRespawnPacket(
                    playerBase.createCommonSpawnInfo(playerBase.level()), ClientboundRespawnPacket.KEEP_ALL_DATA));
                break;
            case S_TELEPORT_ENTITY:
                TickHandlerServer.scheduleNewDimensionChange(new ScheduledDimensionChange(playerBase, (int) PacketSimple.this.data.get(0)));
                break;
            case S_IGNITE_ROCKET:
            {
                if (stats == null || playerBase.isRemoved() || !(playerBase.getVehicle() instanceof EntityTieredRocket ship)
                    || !ship.isAlive() || ship.launchPhase != EnumLaunchPhase.UNIGNITED.ordinal())
                {
                    break;
                }

                if (ship.hasValidFuel())
                {
                    ItemStack parachute = stats.getExtendedInventory().getItem(4);
                    if ((parachute != null && parachute.getItem() instanceof ItemParaChute) || stats.getLaunchAttempts() > 0)
                    {
                        ship.igniteCheckingCooldown();
                        stats.setLaunchAttempts(0);
                    }
                    else if (stats.getChatCooldown() == 0)
                    {
                        playerBase.sendSystemMessage(Component.literal(GCCoreUtil.translate("gui.rocket.warning.noparachute")));
                        stats.setChatCooldown(80);
                        stats.setLaunchAttempts(1);
                    }
                }
                else if (stats.getChatCooldown() == 0)
                {
                    playerBase.sendSystemMessage(Component.literal(GCCoreUtil.translate("gui.rocket.warning.nofuel")));
                    stats.setChatCooldown(250);
                }
                break;
            }
            case S_OPEN_SCHEMATIC_PAGE:
                int pageId = (Integer) this.data.get(0);
                BlockPos bench = new BlockPos((Integer) this.data.get(1), (Integer) this.data.get(2), (Integer) this.data.get(3));
                if (GCMachineMenus.isWorkbenchUsable(playerBase, bench)
                    && (pageId == ConfigManagerCore.idSchematicRocketT1 || pageId == ConfigManagerCore.idSchematicAddSchematic
                        || stats != null && stats.getUnlockedSchematics().stream().anyMatch(page -> page != null && page.getPageID() == pageId)))
                {
                    GCMachineMenus.openSchematic(playerBase, bench, pageId);
                }
                break;
            case S_OPEN_FUEL_GUI:
                if (playerBase != null && player.getVehicle() instanceof EntityBuggy buggy)
                {
                    GCCoreUtil.openBuggyInv(playerBase, buggy, buggy.getBuggyType());
                } else if (playerBase != null && player.getVehicle() instanceof EntityTieredRocket rocket)
                {
                    GCMachineMenus.openCrewRocket(playerBase, rocket);
                }
                break;
            case S_UPDATE_SHIP_YAW:
                if (player.getVehicle() instanceof EntitySpaceshipBase)
                {
                    final EntitySpaceshipBase ship = (EntitySpaceshipBase) player.getVehicle();

                    if (ship != null)
                    {
                        ship.setYRot((Float) this.data.get(0));
                    }
                }
                break;
            case S_UPDATE_SHIP_PITCH:
                if (player.getVehicle() instanceof EntitySpaceshipBase)
                {
                    final EntitySpaceshipBase ship = (EntitySpaceshipBase) player.getVehicle();

                    if (ship != null)
                    {
                        ship.setXRot((Float) this.data.get(0));
                    }
                }
                break;
            case S_SET_ENTITY_FIRE:
                // Reserved for legacy packet numbering. Ignition cannot be requested by a client.
                break;
            case S_BIND_SPACE_STATION_ID:
                int homeID = (Integer) this.data.get(0);
                // Chunk generation can pump incoming packets while the server is iterating its levels.
                StationLevels.queueCreation(playerBase.level().getServer(), () -> createStation(playerBase, homeID));
                break;
            case S_UNLOCK_NEW_SCHEMATIC:
                final AbstractContainerMenu container = player.containerMenu;

                if (stats != null && container instanceof ContainerSchematic schematicContainer && schematicContainer.stillValid(playerBase))
                {

                    ItemStack stack = schematicContainer.craftMatrix.getItem(0);

                    if (!stack.isEmpty())
                    {
                        final ISchematicPage page = SchematicRegistry.getMatchingRecipeForItemStack(stack);

                        if (page != null && !stats.getUnlockedSchematics().contains(page))
                        {
                            SchematicRegistry.addUnlockedPage(playerBase, page);
                            if (!stats.getUnlockedSchematics().contains(page))
                            {
                                break;
                            }
                            SpaceRaceManager.teamUnlockSchematic(playerBase, stack);
                            stack.shrink(1);

                            schematicContainer.craftMatrix.setItem(0, stack);
                            schematicContainer.craftMatrix.setChanged();

                            GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_ADD_NEW_SCHEMATIC, getDimensionID(), new Object[]
                            {page.getPageID()}), playerBase);
                        }
                    }
                }
                break;
            case S_UPDATE_DISABLEABLE_BUTTON:
                final BlockEntity tileAt = player.level().getBlockEntity((BlockPos) this.data.get(0));

                if (tileAt instanceof IDisableableMachine)
                {
                    final IDisableableMachine machine = (IDisableableMachine) tileAt;

                    machine.setDisabled((Integer) this.data.get(1), !machine.getDisabled((Integer) this.data.get(1)));
                }
                break;
            case S_ON_FAILED_CHEST_UNLOCK:
                // Older clients sent this before the server validated their chest interaction.
                break;
            case S_RENAME_SPACE_STATION:
                final SpaceStationWorldData ssdata = SpaceStationWorldData.getStationData(playerBase.level(), (Integer) this.data.get(1), playerBase);

                if (ssdata != null && ssdata.getOwner().equalsIgnoreCase(PlayerUtil.getName(player)))
                {
                    ssdata.setSpaceStationName((String) this.data.get(0));
                    ssdata.setDirty();
                }
                break;
            case S_OPEN_EXTENDED_INVENTORY:
                playerBase.openMenu(new SimpleMenuProvider((id, inventory, viewer) ->
                    new ContainerExtendedInventory(id, viewer, stats.getExtendedInventory()), Component.translatable("container.inventory")));
                break;
            case S_ON_ADVANCED_GUI_CLICKED_INT:
                BlockEntity targetTile = player.level().getBlockEntity((BlockPos) this.data.get(1));
                int operation = (Integer) this.data.get(0);
                int setting = (Integer) this.data.get(2);
                if (operation == 6 && targetTile instanceof IBubbleProvider distributor)
                {
                    distributor.setBubbleVisible(setting == 1);
                }
                else if (targetTile instanceof TileEntityAirLockController airLock
                        && PlayerUtil.getName(player).equals(airLock.ownerName))
                {
                    if (operation < 0 || operation > 5 || setting < 0 || setting > (operation == 2 ? 3 : 1))
                    {
                        break;
                    }
                    boolean selected = setting == 1;
                    switch (operation)
                    {
                        case 0 -> airLock.redstoneActivation = selected;
                        case 1 -> airLock.playerDistanceActivation = selected;
                        case 2 -> airLock.playerDistanceSelection = setting;
                        case 3 -> airLock.playerNameMatches = selected;
                        case 4 -> airLock.invertSelection = selected;
                        case 5 -> {
                            airLock.lastHorizontalModeEnabled = airLock.horizontalModeEnabled;
                            airLock.horizontalModeEnabled = selected;
                        }
                    }
                    airLock.setChanged();
                }
                break;
            case S_ON_ADVANCED_GUI_CLICKED_STRING:
                BlockEntity namedTile = player.level().getBlockEntity((BlockPos) this.data.get(1));
                String targetName = (String) this.data.get(2);
                if ((Integer) this.data.get(0) == 0 && targetName.length() <= 16
                        && namedTile instanceof TileEntityAirLockController airLock
                        && PlayerUtil.getName(player).equals(airLock.ownerName))
                {
                    airLock.playerToOpenFor = targetName;
                    airLock.setChanged();
                }
                break;
            case S_UPDATE_SHIP_MOTION_Y:
                int entityID = (Integer) this.data.get(0);
                boolean up = (Boolean) this.data.get(1);

                Entity entity2 = player.level().getEntity(entityID);

                if (entity2 instanceof EntityAutoRocket autoRocket && player.getVehicle() == autoRocket
                    && autoRocket.launchPhase == EnumLaunchPhase.LANDING.ordinal())
                {
                    autoRocket.setDeltaMovement(autoRocket.getDeltaMovement().with(Direction.Axis.Y, autoRocket.getDeltaMovement().y + (up ? 0.02F : -0.02F)));
                }

                break;
            case S_START_NEW_SPACE_RACE:
                Integer teamID = (Integer) this.data.get(0);
                String teamName = (String) this.data.get(1);
                FlagData flagData = (FlagData) this.data.get(2);
                Vector3 teamColor = (Vector3) this.data.get(3);
                List<String> playerList = new ArrayList<>();

                for (int i = 4; i < this.data.size(); i++)
                {
                    playerList.add((String) this.data.get(i));
                }

                boolean previousData = SpaceRaceManager.getSpaceRaceFromID(teamID) != null;

                SpaceRace newRace = new SpaceRace(playerList, teamName, flagData, teamColor);

                if (teamID > 0)
                {
                    newRace.setSpaceRaceID(teamID);
                }

                SpaceRaceManager.addSpaceRace(newRace);

                if (previousData)
                {
                    SpaceRaceManager.sendSpaceRaceData(server, null, SpaceRaceManager.getSpaceRaceFromPlayer(PlayerUtil.getName(playerBase)));
                }
                break;
            case S_REQUEST_FLAG_DATA:
                SpaceRaceManager.sendSpaceRaceData(server, playerBase, SpaceRaceManager.getSpaceRaceFromPlayer((String) this.data.get(0)));
                break;
            case S_INVITE_RACE_PLAYER:
                ServerPlayer playerInvited = PlayerUtil.getPlayerBaseServerFromPlayerUsername(server, (String) this.data.get(0), true);
                if (playerInvited != null)
                {
                    Integer teamInvitedTo = (Integer) this.data.get(1);
                    SpaceRace race = SpaceRaceManager.getSpaceRaceFromID(teamInvitedTo);

                    if (race != null)
                    {
                        GCPlayerStats.get(playerInvited).setSpaceRaceInviteTeamID(teamInvitedTo);
                        String dA = EnumColor.DARK_AQUA.getCode();
                        String bG = EnumColor.BRIGHT_GREEN.getCode();
                        String dB = EnumColor.PURPLE.getCode();
                        String teamNameTotal = "";
                        String[] teamNameSplit = race.getTeamName().split(" ");
                        for (String teamNamePart : teamNameSplit)
                        {
                            teamNameTotal = teamNameTotal.concat(dB + teamNamePart + " ");
                        }
                        playerInvited.sendSystemMessage(Component.literal(dA + GCCoreUtil.translateWithFormat("gui.space_race.chat.invite_received", bG + PlayerUtil.getName(player) + dA) + "  "
                            + GCCoreUtil.translateWithFormat("gui.space_race.chat.to_join", teamNameTotal, EnumColor.AQUA + "/joinrace" + dA))
                                .setStyle(Style.EMPTY.withColor(ChatFormatting.DARK_AQUA)));
                    }
                }
                break;
            case S_REMOVE_RACE_PLAYER:
                Integer teamInvitedTo = (Integer) this.data.get(1);
                SpaceRace race = SpaceRaceManager.getSpaceRaceFromID(teamInvitedTo);

                if (race != null)
                {
                    String playerToRemove = (String) this.data.get(0);

                    if (!race.getPlayerNames().remove(playerToRemove))
                    {
                        player.sendSystemMessage(Component.literal(GCCoreUtil.translateWithFormat("gui.space_race.chat.not_found", playerToRemove)));
                    } else
                    {
                        SpaceRaceManager.onPlayerRemoval(server, playerToRemove, race);
                    }
                }
                break;
            case S_ADD_RACE_PLAYER:
                Integer teamToAddPlayer = (Integer) this.data.get(1);
                SpaceRace spaceRaceToAddPlayer = SpaceRaceManager.getSpaceRaceFromID(teamToAddPlayer);

                if (spaceRaceToAddPlayer != null)
                {
                    String playerToAdd = (String) this.data.get(0);

                    if (!spaceRaceToAddPlayer.getPlayerNames().contains(playerToAdd))
                    {
                        SpaceRace oldRace = null;
                        while ((oldRace = SpaceRaceManager.getSpaceRaceFromPlayer(playerToAdd)) != null)
                        {
                            SpaceRaceManager.removeSpaceRace(oldRace);
                        }

                        spaceRaceToAddPlayer.getPlayerNames().add(playerToAdd);
                        SpaceRaceManager.sendSpaceRaceData(server, null, spaceRaceToAddPlayer);

                        for (String member : spaceRaceToAddPlayer.getPlayerNames())
                        {
                            ServerPlayer memberObj = PlayerUtil.getPlayerForUsernameVanilla(server, member);

                            if (memberObj != null)
                            {
                                memberObj.sendSystemMessage(Component.literal(
                                    EnumColor.DARK_AQUA + GCCoreUtil.translateWithFormat("gui.space_race.chat.add_success", EnumColor.BRIGHT_GREEN + playerToAdd + EnumColor.DARK_AQUA))
                                        .setStyle(Style.EMPTY.withColor(ChatFormatting.DARK_AQUA)));
                            }
                        }
                    } else
                    {
                        player.sendSystemMessage(Component.literal(GCCoreUtil.translate("gui.space_race.chat.already_part")).setStyle(Style.EMPTY.withColor(ChatFormatting.DARK_RED)));
                    }
                }
                break;
            case S_COMPLETE_CBODY_HANDSHAKE:
                List<CelestialObject> clientObjects = new ArrayList<>();
                for (int i = 0; i < this.data.size(); i++)
                {
                    clientObjects.add(GalaxyRegistry.getCelestialObjectFromTranslationKey((String) this.data.get(i)));
                }
                List<CelestialObject> serverObjects = GalaxyRegistry.getAllRegisteredObjects();
                String missingObjects = "";

                for (CelestialObject celestialObject : serverObjects)
                {
                    if (!clientObjects.contains(celestialObject))
                    {
                        missingObjects = missingObjects.concat(celestialObject.getName() + "\n");
                    }
                }

                if (missingObjects.length() > 0)
                {
                    playerBase.connection.disconnect(Component.literal("Missing Galacticraft Celestial Objects:\n\n " + missingObjects));
                }

                break;
            case S_REQUEST_GEAR_DATA1:
            case S_REQUEST_GEAR_DATA2:
                UUID id = (UUID) this.data.get(0);
                if (id != null)
                {
                    Player otherPlayer = player.level().getPlayerByUUID(id);
                    if (otherPlayer instanceof ServerPlayer trackedPlayer)
                    {
                        GCPlayerStats trackedStats = GCPlayerStats.get(trackedPlayer);
                        if (trackedStats != null)
                        {
                            GCPlayerHandler.checkGear(trackedPlayer, trackedStats, true);
                        }
                    }
                }
                break;
            case S_BUILDFLAGS_UPDATE:
                stats.setBuildFlags((Integer) this.data.get(0));
                break;
            case S_REQUEST_OVERWORLD_IMAGE:
                MapUtil.sendOverworldToClient(playerBase);
                break;
            case S_REQUEST_MAP_IMAGE:
                int dim = (Integer) this.data.get(0);
                int cx = (Integer) this.data.get(1);
                int cz = (Integer) this.data.get(2);
                ServerLevel requestedLevel = WorldUtil.getWorldForDimensionServer(playerBase.level().getServer(), dim);
                if (requestedLevel != null)
                {
                    MapUtil.sendOrCreateMap(requestedLevel, cx, cz, playerBase);
                }
                break;
            case S_REQUEST_PLAYERSKIN:
                String strName = (String) this.data.get(0);
                ServerPlayer playerRequested = server.getPlayerList().getPlayerByName(strName);

                // Player not online
                if (playerRequested == null)
                {
                    return;
                }

                GameProfile gp = playerRequested.getGameProfile();
                if (gp == null)
                {
                    return;
                }

                Property property = (Property) Iterables.getFirst(gp.properties().get("textures"), (Object) null);
                if (property == null || property.signature() == null)
                {
                    return;
                }
                GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_SEND_PLAYERSKIN, getDimensionID(), new Object[]
                {strName, property.value(), property.signature(), playerRequested.getUUID().toString()}), playerBase);
                break;
            case S_CONTROL_ENTITY:
                if (player.getVehicle() != null && player.getVehicle() instanceof IControllableEntity)
                {
                    ((IControllableEntity) player.getVehicle()).pressKey((Integer) this.data.get(0));
                }
                break;
            case S_NOCLIP_PLAYER:
                // Legacy packet ID. A client cannot grant itself collision bypass.
                break;
            case S_REQUEST_DATA:
                ServerLevel requestLevel = playerBase.level();
                BlockPos requestedPosition = (BlockPos) this.data.get(1);
                if (GCCoreUtil.getDimensionID(requestLevel) == (Integer) this.data.get(0)
                    && requestLevel.hasChunkAt(requestedPosition)
                    && requestLevel.getBlockEntity(requestedPosition) instanceof INetworkProvider provider
                    && provider.getNetwork() instanceof FluidNetwork network)
                {
                    network.addUpdate(playerBase, requestedPosition);
                }
                break;
            case S_UPDATE_CHECKLIST:
                for (InteractionHand enumhand : InteractionHand.values())
                {
                    ItemStack stack = player.getItemInHand(enumhand);
                    if (stack != null && stack.getItem() == GCItems.prelaunchChecklist)
                    {
                        CompoundTag checklistData = (CompoundTag) this.data.get(0);
                        GCItemData.update(stack, data -> data.put("checklistData", checklistData.copy()));
                    }
                }
                break;
            case S_REQUEST_MACHINE_DATA:
                BlockEntity tile3 = player.level().getBlockEntity((BlockPos) this.data.get(0));
                if (tile3 instanceof ITileClientUpdates)
                {
                    ((ITileClientUpdates) tile3).sendUpdateToClient(playerBase);
                }
                break;
            case S_REQUEST_CONTAINER_SLOT_REFRESH:
                if (player.containerMenu.containerId == (Integer) this.data.get(0))
                {
                    player.containerMenu.broadcastFullState();
                }
                break;
            default:
                break;
        }
    }

    private static void createStation(ServerPlayer playerBase, int homeID)
    {
        GCPlayerStats stats = GCPlayerStats.get(playerBase);
        if (playerBase.isRemoved() || playerBase.hasDisconnected() || stats == null
            || ConfigManagerCore.disableSpaceStationCreation || !GCPermissions.canCreateStation(playerBase))
        {
            return;
        }
        SpaceStationWorldData.checkAllStations(playerBase, stats);
        int existingStation = stats.getSpaceStationDimensionData().getOrDefault(homeID, 0);
        var stationRecipe = WorldUtil.getSpaceStationRecipe(homeID);
        if ((existingStation == -1 || existingStation == 0) && stationRecipe != null
            && (playerBase.isCreative() || stationRecipe.matches(playerBase, false)) &&
            WorldUtil.bindSpaceStationToNewDimension(playerBase.level(), playerBase, homeID) != null)
        {
            if (!playerBase.isCreative())
            {
                stationRecipe.matches(playerBase, true);
            }
            GCTriggers.CREATE_SPACE_STATION.get().trigger(playerBase);
        }
    }

}
