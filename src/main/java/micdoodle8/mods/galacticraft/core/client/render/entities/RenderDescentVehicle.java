package micdoodle8.mods.galacticraft.core.client.render.entities;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import micdoodle8.mods.galacticraft.core.client.model.VehicleMesh;
import micdoodle8.mods.galacticraft.core.entities.EntityLanderBase;
import micdoodle8.mods.galacticraft.planets.mars.client.model.ModelBalloonParachute;
import micdoodle8.mods.galacticraft.planets.venus.entities.EntityEntryPodVenus;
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

public final class RenderDescentVehicle extends EntityRenderer<EntityLanderBase, RenderDescentVehicle.State>
{
    private final VehicleMesh body;
    private final VehicleMesh flame;
    private final RenderType bodyType;
    private final ModelBalloonParachute parachute;
    private final boolean balloon;

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event -> {
            event.registerEntityRenderer(GCEntityTypes.ENTRY_POD.get(), context -> new RenderDescentVehicle(context, "pod", "PodBody", "space_pod", false, false));
            event.registerEntityRenderer(GCEntityTypes.ENTRY_POD_VENUS.get(), context -> new RenderDescentVehicle(context, "pod_flame", "PodBody", "space_pod", false, true));
            event.registerEntityRenderer(GCEntityTypes.LANDING_BALLOONS.get(), context -> new RenderDescentVehicle(context, "landing_balloon", "Sphere", "landing_balloon", true, false));
        });
    }

    private RenderDescentVehicle(EntityRendererProvider.Context context, String file, String object, String texture, boolean balloon, boolean venus)
    {
        super(context);
        this.balloon = balloon;
        this.shadowRadius = balloon ? 1.2F : 0F;
        this.body = VehicleMesh.load(context.getResourceManager(), file, object);
        this.bodyType = RenderTypes.entityCutout(texture(texture));
        this.flame = venus ? VehicleMesh.load(context.getResourceManager(), file, "Flame_Sphere") : null;
        this.parachute = balloon || venus ? new ModelBalloonParachute() : null;
    }

    private static Identifier texture(String name)
    {
        return Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "textures/blocks/" + name + ".png");
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(EntityLanderBase vehicle, State state, float partialTick)
    {
        super.extractRenderState(vehicle, state, partialTick);
        state.yaw = Mth.rotLerp(partialTick, vehicle.yRotO, vehicle.getYRot());
        state.pitch = Mth.lerp(partialTick, vehicle.xRotO, vehicle.getXRot());
        state.flameAlpha = 0;
        state.showParachute = this.balloon && vehicle.getY() >= 500;
        if (vehicle instanceof EntityEntryPodVenus pod)
        {
            double height = pod.getY();
            if (height > 382)
            {
                state.flameAlpha = height >= 790 ? 255 : Mth.clamp((int) (-(pod.getDeltaMovement().y + 0.6) * 100), 0, 255);
            }
            Integer ground = pod.getGroundPosY();
            state.showParachute = ground != null && height - ground > 5 && height <= 242;
        }
    }

    @Override
    protected AABB getBoundingBoxForCulling(EntityLanderBase vehicle, float partialTick)
    {
        return this.balloon ? vehicle.getBoundingBox().inflate(2, 1, 2) : vehicle.getBoundingBox().inflate(1, 2, 1);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        pose.pushPose();
        if (this.balloon)
        {
            pose.translate(0, 0.8, 0);
            pose.rotateDegrees(Axis.YP, state.yaw);
            pose.rotateDegrees(Axis.XP, 180);
            pose.rotateDegrees(Axis.ZP, state.pitch);
            pose.scale(-0.5F, -0.5F, 0.5F);
        }
        else
        {
            pose.rotateDegrees(Axis.YP, 180 - state.yaw);
            pose.rotateDegrees(Axis.ZP, 180 - state.pitch);
            pose.rotateDegrees(Axis.YP, -state.yaw);
            pose.scale(-0.65F, -0.6F, 0.65F);
        }

        this.body.submit(pose, collector, this.bodyType, state.lightCoords, -1);
        if (this.flame != null && state.flameAlpha > 0)
        {
            float pulse = Mth.sin(state.ageInTicks) / 20 + 0.5F;
            int color = (state.flameAlpha << 24) | 0xFFFFFF;
            submitFlame(pose, collector, 1 + pulse, state.ageInTicks * 20, color);
            submitFlame(pose, collector, 1 + pulse / 6, state.ageInTicks * 5, color);
        }
        if (!this.balloon && state.showParachute)
        {
            submitParachute(pose, collector, state, -1.4, 1.5, -0.3);
        }
        pose.popPose();

        if (this.balloon && state.showParachute)
        {
            submitParachute(pose, collector, state, -1.25, -0.93, -0.3);
        }
        super.submit(state, pose, collector, camera);
    }

    private void submitFlame(PoseStack pose, SubmitNodeCollector collector, float stretch, float angle, int color)
    {
        pose.pushPose();
        pose.scale(1, stretch, 1);
        pose.rotateDegrees(Axis.YP, angle);
        this.flame.submit(pose, collector, RenderTypes.entityTranslucentEmissive(texture("pod_flame")), 0xF000F0, color);
        pose.popPose();
    }

    private void submitParachute(PoseStack pose, SubmitNodeCollector collector, State state, double x, double y, double z)
    {
        pose.pushPose();
        pose.translate(x, y, z);
        pose.scale(2.5F, 3.0F, 2.5F);
        collector.submitModel(this.parachute, state, pose, ModelBalloonParachute.TEXTURE, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
    }

    public static final class State extends EntityRenderState
    {
        private float yaw;
        private float pitch;
        private int flameAlpha;
        private boolean showParachute;
    }
}
