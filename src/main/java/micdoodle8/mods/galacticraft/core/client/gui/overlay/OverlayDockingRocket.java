/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.overlay;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import java.util.Locale;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntityAutoRocket;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase.EnumLaunchPhase;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

public final class OverlayDockingRocket
{
    private static final int GREY = 0xFFDCDCDC;

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(RegisterGuiLayersEvent.class, event -> event.registerAbove(
                VanillaGuiLayers.CAMERA_OVERLAYS, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "rocket_docking"), OverlayDockingRocket::extractHud));
    }

    private static void extractHud(GuiGraphicsExtractor graphics, DeltaTracker delta)
    {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.gui.screen() != null || minecraft.gui.hud.isHidden()
            || minecraft.options.getCameraType().isFirstPerson()
            || !(minecraft.player.getVehicle() instanceof EntityAutoRocket rocket)
            || rocket.launchPhase != EnumLaunchPhase.LANDING.ordinal() || rocket.targetVec == null)
        {
            return;
        }

        double x = rocket.getX() - rocket.targetVec.getX();
        double y = rocket.getY() - rocket.targetVec.getY();
        double z = rocket.getZ() - rocket.targetVec.getZ();
        double targetVelocity = Math.max(y / -100.0, -0.9);
        double velocity = rocket.getDeltaMovement().y;
        int alpha = Mth.clamp(Mth.floor((velocity - targetVelocity) * 300), 0, 255);
        int warning = alpha == 0 ? GREY : (alpha << 24) | 0xFFFFFF;
        int row = graphics.guiHeight() / 3;
        int right = graphics.guiWidth() - 50;
        Component target = measurement("gui.docking_rocket.target_vel.name", targetVelocity);
        Component current = measurement("gui.docking_rocket.current_vel.name", velocity);

        graphics.text(minecraft.font, target, right - minecraft.font.width(target), row + 50, GREY, false);
        graphics.text(minecraft.font, current, right - minecraft.font.width(current), row + 35, GREY, false);
        graphics.text(minecraft.font, Component.translatable("gui.docking_rocket.distance_from.name"), 50, row + 15, GREY, false);
        graphics.text(minecraft.font, "X: " + format(x), 50, row + 35, Math.abs(x) > 15 ? warning : GREY, false);
        boolean blink = Math.abs(y) >= 1.9 && Math.abs(y) <= 50 && rocket.tickCount / 10 % 2 == 0;
        graphics.text(minecraft.font, "Y: " + format(y), 50, row + 45, blink ? warning : GREY, false);
        graphics.text(minecraft.font, "Z: " + format(z), 50, row + 55, Math.abs(z) > 15 ? warning : GREY, false);
    }

    private static Component measurement(String translation, double value)
    {
        return Component.translatable(translation).append(": ").append(format(value));
    }

    private static String format(double value)
    {
        return String.format(Locale.ROOT, "%.2f", value);
    }
}
