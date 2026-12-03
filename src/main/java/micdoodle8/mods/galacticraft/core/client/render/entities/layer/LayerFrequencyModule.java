/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.render.entities.layer;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.client.model.VehicleMesh;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerHandler;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class LayerFrequencyModule extends RenderLayer<AvatarRenderState, PlayerModel>
{
    private static final String NAMESPACE = Constants.MOD_ID_CORE;
    private static final RenderType TEXTURE = RenderTypes.entityCutout(
        Identifier.fromNamespaceAndPath(NAMESPACE, "textures/model/frequency_module.png"));

    private final VehicleMesh module;
    private final VehicleMesh radar;

    private LayerFrequencyModule(AvatarRenderer<AbstractClientPlayer> renderer, VehicleMesh module, VehicleMesh radar)
    {
        super(renderer);
        this.module = module;
        this.radar = radar;
    }

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.AddLayers.class, event -> {
            ResourceManager resources = Minecraft.getInstance().getResourceManager();
            VehicleMesh module = VehicleMesh.loadFromNamespace(resources, NAMESPACE, "frequency_module", "Main");
            VehicleMesh radar = VehicleMesh.loadFromNamespace(resources, NAMESPACE, "frequency_module", "Radar");
            for (var type : event.getSkins())
            {
                AvatarRenderer<AbstractClientPlayer> renderer = event.getPlayerRenderer(type);
                if (renderer != null)
                {
                    renderer.addLayer(new LayerFrequencyModule(renderer, module, radar));
                }
            }
        });
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState state, float yaw, float pitch)
    {
        var level = Minecraft.getInstance().level;
        if (state.isInvisible || level == null || !(level.getEntity(state.id) instanceof AbstractClientPlayer player))
        {
            return;
        }
        var gear = ClientProxyCore.getClientGearData(player);
        if (gear == null || gear.getFrequencyModule() == GCPlayerHandler.GEAR_NOT_PRESENT)
        {
            return;
        }

        boolean wearingMask = gear.getMask() != GCPlayerHandler.GEAR_NOT_PRESENT;
        pose.pushPose();
        this.getParentModel().setupAnim(state);
        this.getParentModel().head.translateAndRotate(pose);
        pose.rotateDegrees(Axis.XP, 180);
        pose.scale(0.3F, 0.3F, 0.3F);
        pose.translate(wearingMask ? -1.1F : -0.9F, wearingMask ? 1.2F : 0.9F, 0);
        this.module.submit(pose, collector, TEXTURE, light, OverlayTexture.NO_OVERLAY, -1);
        pose.translate(0, 1.3F, 0);
        pose.rotateDegrees(Axis.XP, (float) Math.sin(state.ageInTicks * 0.05) * 50F);
        pose.rotateDegrees(Axis.YP, (float) Math.cos(state.ageInTicks * 0.1) * 50F);
        this.radar.submit(pose, collector, TEXTURE, light, OverlayTexture.NO_OVERLAY, -1);
        pose.popPose();
    }
}
