/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.overlay;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.DeltaTracker;
import micdoodle8.mods.galacticraft.api.item.ISensorGlassesArmor;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStatsClient;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class OverlaySensorGlasses
{

    private static final Identifier hudTexture = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/hud.png");
    private static final Identifier indicatorTexture = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/indicator.png");
    public static final Identifier altTexture = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/blocks/sensor_mobs.png");

    private static int zoom;

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(RegisterGuiLayersEvent.class, event -> event.registerAbove(
                VanillaGuiLayers.CAMERA_OVERLAYS, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "sensor_glasses"), OverlaySensorGlasses::extractHud));
    }

    private static void extractHud(GuiGraphicsExtractor graphics, DeltaTracker delta)
    {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (!wearsSensorGlasses(player) || !minecraft.options.getCameraType().isFirstPerson())
        {
            return;
        }

        int centerX = graphics.guiWidth() / 2;
        int height = graphics.guiHeight();
        float pulse = Mth.sin(++zoom / 80.0F) * 0.1F + 0.1F;
        int width = 2 * (height + Math.round(pulse * 80.0F));
        int padding = Math.round(pulse * 40.0F);
        graphics.blit(RenderPipelines.GUI_TEXTURED, hudTexture, centerX - width / 2, -padding,
            0.0F, 0.0F, width, height + 2 * padding, 512, 256, 512, 256);

        if (ClientProxyCore.valueableBlocks.isEmpty())
        {
            return;
        }
        GCPlayerStatsClient stats = GCPlayerStatsClient.get(player);
        boolean advanced = stats != null && stats.isUsingAdvancedGoggles();
        Component mode = Component.translatable(advanced ? "gui.sensor.advancedon" : "gui.sensor.advancedoff");
        graphics.centeredText(minecraft.font, Component.translatable("gui.sensor.advanced").append(": ").append(mode),
            centerX, 4, 0xFF03B88F);

        for (BlockVec3 coords : ClientProxyCore.valueableBlocks)
        {
            double x = ClientProxyCore.playerPosX - coords.x - 0.5D;
            double y = ClientProxyCore.playerPosY - coords.y - 0.5D;
            double z = ClientProxyCore.playerPosZ - coords.z - 0.5D;
            double distance = Math.sqrt(x * x + y * y + z * z) * 0.5D;
            if (distance >= 4.0D)
            {
                continue;
            }

            double angle = Math.PI - Math.atan2(x, z) - Math.toRadians(ClientProxyCore.playerRotationYaw);
            double radius = (advanced ? distance : Math.hypot(x, z) * 0.5D) * 16.0D;
            int markerX = centerX + (int) Math.round(Math.sin(angle) * radius);
            int markerY = height / 2 - (int) Math.round(Math.cos(angle) * radius);
            int alpha = (int) (255 * Mth.clamp((distance - 1.0D) * 0.1D, 0.2D, 1.0D));
            graphics.blit(RenderPipelines.GUI_TEXTURED, indicatorTexture, markerX - 4, markerY - 4,
                0.0F, 0.0F, 8, 8, 16, 16, 16, 16, (alpha << 24) | 0x00FFC6);
        }
    }

    public static boolean overrideMobTexture()
    {
        return wearsSensorGlasses(Minecraft.getInstance().player);
    }

    private static boolean wearsSensorGlasses(Player player)
    {
        return player != null && player.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof ISensorGlassesArmor;
    }
}
