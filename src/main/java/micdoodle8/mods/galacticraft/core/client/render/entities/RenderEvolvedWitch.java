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
import micdoodle8.mods.galacticraft.core.client.model.ModelEvolvedWitch;
import net.minecraft.client.model.monster.witch.WitchModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.WitchRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.WitchRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class RenderEvolvedWitch extends WitchRenderer
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/model/evolved_witch.png");

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
                event.registerEntityRenderer(GCEntityTypes.EVOLVED_WITCH.get(), RenderEvolvedWitch::new));
    }

    public RenderEvolvedWitch(EntityRendererProvider.Context context)
    {
        super(context);
        this.model = new ModelEvolvedWitch();
        this.addLayer(new RenderLayer<WitchRenderState, WitchModel>(this)
        {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector collector, int light, WitchRenderState state, float yaw, float pitch)
            {
                if (OverlaySensorGlasses.overrideMobTexture())
                {
                    collector.submitModel(this.getParentModel(), state, pose, RenderTypes.eyes(OverlaySensorGlasses.altTexture),
                            LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
            }
        });
    }

    @Override
    protected void scale(WitchRenderState state, PoseStack pose)
    {
        pose.scale(0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    public Identifier getTextureLocation(WitchRenderState state)
    {
        return TEXTURE;
    }
}
