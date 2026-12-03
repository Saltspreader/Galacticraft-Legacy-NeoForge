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
import micdoodle8.mods.galacticraft.core.client.model.VehicleMesh;
import micdoodle8.mods.galacticraft.core.tile.TileEntityDish;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class TileEntityDishRenderer implements BlockEntityRenderer<TileEntityDish, TileEntityDishRenderer.State>
{
    private static final RenderType SUPPORT = renderType("telesupport");
    private static final RenderType FORK = renderType("telefork");
    private static final RenderType DISH = renderType("teledish");

    private final VehicleMesh support;
    private final VehicleMesh fork;
    private final VehicleMesh dish;

    private TileEntityDishRenderer()
    {
        var resources = Minecraft.getInstance().getResourceManager();
        this.support = VehicleMesh.loadFromNamespace(resources, Constants.MOD_ID_CORE, "telesupport", "main");
        this.fork = VehicleMesh.loadFromNamespace(resources, Constants.MOD_ID_CORE, "telefork", "main");
        this.dish = VehicleMesh.loadFromNamespace(resources, Constants.MOD_ID_CORE, "teledish", "main");
    }

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
            event.registerBlockEntityRenderer(GCBlockEntities.RADIO_TELESCOPE.get(), context -> new TileEntityDishRenderer()));
    }

    private static RenderType renderType(String name)
    {
        return RenderTypes.entityCutout(Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/model/" + name + ".png"));
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(TileEntityDish tile, State state, float partialTick, Vec3 camera,
        ModelFeatureRenderer.CrumblingOverlay breaking)
    {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTick, camera, breaking);
        state.hour = tile.rotation(partialTick) % 360F;
        state.elevation = tile.elevation(partialTick) % 360F;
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
        pose.pushPose();
        pose.translate(0.5F, 1F, 0.5F);
        pose.scale(1.6F, 1.25F, 1.6F);
        this.support.submit(pose, collector, SUPPORT, state.lightCoords, -1);
        pose.scale(1.25F, 1.6F, 1.25F);
        pose.translate(0, 2.88F * 0.15F / 1.6F, 0);
        pose.scale(0.85F, 0.85F, 0.85F);
        pose.rotateDegrees(Axis.YN, state.hour);
        this.fork.submit(pose, collector, FORK, state.lightCoords, -1);
        pose.translate(0, 2.3F, 0);
        pose.rotateDegrees(Axis.XP, state.elevation);
        pose.translate(0, -2.3F, 0);
        this.dish.submit(pose, collector, DISH, state.lightCoords, -1);
        pose.popPose();
    }

    public static final class State extends BlockEntityRenderState
    {
        private float hour;
        private float elevation;
    }
}
