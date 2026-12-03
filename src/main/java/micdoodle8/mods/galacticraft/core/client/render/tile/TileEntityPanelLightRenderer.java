/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.render.tile;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.blocks.BlockPanelLighting;
import micdoodle8.mods.galacticraft.core.blocks.BlockPanelLighting.PanelType;
import micdoodle8.mods.galacticraft.core.tile.TileEntityPanelLight;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class TileEntityPanelLightRenderer implements BlockEntityRenderer<TileEntityPanelLight, TileEntityPanelLightRenderer.State>
{
    private static final RenderType LIGHT = RenderTypes.entityCutout(
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/model/white.png"));

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
            event.registerBlockEntityRenderer(GCBlockEntities.PANEL_LIGHT.get(), context -> new TileEntityPanelLightRenderer()));
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(TileEntityPanelLight tile, State state, float partialTick, Vec3 camera,
        ModelFeatureRenderer.CrumblingOverlay breaking)
    {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTick, camera, breaking);
        state.mount = tile.meta;
        state.type = tile.getPanelType();
        state.color = tile.getEnabled() ? 0xFF000000 | tile.color : 0xFF181818;
        state.hasBase = tile.getLevel() instanceof ClientLevel;
        if (tile.getLevel() instanceof ClientLevel level)
        {
            var pos = tile.getBlockPos();
            state.base.randomSeedPos = pos;
            state.base.blockPos = pos;
            state.base.blockState = tile.getBaseBlock();
            state.base.biome = level.getBiome(pos);
            state.base.cardinalLighting = level.cardinalLighting();
            state.base.lightEngine = level.getLightEngine();
        }
    }

    @Override
    public int getViewDistance()
    {
        return (int) Math.sqrt(Constants.RENDERDISTANCE_LONG);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        if (state.hasBase)
        {
            collector.submitMovingBlock(pose, state.base, 0);
        }
        int side = (state.mount & 7) ^ 1;
        int rot = state.mount >> 3;
        PanelType type = state.type;
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        switch (side)
        {
            case 0:
                break;
            case 1:
                pose.rotateDegrees(Axis.XP, 180);
                break;
            case 2:
                pose.rotateDegrees(Axis.XP, 90);
                break;
            case 3:
                pose.rotateDegrees(Axis.XN, 90);
                break;
            case 4:
                pose.rotateDegrees(Axis.ZN, 90);
                rot = (rot + 1) % 4;
                break;
            case 5:
                pose.rotateDegrees(Axis.ZP, 90);
                rot = (rot + 1) % 4;
                break;
        }

        if (rot > 0)
        {
            pose.rotateDegrees(Axis.YP, 90F * rot);
        }

        if (type == BlockPanelLighting.PanelType.SFDIAG)
        {
            pose.rotateDegrees(Axis.YP, 45);
        }

        pose.translate(-0.5F, -0.5F, -0.5F);
        int color = state.color;
        collector.submitCustomGeometry(pose, LIGHT, (transform, out) -> {
            if (type == PanelType.SFDIAG)
            {
                rect(transform, out, color, 0.359F, 0.005F, 0.639F, 0.055F);
                rect(transform, out, color, 0.609F, 0.238F, 0.869F, 0.288F);
                rect(transform, out, color, 0.129F, 0.238F, 0.389F, 0.288F);
                return;
            }
            float a = switch (type)
            {
                case SQUARE -> 0.15F;
                case SPOTS -> 0.21F;
                case LINEAR -> 0.08F;
                default -> 0.1F;
            };
            float b = type == PanelType.SPOTS ? 0.29F : type == PanelType.SF ? 0.4F : 0.5F;
            float c = switch (type)
            {
                case LINEAR -> 0.36F;
                case SF -> 0.35F;
                default -> a;
            };
            rect(transform, out, color, a, c, b, b);
            rect(transform, out, color, 1F - b, c, 1F - a, b);
            rect(transform, out, color, a, 1F - b, b, 1F - c);
            rect(transform, out, color, 1F - b, 1F - b, 1F - a, 1F - c);
        });
        pose.popPose();
    }

    private static void rect(PoseStack.Pose pose, VertexConsumer out, int color, float x0, float z0, float x1, float z1)
    {
        vertex(pose, out, color, x0, z1);
        vertex(pose, out, color, x1, z1);
        vertex(pose, out, color, x1, z0);
        vertex(pose, out, color, x0, z0);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, int color, float x, float z)
    {
        out.addVertex(pose, x, 1.01F, z).setColor(color).setUv(0, 0)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
    }

    public static final class State extends BlockEntityRenderState
    {
        private final MovingBlockRenderState base = new MovingBlockRenderState();
        private boolean hasBase;
        private int mount;
        private int color;
        private PanelType type;
    }
}
