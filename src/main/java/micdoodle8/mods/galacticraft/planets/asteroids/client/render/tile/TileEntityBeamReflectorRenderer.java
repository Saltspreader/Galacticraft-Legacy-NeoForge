/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.client.render.tile;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import micdoodle8.mods.galacticraft.planets.asteroids.client.render.NetworkRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.client.model.VehicleMesh;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityBeamReflector;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class TileEntityBeamReflectorRenderer implements BlockEntityRenderer<TileEntityBeamReflector, TileEntityBeamReflectorRenderer.State>
{
    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox(TileEntityBeamReflector blockEntity)
    {
        return blockEntity.getRenderBoundingBox();
    }

    private static final net.minecraft.client.renderer.rendertype.RenderType TEXTURE = RenderTypes.entityCutout(
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "textures/blocks/beam_reflector.png"));
    private final VehicleMesh base;
    private final VehicleMesh axle;
    private final VehicleMesh energyBlaster;
    private final VehicleMesh ring;

    private TileEntityBeamReflectorRenderer()
    {
        var resources = Minecraft.getInstance().getResourceManager();
        this.base = VehicleMesh.load(resources, "block/reflector", "Base");
        this.axle = VehicleMesh.load(resources, "block/reflector", "Axle");
        this.energyBlaster = VehicleMesh.load(resources, "block/reflector", "EnergyBlaster");
        this.ring = VehicleMesh.load(resources, "block/reflector", "Ring");
    }

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
            event.registerBlockEntityRenderer(GCBlockEntities.BEAM_REFLECTOR.get(), context -> new TileEntityBeamReflectorRenderer()));
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(TileEntityBeamReflector tile, State state, float partialTick, Vec3 camera,
        ModelFeatureRenderer.CrumblingOverlay breaking)
    {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTick, camera, breaking);
        state.beam = NetworkRenderer.extractBeam(tile, partialTick);
        state.yaw = tile.yaw;
        state.pitch = tile.pitch;
        state.spin = (tile.ticks % 72 + partialTick) * 5F;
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
        NetworkRenderer.submitBeam(state.beam, pose, collector);
        pose.pushPose();
        pose.translate(0.5F, 0, 0.5F);
        pose.scale(0.5F, 0.5F, 0.5F);
        this.base.submit(pose, collector, TEXTURE, state.lightCoords, -1);
        pose.rotateDegrees(Axis.YP, state.yaw);
        this.axle.submit(pose, collector, TEXTURE, state.lightCoords, -1);
        pose.translate(0, 1.13228F, 0);
        pose.rotateDegrees(Axis.XP, state.pitch);
        pose.translate(0, -1.13228F, 0);
        this.energyBlaster.submit(pose, collector, TEXTURE, state.lightCoords, -1);
        pose.translate(0, 1.13228F, 0);
        pose.rotateDegrees(Axis.ZP, state.spin);
        pose.translate(0, -1.13228F, 0);
        this.ring.submit(pose, collector, TEXTURE, state.lightCoords, -1);
        pose.popPose();
    }

    public static final class State extends BlockEntityRenderState
    {
        private NetworkRenderer.Beam beam;
        private float yaw;
        private float pitch;
        private float spin;
    }
}
