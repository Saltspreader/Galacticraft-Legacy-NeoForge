/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities.player;

import micdoodle8.mods.galacticraft.core.dimension.GCWorldProperties;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.bus.EventBus;
import net.minecraftforge.eventbus.api.event.MutableEvent;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.Map.Entry;
import java.util.UUID;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Prediction;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.server.MinecraftServer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import micdoodle8.mods.galacticraft.core.network.GalacticraftChannelHandler.TargetPoint;
import micdoodle8.mods.galacticraft.core.GCPermissions;

import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.event.oxygen.GCCoreOxygenSuffocationEvent;
import micdoodle8.mods.galacticraft.api.item.EnumExtendedInventorySlot;
import micdoodle8.mods.galacticraft.api.item.IArmorCorrosionResistant;
import micdoodle8.mods.galacticraft.api.item.IHoldableItem;
import micdoodle8.mods.galacticraft.api.item.IItemThermal;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntityAutoRocket;
import micdoodle8.mods.galacticraft.api.recipe.ISchematicPage;
import micdoodle8.mods.galacticraft.api.recipe.SchematicRegistry;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.api.world.ITeleportType;
import micdoodle8.mods.galacticraft.api.world.IZeroGDimension;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.blocks.BlockBasicMoon;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRace;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRaceManager;
import micdoodle8.mods.galacticraft.core.dimension.SpinManager;
import micdoodle8.mods.galacticraft.core.dimension.GCOrbit;
import micdoodle8.mods.galacticraft.core.entities.EntityCelestialFake;
import micdoodle8.mods.galacticraft.core.entities.EntityLanderBase;
import micdoodle8.mods.galacticraft.core.entities.EntityMeteor;
import micdoodle8.mods.galacticraft.core.entities.EntityParachest;
import micdoodle8.mods.galacticraft.core.items.ItemParaChute;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerServer;
import micdoodle8.mods.galacticraft.core.tile.TileEntityTelemetry;
import micdoodle8.mods.galacticraft.core.util.ColorUtil;
import micdoodle8.mods.galacticraft.core.util.CompatibilityManager;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.DamageSourceGC;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.OxygenUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import micdoodle8.mods.galacticraft.core.world.gen.dungeon.DungeonPlacement;
import micdoodle8.mods.galacticraft.core.wrappers.Footprint;
import micdoodle8.mods.galacticraft.planets.asteroids.items.ItemArmorAsteroids;
import micdoodle8.mods.galacticraft.planets.venus.VenusItems;

public class GCPlayerHandler
{

    private static final int              OXYGENHEIGHTLIMIT = 450;
    public static final int               GEAR_NOT_PRESENT  = -1;

    private List<ItemStack>               itemChangesPre    = new ArrayList<>(6);
    private List<ItemStack>               itemChangesPost   = new ArrayList<>(6);
    private static HashMap<UUID, Integer> deathTimes        = new HashMap<>();

    public void onPlayerLogin(PlayerLoggedInEvent event)
    {
        if (event.getEntity() instanceof ServerPlayer player)
        {
            this.onPlayerLogin(player);
        }
    }

    public void onPlayerCloned(PlayerEvent.Clone event)
    {
        GCPlayerStats oldStats = GCPlayerStats.get(event.getOriginal());
        GCPlayerStats newStats = GCPlayerStats.get(event.getEntity());
        if (oldStats == null || newStats == null || !(event.getOriginal().level() instanceof ServerLevel))
        {
            return;
        }
        newStats.copyFrom(oldStats, !event.isWasDeath() || ((ServerLevel) event.getOriginal().level()).getGameRules().get(GameRules.KEEP_INVENTORY));
        if (event.getOriginal() instanceof ServerPlayer && event.getEntity() instanceof ServerPlayer)
        {
            TileEntityTelemetry.updateLinkedPlayer((ServerPlayer) event.getOriginal(), (ServerPlayer) event.getEntity());
        }
        if (event.isWasDeath() && event.getOriginal() instanceof ServerPlayer)
        {
            UUID uu = event.getOriginal().getUUID();
            if (GCWorldProperties.isSpace(event.getOriginal().level()))
            {
                Integer timeA = deathTimes.get(uu);
                int bb = ((ServerLevel) event.getOriginal().level()).getServer().getTickCount();
                if (timeA != null && (bb - timeA) < 1500)
                {
                    String msg = EnumColor.YELLOW + GCCoreUtil.translate("commands.gchouston.help.1") + " " + EnumColor.WHITE + GCCoreUtil.translate("commands.gchouston.help.2");
                    event.getOriginal().sendSystemMessage(Component.literal(msg));
                }
                deathTimes.put(uu, bb);
            }
            else
            {
                deathTimes.remove(uu);
            }
        }
    }

    public void onAttachCapability(AttachCapabilitiesEvent.Entities event)
    {
        if (event.getObject() instanceof ServerPlayer player)
        {
            CapabilityProviderStats provider = new CapabilityProviderStats(player);
            event.addCapability(GCCapabilities.GC_PLAYER_PROP, provider);
            event.addListener(provider::invalidate);
        }
    }

    //    //    public void onEntityConstructing(EntityEvent.EntityConstructing event)
    //    {
    //        if (event.getEntity() instanceof EntityPlayerMP && GCPlayerStats.get((EntityPlayerMP) event.getEntity()) == null)
    //        {
    //            GCPlayerStats.register((EntityPlayerMP) event.getEntity());
    //        }
    //
    //        if (event.entity instanceof EntityPlayer && event.entity.world.isClientSide())
    //        {
    //            this.onEntityConstructingClient(event);
    //        }
    //    }
    //
    //    @SideOnly(Side.CLIENT)
    //    public void onEntityConstructingClient(EntityEvent.EntityConstructing event)
    //    {
    //        if (event.getEntity() instanceof EntityPlayerSP)
    //        {
    //            if (GCPlayerStatsClient.get((EntityPlayerSP) event.getEntity()) == null)
    //            {
    //                GCPlayerStatsClient.register((EntityPlayerSP) event.getEntity());
    //            }
    //
    //            Minecraft.getMinecraft().gameSettings.sendSettingsToServer();
    //        }
    //    }

