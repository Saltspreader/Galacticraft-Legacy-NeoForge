/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.render.entities;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import micdoodle8.mods.galacticraft.core.client.model.ModelLander;
import micdoodle8.mods.galacticraft.core.entities.EntityLander;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class RenderLander extends EntityRenderer<EntityLander, RenderLander.State>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/model/lander.png");
    private final ModelLander model = new ModelLander();

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
                event.registerEntityRenderer(GCEntityTypes.LANDER.get(), RenderLander::new));
    }

    public RenderLander(EntityRendererProvider.Context context)
    {
        super(context);
        this.shadowRadius = 2F;
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(EntityLander lander, State state, float partialTick)
    {
        super.extractRenderState(lander, state, partialTick);
        state.yaw = Mth.rotLerp(partialTick, lander.yRotO, lander.getYRot());
        state.pitch = Mth.lerp(partialTick, lander.xRotO, lander.getXRot());
        float hurtTime = Math.max(0, lander.timeSinceHit - partialTick);
        float damage = Math.max(0, lander.currentDamage - partialTick);
        state.wobble = Mth.sin(hurtTime) * 0.2F * hurtTime * damage / 25F;
    }

    @Override
    protected AABB getBoundingBoxForCulling(EntityLander lander, float partialTick)
    {
        return lander.getBoundingBox().inflate(2, 1, 2);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        pose.pushPose();
        pose.translate(0, 1.55, 0);
        pose.rotateDegrees(Axis.YP, 180F - state.yaw);
        pose.rotateDegrees(Axis.ZP, -state.pitch);
        pose.rotateDegrees(Axis.XP, state.wobble);
        pose.scale(-1, -1, 1);
        collector.submitModel(this.model, state, pose, TEXTURE, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }

    public static final class State extends EntityRenderState
    {
        private float yaw;
        private float pitch;
        private float wobble;
    }
}
