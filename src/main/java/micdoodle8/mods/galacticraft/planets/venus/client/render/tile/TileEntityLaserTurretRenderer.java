/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.client.render.tile;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.client.model.VehicleMesh;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityLaserTurret;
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
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class TileEntityLaserTurretRenderer
    implements BlockEntityRenderer<TileEntityLaserTurret, TileEntityLaserTurretRenderer.RenderState>
{
    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox(TileEntityLaserTurret blockEntity)
    {
        return blockEntity.getRenderBoundingBox();
    }

    private static final RenderType LASER = RenderTypes.entityCutout(texture("laser"));
    private static final RenderType LASER_OFF = RenderTypes.entityCutout(texture("laser_off"));
    private static final RenderType ORB = RenderTypes.entityTranslucent(texture("orb"));
    private static final RenderType BEAM = RenderTypes.entityTranslucent(
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/model/white.png"));

    private final VehicleMesh base;
    private final VehicleMesh phalange;
    private final VehicleMesh axle;
    private final VehicleMesh activeTurrets;
    private final VehicleMesh inactiveTurrets;
    private final VehicleMesh innerOrb;
    private final VehicleMesh outerOrb;

    private TileEntityLaserTurretRenderer(ResourceManager resources)
    {
        this.base = VehicleMesh.load(resources, "laser", "baseConnector0", "baseConnector1");
        this.phalange = VehicleMesh.load(resources, "laser", "phalange");
        this.axle = VehicleMesh.load(resources, "laser", "phalangeAxle");
        this.activeTurrets = VehicleMesh.load(resources, "laser", "turretLeft", "turretRight");
        this.inactiveTurrets = VehicleMesh.load(resources, "laser", "turretLeft_off", "turretRight_off");
        this.innerOrb = VehicleMesh.load(resources, "orb", "inner_Icosphere");
        this.outerOrb = VehicleMesh.load(resources, "orb", "outer_Icosphere.001");
    }

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
            event.registerBlockEntityRenderer(GCBlockEntities.LASER_TURRET.get(),
                context -> new TileEntityLaserTurretRenderer(Minecraft.getInstance().getResourceManager())));
    }

    private static Identifier texture(String name)
    {
        return Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "textures/blocks/" + name + ".png");
    }

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(TileEntityLaserTurret tile, RenderState state, float partialTick, Vec3 camera,
        ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTick, camera, breakProgress);
        state.yaw = tile.yaw;
        state.pitch = tile.pitch;
        state.active = tile.active;
        state.charge = tile.chargeLevel;
        state.orbRotation = Mth.lerp(partialTick, chargeRotation(state.charge), chargeRotation(state.charge + 1));
        state.shotLength = 0F;
        state.shotWidth = 0F;
        if (tile.timeSinceShot > 0 && tile.timeSinceShot < 5 && tile.getLevel() != null)
        {
            Entity target = tile.getLevel().getEntity(tile.targettedEntity);
            if (target != null)
            {
                Vec3 start = Vec3.atBottomCenterOf(tile.getBlockPos()).add(0, 1.78, 0);
                state.shotLength = Math.max(0F, (float) target.getEyePosition(partialTick).distanceTo(start) - 0.8F);
                state.shotWidth = Mth.lerp(partialTick, shotWidth(tile.timeSinceShot), shotWidth(tile.timeSinceShot + 1));
            }
        }
    }

    private static float chargeRotation(int charge)
    {
        return (float) Math.pow(charge / 5F + 1F, 2.5);
    }

    private static float shotWidth(int age)
    {
        return (float) Math.pow((5F - age) / 5F + 1F, 2.5) * 0.5F;
    }

    @Override
    public boolean shouldRenderOffScreen()
    {
        return true;
    }

    @Override
    public int getViewDistance()
    {
        return (int) Math.sqrt(Constants.RENDERDISTANCE_LONG);
    }

    @Override
    public void submit(RenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        pose.pushPose();
        pose.translate(0.5F, 1.5F, 0.5F);
        this.submitTurret(state, pose, collector);

        pose.rotateDegrees(Axis.YP, state.yaw);
        pose.rotateDegrees(Axis.ZN, state.pitch);
        pose.translate(-0.6F, 0.28F, 0F);
        if (state.charge > 0)
        {
            collector.submitCustomGeometry(pose, BEAM, (transform, consumer) -> {
                guideLine(transform, consumer, 0.09F, 0.275F, 0F, 0F);
                guideLine(transform, consumer, 0F, 0F, 0.09F, -0.275F);
                guideLine(transform, consumer, 0.09F, -0.275F, 0.09F, 0.275F);
            });
            pose.pushPose();
            float size = 0.01F + state.charge / 600F;
            pose.scale(size, size, size);
            pose.rotateDegrees(Axis.YP, state.orbRotation);
            this.innerOrb.submit(pose, collector, ORB, LightCoordsUtil.FULL_BRIGHT, 0xFFFFFFFF);
            pose.rotateDegrees(Axis.YP, state.orbRotation);
            this.outerOrb.submit(pose, collector, ORB, LightCoordsUtil.FULL_BRIGHT, 0xFFFFFFFF);
            pose.popPose();
        }

        float length = state.shotLength;
        float width = state.shotWidth;
        if (length > 0F)
        {
            collector.submitCustomGeometry(pose, BEAM, (transform, consumer) -> {
                beamQuad(transform, consumer, length, width * 0.101F, 1F);
                beamQuad(transform, consumer, length, width * 0.101F, -1F);
                beamQuad(transform, consumer, length, width * 0.15F, 1F);
                beamQuad(transform, consumer, length, width * 0.15F, -1F);
            });
        }
        pose.popPose();
    }

    private void submitTurret(RenderState state, PoseStack pose, SubmitNodeCollector collector)
    {
        pose.pushPose();
        pose.scale(1F / 16F, 1F / 16F, 1F / 16F);
        pose.pushPose();
        pose.scale(0.9F, 1F, 0.9F);
        this.base.submit(pose, collector, LASER, state.lightCoords, 0xFFFFFFFF);
        pose.popPose();

        pose.rotateDegrees(Axis.YP, state.yaw);
        float partialRotation = Math.abs(state.pitch) * state.pitch / 120F;
        pose.rotateDegrees(Axis.ZN, partialRotation);
        pose.pushPose();
        pose.scale(1.1F, 1F, 1F);
        this.phalange.submit(pose, collector, LASER, state.lightCoords, 0xFFFFFFFF);
        pose.popPose();

        pose.rotateDegrees(Axis.ZN, state.pitch - partialRotation);
        this.axle.submit(pose, collector, LASER, state.lightCoords, 0xFFFFFFFF);
        if (state.active)
        {
            this.activeTurrets.submit(pose, collector, LASER, state.lightCoords, 0xFFFFFFFF);
        }
        else
        {
            this.inactiveTurrets.submit(pose, collector, LASER_OFF, state.lightCoords, 0xFFFFFFFF);
        }
        pose.popPose();
    }

    private static void guideLine(PoseStack.Pose pose, VertexConsumer out, float x0, float z0, float x1, float z1)
    {
        float dx = x1 - x0;
        float dz = z1 - z0;
        float scale = 0.003F / (float) Math.hypot(dx, dz);
        float xOffset = -dz * scale;
        float zOffset = dx * scale;
        vertex(pose, out, x0 - xOffset, 0F, z0 - zOffset, 0xFF00FF00);
        vertex(pose, out, x0 + xOffset, 0F, z0 + zOffset, 0xFF00FF00);
        vertex(pose, out, x1 + xOffset, 0F, z1 + zOffset, 0xFF00FF00);
        vertex(pose, out, x1 - xOffset, 0F, z1 - zOffset, 0xFF00FF00);
    }

    private static void beamQuad(PoseStack.Pose pose, VertexConsumer out, float length, float radius, float slope)
    {
        float farRadius = radius * 0.4F;
        vertex(pose, out, 0F, radius, radius * slope, 0x8000FF00);
        vertex(pose, out, 0F, -radius, -radius * slope, 0x8000FF00);
        vertex(pose, out, -length, -farRadius, -farRadius * slope, 0x8000FF00);
        vertex(pose, out, -length, farRadius, farRadius * slope, 0x8000FF00);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, float x, float y, float z, int color)
    {
        out.addVertex(pose, x, y, z).setColor(color).setUv(0.5F, 0.5F)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(pose, 0F, 1F, 0F);
    }

    public static final class RenderState extends BlockEntityRenderState
    {
        private float yaw;
        private float pitch;
        private boolean active;
        private int charge;
        private float orbRotation;
        private float shotLength;
        private float shotWidth;
    }
}
