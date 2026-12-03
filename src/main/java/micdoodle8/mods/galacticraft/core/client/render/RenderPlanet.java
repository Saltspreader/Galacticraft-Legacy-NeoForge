/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;

public final class RenderPlanet
{
    private static final Identifier EUROPA = texture("europa");
    private static final Identifier GANYMEDE = texture("ganymede");
    private static final Identifier IO = texture("io");
    private static final Identifier SATURN = texture("saturn");
    private static final Identifier JUPITER_INNER = texture("jupiter_inner");
    private static final Identifier JUPITER_UPPER = texture("jupiter_upper");

    private RenderPlanet()
    {
    }

    public static void renderID(PoseStack pose, SubmitNodeCollector collector, int id, float scale, float ticks)
    {
        Identifier texture = switch (id)
        {
            case 0 -> EUROPA;
            case 2 -> IO;
            case 3 -> JUPITER_INNER;
            case 4 -> SATURN;
            default -> GANYMEDE;
        };
        if (id == 3)
        {
            submitPlanet(pose, collector, texture, scale * 48F / 70F, ticks, 0F);
            submitPlanet(pose, collector, JUPITER_UPPER, scale * 48.048F / 70F, ticks * 0.85F, -0.001F);
        }
        else
        {
            renderPlanet(pose, collector, texture, scale, ticks, 8F);
        }
    }

    public static void renderPlanet(PoseStack pose, SubmitNodeCollector collector, Identifier texture,
        float scale, float ticks, float relativeSize)
    {
        submitPlanet(pose, collector, texture, scale * relativeSize / 70F, ticks, 0F);
    }

    private static void submitPlanet(PoseStack pose, SubmitNodeCollector collector, Identifier texture,
        float size, float ticks, float depth)
    {
        collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(texture), (transform, out) ->
        {
            for (int band = 0; band < 6; band++)
            {
                float factor = 1F + Mth.cos((7.5F + 10F * band) / 62F);
                float scroll = ticks / 1100F - (1F - factor) * 0.15F;
                float u = 1F - (scroll - (float) Math.floor(scroll));
                float span = 0.16F * factor;
                float v = band / 12F;
                submitBand(transform, out, size, depth, u, span, v, v + 1F / 12F);
                submitBand(transform, out, size, depth, u, span, 1F - v - 1F / 12F, 1F - v);
            }
        });
    }

    private static void submitBand(PoseStack.Pose pose, VertexConsumer out, float size, float depth,
        float u, float span, float topV, float bottomV)
    {
        float left = -size / 2F;
        float right = size / 2F;
        float top = (topV - 0.5F) * size;
        float bottom = (bottomV - 0.5F) * size;
        float endU = u + span;
        if (endU <= 1F)
        {
            quad(pose, out, left, right, top, bottom, depth, u, endU, topV, bottomV);
            return;
        }

        float seam = left + size * (1F - u) / span;
        if (seam > left)
        {
            quad(pose, out, left, seam, top, bottom, depth, u, 1F, topV, bottomV);
        }
        quad(pose, out, seam, right, top, bottom, depth, 0F, endU - 1F, topV, bottomV);
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer out, float left, float right, float top,
        float bottom, float depth, float u0, float u1, float v0, float v1)
    {
        vertex(pose, out, left, bottom, depth, u0, v1);
        vertex(pose, out, right, bottom, depth, u1, v1);
        vertex(pose, out, right, top, depth, u1, v0);
        vertex(pose, out, left, top, depth, u0, v0);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, float x, float y, float z, float u, float v)
    {
        out.addVertex(pose, x, y, z).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(pose, 0F, 0F, -1F);
    }

    private static Identifier texture(String name)
    {
        return Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/misc/planets/" + name + ".png");
    }
}
