/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.overlay;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStatsClient;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerClient;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.OxygenUtil;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

public final class OverlayOxygenTanks
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/gui.png");

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(RegisterGuiLayersEvent.class, event -> event.registerAbove(
                VanillaGuiLayers.CAMERA_OVERLAYS, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "oxygen_tanks"), OverlayOxygenTanks::extractHud));
    }

    private static void extractHud(GuiGraphicsExtractor graphics, DeltaTracker delta)
    {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || player.isCreative() || player.isSpectator()
            || !OxygenUtil.shouldDisplayTankGui(minecraft.gui.screen())
            || !OxygenUtil.noAtmosphericCombustion(player.level()))
        {
            return;
        }

        GCPlayerStatsClient stats = GCPlayerStatsClient.get(player);
        if (stats == null)
        {
            return;
        }

        if (!minecraft.getDebugOverlay().showDebugScreen())
        {
            drawTanks(graphics, minecraft, stats);
        }
        if (minecraft.gui.screen() == null && !stats.isOxygenSetupValid())
        {
            OverlayOxygenWarning.draw(graphics, minecraft, player.tickCount + delta.getGameTimeDeltaPartialTick(false));
        }
    }

    private static void drawTanks(GuiGraphicsExtractor graphics, Minecraft minecraft, GCPlayerStatsClient stats)
    {
        int x = ConfigManagerCore.oxygenIndicatorLeft ? 10 : graphics.guiWidth() - 59;
        int y = ConfigManagerCore.oxygenIndicatorBottom ? graphics.guiHeight() - 57 : 11;
        int heatOffset = stats.getThermalLevel();
        int heat = Mth.clamp(heatOffset + 22, 1, 45);
        int markerY = y + 46 - Math.min(heat + 2, 45);

        graphics.pose().pushMatrix().translate(x, y + 47).scale(1, -1);
        blit(graphics, 0, 0, 66, 47, 9, 47);
        graphics.pose().popMatrix();
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 1, markerY, 76, 93 - heat,
                7, 2, 7, 1, 256, 256);
        drawTank(graphics, x + 10, y, TickHandlerClient.airRemaining);
        drawTank(graphics, x + 30, y, TickHandlerClient.airRemaining2);

        if (Math.abs(heatOffset) >= 10 && !stats.isThermalLevelNormalising())
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x - 5, markerY - 3, 84, 47,
                    4, 8, 5, 9, 256, 256, 0xFFFF0000);
            Component warning = Component.translatable("gui.warning.invalid_thermal");
            graphics.text(minecraft.font, warning, x - 8 - minecraft.font.width(warning),
                    markerY - 4, 0xFFFF0A0A, false);
        }
    }

    private static void drawTank(GuiGraphicsExtractor graphics, int x, int y, int airRemaining)
    {
        blit(graphics, x, y, 85, 0, 19, 47);
        int depletion = (90 - Mth.clamp(airRemaining, 0, 90)) / 2;
        if (depletion > 0)
        {
            blit(graphics, x + 1, y + 1, 105, 1, 17, depletion);
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y + depletion, 66, 1,
                    18, 1, 17, 1, 256, 256);
        }
    }

    private static void blit(GuiGraphicsExtractor graphics, int x, int y, int u, int v, int width, int height)
    {
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, u, v, width, height, 256, 256);
    }
}
