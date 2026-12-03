/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.overlay;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.entities.EntityLander;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

public final class OverlayLander
{
    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(RegisterGuiLayersEvent.class, event -> event.registerAbove(
                VanillaGuiLayers.CAMERA_OVERLAYS, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "lander"), OverlayLander::extractHud));
    }

    private static void extractHud(GuiGraphicsExtractor graphics, DeltaTracker delta)
    {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.gui.screen() != null || minecraft.gui.hud.isHidden()
            || minecraft.options.getCameraType().isFirstPerson()
            || !(minecraft.player.getVehicle() instanceof EntityLander lander))
        {
            return;
        }

        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        double verticalSpeed = lander.getDeltaMovement().y;
        if (verticalSpeed < -2.0)
        {
            int alpha = (int) (200 * (Math.sin(lander.tickCount) * 0.5 + 0.5)) + 5;
            int tint = (alpha << 24) | (alpha << 16) | (alpha << 8) | alpha;
            Component brake = Component.translatable("gui.lander.warning2")
                    .append(minecraft.options.keyJump.getTranslatedKeyMessage())
                    .append(Component.translatable("gui.lander.warning3"));
            graphics.pose().pushMatrix().scale(2, 2);
            graphics.centeredText(minecraft.font, Component.translatable("gui.warning"), width / 4, height / 8 - 20, 0xFFFF0000);
            graphics.centeredText(minecraft.font, brake, width / 4, height / 8, tint);
            graphics.pose().popMatrix();
        }

        if (verticalSpeed != 0.0)
        {
            Component velocity = Component.translatable("gui.lander.velocity")
                    .append(": " + Math.round(verticalSpeed * 1000) / 100.0 + " ")
                    .append(Component.translatable("gui.lander.velocityu"));
            int red = Mth.clamp((int) (Math.abs(verticalSpeed) * 51), 0, 255);
            int color = 0xFF000000 | (red << 16) | ((255 - red) << 8);
            graphics.centeredText(minecraft.font, velocity, width / 2, height / 3, color);
        }
    }
}
