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
import micdoodle8.mods.galacticraft.core.client.gui.overlay.OverlaySensorGlasses;
import micdoodle8.mods.galacticraft.planets.venus.client.model.ModelJuicer;
import micdoodle8.mods.galacticraft.planets.venus.entities.EntityJuicer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class RenderJuicer extends MobRenderer<EntityJuicer, RenderJuicer.State, ModelJuicer>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "textures/model/juicer.png");

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
                event.registerEntityRenderer(GCEntityTypes.JUICER.get(), RenderJuicer::new));
    }

    public RenderJuicer(EntityRendererProvider.Context context)
    {
        super(context, new ModelJuicer(), 0.5F);
        this.addLayer(new RenderLayer<State, ModelJuicer>(this)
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
    public void extractRenderState(EntityJuicer entity, State state, float partialTick)
    {
        super.extractRenderState(entity, state, partialTick);
        state.hanging = entity.isHanging();
        state.alert = entity.isAggressive();
        state.sensorGlasses = OverlaySensorGlasses.overrideMobTexture();
    }

    @Override
    protected void setupRotations(State state, PoseStack pose, float bodyRotation, float scale)
    {
        super.setupRotations(state, pose, bodyRotation, scale);
        if (state.hanging)
        {
            pose.translate(0, state.boundingBoxHeight, 0);
            pose.rotateDegrees(Axis.XP, 180F);
        }
        // The mesh is centered at its body. Offset the vanilla model origin back into the hitbox.
        pose.translate(0, -1.3F, 0);
    }

    public static final class State extends LivingEntityRenderState
    {
        public boolean alert;
        private boolean hanging;
        private boolean sensorGlasses;
    }
}
