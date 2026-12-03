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
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import micdoodle8.mods.galacticraft.core.client.model.ModelFlag;
import micdoodle8.mods.galacticraft.core.entities.EntityFlag;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import micdoodle8.mods.galacticraft.core.wrappers.FlagData;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class RenderFlag extends EntityRenderer<EntityFlag, RenderFlag.State>
{
    private static final Identifier POLE = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/model/flag.png");
    private static final RenderType CLOTH = RenderTypes.entityCutout(
        Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/model/white.png"));
    private final ModelFlag model = new ModelFlag();

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
            event.registerEntityRenderer(GCEntityTypes.FLAG.get(), RenderFlag::new));
    }

    public RenderFlag(EntityRendererProvider.Context context)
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
    public void extractRenderState(EntityFlag flag, State state, float partialTick)
    {
        super.extractRenderState(flag, state, partialTick);
        var body = GalaxyRegistry.getCelestialBodyFromDimensionID(GCCoreUtil.getDimensionID(flag.level()));
        state.wind = body == null ? 1F : body.atmosphere.windLevel();
        state.facing = flag.getFacingAngle();
        state.pattern = flag.flagData == null ? FlagData.DEFAULT : flag.flagData;
    }

    @Override
    protected AABB getBoundingBoxForCulling(EntityFlag flag, float partialTick)
    {
        return flag.getBoundingBox().inflate(1, 2, 1);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        pose.pushPose();
        pose.translate(0, 1.5F, 0);
        pose.rotateDegrees(Axis.YP, 180F - state.facing);
        pose.scale(-1, -1, 1);
        collector.submitModel(this.model, state, pose, POLE, state.lightCoords,
            OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.translate(0, -1.05F, 0);
        pose.scale(0.5F, 0.5F, 0.5F);
        FlagData pattern = state.pattern;
        float wind = state.wind;
        float age = state.ageInTicks;
        int light = state.lightCoords;
        collector.submitCustomGeometry(pose, CLOTH, (transform, output) -> {
            for (int column = 0; column < pattern.getWidth(); column++)
            {
                float left = column / 24F;
                float right = (column + 1) / 24F;
                float wave = waveAt(age, wind, column);
                float nextWave = waveAt(age, wind, column + 1);
                for (int row = 0; row < pattern.getHeight(); row++)
                {
                    float top = row / 24F;
                    float bottom = (row + 1) / 24F;
                    Vector3 pixel = pattern.getColorAt(column, row);
                    int color = 0xFF000000 | (int) (pixel.x * 256) << 16
                        | (int) (pixel.y * 256) << 8 | (int) (pixel.z * 256);
                    vertex(transform, output, light, color, left, top + wave, wave);
                    vertex(transform, output, light, color, left, bottom + wave, wave);
                    vertex(transform, output, light, color, right, bottom + nextWave, nextWave);
                    vertex(transform, output, light, color, right, top + nextWave, nextWave);
                }
            }
        });
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }

    private static float waveAt(float age, float wind, int column)
    {
        return (float) Math.sin(age / 2F + column * 50 + 3) * column * wind / 750F;
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer output, int light, int color, float x, float y, float z)
    {
        output.addVertex(pose, x, y, z).setColor(color).setUv(0, 0)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, 0, -1);
    }

    public static final class State extends EntityRenderState
    {
        private int facing;
        private float wind;
        private FlagData pattern;
    }
}
