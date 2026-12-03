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
import micdoodle8.mods.galacticraft.core.client.model.ModelParaChest;
import micdoodle8.mods.galacticraft.core.entities.EntityParachest;
import micdoodle8.mods.galacticraft.core.items.ItemParaChute;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class RenderParaChest extends EntityRenderer<EntityParachest, RenderParaChest.State>
{
    private static final Identifier[] textures =
    {Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/model/parachute/plain.png"), Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/model/parachute/black.png"),
            Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/model/parachute/blue.png"), Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/model/parachute/lime.png"),
            Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/model/parachute/brown.png"), Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/model/parachute/darkblue.png"),
            Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/model/parachute/darkgray.png"), Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/model/parachute/darkgreen.png"),
            Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/model/parachute/gray.png"), Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/model/parachute/magenta.png"),
            Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/model/parachute/orange.png"), Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/model/parachute/pink.png"),
            Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/model/parachute/purple.png"), Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/model/parachute/red.png"),
            Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/model/parachute/teal.png"), Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/model/parachute/yellow.png")};
    private static final Identifier CHEST_TEXTURE = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/model/parachest.png");

    private final ModelParaChest canopy = new ModelParaChest();
    private final Model<EntityRenderState> chest = ModelParaChest.chestModel();

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
            event.registerEntityRenderer(GCEntityTypes.PARACHEST.get(), RenderParaChest::new));
    }

    public RenderParaChest(EntityRendererProvider.Context context)
    {
        super(context);
        this.shadowRadius = 1F;
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(EntityParachest entity, State state, float partialTick)
    {
        super.extractRenderState(entity, state, partialTick);
        state.canopyTexture = textures[ItemParaChute.getParachuteDamageValueFromDyeEnum(entity.getColor())];
    }

    @Override
    protected AABB getBoundingBoxForCulling(EntityParachest entity, float partialTick)
    {
        return entity.getBoundingBox().inflate(3, 4, 3);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        pose.pushPose();
        pose.translate(-0.5, 0, 0);
        collector.submitModel(this.canopy, state, pose, state.canopyTexture, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        collector.submitModel(this.chest, state, pose, CHEST_TEXTURE, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }

    public static final class State extends EntityRenderState
    {
        private Identifier canopyTexture;
    }
}
