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
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import micdoodle8.mods.galacticraft.core.client.model.VehicleMesh;
import micdoodle8.mods.galacticraft.core.entities.EntityBuggy;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class RenderBuggy extends EntityRenderer<EntityBuggy, RenderBuggy.State>
{
    private static final RenderType BODY_TEXTURE = texture("buggy_main");
    private static final RenderType WHEEL_TEXTURE = texture("buggy_wheels");
    private static final RenderType STORAGE_TEXTURE = texture("buggy_storage");
    private static final RenderType RADAR_TEXTURE = texture("white");
    private static final int WHITE = 0xFFFFFFFF;

    private final VehicleMesh body;
    private final VehicleMesh radar;
    private final VehicleMesh rightWheel;
    private final VehicleMesh leftWheel;
    private final VehicleMesh rightCover;
    private final VehicleMesh leftCover;
    private final VehicleMesh[] cargo;

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
            event.registerEntityRenderer(GCEntityTypes.BUGGY.get(), RenderBuggy::new));
    }

    public RenderBuggy(EntityRendererProvider.Context context)
    {
        super(context);
        this.shadowRadius = 1.0F;
        ResourceManager resources = context.getResourceManager();
        this.body = load(resources, "MainBody");
        this.radar = load(resources, "RadarDish_Dish");
        this.rightWheel = load(resources, "Wheel_Right");
        this.leftWheel = load(resources, "Wheel_Left");
        this.rightCover = load(resources, "Wheel_Right_Cover");
        this.leftCover = load(resources, "Wheel_Left_Cover");
        this.cargo = new VehicleMesh[]{load(resources, "CargoLeft"), load(resources, "CargoMid"), load(resources, "CargoRight")};
    }

    private static RenderType texture(String name)
    {
        return RenderTypes.entityCutout(Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/model/" + name + ".png"));
    }

    private static VehicleMesh load(ResourceManager resources, String object)
    {
        return VehicleMesh.loadFromNamespace(resources, Constants.MOD_ID_CORE, "buggy", object);
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(EntityBuggy buggy, State state, float partialTick)
    {
        super.extractRenderState(buggy, state, partialTick);
        state.yaw = Mth.rotLerp(partialTick, buggy.yRotO, buggy.getYRot());
        state.pitch = Mth.lerp(partialTick, buggy.xRotO, buggy.getXRot());
        state.wheelRoll = buggy.wheelRotationX;
        state.steering = buggy.wheelRotationZ;
        state.cargoModules = buggy.getBuggyType();
        state.radarTime = state.ageInTicks + buggy.getId() * 10_000.0;
    }

    @Override
    protected AABB getBoundingBoxForCulling(EntityBuggy buggy, float partialTick)
    {
        return buggy.getBoundingBox().inflate(2, 1, 2);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        pose.pushPose();
        pose.rotateDegrees(Axis.YP, 180 - state.yaw);
        pose.rotateDegrees(Axis.ZP, -state.pitch);
        pose.scale(0.41F, 0.41F, 0.41F);
        this.body.submit(pose, collector, BODY_TEXTURE, state.lightCoords, WHITE);
        this.submitWheel(state, pose, collector, this.rightWheel, this.rightCover, 1.25F, -2.727F);
        this.submitWheel(state, pose, collector, this.leftWheel, this.leftCover, -1.25F, -2.727F);
        this.submitWheel(state, pose, collector, this.rightWheel, null, 1.9F, 2.727F);
        this.submitWheel(state, pose, collector, this.leftWheel, null, -1.9F, 2.727F);

        pose.pushPose();
        pose.translate(-1.178F, 4.1F, -2.397F);
        pose.rotateDegrees(Axis.XP, (float) Math.sin(state.radarTime * 0.05) * 50.0F);
        pose.rotateDegrees(Axis.ZP, (float) Math.cos(state.radarTime * 0.1) * 50.0F);
        this.radar.submit(pose, collector, RADAR_TEXTURE, state.lightCoords, 0xFFA3A3A3);
        pose.popPose();

        for (int i = 0; i < state.cargoModules; i++)
        {
            this.cargo[i].submit(pose, collector, STORAGE_TEXTURE, state.lightCoords, WHITE);
        }
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }

    private void submitWheel(State state, PoseStack pose, SubmitNodeCollector collector,
        VehicleMesh wheel, VehicleMesh cover, float x, float z)
    {
        pose.pushPose();
        pose.translate(x, 0.976F, z);
        pose.rotateDegrees(Axis.YP, z < 0 ? state.steering : -state.steering);
        if (cover != null)
        {
            cover.submit(pose, collector, WHEEL_TEXTURE, state.lightCoords, WHITE);
        }
        pose.rotateDegrees(Axis.XP, state.wheelRoll);
        wheel.submit(pose, collector, WHEEL_TEXTURE, state.lightCoords, WHITE);
        pose.popPose();
    }

    public static final class State extends EntityRenderState
    {
        private float yaw;
        private float pitch;
        private float wheelRoll;
        private float steering;
        private int cargoModules;
        private double radarTime;
    }
}
