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
import micdoodle8.mods.galacticraft.core.client.gui.overlay.OverlaySensorGlasses;
import micdoodle8.mods.galacticraft.core.client.model.ModelEvolvedSkeleton;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedSkeleton;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.AbstractSkeletonRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.joml.Vector3f;

public final class RenderEvolvedSkeleton extends AbstractSkeletonRenderer<EntityEvolvedSkeleton, RenderEvolvedSkeleton.State>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/model/skeleton.png");

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
                event.registerEntityRenderer(GCEntityTypes.EVOLVED_SKELETON.get(), RenderEvolvedSkeleton::new));
    }

    public RenderEvolvedSkeleton(EntityRendererProvider.Context context)
    {
        super(context, ModelLayers.SKELETON_ARMOR, new ModelEvolvedSkeleton());
        this.shadowRadius = 0.6F;
        this.addLayer(new RenderLayer<State, SkeletonModel<State>>(this)
        {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector collector, int light, State state, float yaw, float pitch)
            {
                if (state.sensorGlasses)
                {
                    collector.submitModel(this.getParentModel(), state, pose, RenderTypes.eyes(OverlaySensorGlasses.altTexture),
                            LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
            }
        });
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
    public void extractRenderState(EntityEvolvedSkeleton entity, State state, float partialTick)
    {
        super.extractRenderState(entity, state, partialTick);
        state.tumble = entity.getTumbleAngle(partialTick);
        state.tumbleAxis.set(-entity.getTumbleAxisX(), 0F, entity.getTumbleAxisZ());
        state.sensorGlasses = OverlaySensorGlasses.overrideMobTexture();
    }

    @Override
    protected void setupRotations(State state, PoseStack pose, float bodyRotation, float scale)
    {
        if (state.tumble != 0F)
        {
            float pivot = state.boundingBoxHeight * 0.55F;
            pose.translate(0F, pivot, 0F);
            pose.rotateDegrees(Axis.of(state.tumbleAxis), state.tumble);
            pose.translate(0F, -pivot, 0F);
        }
        super.setupRotations(state, pose, bodyRotation, scale);
    }

    @Override
    protected void scale(State state, PoseStack pose)
    {
        pose.scale(1.2F, 1.2F, 1.2F);
    }

    public static final class State extends SkeletonRenderState
    {
        private float tumble;
        private final Vector3f tumbleAxis = new Vector3f();
        private boolean sensorGlasses;
    }
}
