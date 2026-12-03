/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.client.render.entity;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import micdoodle8.mods.galacticraft.core.client.gui.overlay.OverlaySensorGlasses;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.mars.client.model.ModelSlimeling;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntitySlimeling;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class RenderSlimeling extends MobRenderer<EntitySlimeling, RenderSlimeling.State, ModelSlimeling>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(GalacticraftPlanets.ASSET_PREFIX, "textures/model/slimeling/green.png");

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
            event.registerEntityRenderer(GCEntityTypes.SLIMELING.get(), RenderSlimeling::new));
    }

    public RenderSlimeling(EntityRendererProvider.Context context)
    {
        super(context, new ModelSlimeling(), 0.5F);
        this.addLayer(new RenderLayer<State, ModelSlimeling>(this)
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
    public void extractRenderState(EntitySlimeling entity, State state, float partialTick)
    {
        super.extractRenderState(entity, state, partialTick);
        state.tint = ARGB.colorFromFloat(1.0F, entity.getColorRed(), entity.getColorGreen(), entity.getColorBlue());
        state.slimelingScale = entity.getAgeScale();
        state.sensorGlasses = OverlaySensorGlasses.overrideMobTexture();
    }

    @Override
    protected int getModelTint(State state)
    {
        return state.tint;
    }

    @Override
    protected void scale(State state, PoseStack pose)
    {
        pose.rotateDegrees(Axis.YP, 180F);
        pose.scale(state.slimelingScale, state.slimelingScale, state.slimelingScale);
    }

    @Override
    public Identifier getTextureLocation(State state)
    {
        return TEXTURE;
    }

    public static final class State extends LivingEntityRenderState
    {
        private int tint;
        private float slimelingScale;
        private boolean sensorGlasses;
    }
}
