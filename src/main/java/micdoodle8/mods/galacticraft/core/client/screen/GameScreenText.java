/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.screen;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import micdoodle8.mods.galacticraft.core.dimension.GCWorldProperties;
import micdoodle8.mods.galacticraft.api.client.IGameScreen;
import micdoodle8.mods.galacticraft.api.client.IScreenManager;
import micdoodle8.mods.galacticraft.api.entity.ITelemetry;
import micdoodle8.mods.galacticraft.core.tile.TileEntityTelemetry;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public final class GameScreenText implements IGameScreen
{
    private static final int LINE_HEIGHT = 10;
    private float frame;

    @Override
    public void setFrameSize(float frameSize)
    {
        this.frame = frameSize;
    }

    @Override
    public void submit(int type, float ticks, float width, float height, IScreenManager manager,
        PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        GameScreenBasic.quad(pose, collector, GameScreenBasic.BLANK, 0xFF000000, this.frame, this.frame,
            width - this.frame, height - this.frame, 0.005F, 0, 0, 1, 1);
        DrawGameScreen screen = manager instanceof DrawGameScreen display ? display : null;
        TileEntityTelemetry telemetry = screen == null ? null : TileEntityTelemetry.getNearest(screen.driver);
        Entity subject = telemetry == null ? null : screen.telemetrySubject(telemetry);
        List<String> lines = this.lines(manager.getLevel(), telemetry, subject);
        Font font = Minecraft.getInstance().font;
        int textWidth = lines.stream().mapToInt(font::width).max().orElse(1);
        int textHeight = lines.size() * LINE_HEIGHT;
        float padding = this.frame + 0.025F * Math.min(width, height);
        float previewWidth = subject == null ? 0 : (width - 2 * padding) * 0.3F;
        float scale = Math.min((width - 2 * padding - previewWidth) / Math.max(1, textWidth),
            (height - 2 * padding) / textHeight);
        if (scale <= 0)
        {
            return;
        }

        pose.pushPose();
        pose.translate((width - previewWidth - textWidth * scale) / 2, (height - textHeight * scale) / 2, 0);
        pose.scale(scale, scale, scale);
        for (int line = 0; line < lines.size(); line++)
        {
            collector.submitText(pose, 0, line * LINE_HEIGHT,
                Component.literal(lines.get(line)).getVisualOrderText(), false,
                Font.DisplayMode.NORMAL, LightCoordsUtil.FULL_BRIGHT, -1, 0, 0);
        }
        pose.popPose();
        if (subject != null)
        {
            this.submitPreview(telemetry, subject, width - padding - previewWidth / 2, height,
                Math.min(previewWidth, height - 2 * padding), pose, collector, camera);
        }
    }

    private void submitPreview(TileEntityTelemetry telemetry, Entity subject, float x, float height, float size,
        PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        EntityRenderState state = dispatcher.extractEntity(subject, 0);
        state.nameTag = null;
        state.scoreText = null;
        state.passengerOffset = null;
        state.leashStates = null;
        state.shadowPieces.clear();
        state.displayFireAnimation = false;
        state.isInvisible = false;
        state.outlineColor = EntityRenderState.NO_OUTLINE;
        state.lightCoords = LightCoordsUtil.FULL_BRIGHT;
        float scale = size * 0.65F / Math.max(0.25F, Math.max(subject.getBbWidth(), subject.getBbHeight()));
        pose.pushPose();
        pose.translate(x, (height + subject.getBbHeight() * scale) / 2, -size / 2);
        pose.rotateDegrees(Axis.ZP, 180);
        pose.rotateDegrees(Axis.YP, 25);
        pose.scale(scale, scale, scale);
        if (subject instanceof ITelemetry custom)
        {
            custom.adjustDisplay(telemetry.clientData, pose);
        }
        dispatcher.submit(state, camera, 0, 0, 0, pose, collector);
        pose.popPose();
    }

    private List<String> lines(Level level, TileEntityTelemetry telemetry, Entity subject)
    {
        if (telemetry == null || telemetry.clientName.isEmpty())
        {
            long dayLength = level == null ? 0 : GCWorldProperties.dayLength(level);
            long seconds = dayLength <= 0 ? 0 : (Math.floorMod(level.getDefaultClockTime(), dayLength) * 86400L / dayLength + 21600L) % 86400L;
            return List.of(GCCoreUtil.translate("gui.display.nolink"),
                String.format(Locale.ROOT, "%02d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60));
        }

        List<String> lines = new ArrayList<>();
        lines.add(telemetry.clientName);
        int[] data = telemetry.clientData;
        if (subject instanceof ITelemetry custom)
        {
            String[] status = {"", "", "", "", ""};
            custom.receiveData(data, status);
            for (String line : status)
            {
                if (line != null && !line.isEmpty())
                {
                    lines.add(line);
                }
            }
        }
        else if (telemetry.clientLiving)
        {
            if (data[0] > 0)
            {
                lines.add(GCCoreUtil.translate("gui.player.ouch"));
            }
            if (data[1] >= 0)
            {
                lines.add(GCCoreUtil.translate("gui.player.health") + ": " + data[1] + "%");
            }
            lines.add(data[2] + " " + GCCoreUtil.translate("gui.player.bpm"));
            if (telemetry.clientPlayer && data[3] >= 0)
            {
                lines.add(GCCoreUtil.translate("gui.player.food") + ": " + data[3] + "%");
            }
            if (telemetry.clientPlayer && data[4] >= 0)
            {
                int oxygen = data[4] % 4096 + data[4] / 4096;
                String remaining = oxygen == 180 || oxygen == 90 ? "OK"
                    : oxygen * 9 / 20 + "." + oxygen * 9 % 20 / 2 + GCCoreUtil.translate("gui.seconds");
                lines.add(GCCoreUtil.translate("gui.oxygen_storage.desc.1") + ": " + remaining);
            }
        }
        else if (data[2] >= 0)
        {
            lines.add(makeSpeedString(data[2]));
        }
        return lines;
    }

    public static String makeSpeedString(int speed100)
    {
        int whole = speed100 / 100;
        int fraction = speed100 % 100;
        return GCCoreUtil.translate("gui.rocket.speed") + ": " + whole + "."
            + (fraction > 9 ? "" : "0") + fraction + " " + GCCoreUtil.translate("gui.lander.velocityu");
    }
}
