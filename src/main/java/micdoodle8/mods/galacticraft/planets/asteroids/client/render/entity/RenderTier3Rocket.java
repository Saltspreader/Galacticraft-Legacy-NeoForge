/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.client.render.entity;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import micdoodle8.mods.galacticraft.core.client.model.VehicleMesh;
import micdoodle8.mods.galacticraft.core.util.ClientUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntityTier3Rocket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class RenderTier3Rocket extends EntityRenderer<EntityTier3Rocket, RenderTier3Rocket.State>
{
    private static final RenderType BODY = RenderTypes.entityCutout(Identifier.fromNamespaceAndPath(
            Constants.MOD_ID_PLANETS, "textures/blocks/tier3rocket.png"));
    private static final RenderType COLOR = RenderTypes.entityCutout(Identifier.fromNamespaceAndPath(
            Constants.MOD_ID_CORE, "textures/model/white.png"));
    private final VehicleMesh body;
    private final VehicleMesh cone;
    private final VehicleMesh beacon;

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
                event.registerEntityRenderer(GCEntityTypes.ROCKET_TIER_3.get(), RenderTier3Rocket::new));
    }

    public RenderTier3Rocket(EntityRendererProvider.Context context)
    {
        super(context);
        this.shadowRadius = 2F;
        var resources = context.getResourceManager();
        this.body = VehicleMesh.load(resources, "tier3rocket", "Boosters", "Rocket");
        this.cone = VehicleMesh.load(resources, "tier3rocket", "NoseCone");
        this.beacon = VehicleMesh.load(resources, "tier3rocket", "Cube");
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(EntityTier3Rocket rocket, State state, float partialTick)
    {
        super.extractRenderState(rocket, state, partialTick);
        state.yaw = Mth.rotLerp(partialTick, rocket.yRotO, rocket.getYRot());
        state.pitch = Mth.lerp(partialTick, rocket.xRotO, rocket.getXRot());
        state.offset = rocket.getRenderOffsetY();
        float roll = rocket.rollAmplitude / 3 - partialTick;
        float amount = rocket.getLaunched() ? (5 - Mth.floor(rocket.timeUntilLaunch / 85)) / 10F : 0.3F;
        state.wobble = roll > 0 ? Mth.sin(roll) * roll * amount * partialTick : 0;

        var player = Minecraft.getInstance().player;
        var color = player == null ? null : ClientUtil.updateTeamColor(PlayerUtil.getName(player), true);
        state.coneColor = color == null ? 0 : 0xFF000000 | (channel(color.floatX()) << 16)
                | (channel(color.floatY()) << 8) | channel(color.floatZ());
        state.beaconColor = rocket.tickCount / 10 % 2 == 0 ? 0xFFFF0000 : 0xFF00FF00;
    }

    private static int channel(float value)
    {
        return (int) (Mth.clamp(value, 0F, 1F) * 255F);
    }

    @Override
    protected AABB getBoundingBoxForCulling(EntityTier3Rocket rocket, float partialTick)
    {
        return rocket.getBoundingBox().inflate(0.5D, 0, 0.5D);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        pose.pushPose();
        pose.rotateDegrees(Axis.YP, 180F - state.yaw);
        pose.rotateDegrees(Axis.ZP, -180F - state.pitch);
        pose.translate(0, state.offset, 0);
        pose.rotateDegrees(Axis.XP, state.wobble);
        pose.rotateDegrees(Axis.of(new org.joml.Vector3f(1, 0, 1).normalize()), state.wobble);
        pose.scale(-0.8F, -0.8F, 0.8F);
        this.body.submit(pose, collector, BODY, state.lightCoords, -1);
        this.cone.submit(pose, collector, state.coneColor == 0 ? BODY : COLOR, state.lightCoords,
                state.coneColor == 0 ? -1 : state.coneColor);
        this.beacon.submit(pose, collector, COLOR, 0xF000F0, state.beaconColor);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }

    public static final class State extends EntityRenderState
    {
        private float yaw;
        private float pitch;
        private float offset;
        private float wobble;
        private int coneColor;
        private int beaconColor;
    }
}
