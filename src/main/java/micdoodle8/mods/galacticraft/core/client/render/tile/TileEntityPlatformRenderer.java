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
import micdoodle8.mods.galacticraft.core.blocks.BlockPlatform;
import micdoodle8.mods.galacticraft.core.tile.TileEntityPlatform;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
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

public final class TileEntityPlatformRenderer implements BlockEntityRenderer<TileEntityPlatform, TileEntityPlatformRenderer.State>
{
    private static final RenderType PLATFORM = RenderTypes.entityCutout(
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/model/platform_moving.png"));
    private static final RenderType LIGHT = RenderTypes.entityCutout(
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/model/white.png"));
    private final Model<State> panel = createModel();

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
            event.registerBlockEntityRenderer(GCBlockEntities.PLATFORM.get(), context -> new TileEntityPlatformRenderer()));
    }

    private static Model<State> createModel()
    {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("panel", CubeListBuilder.create().texOffs(0, 0).mirror()
            .addBox(-22F, -3.5F, -22F, 44F, 7F, 44F), PartPose.ZERO);
        return new Model<>(LayerDefinition.create(mesh, 128, 128).bakeRoot(), RenderTypes::entityCutout) {};
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(TileEntityPlatform tile, State state, float partialTick, Vec3 camera,
        ModelFeatureRenderer.CrumblingOverlay breaking)
    {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTick, camera, breaking);
        state.corner = tile.getBlockState().getValue(BlockPlatform.CORNER) == BlockPlatform.EnumCorner.NW;
        if (!state.corner)
        {
            return;
        }
        state.moving = tile.isMoving();
        state.drawPanel = tile.shouldRenderMovingPanel();
        state.offset = tile.getYOffset(partialTick);
        state.activation = tile.lightEnabled() ? (tile.lightColor() == 1 ? 0xFFFF7373 : 0xFF7DFF7D) : 0;
        state.lightCoords = state.moving
            ? Math.round(tile.getMeanLightX(state.offset)) | (Math.round(tile.getMeanLightZ(state.offset)) << 16)
            : tile.getBlendedLight();
    }

    @Override
    public boolean shouldRenderOffScreen()
    {
        return true;
    }

    @Override
    public int getViewDistance()
    {
        return (int) Math.sqrt(Constants.RENDERDISTANCE_MEDIUM);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        if (!state.corner)
        {
            return;
        }

        pose.pushPose();
        pose.translate(1, 0, 1);
        pose.rotateDegrees(Axis.YP, 90);
        if (state.drawPanel)
        {
            pose.pushPose();
            pose.translate(0, 0.79F + state.offset, 0);
            float scale = 1.125F * 16F / 44F;
            pose.scale(scale, scale, scale);
            collector.submitModel(this.panel, state, pose, PLATFORM, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }

        if (state.activation != 0 || state.moving && state.drawPanel)
        {
            int activation = state.activation;
            float offset = state.offset;
            boolean moving = state.moving && state.drawPanel;
            for (int side = 0; side < 4; side++)
            {
                collector.submitCustomGeometry(pose, LIGHT, (transform, out) -> {
                    if (activation != 0)
                    {
                        vertex(transform, out, activation, -0.58F, 0.9376F, 0.72F, 0, 1, 0);
                        vertex(transform, out, activation, 0.58F, 0.9376F, 0.72F, 0, 1, 0);
                        vertex(transform, out, activation, 0.58F, 0.9376F, 0.7F, 0, 1, 0);
                        vertex(transform, out, activation, -0.58F, 0.9376F, 0.7F, 0, 1, 0);
                    }
                    if (moving)
                    {
                        strip(transform, out, 0.812F + offset, 0.838F + offset);
                        strip(transform, out, 0.742F + offset, 0.764666F + offset);
                    }
                });
                pose.rotateDegrees(Axis.YP, 90);
            }
        }
        pose.popPose();
    }

    private static void strip(PoseStack.Pose pose, VertexConsumer out, float bottom, float top)
    {
        int yellow = 0xFFFFD641;
        vertex(pose, out, yellow, -0.563F, bottom, 0.523F, -1, 0, 0);
        vertex(pose, out, yellow, -0.563F, top, 0.523F, -1, 0, 0);
        vertex(pose, out, yellow, -0.563F, top, -0.523F, -1, 0, 0);
        vertex(pose, out, yellow, -0.563F, bottom, -0.523F, -1, 0, 0);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, int color, float x, float y, float z,
        float nx, float ny, float nz)
    {
        out.addVertex(pose, x, y, z).setColor(color).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(pose, nx, ny, nz);
    }

    public static final class State extends BlockEntityRenderState
    {
        private boolean corner;
        private boolean drawPanel;
        private boolean moving;
        private float offset;
        private int activation;
    }
}
