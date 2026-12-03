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
import micdoodle8.mods.galacticraft.core.client.model.ModelEvolvedCreeper;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedCreeper;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class RenderEvolvedCreeper extends AgeableMobRenderer<EntityEvolvedCreeper, CreeperRenderState, ModelEvolvedCreeper>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/model/creeper.png");
    private static final Identifier CHARGE = Identifier.withDefaultNamespace("textures/entity/creeper/creeper_armor.png");

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
                event.registerEntityRenderer(GCEntityTypes.EVOLVED_CREEPER.get(), RenderEvolvedCreeper::new));
    }

    public RenderEvolvedCreeper(EntityRendererProvider.Context context)
    {
        super(context, new ModelEvolvedCreeper(false, CubeDeformation.NONE),
                new ModelEvolvedCreeper(true, CubeDeformation.NONE), 0.5F);
        this.addLayer(new RenderLayer<CreeperRenderState, ModelEvolvedCreeper>(this)
        {
            private final ModelEvolvedCreeper adultCharge = new ModelEvolvedCreeper(false, new CubeDeformation(2F));
            private final ModelEvolvedCreeper babyCharge = new ModelEvolvedCreeper(true, new CubeDeformation(2F));

            @Override
            public void submit(PoseStack pose, SubmitNodeCollector collector, int light, CreeperRenderState state, float yaw, float pitch)
            {
                if (state.isPowered)
                {
                    float scroll = state.ageInTicks * 0.01F;
                    collector.submitModel(state.isBaby ? this.babyCharge : this.adultCharge, state, pose,
                            RenderTypes.energySwirl(CHARGE, scroll % 1F, scroll % 1F), light,
                            OverlayTexture.NO_OVERLAY, 0xFF808080, null, state.outlineColor);
                }
                if (OverlaySensorGlasses.overrideMobTexture())
                {
                    collector.submitModel(this.getParentModel(), state, pose, RenderTypes.eyes(OverlaySensorGlasses.altTexture),
                            LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
            }
        });
    }

    @Override
    public CreeperRenderState createRenderState()
    {
        return new CreeperRenderState();
    }

    @Override
    public Identifier getTextureLocation(CreeperRenderState state)
    {
        return TEXTURE;
    }

    @Override
    public void extractRenderState(EntityEvolvedCreeper entity, CreeperRenderState state, float partialTick)
    {
        super.extractRenderState(entity, state, partialTick);
        state.swelling = entity.getSwelling(partialTick);
        state.isPowered = entity.isPowered();
    }

    @Override
    protected void scale(CreeperRenderState state, PoseStack pose)
    {
        float swelling = state.swelling;
        float pulse = 1F + Mth.sin(swelling * 100F) * swelling * 0.01F;
        float expansion = Mth.clamp(swelling, 0F, 1F);
        expansion *= expansion;
        expansion *= expansion;
        float width = 0.2F + (1F + expansion * 0.4F) * pulse;
        float height = 0.2F + (1F + expansion * 0.1F) / pulse;
        pose.scale(width, height, width);
        pose.translate(0F, 0.125F, 0F);
    }

    @Override
    protected float getWhiteOverlayProgress(CreeperRenderState state)
    {
        return (int) (state.swelling * 10F) % 2 == 0 ? 0F : Mth.clamp(state.swelling * 0.2F, 0F, 1F);
    }
}
