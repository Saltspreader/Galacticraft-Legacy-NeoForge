/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.render.tile;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import micdoodle8.mods.galacticraft.api.transmission.tile.IBufferTransmitter;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.fluid.FluidNetwork;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFluidPipe;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFluidTank;
import micdoodle8.mods.galacticraft.core.util.OxygenUtil;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;

public final class TileEntityFluidPipeRenderer
    implements BlockEntityRenderer<TileEntityFluidPipe, TileEntityFluidPipeRenderer.RenderState>
{
    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox(TileEntityFluidPipe blockEntity)
    {
        return blockEntity.getRenderBoundingBox();
    }

    private static final float RADIUS = 0.09F;
    private static final Identifier CONNECTOR = Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/blocks/pipe_pull.png");
    private final SpriteGetter sprites;

    private TileEntityFluidPipeRenderer(SpriteGetter sprites)
    {
        this.sprites = sprites;
    }

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
            event.registerBlockEntityRenderer(GCBlockEntities.FLUID_PIPE.get(), context -> new TileEntityFluidPipeRenderer(context.sprites())));
    }

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(TileEntityFluidPipe pipe, RenderState state, float partialTick, Vec3 camera,
        ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(pipe, state, partialTick, camera, breakProgress);
        state.texture = null;
        state.connections = 0;
        state.connectors = 0;
        state.tankConnectors = 0;
        var buffer = pipe.getBuffer();
        Fluid fluid = buffer == null || buffer.isEmpty() ? null : buffer.getFluid();
        float scale = pipe.buffer.getFluidAmount() / (float) Math.max(1, pipe.buffer.getCapacity());
        if (pipe.hasNetwork() && pipe.getNetwork() instanceof FluidNetwork network)
        {
            fluid = network.refFluid;
            scale = network.fluidScale;
        }

        boolean pull = pipe.getBlockState().is(GCBlocks.oxygenPipePull);
        if (pull || fluid != null && scale > 0.01F)
        {
            BlockEntity[] neighbors = OxygenUtil.getAdjacentFluidConnections(pipe);
            for (Direction direction : Direction.values())
            {
                BlockEntity neighbor = neighbors[direction.ordinal()];
                if (neighbor != null)
                {
                    int bit = 1 << direction.ordinal();
                    state.connections |= bit;
                    if (pull && !(neighbor instanceof IBufferTransmitter))
                    {
                        state.connectors |= bit;
                        if (neighbor instanceof TileEntityFluidTank)
                        {
                            state.tankConnectors |= bit;
                        }
                    }
                }
            }
        }

        if (fluid != null && scale > 0.01F)
        {
            var model = net.minecraft.client.Minecraft.getInstance().getModelManager().getFluidStateModelSet()
                    .get(fluid.defaultFluidState());
            state.texture = model.stillMaterial().sprite().contents().name();
            state.color = model.fluidTintSource() == null ? 0xffffffff : model.fluidTintSource().color(fluid.defaultFluidState());
            scale = Mth.clamp(scale, 0, 1);
            boolean gas = fluid.getFluidType().isLighterThanAir();
            if (gas)
            {
                state.color = (state.color & 0xffffff) | Math.round((state.color >>> 24) * scale) << 24;
            }
            state.fill = gas ? 1 : Math.max(0.03F, scale);
        }
    }

    @Override
    public void submit(RenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        for (Direction direction : Direction.values())
        {
            int bit = 1 << direction.ordinal();
            if ((state.connectors & bit) == 0)
            {
                continue;
            }
            pose.pushPose();
            if (direction.getAxis().isHorizontal() && (state.tankConnectors & bit) != 0)
            {
                pose.translate(direction.getStepX() / 16F, 0, direction.getStepZ() / 16F);
            }
            pose.translate(0.5, 0.5, 0.5);
            switch (direction)
            {
                case EAST -> pose.rotateDegrees(Axis.YP, -90);
                case SOUTH -> pose.rotateDegrees(Axis.YP, 180);
                case WEST -> pose.rotateDegrees(Axis.YP, 90);
                case UP -> pose.rotateDegrees(Axis.XP, 90);
                case DOWN -> pose.rotateDegrees(Axis.XP, -90);
                default -> { }
            }
            pose.translate(-0.5, -0.5, -0.5);
            int light = state.lightCoords;
            collector.submitCustomGeometry(pose, RenderTypes.entityCutout(CONNECTOR),
                (transform, out) -> drawConnector(transform, out, light));
            pose.popPose();
        }

        if (state.texture == null)
        {
            return;
        }

        var sprite = this.sprites.get(new SpriteId(TextureAtlas.LOCATION_BLOCKS, state.texture));
        float fill = state.fill;
        int connections = state.connections;
        int color = state.color;
        collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS), (transform, out) ->
        {
            float low = 0.5F - RADIUS, high = 0.5F + RADIUS;
            float top = low + 2 * RADIUS * fill;
            float narrowLow = 0.5F - RADIUS * fill, narrowHigh = 0.5F + RADIUS * fill;
            box(transform, out, sprite, color, low, low, low, high, top, high);
            for (Direction direction : Direction.values())
            {
                if ((connections & (1 << direction.ordinal())) == 0)
                {
                    continue;
                }
                switch (direction)
                {
                    case DOWN -> box(transform, out, sprite, color, narrowLow, 0, narrowLow, narrowHigh, low, narrowHigh);
                    case UP -> box(transform, out, sprite, color, narrowLow, top, narrowLow, narrowHigh, 1, narrowHigh);
                    case NORTH -> box(transform, out, sprite, color, low, low, 0, high, top, low);
                    case SOUTH -> box(transform, out, sprite, color, low, low, high, high, top, 1);
                    case WEST -> box(transform, out, sprite, color, 0, low, low, low, top, high);
                    case EAST -> box(transform, out, sprite, color, high, low, low, 1, top, high);
                }
            }
        });
    }

    private static void drawConnector(PoseStack.Pose pose, VertexConsumer out, int light)
    {
        float low = 6F / 16F, high = 10F / 16F;
        float front = 0.01F / 16F, back = 4F / 16F;
        float quarter = 0.25F;
        // The connector texture stores four faces in its top strip.
        TileEntityFluidTankRenderer.quad(pose, out, -1, light, 0.75F, 1F, 0F, quarter,
            0, 0, -1, low, high, front, high, high, front, high, low, front, low, low, front);
        TileEntityFluidTankRenderer.quad(pose, out, -1, light, 0F, quarter, 0F, quarter,
            0, 0, 1, high, high, back, low, high, back, low, low, back, high, low, back);
        TileEntityFluidTankRenderer.quad(pose, out, -1, light, 0.5F, 0.75F, 0F, quarter,
            -1, 0, 0, low, high, back, low, high, front, low, low, front, low, low, back);
        TileEntityFluidTankRenderer.quad(pose, out, -1, light, quarter, 0.5F, 0F, quarter,
            1, 0, 0, high, high, front, high, high, back, high, low, back, high, low, front);
        TileEntityFluidTankRenderer.quad(pose, out, -1, light, quarter, 0.5F, 0F, quarter,
            0, 1, 0, low, high, back, high, high, back, high, high, front, low, high, front);
        TileEntityFluidTankRenderer.quad(pose, out, -1, light, 0.5F, 0.75F, 0F, quarter,
            0, -1, 0, low, low, front, high, low, front, high, low, back, low, low, back);
    }

    private static void box(PoseStack.Pose pose, VertexConsumer out, TextureAtlasSprite sprite, int color,
        float x0, float y0, float z0, float x1, float y1, float z1)
    {
        float u0 = sprite.getU0(), u1 = sprite.getU1();
        float v0 = sprite.getV0(), v1 = sprite.getV1();
        TileEntityFluidTankRenderer.quad(pose, out, color, u0, u1, v0, v1, 0, 0, -1, x0, y1, z0, x1, y1, z0, x1, y0, z0, x0, y0, z0);
        TileEntityFluidTankRenderer.quad(pose, out, color, u0, u1, v0, v1, 0, 0, 1, x1, y1, z1, x0, y1, z1, x0, y0, z1, x1, y0, z1);
        TileEntityFluidTankRenderer.quad(pose, out, color, u0, u1, v0, v1, -1, 0, 0, x0, y1, z1, x0, y1, z0, x0, y0, z0, x0, y0, z1);
        TileEntityFluidTankRenderer.quad(pose, out, color, u0, u1, v0, v1, 1, 0, 0, x1, y1, z0, x1, y1, z1, x1, y0, z1, x1, y0, z0);
        TileEntityFluidTankRenderer.quad(pose, out, color, u0, u1, v0, v1, 0, 1, 0, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0);
        TileEntityFluidTankRenderer.quad(pose, out, color, u0, u1, v0, v1, 0, -1, 0, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
    }

    public static final class RenderState extends BlockEntityRenderState
    {
        private Identifier texture;
        private int color;
        private float fill;
        private int connections;
        private int connectors;
        private int tankConnectors;
    }
}
