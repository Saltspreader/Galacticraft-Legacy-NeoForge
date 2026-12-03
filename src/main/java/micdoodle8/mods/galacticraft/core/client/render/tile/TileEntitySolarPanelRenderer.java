/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.render.tile;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.client.model.block.ModelSolarPanel;
import micdoodle8.mods.galacticraft.core.tile.TileEntitySolar;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class TileEntitySolarPanelRenderer
    implements BlockEntityRenderer<TileEntitySolar, TileEntitySolarPanelRenderer.RenderState>
{
    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox(TileEntitySolar blockEntity)
    {
        return blockEntity.getRenderBoundingBox();
    }

    private static final Identifier BASIC = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/model/solar_panel_basic.png");
    private static final Identifier ADVANCED = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/model/solar_panel_advanced.png");
    private final ModelSolarPanel pole = new ModelSolarPanel(true);
    private final ModelSolarPanel panel = new ModelSolarPanel(false);

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
            event.registerBlockEntityRenderer(GCBlockEntities.SOLAR_PANEL.get(), context -> new TileEntitySolarPanelRenderer()));
    }

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(TileEntitySolar tile, RenderState state, float partialTick, Vec3 camera,
        ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTick, camera, breakProgress);
        state.texture = tile.tierGC == 2 ? ADVANCED : BASIC;
        // The two legacy sky angles differed by this fixed fraction of a turn.
        state.tilt = tile.currentAngle + 0.784690560F * 360F;
    }

    @Override
    public boolean shouldRenderOffScreen()
    {
        return true;
    }

    @Override
    public void submit(RenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        pose.pushPose();
        pose.translate(0.5, 1.0, 0.5);
        collector.submitModel(this.pole, null, pose, state.texture, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);

        pose.translate(0.0, 1.5, 0.0);
        pose.rotateDegrees(Axis.ZP, 180F);
        pose.rotateDegrees(Axis.YP, -90F);
        pose.rotateDegrees(Axis.XP, state.tilt);
        collector.submitModel(this.panel, null, pose, state.texture, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }

    public static final class RenderState extends BlockEntityRenderState
    {
        private Identifier texture;
        private float tilt;
    }
}
