/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tick;

import net.neoforged.neoforge.common.NeoForge;

import net.neoforged.neoforge.client.event.ClientTickEvent;

import micdoodle8.mods.galacticraft.api.prefab.entity.EntityAutoRocket;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase.EnumLaunchPhase;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.client.gui.screen.GuiCelestialSelection;
import micdoodle8.mods.galacticraft.core.entities.EntityBuggy;
import micdoodle8.mods.galacticraft.core.entities.EntityLander;
import micdoodle8.mods.galacticraft.core.entities.IControllableEntity;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStatsClient;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import com.mojang.blaze3d.platform.InputConstants;

public final class KeyHandlerClient
{
    public static KeyMapping galaxyMap;
    public static KeyMapping openFuelGui;
    public static KeyMapping toggleAdvGoggles;

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(RegisterKeyMappingsEvent.class, KeyHandlerClient::registerMappings);
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Pre.class, event -> handleVehicleInventory());
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> tick());
    }

    private static void registerMappings(RegisterKeyMappingsEvent event)
    {
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "controls"));
        galaxyMap = new KeyMapping("keybind.map.name", key(ConfigManagerCore.keyOverrideMapI, InputConstants.KEY_M), category);
        openFuelGui = new KeyMapping("keybind.spaceshipinv.name", key(ConfigManagerCore.keyOverrideFuelLevelI, InputConstants.KEY_F), category);
        toggleAdvGoggles = new KeyMapping("keybind.sensortoggle.name", key(ConfigManagerCore.keyOverrideToggleAdvGogglesI, InputConstants.KEY_K), category);
        event.register(galaxyMap);
        event.register(openFuelGui);
        event.register(toggleAdvGoggles);
    }

    private static int key(int configured, int fallback)
    {
        return configured == 0 ? fallback : configured;
    }

    private static void handleVehicleInventory()
    {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.gui.screen() != null || minecraft.gui.overlay() != null
            || openFuelGui == null || !openFuelGui.consumeClick())
        {
            return;
        }

        var vehicle = player.getVehicle();
        if (vehicle instanceof EntitySpaceshipBase || vehicle instanceof EntityBuggy)
        {
            KeyMapping swap = minecraft.options.keySwapOffhand;
            if (openFuelGui.same(swap))
            {
                // Both actions default to F. Give the vehicle inventory priority while mounted.
                while (swap.consumeClick())
                {
                    // Discard queued hand swaps before vanilla processes them.
                }
            }
            GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(EnumSimplePacket.S_OPEN_FUEL_GUI,
                GCCoreUtil.getDimensionID(player.level()), new Object[] {PlayerUtil.getName(player)}));
        }
    }

    private static void tick()
    {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.gui.screen() != null || galaxyMap == null)
        {
            return;
        }

        var vehicle = player.getVehicle();
        int dimensionId = GCCoreUtil.getDimensionID(player.level());
        if (galaxyMap.consumeClick())
        {
            minecraft.gui.setScreen(new GuiCelestialSelection(true, null, true));
            return;
        }
        if (toggleAdvGoggles.consumeClick())
        {
            GCPlayerStatsClient stats = GCPlayerStatsClient.get(player);
            if (stats != null)
            {
                stats.setUsingAdvancedGoggles(!stats.isUsingAdvancedGoggles());
            }
        }

        var options = minecraft.options;
        if (vehicle instanceof IControllableEntity controllable)
        {
            KeyMapping[] controls = {options.keyUp, options.keyDown, options.keyLeft, options.keyRight, options.keyJump, options.keyShift};
            for (int index = 0; index < controls.length; index++)
            {
                if (controls[index].isDown())
                {
                    if (vehicle instanceof EntityLander lander)
                    {
                        if (!lander.onGround())
                        {
                            GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(EnumSimplePacket.S_CONTROL_ENTITY,
                                dimensionId, new Object[] {index}));
                        }
                    }
                    else
                    {
                        controllable.pressKey(index);
                    }
                }
            }
        }
        else if (vehicle instanceof EntityAutoRocket rocket && rocket.launchPhase == EnumLaunchPhase.LANDING.ordinal())
        {
            if (options.keyShift.isDown())
            {
                changeLandingMotion(rocket, dimensionId, false);
            }
            if (options.keyJump.isDown())
            {
                changeLandingMotion(rocket, dimensionId, true);
            }
        }
    }

    private static void changeLandingMotion(EntityAutoRocket rocket, int dimensionId, boolean upward)
    {
        GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(EnumSimplePacket.S_UPDATE_SHIP_MOTION_Y,
                dimensionId, new Object[] {rocket.getId(), upward}));
    }
}
