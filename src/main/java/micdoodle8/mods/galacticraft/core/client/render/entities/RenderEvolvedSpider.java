/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.render.entities;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import com.mojang.blaze3d.vertex.PoseStack;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import micdoodle8.mods.galacticraft.core.client.gui.overlay.OverlaySensorGlasses;
import micdoodle8.mods.galacticraft.core.client.model.ModelEvolvedSpider;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedSpider;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class RenderEvolvedSpider extends MobRenderer<EntityEvolvedSpider, RenderEvolvedSpider.State, ModelEvolvedSpider>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/model/spider.png");

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
                event.registerEntityRenderer(GCEntityTypes.EVOLVED_SPIDER.get(), RenderEvolvedSpider::new));
    }

    public RenderEvolvedSpider(EntityRendererProvider.Context context)
    {
        super(context, new ModelEvolvedSpider(), 1F);
        this.addLayer(new RenderLayer<State, ModelEvolvedSpider>(this)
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
    public void extractRenderState(EntityEvolvedSpider entity, State state, float partialTick)
    {
        super.extractRenderState(entity, state, partialTick);
        state.sensorGlasses = OverlaySensorGlasses.overrideMobTexture();
    }

    @Override
    protected float getFlipDegrees()
    {
        return 180F;
    }

    @Override
    protected void scale(State state, PoseStack pose)
    {
        pose.scale(1.2F, 1.2F, 1.2F);
    }

    public static final class State extends LivingEntityRenderState
    {
        private boolean sensorGlasses;
    }
}
