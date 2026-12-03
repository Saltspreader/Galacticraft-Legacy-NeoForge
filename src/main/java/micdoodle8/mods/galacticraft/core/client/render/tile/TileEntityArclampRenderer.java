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
import micdoodle8.mods.galacticraft.core.blocks.BlockBrightLamp;
import micdoodle8.mods.galacticraft.core.client.model.VehicleMesh;
import micdoodle8.mods.galacticraft.core.tile.TileEntityArclamp;
import net.minecraft.client.Minecraft;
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

public final class TileEntityArclampRenderer implements BlockEntityRenderer<TileEntityArclamp, TileEntityArclampRenderer.State>
{
    public static final Identifier lightTexture = Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/misc/light.png");
    private static final RenderType METAL = RenderTypes.entityCutout(
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/misc/underoil.png"));
    private static final RenderType LIGHT = RenderTypes.entityCutout(
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/model/white.png"));
    private final VehicleMesh metal = VehicleMesh.loadFromNamespace(
        Minecraft.getInstance().getResourceManager(), Constants.MOD_ID_CORE, "arclamp_metal", "main");

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
            event.registerBlockEntityRenderer(GCBlockEntities.ARCLAMP.get(), context -> new TileEntityArclampRenderer()));
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(TileEntityArclamp tile, State state, float partialTick, Vec3 camera,
        ModelFeatureRenderer.CrumblingOverlay breaking)
    {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTick, camera, breaking);
        state.side = tile.getBlockState().getValue(BlockBrightLamp.FACING).get3DDataValue();
        state.facing = tile.facing;
        state.color = tile.getEnabled() ? 0xFFFFFFFF : 0xFF1A1A1A;
    }

    @Override
    public int getViewDistance()
    {
        return (int) Math.sqrt(Constants.RENDERDISTANCE_LONG);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        int side = state.side;
        int metaFacing = state.facing;
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        switch (side)
        {
            case 0:
                break;
            case 1:
                pose.rotateDegrees(Axis.XP, 180);
                if (metaFacing < 2)
                {
                    metaFacing ^= 1;
                }
                break;
            case 2:
                pose.rotateDegrees(Axis.XP, 90);
                metaFacing ^= 1;
                break;
            case 3:
                pose.rotateDegrees(Axis.XN, 90);
                break;
            case 4:
                pose.rotateDegrees(Axis.ZN, 90);
                metaFacing -= 2;
                if (metaFacing < 0)
                {
                    metaFacing = 1 - metaFacing;
                }
                break;
            case 5:
                pose.rotateDegrees(Axis.ZP, 90);
                metaFacing += 2;
                if (metaFacing > 3)
                {
                    metaFacing = 5 - metaFacing;
                }
                break;
        }

        pose.translate(0, -0.175F, 0);

        switch (metaFacing)
        {
            case 0:
                break;
            case 1:
                pose.rotateDegrees(Axis.YP, 180);
                break;
            case 2:
                pose.rotateDegrees(Axis.YP, 90);
                break;
            case 3:
                pose.rotateDegrees(Axis.YP, 270);
                break;
        }

        pose.rotateDegrees(Axis.XN, 45);
        pose.scale(0.048F, 0.048F, 0.048F);
        this.metal.submit(pose, collector, METAL, state.lightCoords, -1);
        int color = state.color;
        collector.submitCustomGeometry(pose, LIGHT, (transform, out) -> {
            vertex(transform, out, color, -3.4331F, 3.4331F);
            vertex(transform, out, color, 3.4331F, 3.4331F);
            vertex(transform, out, color, 3.4331F, -3.4331F);
            vertex(transform, out, color, -3.4331F, -3.4331F);
        });
        pose.popPose();
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, int color, float x, float z)
    {
        out.addVertex(pose, x, 2.3703F, z).setColor(color).setUv(0, 0)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
    }

    public static final class State extends BlockEntityRenderState
    {
        private int side;
        private int facing;
        private int color;
    }
}
