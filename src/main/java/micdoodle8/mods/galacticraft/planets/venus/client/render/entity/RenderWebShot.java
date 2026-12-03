/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.client.render.entity;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import micdoodle8.mods.galacticraft.planets.venus.entities.EntityWebShot;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class RenderWebShot extends EntityRenderer<EntityWebShot, RenderWebShot.State>
{
    private final BlockModelResolver models;

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
                event.registerEntityRenderer(GCEntityTypes.WEB_SHOT.get(), RenderWebShot::new));
    }

    public RenderWebShot(EntityRendererProvider.Context context)
    {
        super(context);
        this.models = context.getBlockModelResolver();
        this.shadowRadius = 0.5F;
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(EntityWebShot projectile, State state, float partialTick)
    {
        super.extractRenderState(projectile, state, partialTick);
        state.web.clear();
        this.models.update(state.web, Blocks.COBWEB.defaultBlockState(), BlockDisplayContext.create());
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        pose.pushPose();
        pose.translate(0, 0.25, 0);
        pose.rotateDegrees(Axis.YP, state.ageInTicks * 50F);
        pose.scale(0.5F, 0.5F, 0.5F);
        pose.translate(-0.5, -0.5, -0.5);
        state.web.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }

    public static final class State extends EntityRenderState
    {
        private final BlockModelRenderState web = new BlockModelRenderState();
    }
}
