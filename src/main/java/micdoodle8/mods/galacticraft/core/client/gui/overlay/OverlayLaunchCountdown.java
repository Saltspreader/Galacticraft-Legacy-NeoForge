/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.overlay;

import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.gui.overlay.ForgeLayeredDraw;

public final class OverlayLaunchCountdown
{
    public static void register()
    {
        AddGuiOverlayLayersEvent.BUS.addListener(event -> event.getLayeredDraw().addAbove(
                ForgeLayeredDraw.PRE_SLEEP_STACK,
                Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "launch_countdown"), ForgeLayeredDraw.CAMERA_OVERLAY, OverlayLaunchCountdown::extractHud));
    }

    private static void extractHud(GuiGraphicsExtractor graphics, DeltaTracker delta)
    {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.gui.screen() != null || minecraft.gui.hud.isHidden()
            || minecraft.options.getCameraType().isFirstPerson()
            || !(minecraft.player.getVehicle() instanceof EntitySpaceshipBase ship) || ship.getLaunched())
        {
            return;
        }

        int seconds = Math.floorDiv(ship.timeUntilLaunch, 20);
        int scale = seconds <= 10 ? 4 : 2;
        int y = seconds <= 10 ? graphics.guiHeight() / 20 : graphics.guiHeight() / 8;
        graphics.pose().pushMatrix().scale(scale, scale);
        graphics.centeredText(minecraft.font, Integer.toString(seconds), graphics.guiWidth() / (2 * scale), y, 0xFFFF0000);
        graphics.pose().popMatrix();
    }
}
