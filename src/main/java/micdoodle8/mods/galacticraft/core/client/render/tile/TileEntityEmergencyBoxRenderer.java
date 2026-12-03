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
import micdoodle8.mods.galacticraft.core.blocks.BlockEmergencyBox;
import micdoodle8.mods.galacticraft.core.tile.TileEntityEmergencyBox;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class TileEntityEmergencyBoxRenderer
    implements BlockEntityRenderer<TileEntityEmergencyBox, TileEntityEmergencyBoxRenderer.RenderState>
{
    private static final Identifier BOX = texture("blocks/emergency_box.png");
    private static final Identifier FLAP = texture("blocks/emergency_box_flap.png");
    private static final Identifier PACK = texture("model/parachute/red.png");
    private static final Identifier MASK = texture("model/oxygen.png");
    private static final Identifier TANK = texture("model/player.png");
    private static final CubeDeformation INFLATED = new CubeDeformation(1);

    private final BoxPart flap = new BoxPart(CubeListBuilder.create().mirror().texOffs(0, 0)
        .addBox(-6, -6, 0, 12, 6, 1), PartPose.offset(0, 6, -7), 32, 32);
    private final BoxPart plinth = new BoxPart(CubeListBuilder.create().mirror().texOffs(0, 0)
        .addBox(-6, -7, -6, 12, 1, 12), PartPose.ZERO, 16, 16);
    private final BoxPart pack = new BoxPart(CubeListBuilder.create().mirror().texOffs(50, 50)
        .addBox(-6, -11, -10, 12, 1, 20, INFLATED), PartPose.ZERO, 256, 256);
    private final BoxPart mask = new BoxPart(CubeListBuilder.create().mirror().texOffs(0, 0)
        .addBox(-8, -4, -8, 16, 16, 16, INFLATED), PartPose.ZERO, 128, 64);
    private final BoxPart tank = new BoxPart(CubeListBuilder.create().mirror().texOffs(4, 0)
        .addBox(-1.5F, 0, -1.5F, 3, 7, 3, INFLATED), PartPose.ZERO, 128, 64);

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
            event.registerBlockEntityRenderer(GCBlockEntities.EMERGENCY_BOX.get(), context -> new TileEntityEmergencyBoxRenderer()));
    }

    private static Identifier texture(String path)
    {
        return Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/" + path);
    }

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(TileEntityEmergencyBox box, RenderState state, float partialTick, Vec3 camera,
        ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(box, state, partialTick, camera, breakProgress);
        state.north = box.getAngleA(partialTick);
        state.west = box.getAngleB(partialTick);
        state.south = box.getAngleC(partialTick);
        state.east = box.getAngleD(partialTick);
        state.hasKit = box.getBlockState().getValue(BlockEmergencyBox.KIT);
    }

    @Override
    public void submit(RenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        float height = Math.max(Math.max(state.north, state.west), Math.max(state.south, state.east)) / 90F / 16F;
        if (height > 0 && state.hasKit)
        {
            pose.pushPose();
            pose.translate(0, height, 0);
            drawAccessory(this.pack, PACK, 0.5F, state, pose, collector);
            pose.rotateDegrees(Axis.XP, 180);
            pose.translate(0, 0, -0.07);
            drawAccessory(this.mask, MASK, 1F / 3F, state, pose, collector);
            pose.translate(0.1, 0.11, 0.3);
            drawAccessory(this.tank, TANK, 1F / 3F, state, pose, collector);
            pose.translate(-0.2, 0, 0);
            drawAccessory(this.tank, TANK, 1F / 3F, state, pose, collector);
            pose.popPose();
        }

        pose.pushPose();
        pose.translate(0, height, 0);
        draw(this.plinth, BOX, 0, state, pose, collector);
        pose.popPose();

        for (float angle : new float[] {state.north, state.west, state.south, state.east})
        {
            draw(this.flap, FLAP, angle, state, pose, collector);
            pose.rotateDegrees(Axis.YP, 90);
        }
        pose.rotateDegrees(Axis.YP, -90);
        pose.rotateDegrees(Axis.XP, 180);
        for (float angle : new float[] {state.west, state.north, state.east, state.south})
        {
            draw(this.flap, FLAP, angle, state, pose, collector);
            pose.rotateDegrees(Axis.YP, 90);
        }
        pose.popPose();
    }

    private static void drawAccessory(BoxPart model, Identifier texture, float scale, RenderState state,
        PoseStack pose, SubmitNodeCollector collector)
    {
        pose.pushPose();
        pose.scale(scale, scale, scale);
        draw(model, texture, 0, state, pose, collector);
        pose.popPose();
    }

    private static void draw(BoxPart model, Identifier texture, float angle, RenderState state, PoseStack pose,
        SubmitNodeCollector collector)
    {
        collector.submitModel(model, angle, pose, texture, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
    }

    public static final class RenderState extends BlockEntityRenderState
    {
        private float north;
        private float west;
        private float south;
        private float east;
        private boolean hasKit;
    }

    private static final class BoxPart extends Model<Float>
    {
        private BoxPart(CubeListBuilder cubes, PartPose pivot, int width, int height)
        {
            super(bake(cubes, pivot, width, height).bakeRoot(), RenderTypes::entityCutout);
        }

        private static LayerDefinition bake(CubeListBuilder cubes, PartPose pivot, int width, int height)
        {
            MeshDefinition mesh = new MeshDefinition();
            mesh.getRoot().addOrReplaceChild("part", cubes, pivot);
            return LayerDefinition.create(mesh, width, height);
        }

        @Override
        public void setupAnim(Float angle)
        {
            this.root().getChild("part").xRot = angle * (float) (Math.PI / 180);
        }
    }
}