    private void onPlayerLogin(ServerPlayer player)
    {
        //        GCPlayerStats oldData = this.playerStatsMap.remove(player.getPersistentID());
        //        if (oldData != null)
        //        {
        //            oldData.saveNBTData(player.getEntityData());
        //        }

        GCPlayerStats stats = GCPlayerStats.get(player);

        GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_GET_CELESTIAL_BODY_LIST, GCCoreUtil.getDimensionID(player.level()), new Object[] {}), player);
        int repeatCount = stats.getBuildFlags() >> 9;
        if (repeatCount < 3)
        {
            stats.setBuildFlags(stats.getBuildFlags() & 1536);
        }
        GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_UPDATE_STATS, GCCoreUtil.getDimensionID(player.level()), stats.getMiscNetworkedStats()), player);
        ColorUtil.sendUpdatedColorsToPlayer(stats);
    }

    //    private void onPlayerLogout(EntityPlayerMP player)
    //    {
    //    }
    //
    //    private void onPlayerRespawn(EntityPlayerMP player)
    //    {
    //        GCPlayerStats oldData = this.playerStatsMap.remove(player.getPersistentID());
    //        GCPlayerStats stats = GCPlayerStats.get(player);
    //
    //        if (oldData != null)
    //        {
    //            stats.copyFrom(oldData, false);
    //        }
    //
    //        stats.player = new WeakReference<EntityPlayerMP>(player);
    //    }

    public static void checkGear(ServerPlayer player, GCPlayerStats stats, boolean forceSend)
    {
        stats.setMaskInSlot(stats.getExtendedInventory().getItem(0));
        stats.setGearInSlot(stats.getExtendedInventory().getItem(1));
        stats.setTankInSlot1(stats.getExtendedInventory().getItem(2));
        stats.setTankInSlot2(stats.getExtendedInventory().getItem(3));
        stats.setParachuteInSlot(stats.getExtendedInventory().getItem(4));
        stats.setFrequencyModuleInSlot(stats.getExtendedInventory().getItem(5));
        stats.setThermalHelmetInSlot(stats.getExtendedInventory().getItem(6));
        stats.setThermalChestplateInSlot(stats.getExtendedInventory().getItem(7));
        stats.setThermalLeggingsInSlot(stats.getExtendedInventory().getItem(8));
        stats.setThermalBootsInSlot(stats.getExtendedInventory().getItem(9));
        stats.setShieldControllerInSlot(stats.getExtendedInventory().getItem(10));
        //

        if (stats.getFrequencyModuleInSlot() != stats.getLastFrequencyModuleInSlot() || forceSend)
        {
            if (player.level().getServer() != null)
            {
                if (stats.getFrequencyModuleInSlot().isEmpty())
                {
                    GCPlayerHandler.sendGearUpdatePacket(player, EnumModelPacketType.REMOVE, EnumExtendedInventorySlot.FREQUENCY_MODULE);
                    TileEntityTelemetry.frequencyModulePlayer(stats.getLastFrequencyModuleInSlot(), player, true);
                }
                else
                {
                    int gearID = GalacticraftRegistry.findMatchingGearID(stats.getFrequencyModuleInSlot(), EnumExtendedInventorySlot.FREQUENCY_MODULE);

                    if (gearID >= 0)
                    {
                        GCPlayerHandler.sendGearUpdatePacket(player, EnumModelPacketType.ADD, EnumExtendedInventorySlot.FREQUENCY_MODULE, gearID);
                        if (stats.getFrequencyModuleInSlot() != stats.getLastFrequencyModuleInSlot())
                        {
                            TileEntityTelemetry.frequencyModulePlayer(stats.getLastFrequencyModuleInSlot(), player, true);
                            TileEntityTelemetry.frequencyModulePlayer(stats.getFrequencyModuleInSlot(), player, false);
                        }
                    }
                }
            }

            stats.setLastFrequencyModuleInSlot(stats.getFrequencyModuleInSlot());
        }

        //

        if (stats.getMaskInSlot() != stats.getLastMaskInSlot() || forceSend)
        {
            if (stats.getMaskInSlot().isEmpty())
            {
                GCPlayerHandler.sendGearUpdatePacket(player, EnumModelPacketType.REMOVE, EnumExtendedInventorySlot.MASK);
            }
            else if (stats.getLastMaskInSlot().isEmpty() || forceSend)
            {
                int gearID = GalacticraftRegistry.findMatchingGearID(stats.getMaskInSlot(), EnumExtendedInventorySlot.MASK);

                if (gearID >= 0)
                {
                    GCPlayerHandler.sendGearUpdatePacket(player, EnumModelPacketType.ADD, EnumExtendedInventorySlot.MASK, gearID);
                }
            }

            stats.setLastMaskInSlot(stats.getMaskInSlot());
        }

        //

        if (stats.getGearInSlot() != stats.getLastGearInSlot() || forceSend)
        {
            if (stats.getGearInSlot().isEmpty())
            {
                GCPlayerHandler.sendGearUpdatePacket(player, EnumModelPacketType.REMOVE, EnumExtendedInventorySlot.GEAR);
            }
            else if (stats.getGearInSlot().getItem() == GCItems.oxygenGear && (stats.getLastGearInSlot().isEmpty() || forceSend))
            {
                int gearID = GalacticraftRegistry.findMatchingGearID(stats.getGearInSlot(), EnumExtendedInventorySlot.GEAR);

                if (gearID >= 0)
                {
                    GCPlayerHandler.sendGearUpdatePacket(player, EnumModelPacketType.ADD, EnumExtendedInventorySlot.GEAR, gearID);
                }
            }

            stats.setLastGearInSlot(stats.getGearInSlot());
        }

        //

        if (stats.getTankInSlot1() != stats.getLastTankInSlot1() || forceSend)
        {
            if (stats.getTankInSlot1().isEmpty())
            {
                GCPlayerHandler.sendGearUpdatePacket(player, EnumModelPacketType.REMOVE, EnumExtendedInventorySlot.LEFT_TANK);
                stats.setAirRemaining(0);
                GCPlayerHandler.sendAirRemainingPacket(player, stats);
            }
            else if (stats.getLastTankInSlot1().isEmpty() || forceSend)
            {
                int gearID = GalacticraftRegistry.findMatchingGearID(stats.getTankInSlot1(), EnumExtendedInventorySlot.LEFT_TANK);

                if (gearID >= 0)
                {
                    GCPlayerHandler.sendGearUpdatePacket(player, EnumModelPacketType.ADD, EnumExtendedInventorySlot.LEFT_TANK, gearID);
                }
                if (!stats.getMaskInSlot().isEmpty() && !stats.getGearInSlot().isEmpty())
                {
                    stats.setAirRemaining(stats.getTankInSlot1().getMaxDamage() - GCItemData.variant(stats.getTankInSlot1()));
                    GCPlayerHandler.sendAirRemainingPacket(player, stats);
                }
            }
            // if the else is reached then both tankInSlot and lastTankInSlot
            // are non-null
            else if (stats.getTankInSlot1().getItem() != stats.getLastTankInSlot1().getItem())
            {
                int gearID = GalacticraftRegistry.findMatchingGearID(stats.getTankInSlot1(), EnumExtendedInventorySlot.LEFT_TANK);

                if (gearID >= 0)
                {
                    GCPlayerHandler.sendGearUpdatePacket(player, EnumModelPacketType.ADD, EnumExtendedInventorySlot.LEFT_TANK, gearID);
                }
                if (!stats.getMaskInSlot().isEmpty() && !stats.getGearInSlot().isEmpty())
                {
                    stats.setAirRemaining(stats.getTankInSlot1().getMaxDamage() - GCItemData.variant(stats.getTankInSlot1()));
                    GCPlayerHandler.sendAirRemainingPacket(player, stats);
                }
            }

            stats.setLastTankInSlot1(stats.getTankInSlot1());
        }

        //

        if (stats.getTankInSlot2() != stats.getLastTankInSlot2() || forceSend)
        {
            if (stats.getTankInSlot2().isEmpty())
            {
                GCPlayerHandler.sendGearUpdatePacket(player, EnumModelPacketType.REMOVE, EnumExtendedInventorySlot.RIGHT_TANK);
                stats.setAirRemaining2(0);
                GCPlayerHandler.sendAirRemainingPacket(player, stats);
            }
            else if (stats.getLastTankInSlot2().isEmpty() || forceSend)
            {
                int gearID = GalacticraftRegistry.findMatchingGearID(stats.getTankInSlot2(), EnumExtendedInventorySlot.RIGHT_TANK);

                if (gearID >= 0)
                {
                    GCPlayerHandler.sendGearUpdatePacket(player, EnumModelPacketType.ADD, EnumExtendedInventorySlot.RIGHT_TANK, gearID);
                }
                if (!stats.getMaskInSlot().isEmpty() && !stats.getGearInSlot().isEmpty())
                {
                    stats.setAirRemaining2(stats.getTankInSlot2().getMaxDamage() - GCItemData.variant(stats.getTankInSlot2()));
                    GCPlayerHandler.sendAirRemainingPacket(player, stats);
                }
            }
            // if the else is reached then both tankInSlot and lastTankInSlot
            // are non-null
            else if (stats.getTankInSlot2().getItem() != stats.getLastTankInSlot2().getItem())
            {
                int gearID = GalacticraftRegistry.findMatchingGearID(stats.getTankInSlot2(), EnumExtendedInventorySlot.RIGHT_TANK);

                if (gearID >= 0)
                {
                    GCPlayerHandler.sendGearUpdatePacket(player, EnumModelPacketType.ADD, EnumExtendedInventorySlot.RIGHT_TANK, gearID);
                }
                if (!stats.getMaskInSlot().isEmpty() && !stats.getGearInSlot().isEmpty())
                {
                    stats.setAirRemaining2(stats.getTankInSlot2().getMaxDamage() - GCItemData.variant(stats.getTankInSlot2()));
                    GCPlayerHandler.sendAirRemainingPacket(player, stats);
                }
            }

            stats.setLastTankInSlot2(stats.getTankInSlot2());
        }

        //

        if (stats.getParachuteInSlot() != stats.getLastParachuteInSlot() || forceSend)
        {
            if (stats.isUsingParachute())
            {
                if (stats.getParachuteInSlot().isEmpty())
                {
                    GCPlayerHandler.sendGearUpdatePacket(player, EnumModelPacketType.REMOVE, EnumExtendedInventorySlot.PARACHUTE);
                }
                else if (forceSend || stats.getLastParachuteInSlot().isEmpty() || GCItemData.variant(stats.getParachuteInSlot()) != GCItemData.variant(stats.getLastParachuteInSlot()))
                {
                    int gearID = GalacticraftRegistry.findMatchingGearID(stats.getParachuteInSlot(), EnumExtendedInventorySlot.PARACHUTE);

                    if (gearID >= 0)
                    {
                        GCPlayerHandler.sendGearUpdatePacket(player, EnumModelPacketType.ADD, EnumExtendedInventorySlot.PARACHUTE, GCItemData.variant(stats.getParachuteInSlot()));
                    }
                }
            }

            stats.setLastParachuteInSlot(stats.getParachuteInSlot());
        }

        //

        if (stats.getThermalHelmetInSlot() != stats.getLastThermalHelmetInSlot() || forceSend)
        {
            ThermalArmorEvent armorEvent = new ThermalArmorEvent(0, stats.getThermalHelmetInSlot());
            ThermalArmorEvent.BUS.post(armorEvent);

            if (armorEvent.armorResult != ThermalArmorEvent.ArmorAddResult.NOTHING)
            {
                if (stats.getThermalHelmetInSlot().isEmpty() || armorEvent.armorResult == ThermalArmorEvent.ArmorAddResult.REMOVE)
                {
                    GCPlayerHandler.sendGearUpdatePacket(player, EnumModelPacketType.REMOVE, EnumExtendedInventorySlot.THERMAL_HELMET);
                }
                else if (armorEvent.armorResult == ThermalArmorEvent.ArmorAddResult.ADD)
                {
                    int gearID = GalacticraftRegistry.findMatchingGearID(stats.getThermalHelmetInSlot(), EnumExtendedInventorySlot.THERMAL_HELMET);

                    if (gearID >= 0)
                    {
                        GCPlayerHandler.sendGearUpdatePacket(player, EnumModelPacketType.ADD, EnumExtendedInventorySlot.THERMAL_HELMET, gearID);
                    }
                }
            }

            stats.setLastThermalHelmetInSlot(stats.getThermalHelmetInSlot());
        }

        if (stats.getThermalChestplateInSlot() != stats.getLastThermalChestplateInSlot() || forceSend)
        {
            ThermalArmorEvent armorEvent = new ThermalArmorEvent(1, stats.getThermalChestplateInSlot());
            ThermalArmorEvent.BUS.post(armorEvent);

            if (armorEvent.armorResult != ThermalArmorEvent.ArmorAddResult.NOTHING)
            {
                if (stats.getThermalChestplateInSlot().isEmpty() || armorEvent.armorResult == ThermalArmorEvent.ArmorAddResult.REMOVE)
                {
                    GCPlayerHandler.sendGearUpdatePacket(player, EnumModelPacketType.REMOVE, EnumExtendedInventorySlot.THERMAL_CHESTPLATE);
                }
                else if (armorEvent.armorResult == ThermalArmorEvent.ArmorAddResult.ADD)
                {
                    int gearID = GalacticraftRegistry.findMatchingGearID(stats.getThermalChestplateInSlot(), EnumExtendedInventorySlot.THERMAL_CHESTPLATE);

                    if (gearID >= 0)
                    {
                        GCPlayerHandler.sendGearUpdatePacket(player, EnumModelPacketType.ADD, EnumExtendedInventorySlot.THERMAL_CHESTPLATE, gearID);
                    }
                }
            }

            stats.setLastThermalChestplateInSlot(stats.getThermalChestplateInSlot());
        }

        if (stats.getThermalLeggingsInSlot() != stats.getLastThermalLeggingsInSlot() || forceSend)
        {
            ThermalArmorEvent armorEvent = new ThermalArmorEvent(2, stats.getThermalLeggingsInSlot());
            ThermalArmorEvent.BUS.post(armorEvent);

            if (armorEvent.armorResult != ThermalArmorEvent.ArmorAddResult.NOTHING)
            {
                if (stats.getThermalLeggingsInSlot().isEmpty() || armorEvent.armorResult == ThermalArmorEvent.ArmorAddResult.REMOVE)
                {
                    GCPlayerHandler.sendGearUpdatePacket(player, EnumModelPacketType.REMOVE, EnumExtendedInventorySlot.THERMAL_LEGGINGS);
                }
                else if (armorEvent.armorResult == ThermalArmorEvent.ArmorAddResult.ADD)
                {
                    int gearID = GalacticraftRegistry.findMatchingGearID(stats.getThermalLeggingsInSlot(), EnumExtendedInventorySlot.THERMAL_LEGGINGS);

                    if (gearID >= 0)
                    {
                        GCPlayerHandler.sendGearUpdatePacket(player, EnumModelPacketType.ADD, EnumExtendedInventorySlot.THERMAL_LEGGINGS, gearID);
                    }
                }
            }

            stats.setLastThermalLeggingsInSlot(stats.getThermalLeggingsInSlot());
        }

        if (stats.getThermalBootsInSlot() != stats.getLastThermalBootsInSlot() || forceSend)
        {
            ThermalArmorEvent armorEvent = new ThermalArmorEvent(3, stats.getThermalBootsInSlot());
            ThermalArmorEvent.BUS.post(armorEvent);

            if (armorEvent.armorResult != ThermalArmorEvent.ArmorAddResult.NOTHING)
            {
                if (stats.getThermalBootsInSlot().isEmpty() || armorEvent.armorResult == ThermalArmorEvent.ArmorAddResult.REMOVE)
                {
                    GCPlayerHandler.sendGearUpdatePacket(player, EnumModelPacketType.REMOVE, EnumExtendedInventorySlot.THERMAL_BOOTS);
                }
                else if (armorEvent.armorResult == ThermalArmorEvent.ArmorAddResult.ADD)
                {
                    int gearID = GalacticraftRegistry.findMatchingGearID(stats.getThermalBootsInSlot(), EnumExtendedInventorySlot.THERMAL_BOOTS);

                    if (gearID >= 0)
                    {
                        GCPlayerHandler.sendGearUpdatePacket(player, EnumModelPacketType.ADD, EnumExtendedInventorySlot.THERMAL_BOOTS, gearID);
                    }
                }
            }

            stats.setLastThermalBootsInSlot(stats.getThermalBootsInSlot());
        }

        if ((stats.getShieldControllerInSlot() != stats.getLastShieldControllerInSlot() || forceSend))
        {
            if (stats.getShieldControllerInSlot().isEmpty())
            {
                GCPlayerHandler.sendGearUpdatePacket(player, EnumModelPacketType.REMOVE, EnumExtendedInventorySlot.SHIELD_CONTROLLER);
            }
            else if (stats.getShieldControllerInSlot().getItem() == VenusItems.basicItem && (stats.getLastShieldControllerInSlot().isEmpty() || forceSend))
            {
                int gearID = GalacticraftRegistry.findMatchingGearID(stats.getShieldControllerInSlot(), EnumExtendedInventorySlot.SHIELD_CONTROLLER);

                if (gearID >= 0)
                {
                    GCPlayerHandler.sendGearUpdatePacket(player, EnumModelPacketType.ADD, EnumExtendedInventorySlot.SHIELD_CONTROLLER, gearID);
                }
            }

            stats.setLastShieldControllerInSlot(stats.getShieldControllerInSlot());
        }
    }

    protected void checkThermalStatus(ServerPlayer player, GCPlayerStats playerStats)
    {
        if (GCWorldProperties.isSpace(player.level()) && !player.isCreative() && !player.isSpectator()
            && !CompatibilityManager.isAndroid(player))
        {
            int pieces = 0;
            float strength = 0.0F;
            for (int slot = 6; slot <= 9; slot++)
            {
                if (playerStats.getExtendedInventory().getItem(slot).getItem() instanceof IItemThermal padding
                    && padding.getThermalStrength() > 0)
                {
                    pieces++;
                    strength += padding.getThermalStrength();
                }
            }
            boolean protectedBySuit = pieces == 4;
            float lowestThermalStrength = strength / 4.0F;
            float thermalLevelMod = GCWorldProperties.thermalLevel(player.level());
            float absThermalLevelMod = Math.abs(thermalLevelMod);

            if (absThermalLevelMod > 0D)
            {
                int thermalLevelCooldownBase = Math.max(1, Mth.floor(200 / absThermalLevelMod));
                int normaliseCooldown = Integer.MAX_VALUE;
                int thermalLevelTickCooldown = thermalLevelCooldownBase;
                if (protectedBySuit)
                {
                    normaliseCooldown = Mth.floor(150 / lowestThermalStrength);
                    // If the thermal strength exceeds the dimension's thermal
                    // level mod, it can't improve the normalise
                    // This factor of 1.5F is chosen so that a combination of
                    // Tier 1 and Tier 2 thermal isn't enough to normalise on
                    // Venus (three Tier 2, one Tier 1 stays roughly constant)
                    float relativeFactor = Math.max(1.0F, absThermalLevelMod / lowestThermalStrength) / 1.5F;
                    normaliseCooldown = Mth.floor(normaliseCooldown / absThermalLevelMod * relativeFactor);
                    if (normaliseCooldown < 1)
                    {
                        normaliseCooldown = 1; // Prevent divide by zero errors
                    }
                    // Player is wearing all required thermal padding items
                    if ((player.tickCount - 1) % normaliseCooldown == 0)
                    {
                        this.normaliseThermalLevel(player, playerStats, 1);
                    }
                    thermalLevelMod /= Math.max(1.0F, lowestThermalStrength / 2.0F);
                    absThermalLevelMod = Math.abs(thermalLevelMod);
                }

                if (OxygenUtil.isAABBInBreathableAirBlock(player, true))
                {
                    playerStats.setThermalLevelNormalising(true);
                    this.normaliseThermalLevel(player, playerStats, 1);
                    // If player is in ambient thermal area, slowly reset to
                    // normal
                    return;
                }

                thermalLevelTickCooldown += pieces * thermalLevelCooldownBase;

                // Instead of increasing/decreasing the thermal level by a large
                // amount every ~200 ticks, increase/decrease
                // by a small amount each time (still the same average
                // increase/decrease)
                int thermalLevelTickCooldownSingle = Mth.floor(thermalLevelTickCooldown / absThermalLevelMod);
                if (thermalLevelTickCooldownSingle < 1)
                {
                    thermalLevelTickCooldownSingle = 1; // Prevent divide by
                                                        // zero errors
                }

                if ((player.tickCount - 1) % thermalLevelTickCooldownSingle == 0)
                {
                    int last = playerStats.getThermalLevel();
                    playerStats.setThermalLevel(Math.min(Math.max(last + (thermalLevelMod < 0 ? -1 : 1), -22), 22));

                    if (playerStats.getThermalLevel() != last)
                    {
                        this.sendThermalLevelPacket(player, playerStats);
                    }
                }

                // If the normalisation is outpacing the freeze/overheat
                playerStats.setThermalLevelNormalising(protectedBySuit && thermalLevelTickCooldownSingle > normaliseCooldown);

                if (!playerStats.isThermalLevelNormalising())
                {
                    if ((player.tickCount - 1) % thermalLevelTickCooldown == 0)
                    {
                        if (Math.abs(playerStats.getThermalLevel()) >= 22)
                        {
                            player.hurtServer((ServerLevel) player.level(), DamageSourceGC.source(player.level(), DamageSourceGC.THERMAL), 1.5F);
                        }
                    }

                    if (playerStats.getThermalLevel() < -15)
                    {
                        player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 5, 2, true, true));
                    }

                    if (playerStats.getThermalLevel() > 15)
                    {
                        player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 5, 2, true, true));
                    }
                }
            }
            else
            // Normalise thermal level if on Space Station or non-modifier
            // planet
            {
                playerStats.setThermalLevelNormalising(true);
                this.normaliseThermalLevel(player, playerStats, 2);
            }
        }
        else
        // Normalise thermal level if on Overworld or any non-GC dimension
        {
            playerStats.setThermalLevelNormalising(true);
            this.normaliseThermalLevel(player, playerStats, 3);
        }
    }

    public void normaliseThermalLevel(ServerPlayer player, GCPlayerStats stats, int increment)
    {
        final int last = stats.getThermalLevel();

        if (stats.getThermalLevel() < 0)
        {
            stats.setThermalLevel(stats.getThermalLevel() + Math.min(increment, -stats.getThermalLevel()));
        }
        else if (stats.getThermalLevel() > 0)
        {
            stats.setThermalLevel(stats.getThermalLevel() - Math.min(increment, stats.getThermalLevel()));
        }

        if (stats.getThermalLevel() != last)
        {
            this.sendThermalLevelPacket(player, stats);
        }
    }

    protected void checkShield(ServerPlayer player, GCPlayerStats stats)
    {
        if (player.tickCount % 20 != 0 || !GCWorldProperties.corrodesArmor(player.level()))
        {
            return;
        }
        ItemStack shield = stats.getExtendedInventory().getItem(10);
        if (!shield.isEmpty() && GalacticraftRegistry.findMatchingGearID(shield, EnumExtendedInventorySlot.SHIELD_CONTROLLER) != -1)
        {
            return;
        }

        for (EquipmentSlot slot : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET))
        {
            ItemStack armor = player.getItemBySlot(slot);
            if (armor.has(DataComponents.EQUIPPABLE) && !(armor.getItem() instanceof IArmorCorrosionResistant))
            {
                armor.hurtAndBreak(1, player, slot);
            }
        }
    }

    protected void checkOxygen(ServerPlayer player, GCPlayerStats stats)
    {
        if (GCWorldProperties.requiresOxygen(player.level(), player.getY(), OXYGENHEIGHTLIMIT)
            && !player.isCreative() && !(player.getVehicle() instanceof EntityLanderBase)
            && !(player.getVehicle() instanceof EntityAutoRocket) && !(player.getVehicle() instanceof EntityCelestialFake)
            && !CompatibilityManager.isAndroid(player))
        {
            final ItemStack tankInSlot = stats.getExtendedInventory().getItem(2);
            final ItemStack tankInSlot2 = stats.getExtendedInventory().getItem(3);

            final int drainSpacing = OxygenUtil.getDrainSpacing(tankInSlot, tankInSlot2);

            if (tankInSlot.isEmpty())
            {
                stats.setAirRemaining(0);
            }
            else
            {
                stats.setAirRemaining(tankInSlot.getMaxDamage() - GCItemData.variant(tankInSlot));
            }

            if (tankInSlot2.isEmpty())
            {
                stats.setAirRemaining2(0);
            }
            else
            {
                stats.setAirRemaining2(tankInSlot2.getMaxDamage() - GCItemData.variant(tankInSlot2));
            }

            if (drainSpacing > 0)
            {
                if ((player.tickCount - 1) % drainSpacing == 0 && !OxygenUtil.isAABBInBreathableAirBlock(player) && !stats.isUsingPlanetSelectionGui())
                {
                    int toTake = 1;
                    // Take 1 oxygen from Tank 1
                    if (stats.getAirRemaining() > 0)
                    {
                        tankInSlot.setDamageValue(tankInSlot.getDamageValue() + 1);
                        stats.setAirRemaining(stats.getAirRemaining() - 1);
                        toTake = 0;
                    }

                    // Alternatively, take 1 oxygen from Tank 2
                    if (toTake > 0 && stats.getAirRemaining2() > 0)
                    {
                        tankInSlot2.setDamageValue(tankInSlot2.getDamageValue() + 1);
                        stats.setAirRemaining2(stats.getAirRemaining2() - 1);
                        toTake = 0;
                    }
                }
            }
            else
            {
                if ((player.tickCount - 1) % 60 == 0)
                {
                    if (OxygenUtil.isAABBInBreathableAirBlock(player))
                    {
                        if (stats.getAirRemaining() < 90 && !tankInSlot.isEmpty())
                        {
                            stats.setAirRemaining(Math.min(stats.getAirRemaining() + 1, tankInSlot.getMaxDamage() - GCItemData.variant(tankInSlot)));
                        }

                        if (stats.getAirRemaining2() < 90 && !tankInSlot2.isEmpty())
                        {
                            stats.setAirRemaining2(Math.min(stats.getAirRemaining2() + 1, tankInSlot2.getMaxDamage() - GCItemData.variant(tankInSlot2)));
                        }
                    }
                    else
                    {
                        if (stats.getAirRemaining() > 0)
                        {
                            stats.setAirRemaining(stats.getAirRemaining() - 1);
                        }

                        if (stats.getAirRemaining2() > 0)
                        {
                            stats.setAirRemaining2(stats.getAirRemaining2() - 1);
                        }
                    }
                }
            }

            final boolean airEmpty = stats.getAirRemaining() <= 0 && stats.getAirRemaining2() <= 0;

            if (player.onClimbable())
            {
                stats.setOxygenSetupValid(stats.isLastOxygenSetupValid());
            }
            else
            {
                stats.setOxygenSetupValid(((OxygenUtil.hasValidOxygenSetup(player) && !airEmpty) || OxygenUtil.isAABBInBreathableAirBlock(player)));
            }

            if (!player.level().isClientSide() && player.isAlive())
            {
                if (!stats.isOxygenSetupValid())
                {
                    if (!GCCoreOxygenSuffocationEvent.Pre.BUS.post(new GCCoreOxygenSuffocationEvent.Pre(player)))
                    {
                        if (stats.getDamageCounter() == 0)
                        {
                            stats.setDamageCounter(ConfigManagerCore.suffocationCooldown);

                            player.hurtServer((ServerLevel) player.level(), DamageSourceGC.source(player.level(), DamageSourceGC.OXYGEN_SUFFOCATION), ConfigManagerCore.suffocationDamage * (2 + stats.getIncrementalDamage()) / 2);
                            if (ConfigManagerCore.hardMode)
                                stats.setIncrementalDamage(stats.getIncrementalDamage() + 1);

                            GCCoreOxygenSuffocationEvent.Post.BUS.post(new GCCoreOxygenSuffocationEvent.Post(player));
                        }
                    }
                    else
                        stats.setOxygenSetupValid(true);
                }
                else
                    stats.setIncrementalDamage(0);
            }
        }
        else if ((player.tickCount - 1) % 20 == 0 && !player.isCreative() && stats.getAirRemaining() < 90)
        {
            stats.setAirRemaining(stats.getAirRemaining() + 1);
            stats.setAirRemaining2(stats.getAirRemaining2() + 1);
        }
        else if (player.isCreative())
        {
            stats.setAirRemaining(90);
            stats.setAirRemaining2(90);
        }
        else
        {
            stats.setOxygenSetupValid(true);
        }
    }

    protected void throwMeteors(ServerPlayer player)
    {
        ServerLevel world = (ServerLevel) player.level();
        double frequency = GCWorldProperties.meteorFrequency(world);
        if (frequency <= 0D || ConfigManagerCore.meteorSpawnMod <= 0D)
        {
            return;
        }

        int interval = (int) Math.clamp(frequency * 750D / ConfigManagerCore.meteorSpawnMod, 1D, Integer.MAX_VALUE / 3D);
        var random = world.getRandom();
        if (random.nextInt(interval) == 0)
        {
            this.spawnMeteor(player, world, 1);
        }
        if (random.nextInt(interval * 3) == 0)
        {
            this.spawnMeteor(player, world, 6);
        }
    }

    private void spawnMeteor(ServerPlayer player, ServerLevel world, int size)
    {
        Player nearest = world.getNearestPlayer(player, 100);
        if (nearest != null && nearest.getId() > player.getId())
        {
            return;
        }
        var random = world.getRandom();
        int x = random.nextInt(20) + 160;
        int z = random.nextInt(20) - 10;
        double motionX = random.nextDouble() * 2D - 2.5D;
        double motionZ = random.nextDouble() * 5D - 2.5D;
        int playerX = Mth.floor(player.getX());
        int viewDistance = world.getServer().getPlayerList().getViewDistance();
        if (((x + playerX) >> 4) - (playerX >> 4) >= viewDistance)
        {
            x = (((playerX >> 4) + viewDistance) << 4) - 1 - playerX;
        }
        world.addFreshEntity(new EntityMeteor(world, player.getX() + x, 355D, player.getZ() + z,
            motionX, 0D, motionZ, size));
    }

    protected void checkCurrentItem(ServerPlayer player)
    {
        ItemStack theCurrentItem = player.getInventory().getSelectedItem();
        ItemStack offHandItem = player.getOffhandItem();

        int postChangeItem = 0;
        for (ItemStack i : itemChangesPre)
        {
            if (!theCurrentItem.isEmpty() && i.getItem() == theCurrentItem.getItem() && GCItemData.variant(i) == GCItemData.variant(theCurrentItem))
            {
                ItemStack postChange = itemChangesPost.get(postChangeItem).copy();
                postChange.setCount(theCurrentItem.getCount());
                player.getInventory().getNonEquipmentItems().set(player.getInventory().getSelectedSlot(), postChange);
                break;
            }
            if (!offHandItem.isEmpty() && i.getItem() == offHandItem.getItem() && GCItemData.variant(i) == GCItemData.variant(offHandItem))
            {
                ItemStack postChange = itemChangesPost.get(postChangeItem).copy();
                postChange.setCount(offHandItem.getCount());
                player.getInventory().setItem(net.minecraft.world.entity.player.Inventory.SLOT_OFFHAND, postChange);
                break;
            }
            postChangeItem++;
        }
        // If the player is holding a two-handed item in both hands, switch the
        // off-hand item out, or drop if necessary
        if (!theCurrentItem.isEmpty() && !offHandItem.isEmpty())
        {
            if (theCurrentItem.getItem() instanceof IHoldableItem && offHandItem.getItem() instanceof IHoldableItem)
            {
                int emptyStack = player.getInventory().getFreeSlot();

                if (emptyStack >= 0)
                {
                    ItemStack copyOffHandItem = offHandItem.copy();
                    player.getInventory().getNonEquipmentItems().set(emptyStack, copyOffHandItem);
                }
                else
                {
                    player.drop(offHandItem, false, Prediction.SERVER_ONLY);
                }

                player.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            }
        }
    }

    public void registerItemChanges()
    {
        for (Entry<Block, Block> type : GCBlocks.itemChanges.entrySet())
        {
            itemChangesPre.add(new ItemStack(type.getKey()));
            itemChangesPost.add(new ItemStack(type.getValue()));
        }
        for (Entry<ItemStack, ItemStack> type : GCItems.itemChanges.entrySet())
        {
            itemChangesPre.add(type.getKey());
            itemChangesPost.add(type.getValue());
        }
    }

    public static void setUsingParachute(ServerPlayer player, GCPlayerStats playerStats, boolean tf)
    {
        playerStats.setUsingParachute(tf);

        if (tf)
        {
            int subtype = GCPlayerHandler.GEAR_NOT_PRESENT;

            if (!playerStats.getParachuteInSlot().isEmpty())
            {
                subtype = GCItemData.variant(playerStats.getParachuteInSlot());
            }

            GCPlayerHandler.sendGearUpdatePacket(player, EnumModelPacketType.ADD, EnumExtendedInventorySlot.PARACHUTE, subtype);
        }
        else
        {
            GCPlayerHandler.sendGearUpdatePacket(player, EnumModelPacketType.REMOVE, EnumExtendedInventorySlot.PARACHUTE);
        }
    }

    protected static void updateFeet(ServerPlayer player, double motionX, double motionZ)
    {
        double motionSqrd = motionX * motionX + motionZ * motionZ;
        if (motionSqrd > 0.001D && !player.getAbilities().flying)
        {
            int iPosX = Mth.floor(player.getX());
            int iPosY = Mth.floor(player.getY() - 0.05);
            int iPosZ = Mth.floor(player.getZ());

            // If the block below is the moon block
            BlockState state = player.level().getBlockState(new BlockPos(iPosX, iPosY, iPosZ));
            if (state.getBlock() == GCBlocks.blockMoon)
            {
                // And is the correct metadata (moon turf)
                if (state.getValue(BlockBasicMoon.BASIC_TYPE_MOON) == BlockBasicMoon.EnumBlockBasicMoon.MOON_TURF)
                {
                    GCPlayerStats stats = GCPlayerStats.get(player);
                    // If it has been long enough since the last step
                    if (stats.getDistanceSinceLastStep() > 0.35D)
                    {
                        Vector3 pos = new Vector3(player);
                        // Set the footprint position to the block below and add
                        // random number to stop z-fighting
                        pos.y = Mth.floor(player.getY() - 1D) + player.level().getRandom().nextFloat() / 100.0F;

                        // Adjust footprint to left or right depending on step
                        // count
                        switch (stats.getLastStep())
                        {
                            case 0:
                                float a = (-player.getYRot() + 90F) / Constants.RADIANS_TO_DEGREES;
                                pos.translate(new Vector3(Mth.sin(a) * 0.25F, 0, Mth.cos(a) * 0.25F));
                                break;
                            case 1:
                                a = (-player.getYRot() - 90F) / Constants.RADIANS_TO_DEGREES;
                                pos.translate(new Vector3(Mth.sin(a) * 0.25, 0, Mth.cos(a) * 0.25));
                                break;
                        }

                        float rotation = player.getYRot() - 180;
                        pos = WorldUtil.getFootprintPosition(player.level(), rotation, pos, new BlockVec3(player));

                        long chunkKey = ChunkPos.pack(pos.intX() >> 4, pos.intZ() >> 4);
                        TickHandlerServer.addFootprint(chunkKey, new Footprint(GCCoreUtil.getDimensionID(player.level()), pos, rotation, PlayerUtil.getName(player), -1), GCCoreUtil.getDimensionID(player.level()));

                        // Increment and cap step counter at 1
                        stats.setLastStep((stats.getLastStep() + 1) % 2);
                        stats.setDistanceSinceLastStep(0);
                    }
                    else
                    {
                        stats.setDistanceSinceLastStep(stats.getDistanceSinceLastStep() + motionSqrd);
                    }
                }
            }
        }
    }

    protected void updateSchematics(ServerPlayer player, GCPlayerStats stats)
    {
        SchematicRegistry.addUnlockedPage(player, SchematicRegistry.getMatchingRecipeForID(0));
        SchematicRegistry.addUnlockedPage(player, SchematicRegistry.getMatchingRecipeForID(Integer.MAX_VALUE));

        Collections.sort(stats.getUnlockedSchematics());

        if (player.connection != null && (stats.getUnlockedSchematics().size() != stats.getLastUnlockedSchematics().size() || (player.tickCount - 1) % 100 == 0))
        {
            Integer[] iArray = new Integer[stats.getUnlockedSchematics().size()];

            for (int i = 0; i < iArray.length; i++)
            {
                ISchematicPage page = stats.getUnlockedSchematics().get(i);
                iArray[i] = page == null ? -2 : page.getPageID();
            }

            List<Object> objList = new ArrayList<>();
            objList.add(iArray);

            GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_UPDATE_SCHEMATIC_LIST, GCCoreUtil.getDimensionID(player.level()), objList), player);
        }
    }

    public static class ThermalArmorEvent extends MutableEvent
    {
        public static final EventBus<ThermalArmorEvent> BUS = EventBus.create(ThermalArmorEvent.class);

        public ArmorAddResult  armorResult = ArmorAddResult.NOTHING;
        public final int       armorIndex;
        public final ItemStack armorStack;

        public ThermalArmorEvent(int armorIndex, ItemStack armorStack)
        {
            this.armorIndex = armorIndex;
            this.armorStack = armorStack;
        }

        public void setArmorAddResult(ArmorAddResult result)
        {
            this.armorResult = result;
        }

        public enum ArmorAddResult
        {
            ADD, REMOVE, NOTHING
        }
    }

    protected void sendPlanetList(ServerPlayer player, GCPlayerStats stats)
    {
        HashMap<String, Integer> map;
        if (player.tickCount % 50 == 0)
        // Check for genuine update - e.g. maybe some other player created a
        // space station or changed permissions
        // CAUTION: possible server load due to dimension loading, if any
        // planets or moons were (contrary to GC default) set to hotload
        {
            map = WorldUtil.getArrayOfPossibleDimensions(stats.getSpaceshipTier(), player);
        }
        else
        {
            map = WorldUtil.getArrayOfPossibleDimensionsAgain(stats.getSpaceshipTier(), player);
        }

        String temp = "";
        int count = 0;

        for (Entry<String, Integer> entry : map.entrySet())
        {
            temp = temp.concat(entry.getKey() + (count < map.entrySet().size() - 1 ? "?" : ""));
            count++;
        }

        if (!temp.equals(stats.getSavedPlanetList()) || (player.tickCount % 100 == 0))
        {
            boolean canCreateStations = GCPermissions.canCreateStation(player);
            GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_UPDATE_DIMENSION_LIST, GCCoreUtil.getDimensionID(player.level()), new Object[] {PlayerUtil.getName(player), temp, canCreateStations}), player);
            stats.setSavedPlanetList(temp);
            // GalacticraftCore.logger.debug("Sending to " + PlayerUtil.getName(player) + ": " +
            // temp);
        }
    }

    protected static void sendAirRemainingPacket(ServerPlayer player, GCPlayerStats stats)
    {
        final float f1 = stats.getTankInSlot1().isEmpty() ? 0.0F : stats.getTankInSlot1().getMaxDamage() / 90.0F;
        final float f2 = stats.getTankInSlot2().isEmpty() ? 0.0F : stats.getTankInSlot2().getMaxDamage() / 90.0F;
        GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_AIR_REMAINING, GCCoreUtil.getDimensionID(player.level()), new Object[] {Mth.floor(stats.getAirRemaining() / f1), Mth.floor(stats.getAirRemaining2() / f2), PlayerUtil.getName(player)}), player);
    }

    protected void sendThermalLevelPacket(ServerPlayer player, GCPlayerStats stats)
    {
        GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_UPDATE_THERMAL_LEVEL, GCCoreUtil.getDimensionID(player.level()), new Object[] {stats.getThermalLevel(), stats.isThermalLevelNormalising()}), player);
    }

    protected void sendDungeonDirectionPacket(ServerPlayer player, GCPlayerStats stats)
    {
        GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_UPDATE_DUNGEON_DIRECTION, GCCoreUtil.getDimensionID(player.level()), new Object[] {DungeonPlacement.directionToNearest(player.level(), player.getX() + player.getDeltaMovement().x, player.getZ() + player.getDeltaMovement().z)}), player);
    }

    public static void sendGearUpdatePacket(ServerPlayer player, EnumModelPacketType packetType, EnumExtendedInventorySlot gearType)
    {
        GCPlayerHandler.sendGearUpdatePacket(player, packetType, gearType, GCPlayerHandler.GEAR_NOT_PRESENT);
    }

    public static void sendGearUpdatePacket(ServerPlayer player, EnumModelPacketType packetType, EnumExtendedInventorySlot gearType, int gearID)
    {
        MinecraftServer theServer = player.level().getServer();
        if (theServer != null && PlayerUtil.getPlayerForUsernameVanilla(theServer, PlayerUtil.getName(player)) != null)
        {
            GalacticraftCore.packetPipeline.sendToAllAround(new PacketSimple(EnumSimplePacket.C_UPDATE_GEAR_SLOT, GCCoreUtil.getDimensionID(player.level()), new Object[] {PlayerUtil.getName(player), packetType.ordinal(), gearType.ordinal(), gearID}), new TargetPoint(GCCoreUtil.getDimensionID(player.level()), player.getX(), player.getY(), player.getZ(), 50.0D));
        }
    }

    public enum EnumModelPacketType
    {
        ADD, REMOVE
    }

    public void onPlayerUpdate(ServerPlayer player)
    {
        int tick = player.tickCount - 1;

        // This will speed things up a little
        GCPlayerStats stats = GCPlayerStats.get(player);
        if (stats == null)
        {
            return;
        }


        if ((ConfigManagerCore.challengeSpawnHandling) && stats.getUnlockedSchematics().size() == 0)
        {
            ServerLevel current = (ServerLevel) player.level();
            ServerLevel destination = current;
            if (!stats.getStartDimension().isEmpty())
            {
                stats.setStartDimension("");
            }
            else
            {
                destination = WorldUtil.getStartWorld(current);
            }

            if (destination == null)
            {
                return;
            }
            ITeleportType type = GalacticraftRegistry.getTeleportTypeForDimension(destination);
            if (type == null)
            {
                return;
            }
            Vector3 spawn = type.getPlayerSpawnLocation(destination, player);
            var transition = new TeleportTransition(destination, new Vec3(spawn.x, spawn.y, spawn.z),
                Vec3.ZERO, player.getYRot(), player.getXRot(), Set.of(), TeleportTransition.PLACE_PORTAL_TICKET);
            if (player.teleport(transition) == null)
            {
                return;
            }
            type.setupAdventureSpawn(player);
            type.onSpaceDimensionChanged(destination, player, false);
            if (current != destination && GCOrbit.isOrbit(destination))
            {
                GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_RESET_THIRD_PERSON,
                    GCCoreUtil.getDimensionID(destination), new Object[0]), player);
            }
            var respawn = new LevelData.RespawnData(GlobalPos.of(destination.dimension(), new BlockPos(spawn.intX(), spawn.intY(), spawn.intZ())),
                player.getYRot(), player.getXRot());
            player.setRespawnPosition(new ServerPlayer.RespawnConfig(respawn, true), false);
            stats.setNewAdventureSpawn(true);
        }
        final boolean isInGCDimension = GCWorldProperties.isSpace(player.level());

        if (tick >= 25)
        {
            if (ConfigManagerCore.enableSpaceRaceManagerPopup && !stats.hasOpenedSpaceRaceManager())
            {
                SpaceRace race = SpaceRaceManager.getSpaceRaceFromPlayer(PlayerUtil.getName(player));

                if (race == null || race.teamName.equals(SpaceRace.DEFAULT_NAME))
                {
                    GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_OPEN_SPACE_RACE_GUI, GCCoreUtil.getDimensionID(player.level()), new Object[] {}), player);
                }

                stats.setOpenedSpaceRaceManager(true);
            }
            if (!stats.hasSentFlags())
            {
                GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_UPDATE_STATS, GCCoreUtil.getDimensionID(player.level()), stats.getMiscNetworkedStats()), player);
                stats.setSentFlags(true);
            }
        }

        if (stats.getCryogenicChamberCooldown() > 0)
        {
            stats.setCryogenicChamberCooldown(stats.getCryogenicChamberCooldown() - 1);
        }

        if (!player.onGround() && stats.isLastOnGround())
        {
            stats.setTouchedGround(true);
        }

        if (stats.getTeleportCooldown() > 0)
        {
            stats.setTeleportCooldown(stats.getTeleportCooldown() - 1);
        }

        if (stats.getChatCooldown() > 0)
        {
            stats.setChatCooldown(stats.getChatCooldown() - 1);
        }

        if (stats.getOpenPlanetSelectionGuiCooldown() > 0)
        {
            stats.setOpenPlanetSelectionGuiCooldown(stats.getOpenPlanetSelectionGuiCooldown() - 1);

            if (stats.getOpenPlanetSelectionGuiCooldown() == 1 && !stats.hasOpenedPlanetSelectionGui())
            {
                boolean opened = WorldUtil.toCelestialSelection(player, stats, stats.getSpaceshipTier());
                stats.setHasOpenedPlanetSelectionGui(opened);
            }
        }

        if (stats.isUsingParachute())
        {
            if (!stats.getLastParachuteInSlot().isEmpty())
            {
                player.fallDistance = 0.0F;
            }
            if (player.onGround())
            {
                GCPlayerHandler.setUsingParachute(player, stats, false);
            }
        }

        this.checkCurrentItem(player);

        if (stats.isUsingPlanetSelectionGui())
        {
            // This sends the planets list again periodically (forcing the
            // Celestial Selection screen to open) in case of server/client lag
            // #PACKETSPAM
            this.sendPlanetList(player, stats);
        }

        /*
         * if (isInGCDimension || player.usingPlanetSelectionGui) {
         * player.connection.ticksForFloatKick = 0; }
         */
        if (stats.getDamageCounter() > 0)
        {
            stats.setDamageCounter(stats.getDamageCounter() - 1);
        }

        if (isInGCDimension)
        {
            if (tick % 10 == 0)
            {
                boolean doneDungeon = false;
                ItemStack current = player.getInventory().getSelectedItem();
                if (current != null && current.getItem() == GCItems.dungeonFinder)
                {
                    this.sendDungeonDirectionPacket(player, stats);
                    doneDungeon = true;
                }
                if (tick % 30 == 0)
                {
                    GCPlayerHandler.sendAirRemainingPacket(player, stats);
                    this.sendThermalLevelPacket(player, stats);

                    if (!doneDungeon)
                    {
                        for (ItemStack stack : player.getInventory().getNonEquipmentItems())
                        {
                            if (stack != null && stack.getItem() == GCItems.dungeonFinder)
                            {
                                this.sendDungeonDirectionPacket(player, stats);
                                break;
                            }
                        }
                    }
                }
            }

            if (player.getVehicle() instanceof EntityLanderBase)
            {
                stats.setInLander(true);
                stats.setJustLanded(false);
            }
            else
            {
                if (stats.isInLander())
                {
                    stats.setJustLanded(true);
                }
                stats.setInLander(false);
            }

            if (player.onGround() && stats.hasJustLanded())
            {
                stats.setJustLanded(false);

                // Set spawn point here if just descended from a lander for the
                // first time
                if (player.getRespawnConfig() == null || !player.getRespawnConfig().respawnData().dimension().equals(player.level().dimension()) || stats.isNewAdventureSpawn())
                {
                    int i = 30000000;
                    int j = Math.min(i, Math.max(-i, Mth.floor(player.getX() + 0.5D)));
                    int k = Math.min(256, Math.max(0, Mth.floor(player.getY() + 1.5D)));
                    int l = Math.min(i, Math.max(-i, Mth.floor(player.getZ() + 0.5D)));
                    BlockPos coords = new BlockPos(j, k, l);
                    var respawn = new LevelData.RespawnData(GlobalPos.of(player.level().dimension(), coords), player.getYRot(), player.getXRot());
                    player.setRespawnPosition(new ServerPlayer.RespawnConfig(respawn, true), false);
                    stats.setNewAdventureSpawn(false);
                }

                GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_RESET_THIRD_PERSON, GCCoreUtil.getDimensionID(player.level()), new Object[] {}), player);
            }

            SpinManager spin = SpinManager.get(player.level());
            if (GCOrbit.isZeroGravity(player.level()))
            {
                this.preventFlyingKicks(player);
                if (spin != null && stats.isNewInOrbit())
                {
                    spin.sendPackets(player);
                    stats.setNewInOrbit(false);
                }
            }
            else
            {
                stats.setNewInOrbit(true);
            }
        }
        else
        {
            stats.setNewInOrbit(true);
        }


        if (stats.getChestSpawnCooldown() > 0)
        {
            stats.setChestSpawnCooldown(stats.getChestSpawnCooldown() - 1);

            if (stats.getChestSpawnCooldown() == 180)
            {
                if (stats.getChestSpawnVector() != null)
                {
                    EntityParachest chest = new EntityParachest(player.level(), stats.getRocketStacks(), stats.getFuelLevel());

                    chest.setPos(stats.getChestSpawnVector().x, stats.getChestSpawnVector().y, stats.getChestSpawnVector().z);
                    chest.setColor(stats.getParachuteInSlot().isEmpty() ? DyeColor.WHITE : ItemParaChute.getDyeEnumFromParachuteDamage(GCItemData.variant(stats.getParachuteInSlot())));

                    if (!player.level().isClientSide())
                    {
                        player.level().addFreshEntity(chest);
                    }
                }
            }
        }

        //

        if (stats.getLaunchAttempts() > 0 && player.getVehicle() == null)
        {
            stats.setLaunchAttempts(0);
        }

        boolean wasNormalising = stats.isThermalLevelNormalising();
        this.checkThermalStatus(player, stats);
        if (wasNormalising != stats.isThermalLevelNormalising())
        {
            this.sendThermalLevelPacket(player, stats);
        }
        this.checkOxygen(player, stats);
        this.checkShield(player, stats);

        if (isInGCDimension && (stats.isOxygenSetupValid() != stats.isLastOxygenSetupValid() || tick % 100 == 0))
        {
            GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_UPDATE_OXYGEN_VALIDITY, GCCoreUtil.getDimensionID(player.level()), new Object[] {stats.isOxygenSetupValid()}), player);
        }

        this.throwMeteors(player);

        this.updateSchematics(player, stats);

        if (tick % 250 == 0 && stats.getFrequencyModuleInSlot().isEmpty() && !stats.hasReceivedSoundWarning() && isInGCDimension && player.onGround() && tick > 0 && GCWorldProperties.soundReduction(player.level()) > 1.0F)
        {
            String[] string2 = GCCoreUtil.translate("gui.frequencymodule.warning1").split(" ");
            StringBuilder sb = new StringBuilder();
            for (String aString2 : string2)
            {
                sb.append(" ").append(EnumColor.YELLOW).append(aString2);
            }
            player.sendSystemMessage(Component.literal(EnumColor.YELLOW + GCCoreUtil.translate("gui.frequencymodule.warning0") + " " + EnumColor.AQUA + GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 19).getHoverName().getString() + sb.toString()));
            stats.setReceivedSoundWarning(true);
        }

        // Player moves and sprints 18% faster with full set of Titanium Armor
        if (tick % 40 == 1 && player.getInventory() != null)
        {
            int titaniumCount = 0;
            for (ItemStack armorPiece : PlayerUtil.getEquippedArmor(player))
            {
                if (armorPiece != null && armorPiece.getItem() instanceof ItemArmorAsteroids)
                {
                    titaniumCount++;
                }
            }
            if (stats.getSavedSpeed() == 0F)
            {
                if (titaniumCount == 4)
                {
                    float speed = player.getAbilities().getWalkingSpeed();
                    if (speed < 0.118F)
                    {
                        player.getAbilities().setWalkingSpeed(0.118F);
                        stats.setSavedSpeed(speed);
                        player.onUpdateAbilities();
                    }
                }
            }
            else if (titaniumCount < 4)
            {
                player.getAbilities().setWalkingSpeed(stats.getSavedSpeed());
                stats.setSavedSpeed(0F);
                player.onUpdateAbilities();
            }
        }

        stats.setLastOxygenSetupValid(stats.isOxygenSetupValid());
        stats.setLastUnlockedSchematics(stats.getUnlockedSchematics());
        stats.setLastOnGround(player.onGround());
    }

    public void preventFlyingKicks(ServerPlayer player)
    {
        player.fallDistance = 0.0F;
        player.connection.aboveGroundTickCount = 0;
    }
}
