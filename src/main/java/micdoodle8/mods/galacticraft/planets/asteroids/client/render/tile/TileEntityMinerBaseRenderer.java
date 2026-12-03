/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.client.render.tile;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.client.model.VehicleMesh;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityMinerBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class TileEntityMinerBaseRenderer
    implements BlockEntityRenderer<TileEntityMinerBase, TileEntityMinerBaseRenderer.State>
{
    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox(TileEntityMinerBase blockEntity)
    {
        return blockEntity.getRenderBoundingBox();
    }

    private static final RenderType DOCK = RenderTypes.entityCutout(
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "textures/blocks/minerbase.png"));

    private final VehicleMesh mesh = VehicleMesh.load(Minecraft.getInstance().getResourceManager(), "minerbase0", "dock.001");

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
            event.registerBlockEntityRenderer(GCBlockEntities.MINER_BASE.get(), context -> new TileEntityMinerBaseRenderer()));
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(TileEntityMinerBase tile, State state, float partialTick, Vec3 camera,
        ModelFeatureRenderer.CrumblingOverlay breaking)
    {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTick, camera, breaking);
        state.master = tile.isMaster;
        state.yaw = switch (tile.facing)
        {
            case WEST -> 90F;
            case SOUTH -> 180F;
            case EAST -> 270F;
            default -> 0F;
        };
        var level = tile.getLevel();
        if (!state.master || level == null)
        {
            return;
        }

        int blockLight = 0;
        int skyLight = 0;
        BlockPos corner = tile.getBlockPos();
        for (BlockPos pos : BlockPos.betweenClosed(corner, corner.offset(1, 1, 1)))
        {
            int packed = LightCoordsUtil.getLightCoords(level, pos);
            blockLight += LightCoordsUtil.block(packed);
            skyLight += LightCoordsUtil.sky(packed);
        }
        state.lightCoords = LightCoordsUtil.pack(blockLight / 8, skyLight / 8);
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
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        if (!state.master)
        {
            return;
        }

        pose.pushPose();
        pose.translate(1F, 1F, 1F);
        pose.rotateDegrees(Axis.YP, state.yaw);
        pose.scale(0.05F, 0.05F, 0.05F);
        this.mesh.submit(pose, collector, DOCK, state.lightCoords, -1);
        pose.popPose();
    }

    public static final class State extends BlockEntityRenderState
    {
        private boolean master;
        private float yaw;
    }
}
