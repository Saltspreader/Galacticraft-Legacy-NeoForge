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
import micdoodle8.mods.galacticraft.core.client.model.ModelEvolvedEnderman;
import net.minecraft.client.model.monster.enderman.EndermanModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EndermanRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.EnderEyesLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EndermanRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class RenderEvolvedEnderman extends EndermanRenderer
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/model/evolved_enderman.png");
    private static final Identifier EYES = Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/model/evolved_enderman_eyes.png");

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
                event.registerEntityRenderer(GCEntityTypes.EVOLVED_ENDERMAN.get(), RenderEvolvedEnderman::new));
    }

    public RenderEvolvedEnderman(EntityRendererProvider.Context context)
    {
        super(context);
        this.model = new ModelEvolvedEnderman();
        this.layers.removeIf(layer -> layer instanceof EnderEyesLayer);
        this.addLayer(new RenderLayer<EndermanRenderState, EndermanModel<EndermanRenderState>>(this)
        {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector collector, int light, EndermanRenderState state, float yaw, float pitch)
            {
                collector.submitModel(this.getParentModel(), state, pose, RenderTypes.eyes(EYES),
                        LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, state.outlineColor);
                if (OverlaySensorGlasses.overrideMobTexture())
                {
                    collector.submitModel(this.getParentModel(), state, pose, RenderTypes.eyes(OverlaySensorGlasses.altTexture),
                            LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
            }
        });
    }

    @Override
    public Identifier getTextureLocation(EndermanRenderState state)
    {
        return TEXTURE;
    }
}
