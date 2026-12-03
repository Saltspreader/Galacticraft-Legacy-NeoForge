/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.client.render.entity;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import com.mojang.blaze3d.vertex.PoseStack;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import micdoodle8.mods.galacticraft.core.client.gui.overlay.OverlaySensorGlasses;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.mars.client.model.ModelSludgeling;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntitySludgeling;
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

public final class RenderSludgeling extends MobRenderer<EntitySludgeling, RenderSludgeling.State, ModelSludgeling>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(GalacticraftPlanets.ASSET_PREFIX, "textures/model/sludgeling.png");

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
            event.registerEntityRenderer(GCEntityTypes.SLUDGELING.get(), RenderSludgeling::new));
    }

    public RenderSludgeling(EntityRendererProvider.Context context)
    {
        super(context, new ModelSludgeling(), 0.3F);
        this.addLayer(new RenderLayer<State, ModelSludgeling>(this)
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
    public void extractRenderState(EntitySludgeling entity, State state, float partialTick)
    {
        super.extractRenderState(entity, state, partialTick);
        state.sensorGlasses = OverlaySensorGlasses.overrideMobTexture();
    }

    @Override
    protected float getFlipDegrees()
    {
        return 180.0F;
    }

    @Override
    public Identifier getTextureLocation(State state)
    {
        return TEXTURE;
    }

    public static final class State extends LivingEntityRenderState
    {
        private boolean sensorGlasses;
    }
}
