/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.client.render.entity;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntitySmallAsteroid;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class RenderSmallAsteroid extends EntityRenderer<EntitySmallAsteroid, RenderSmallAsteroid.State>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "textures/block/asteroid_entity.png");
    private final Model<State> model;

    private RenderSmallAsteroid(EntityRendererProvider.Context context)
    {
        super(context);
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("rock", CubeListBuilder.create().addBox(-8, -8, -8, 16, 16, 16), PartPose.ZERO);
        this.model = new Model<>(LayerDefinition.create(mesh, 64, 32).bakeRoot(), RenderTypes::entityCutout) {};
    }

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
            event.registerEntityRenderer(GCEntityTypes.SMALL_ASTEROID.get(), RenderSmallAsteroid::new));
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(EntitySmallAsteroid entity, State state, float partialTick)
    {
        super.extractRenderState(entity, state, partialTick);
        state.pitch = Mth.rotLerp(partialTick, entity.xRotO, entity.getXRot());
        state.yaw = Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot());
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        pose.pushPose();
        pose.translate(0, 0.5F, 0);
        pose.rotateDegrees(Axis.XP, state.pitch);
        pose.rotateDegrees(Axis.YP, state.yaw);
        collector.submitModel(this.model, state, pose, TEXTURE, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }

    public static final class State extends EntityRenderState
    {
        private float pitch;
        private float yaw;
    }
}
