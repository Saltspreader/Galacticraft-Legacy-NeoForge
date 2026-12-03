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
import micdoodle8.mods.galacticraft.core.client.model.ModelMeteorChunk;
import micdoodle8.mods.galacticraft.core.entities.EntityMeteorChunk;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class RenderMeteorChunk extends EntityRenderer<EntityMeteorChunk, RenderMeteorChunk.State>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/blocks/meteor_chunk.png");
    private static final Identifier HOT_TEXTURE = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/blocks/meteor_chunk_hot.png");
    private final ModelMeteorChunk model = new ModelMeteorChunk();

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
            event.registerEntityRenderer(GCEntityTypes.METEOR_CHUNK.get(), RenderMeteorChunk::new));
    }

    public RenderMeteorChunk(EntityRendererProvider.Context context)
    {
        super(context);
        this.shadowRadius = 0.1F;
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(EntityMeteorChunk meteor, State state, float partialTick)
    {
        super.extractRenderState(meteor, state, partialTick);
        state.yaw = Mth.rotLerp(partialTick, meteor.yRotO, meteor.getYRot());
        state.pitch = Mth.rotLerp(partialTick, meteor.xRotO, meteor.getXRot());
        state.hot = meteor.isHot();
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        pose.pushPose();
        pose.scale(0.3F, 0.3F, 0.3F);
        pose.rotateDegrees(Axis.XP, state.yaw);
        pose.rotateDegrees(Axis.ZP, state.pitch);
        collector.submitModel(this.model, state, pose, state.hot ? HOT_TEXTURE : TEXTURE, state.lightCoords,
            OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }

    public static final class State extends EntityRenderState
    {
        private float yaw;
        private float pitch;
        private boolean hot;
    }
}
