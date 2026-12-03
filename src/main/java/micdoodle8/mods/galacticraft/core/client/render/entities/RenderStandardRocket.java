/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.render.entities;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import micdoodle8.mods.galacticraft.core.client.model.ModelRocketTier1;
import micdoodle8.mods.galacticraft.core.client.model.VehicleMesh;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.joml.Vector3f;

public final class RenderStandardRocket extends EntityRenderer<EntitySpaceshipBase, RenderStandardRocket.State>
{
    private static final Identifier TIER_1_TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/model/rocket_t1.png");
    private static final Axis ROLL_AXIS = Axis.of(new Vector3f(1, 0, 1).normalize());

    private final Variant variant;
    private final ModelRocketTier1 model;
    private final VehicleMesh mesh;
    private final RenderType meshType;

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event -> {
            event.registerEntityRenderer(GCEntityTypes.ROCKET_TIER_1.get(), context -> new RenderStandardRocket(context, Variant.TIER_1));
            event.registerEntityRenderer(GCEntityTypes.ROCKET_TIER_2.get(), context -> new RenderStandardRocket(context, Variant.TIER_2));
            event.registerEntityRenderer(GCEntityTypes.CARGO_ROCKET.get(), context -> new RenderStandardRocket(context, Variant.CARGO));
        });
    }

    private RenderStandardRocket(EntityRendererProvider.Context context, Variant variant)
    {
        super(context);
        this.variant = variant;
        this.shadowRadius = variant == Variant.TIER_1 ? 0.9F : 2F;
        this.model = variant == Variant.TIER_1 ? new ModelRocketTier1() : null;
        this.mesh = variant == Variant.TIER_1 ? null : VehicleMesh.load(context.getResourceManager(), variant.meshName, "Rocket");
        this.meshType = variant == Variant.TIER_1 ? null : RenderTypes.entityCutout(Identifier.fromNamespaceAndPath(
                Constants.MOD_ID_PLANETS, "textures/blocks/" + variant.meshName + ".png"));
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(EntitySpaceshipBase rocket, State state, float partialTick)
    {
        super.extractRenderState(rocket, state, partialTick);
        state.yaw = Mth.rotLerp(partialTick, rocket.yRotO, rocket.getYRot());
        state.pitch = Mth.lerp(partialTick, rocket.xRotO, rocket.getXRot());
        state.offset = rocket.getRenderOffsetY();
        float roll = rocket.rollAmplitude / (this.variant == Variant.TIER_2 ? 3 : 1) - partialTick;
        float amount = rocket.getLaunched() ? (5 - Mth.floor(rocket.timeUntilLaunch / 85)) / 10F : 0.3F;
        state.wobble = roll > 0 ? Mth.sin(roll) * roll * amount * partialTick : 0;
    }

    @Override
    protected AABB getBoundingBoxForCulling(EntitySpaceshipBase rocket, float partialTick)
    {
        return this.variant == Variant.TIER_1 ? rocket.getBoundingBox().inflate(0.6, 1, 0.6)
                : rocket.getBoundingBox().inflate(0.5, 0, 0.5);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        pose.pushPose();
        if (this.variant == Variant.CARGO)
        {
            pose.translate(0, state.offset, 0);
            pose.scale(0.4F, 0.4F, 0.4F);
            pose.rotateDegrees(Axis.YP, 180F - state.yaw);
            pose.rotateDegrees(Axis.ZP, -180F - state.pitch);
        }
        else
        {
            pose.rotateDegrees(Axis.YP, 180F - state.yaw);
            pose.rotateDegrees(Axis.ZP, -state.pitch - (this.variant == Variant.TIER_2 ? 180F : 0F));
            if (this.variant == Variant.TIER_1)
            {
                pose.rotateDegrees(Axis.YP, -state.yaw);
            }
            pose.translate(0, state.offset, 0);
            pose.rotateDegrees(Axis.XP, state.wobble);
            pose.rotateDegrees(ROLL_AXIS, state.wobble);
            float scale = this.variant == Variant.TIER_2 ? 0.8F : 1;
            pose.scale(-scale, -scale, scale);
        }

        if (this.model != null)
        {
            collector.submitModel(this.model, state, pose, TIER_1_TEXTURE, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }
        else
        {
            this.mesh.submit(pose, collector, this.meshType, state.lightCoords, -1);
        }
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }

    private enum Variant
    {
        TIER_1(null), TIER_2("rocket_t2"), CARGO("cargo_rocket");

        private final String meshName;

        Variant(String meshName)
        {
            this.meshName = meshName;
        }
    }

    public static final class State extends EntityRenderState
    {
        private float yaw;
        private float pitch;
        private float offset;
        private float wobble;
    }
}
