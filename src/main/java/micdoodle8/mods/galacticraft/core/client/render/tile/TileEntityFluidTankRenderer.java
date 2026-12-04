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
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFluidTank;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

public final class TileEntityFluidTankRenderer
    implements BlockEntityRenderer<TileEntityFluidTank, TileEntityFluidTankRenderer.RenderState>
{
    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox(TileEntityFluidTank blockEntity)
    {
        return blockEntity.getRenderBoundingBox();
    }

    private static final float MIN = 0.101F;
    private static final float MAX = 0.899F;
    private final SpriteGetter sprites;

    private TileEntityFluidTankRenderer(SpriteGetter sprites)
    {
        this.sprites = sprites;
    }

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
            event.registerBlockEntityRenderer(GCBlockEntities.FLUID_TANK.get(), context -> new TileEntityFluidTankRenderer(context.sprites())));
    }

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(TileEntityFluidTank tank, RenderState state, float partialTick, Vec3 camera,
        ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(tank, state, partialTick, camera, breakProgress);
        state.texture = null;
        var snapshots = tank.getTankInfo(net.minecraft.core.Direction.DOWN);
        if (snapshots.length != 1)
        {
            return;
        }

        FluidStack composite = snapshots[0].fluid();
        if (composite.isEmpty())
        {
            return;
        }

        boolean gas = composite.getFluid().getFluidType().isLighterThanAir();
        float fill = tank.fluidTank.getFluidAmount() / 16400F;
        if (!gas && fill <= 0.012F)
        {
            return;
        }

        var model = net.minecraft.client.Minecraft.getInstance().getModelManager().getFluidStateModelSet()
                .get(composite.getFluid().defaultFluidState());
        state.texture = model.stillMaterial().sprite().contents().name();
        int tint = model.fluidTintSource() == null ? 0xffffffff : model.fluidTintSource().colorAsStack(composite);
        if (gas)
        {
            float fullness = Mth.clamp(composite.getAmount() / (float) Math.max(1, snapshots[0].capacity()), 0, 1);
            int alpha = Math.round((tint >>> 24) * (0.2F + 0.8F * fullness));
            tint = (tint & 0xffffff) | alpha << 24;
        }
        state.color = tint;
        state.height = gas ? 1F : Mth.clamp(fill + 0.012F, 0, 1);
        var above = tank.getNextTank(tank.getBlockPos());
        var below = tank.getPreviousTank(tank.getBlockPos());
        state.top = above == null || !gas && above.fluidTank.isEmpty();
        state.bottom = below == null || !gas && below.fluidTank.isEmpty();
    }

    @Override
    public void submit(RenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        if (state.texture == null)
        {
            return;
        }
        var sprite = this.sprites.get(new SpriteId(TextureAtlas.LOCATION_BLOCKS, state.texture));
        float u0 = sprite.getU0(), u1 = sprite.getU1();
        float v0 = sprite.getV0(), v1 = sprite.getV1();
        float height = state.height;
        float sideV = Mth.lerp(height, v0, v1);
        int color = state.color;
        boolean top = state.top, bottom = state.bottom;
        collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS), (transform, out) ->
        {
            quad(transform, out, color, u0, u1, v0, sideV, 0, 0, -1, MIN, height, MIN, MAX, height, MIN, MAX, 0, MIN, MIN, 0, MIN);
            quad(transform, out, color, u0, u1, v0, sideV, 0, 0, 1, MAX, height, MAX, MIN, height, MAX, MIN, 0, MAX, MAX, 0, MAX);
            quad(transform, out, color, u0, u1, v0, sideV, -1, 0, 0, MIN, height, MAX, MIN, height, MIN, MIN, 0, MIN, MIN, 0, MAX);
            quad(transform, out, color, u0, u1, v0, sideV, 1, 0, 0, MAX, height, MIN, MAX, height, MAX, MAX, 0, MAX, MAX, 0, MIN);
            if (top)
            {
                float y = height - 0.01F;
                quad(transform, out, color, u0, u1, v0, v1, 0, 1, 0, MIN, y, MAX, MAX, y, MAX, MAX, y, MIN, MIN, y, MIN);
            }
            if (bottom)
            {
                float y = 0.01F;
                quad(transform, out, color, u0, u1, v0, v1, 0, -1, 0, MIN, y, MIN, MAX, y, MIN, MAX, y, MAX, MIN, y, MAX);
            }
        });
    }

    static void quad(PoseStack.Pose pose, VertexConsumer out, int color, float u0, float u1, float v0, float v1,
        float nx, float ny, float nz, float ax, float ay, float az, float bx, float by, float bz,
        float cx, float cy, float cz, float dx, float dy, float dz)
    {
        quad(pose, out, color, LightCoordsUtil.FULL_BRIGHT, u0, u1, v0, v1, nx, ny, nz,
            ax, ay, az, bx, by, bz, cx, cy, cz, dx, dy, dz);
    }

    static void quad(PoseStack.Pose pose, VertexConsumer out, int color, int light, float u0, float u1, float v0, float v1,
        float nx, float ny, float nz, float ax, float ay, float az, float bx, float by, float bz,
        float cx, float cy, float cz, float dx, float dy, float dz)
    {
        vertex(pose, out, color, light, u0, v0, nx, ny, nz, ax, ay, az);
        vertex(pose, out, color, light, u1, v0, nx, ny, nz, bx, by, bz);
        vertex(pose, out, color, light, u1, v1, nx, ny, nz, cx, cy, cz);
        vertex(pose, out, color, light, u0, v1, nx, ny, nz, dx, dy, dz);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, int color, int light, float u, float v,
        float nx, float ny, float nz, float x, float y, float z)
    {
        out.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(light).setNormal(pose, nx, ny, nz);
    }

    public static final class RenderState extends BlockEntityRenderState
    {
        private Identifier texture;
        private int color;
        private float height;
        private boolean top;
        private boolean bottom;
    }
}
