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
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import micdoodle8.mods.galacticraft.core.client.model.VehicleMesh;
import micdoodle8.mods.galacticraft.planets.venus.client.model.ModelSpiderQueen;
import micdoodle8.mods.galacticraft.planets.venus.entities.EntitySpiderQueen;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class RenderSpiderQueen extends MobRenderer<EntitySpiderQueen, RenderSpiderQueen.State, ModelSpiderQueen>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "textures/model/spider_queen.png");
    private static final RenderType WEB_TYPE = RenderTypes.entityTranslucent(
            Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "textures/blocks/web.png"));

    private final VehicleMesh web;

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
                event.registerEntityRenderer(GCEntityTypes.SPIDER_QUEEN.get(), RenderSpiderQueen::new));
    }

    public RenderSpiderQueen(EntityRendererProvider.Context context)
    {
        super(context, new ModelSpiderQueen(), 1F);
        this.web = VehicleMesh.load(context.getResourceManager(), "web", "Sphere");
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public Identifier getTextureLocation(State state)
    {
        return TEXTURE;
    }

    @Override
    public void extractRenderState(EntitySpiderQueen entity, State state, float partialTick)
    {
        super.extractRenderState(entity, state, partialTick);
        state.burrowed = entity.getBurrowedCount() >= 0;
        int death = entity.deathTicks;
        state.deathSpin = death == 0 ? 0 : (death * death + (2 * death - 1) * partialTick) / 5F;
    }

    @Override
    protected boolean affectedByCulling(EntitySpiderQueen entity)
    {
        return false;
    }

    @Override
    protected float getFlipDegrees()
    {
        return 0F;
    }

    @Override
    protected void setupRotations(State state, PoseStack pose, float bodyRotation, float scale)
    {
        super.setupRotations(state, pose, bodyRotation, scale);
        if (state.burrowed)
        {
            pose.rotateDegrees(Axis.ZP, 180F);
            pose.translate(0, state.boundingBoxHeight, 0);
        }
        pose.rotateDegrees(Axis.YP, state.deathSpin);
    }

    @Override
    protected void scale(State state, PoseStack pose)
    {
        pose.scale(1.5F, 1.5F, 1.5F);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        super.submit(state, pose, collector, camera);
        if (state.burrowed)
        {
            pose.pushPose();
            pose.translate(0, 0.8F, 0);
            pose.scale(1.4F, 1.5F, 1.4F);
            this.web.submit(pose, collector, WEB_TYPE, state.lightCoords, -1);
            pose.scale(1.05F, 1.1F, 1.05F);
            pose.rotateDegrees(Axis.YP, 192.5F);
            this.web.submit(pose, collector, WEB_TYPE, state.lightCoords, -1);
            pose.popPose();
        }
    }

    public static final class State extends LivingEntityRenderState
    {
        private boolean burrowed;
        private float deathSpin;
    }
}
