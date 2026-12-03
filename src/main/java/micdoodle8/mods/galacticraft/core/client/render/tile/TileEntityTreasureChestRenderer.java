/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.render.tile;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.blocks.BlockTier1TreasureChest;
import micdoodle8.mods.galacticraft.core.client.model.block.ModelTreasureChest;
import micdoodle8.mods.galacticraft.core.tile.TileEntityTreasureChest;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class TileEntityTreasureChestRenderer
    implements BlockEntityRenderer<TileEntityTreasureChest, TileEntityTreasureChestRenderer.RenderState>
{
    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox(TileEntityTreasureChest blockEntity)
    {
        return blockEntity.getRenderBoundingBox();
    }

    private static final Identifier MOON_TEXTURE =
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/model/treasure.png");
    private static final Identifier MARS_TEXTURE =
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "textures/model/treasure.png");
    private static final Identifier VENUS_TEXTURE =
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "textures/model/treasure_venus.png");

    private final ModelTreasureChest model = new ModelTreasureChest();

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
        {
            event.registerBlockEntityRenderer(GCBlockEntities.TREASURE_CHEST.get(), context -> new TileEntityTreasureChestRenderer());
            event.registerBlockEntityRenderer(GCBlockEntities.TREASURE_CHEST_TIER_2.get(), context -> new TileEntityTreasureChestRenderer());
            event.registerBlockEntityRenderer(GCBlockEntities.TREASURE_CHEST_TIER_3.get(), context -> new TileEntityTreasureChestRenderer());
        });
    }

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(TileEntityTreasureChest chest, RenderState state, float partialTick, Vec3 camera,
        ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(chest, state, partialTick, camera, breakProgress);
        state.yaw = switch (chest.getBlockState().getValue(BlockTier1TreasureChest.FACING))
        {
            case NORTH -> 180;
            case WEST -> 90;
            case EAST -> -90;
            default -> 0;
        };
        float closed = 1 - Mth.lerp(partialTick, chest.prevLidAngle, chest.lidAngle);
        state.animation = new ModelTreasureChest.Animation(-(1 - closed * closed * closed) * (float) (Math.PI / 4), chest.locked);
        state.texture = switch (chest.getTierOfKeyRequired())
        {
            case 2 -> MARS_TEXTURE;
            case 3 -> VENUS_TEXTURE;
            default -> MOON_TEXTURE;
        };
    }

    @Override
    public void submit(RenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.scale(1, -1, -1);
        pose.rotateDegrees(Axis.YP, state.yaw);
        pose.translate(-0.5, -0.5, -0.5);
        var renderType = this.model.renderType(state.texture);
        collector.submitModel(this.model, state.animation, pose, renderType, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        if (state.breakProgress != null)
        {
            collector.order(1).submitCrumblingOverlay(this.model, state.animation, pose, renderType,
                state.lightCoords, OverlayTexture.NO_OVERLAY, -1, state.breakProgress);
        }
        pose.popPose();
    }

    public static final class RenderState extends BlockEntityRenderState
    {
        private float yaw;
        private ModelTreasureChest.Animation animation;
        private Identifier texture;
    }
}
