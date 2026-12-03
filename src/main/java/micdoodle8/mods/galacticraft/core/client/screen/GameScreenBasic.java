/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.screen;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import micdoodle8.mods.galacticraft.api.client.IGameScreen;
import micdoodle8.mods.galacticraft.api.client.IScreenManager;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;

public final class GameScreenBasic implements IGameScreen
{
    static final RenderType BLANK = RenderTypes.entityCutout(
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/model/white.png"));
    private static final RenderType EARTH = RenderTypes.entityCutout(
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/gui/celestialbodies/earth.png"));
    private float frame;

    @Override
    public void setFrameSize(float frameSize)
    {
        this.frame = frameSize;
    }

    @Override
    public void submit(int type, float ticks, float width, float height, IScreenManager screen,
        PoseStack pose, SubmitNodeCollector collector)
    {
        boolean blank = type == 0;
        float u = Math.max(0, (1F - width / height) / 2F);
        float v = Math.max(0, (1F - height / width) / 2F);
        float edge = this.frame;
        float right = width - edge;
        float bottom = height - edge;
        float depth = blank ? 0.005F : 0F;
        int color = blank ? 0xFF171717 : -1;
        quad(pose, collector, blank ? BLANK : EARTH, color, edge, edge, right, bottom, depth, u, v, 1 - u, 1 - v);
    }

    static void quad(PoseStack pose, SubmitNodeCollector collector, RenderType texture, int color,
        float left, float top, float right, float bottom, float depth, float u0, float v0, float u1, float v1)
    {
        collector.submitCustomGeometry(pose, texture, (transform, out) -> {
            vertex(transform, out, color, left, bottom, depth, u0, v1);
            vertex(transform, out, color, right, bottom, depth, u1, v1);
            vertex(transform, out, color, right, top, depth, u1, v0);
            vertex(transform, out, color, left, top, depth, u0, v0);
        });
    }

    static void vertex(PoseStack.Pose pose, VertexConsumer out, int color, float x, float y, float z, float u, float v)
    {
        out.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(pose, 0, 0, -1);
    }
}
