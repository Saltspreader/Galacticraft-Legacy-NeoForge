/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.render.tile;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import com.mojang.blaze3d.vertex.PoseStack;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.client.model.VehicleMesh;
import micdoodle8.mods.galacticraft.core.entities.IBubbleProviderColored;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class TileEntityBubbleProviderRenderer<E extends BlockEntity & IBubbleProviderColored>
    implements BlockEntityRenderer<E, TileEntityBubbleProviderRenderer.RenderState>
{
    private static final RenderType SHELL = RenderTypes.entityTranslucent(
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/model/white.png"));

    private final VehicleMesh sphere = VehicleMesh.loadFromNamespace(
        Minecraft.getInstance().getResourceManager(), Constants.MOD_ID_CORE, "sphere", "Sphere");

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event -> {
            event.registerBlockEntityRenderer(GCBlockEntities.OXYGEN_DISTRIBUTOR.get(), context -> new TileEntityBubbleProviderRenderer<>());
            event.registerBlockEntityRenderer(GCBlockEntities.TERRAFORMER.get(), context -> new TileEntityBubbleProviderRenderer<>());
        });
    }

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(E tile, RenderState state, float partialTick, Vec3 camera,
        ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTick, camera, breakProgress);
        state.radius = tile.getBubbleVisible() ? tile.getBubbleSize() : 0F;
        var color = tile.getColor();
        state.color = ARGB.colorFromFloat(30F / 255F, (float) color.x, (float) color.y, (float) color.z);
    }

    @Override
    public AABB getRenderBoundingBox(E tile)
    {
        Vec3 center = Vec3.atBottomCenterOf(tile.getBlockPos()).add(0, 1, 0);
        double radius = Math.max(0.5, tile.getBubbleSize());
        return AABB.ofSize(center, radius * 2, radius * 2, radius * 2);
    }

    @Override
    public boolean shouldRenderOffScreen()
    {
        return true;
    }

    @Override
    public void submit(RenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        if (state.radius > 0F)
        {
            pose.pushPose();
            pose.translate(0.5, 1, 0.5);
            pose.scale(state.radius, state.radius, state.radius);
            this.sphere.submit(pose, collector, SHELL, LightCoordsUtil.FULL_BRIGHT, state.color);
            pose.popPose();
        }
    }

    public static final class RenderState extends BlockEntityRenderState
    {
        private float radius;
        private int color;
    }
}
