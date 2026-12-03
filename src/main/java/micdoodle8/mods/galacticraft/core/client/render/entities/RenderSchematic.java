/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.render.entities;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import micdoodle8.mods.galacticraft.api.recipe.SchematicRegistry;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import micdoodle8.mods.galacticraft.core.entities.EntityHangingSchematic;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.items.ItemSchematic;
import micdoodle8.mods.galacticraft.planets.mars.items.ItemSchematicTier2;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class RenderSchematic extends EntityRenderer<EntityHangingSchematic, RenderSchematic.State>
{
    private static final float HALF_THICKNESS = 1F / 32F;
    private static final float BACK_U = 0.75F;
    private static final float BACK_END_U = 0.8125F;
    private static final float BORDER_V = 0.0625F;

    public static void register()
    {
        ItemSchematic.registerTextures();
        ItemSchematicTier2.registerTextures();
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
            event.registerEntityRenderer(GCEntityTypes.HANGING_SCHEMATIC.get(), RenderSchematic::new));
    }

    public RenderSchematic(EntityRendererProvider.Context context)
    {
        super(context);
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(EntityHangingSchematic schematic, State state, float partialTick)
    {
        super.extractRenderState(schematic, state, partialTick);
        state.texture = SchematicRegistry.getSchematicTexture(schematic.getSchematic());
        Direction facing = schematic.getDirection();
        state.rotation = 180F - facing.toYRot();
        Direction left = facing.getCounterClockWise();
        Vec3 center = schematic.position().relative(facing, 0.5D);
        for (int column = 0; column < 2; column++)
        {
            for (int row = 0; row < 2; row++)
            {
                Vec3 sample = center.relative(left, 0.5D - column).add(0, row - 0.5D, 0);
                state.light[column * 2 + row] = BlockUtil.packedLight(schematic.level(), BlockPos.containing(sample));
            }
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        pose.pushPose();
        pose.rotateDegrees(Axis.YP, state.rotation);
        int[] lights = state.light.clone();
        collector.submitCustomGeometry(pose, RenderTypes.entityCutoutCull(state.texture), (matrix, out) -> {
            for (int column = 0; column < 2; column++)
            {
                for (int row = 0; row < 2; row++)
                {
                    drawPanel(matrix, out, column, row, lights[column * 2 + row]);
                }
            }
        });
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }

    private static void drawPanel(PoseStack.Pose pose, VertexConsumer out, int column, int row, int light)
    {
        float left = column - 1;
        float right = column;
        float bottom = row - 1;
        float top = row;
        float front = -HALF_THICKNESS;
        float back = HALF_THICKNESS;
        float uLeft = 1 - column * 0.5F;
        float uRight = uLeft - 0.5F;
        float vBottom = 1 - row * 0.5F;
        float vTop = vBottom - 0.5F;

        vertex(pose, out, light, right, bottom, front, uRight, vBottom, 0, 0, -1);
        vertex(pose, out, light, left, bottom, front, uLeft, vBottom, 0, 0, -1);
        vertex(pose, out, light, left, top, front, uLeft, vTop, 0, 0, -1);
        vertex(pose, out, light, right, top, front, uRight, vTop, 0, 0, -1);

        vertex(pose, out, light, right, top, back, BACK_U, 0, 0, 0, 1);
        vertex(pose, out, light, left, top, back, BACK_END_U, 0, 0, 0, 1);
        vertex(pose, out, light, left, bottom, back, BACK_END_U, BORDER_V, 0, 0, 1);
        vertex(pose, out, light, right, bottom, back, BACK_U, BORDER_V, 0, 0, 1);

        if (row == 1)
        {
            vertex(pose, out, light, right, top, front, BACK_U, 0, 0, 1, 0);
            vertex(pose, out, light, left, top, front, BACK_END_U, 0, 0, 1, 0);
            vertex(pose, out, light, left, top, back, BACK_END_U, BORDER_V, 0, 1, 0);
            vertex(pose, out, light, right, top, back, BACK_U, BORDER_V, 0, 1, 0);
        }
        else
        {
            vertex(pose, out, light, right, bottom, back, BACK_U, 0, 0, -1, 0);
            vertex(pose, out, light, left, bottom, back, BACK_END_U, 0, 0, -1, 0);
            vertex(pose, out, light, left, bottom, front, BACK_END_U, BORDER_V, 0, -1, 0);
            vertex(pose, out, light, right, bottom, front, BACK_U, BORDER_V, 0, -1, 0);
        }

        if (column == 0)
        {
            vertex(pose, out, light, left, top, front, BACK_U, 0, -1, 0, 0);
            vertex(pose, out, light, left, bottom, front, BACK_U, BORDER_V, -1, 0, 0);
            vertex(pose, out, light, left, bottom, back, BACK_END_U, BORDER_V, -1, 0, 0);
            vertex(pose, out, light, left, top, back, BACK_END_U, 0, -1, 0, 0);
        }
        else
        {
            vertex(pose, out, light, right, top, back, BACK_END_U, 0, 1, 0, 0);
            vertex(pose, out, light, right, bottom, back, BACK_END_U, BORDER_V, 1, 0, 0);
            vertex(pose, out, light, right, bottom, front, BACK_U, BORDER_V, 1, 0, 0);
            vertex(pose, out, light, right, top, front, BACK_U, 0, 1, 0, 0);
        }
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, int light, float x, float y, float z,
        float u, float v, float nx, float ny, float nz)
    {
        out.addVertex(pose, x, y, z).setColor(-1).setUv(u, v).setLight(light)
            .setOverlay(OverlayTexture.NO_OVERLAY).setNormal(pose, nx, ny, nz);
    }

    public static final class State extends EntityRenderState
    {
        private Identifier texture;
        private float rotation;
        private final int[] light = new int[4];
    }
}
