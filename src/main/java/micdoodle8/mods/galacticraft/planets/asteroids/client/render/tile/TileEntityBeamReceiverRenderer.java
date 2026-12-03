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
import micdoodle8.mods.galacticraft.core.tile.ReceiverMode;
import micdoodle8.mods.galacticraft.core.client.model.VehicleMesh;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityBeamReceiver;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class TileEntityBeamReceiverRenderer implements BlockEntityRenderer<TileEntityBeamReceiver, TileEntityBeamReceiverRenderer.State>
{
    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox(TileEntityBeamReceiver blockEntity)
    {
        return blockEntity.getRenderBoundingBox();
    }

    private static final net.minecraft.client.renderer.rendertype.RenderType TEXTURE = RenderTypes.entityCutout(
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "textures/blocks/beam_receiver.png"));
    private static final net.minecraft.client.renderer.rendertype.RenderType COLOR = RenderTypes.entityCutout(
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/model/white.png"));
    private final VehicleMesh main;
    private final VehicleMesh receiver;
    private final VehicleMesh ring;

    private TileEntityBeamReceiverRenderer()
    {
        var resources = Minecraft.getInstance().getResourceManager();
        this.main = VehicleMesh.load(resources, "block/receiver", "Main");
        this.receiver = VehicleMesh.load(resources, "block/receiver", "Receiver");
        this.ring = VehicleMesh.load(resources, "block/receiver", "Ring");
    }

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
            event.registerBlockEntityRenderer(GCBlockEntities.BEAM_RECEIVER.get(), context -> new TileEntityBeamReceiverRenderer()));
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(TileEntityBeamReceiver tile, State state, float partialTick, Vec3 camera,
        ModelFeatureRenderer.CrumblingOverlay breaking)
    {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTick, camera, breaking);
        state.beam = NetworkRenderer.extractBeam(tile, partialTick);
        state.facing = tile.facing;
        boolean receiving = tile.modeReceive == ReceiverMode.RECEIVE.ordinal();
        boolean extracting = tile.modeReceive == ReceiverMode.EXTRACT.ordinal();
        state.color = receiving ? 0xFF00CC00 : extracting ? 0xFF000099 : 0xFF191919;
        state.spin = receiving || extracting ? -((tile.ticks % 36 + partialTick) * 50F) : 0;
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
        if (state.facing == null)
        {
            return;
        }
        pose.pushPose();
        pose.translate(0.5F, 0, 0.5F);
        pose.scale(0.85F, 0.85F, 0.85F);
        switch (state.facing)
        {
            case DOWN -> {
                pose.translate(0.7F, -0.15F, 0);
                pose.rotateDegrees(Axis.ZP, 90);
            }
            case UP -> {
                pose.translate(-0.7F, 1.3F, 0);
                pose.rotateDegrees(Axis.ZP, -90);
            }
            default -> {
                pose.translate(state.facing.getStepX() * 0.7F, -0.15F, state.facing.getStepZ() * 0.7F);
                float yaw = switch (state.facing)
                {
                    case EAST -> 180F;
                    case SOUTH -> 90F;
                    case NORTH -> 270F;
                    default -> 0F;
                };
                pose.rotateDegrees(Axis.YP, yaw);
            }
        }
        this.main.submit(pose, collector, TEXTURE, state.lightCoords, -1);
        this.receiver.submit(pose, collector, COLOR, state.lightCoords, state.color);
        pose.translate(0.34772F, 0.75097F, 0);
        pose.rotateDegrees(Axis.XP, state.spin);
        pose.translate(-0.34772F, -0.75097F, 0);
        this.ring.submit(pose, collector, TEXTURE, state.lightCoords, -1);
        pose.popPose();
    }

    public static final class State extends BlockEntityRenderState
    {
        private NetworkRenderer.Beam beam;
        private Direction facing;
        private int color;
        private float spin;
    }
}
