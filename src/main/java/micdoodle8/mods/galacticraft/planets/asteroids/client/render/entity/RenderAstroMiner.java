/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.client.render.entity;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import micdoodle8.mods.galacticraft.core.client.model.VehicleMesh;
import micdoodle8.mods.galacticraft.core.perlin.generator.Gradient;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntityAstroMiner;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class RenderAstroMiner extends EntityRenderer<EntityAstroMiner, RenderAstroMiner.State>
{
    private static final RenderType ACTIVE = RenderTypes.entityCutout(texture("blocks/astro_miner"));
    private static final RenderType INACTIVE = RenderTypes.entityCutout(texture("blocks/astro_miner_off"));
    private static final RenderType GLOW = RenderTypes.entityTranslucent(texture("blocks/astro_miner_fx"));
    private static final RenderType SCAN = RenderTypes.entityTranslucent(texture("misc/gradient"));
    private static final RenderType BEAM = RenderTypes.entityTranslucent(
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/model/white.png"));

    private final VehicleMesh hull;
    private final VehicleMesh idleHull;
    private final VehicleMesh pad;
    private final VehicleMesh glow;
    private final VehicleMesh front;
    private final VehicleMesh center;
    private final VehicleMesh guard;
    private final Gradient[] wobble;

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
            event.registerEntityRenderer(GCEntityTypes.ASTRO_MINER.get(), RenderAstroMiner::new));
    }

    private RenderAstroMiner(EntityRendererProvider.Context context)
    {
        super(context);
        this.shadowRadius = 2F;
        var resources = context.getResourceManager();
        String model = "astro_miner_full";
        this.hull = VehicleMesh.load(resources, model, "Hull", "Lasers_Main_Laser_Base");
        this.idleHull = VehicleMesh.load(resources, "astro_miner_full_off", "Hull", "Lasers_Main_Laser_Base", "HoverPad");
        this.pad = VehicleMesh.load(resources, model, "HoverPad");
        this.glow = VehicleMesh.load(resources, model, "Glow");
        this.front = VehicleMesh.load(resources, model, "Main_Laser_Front");
        this.center = VehicleMesh.load(resources, model, "Main_Laser_Center");
        this.guard = VehicleMesh.load(resources, model, "Main_Laser_Left_Guard");
        Random random = new Random(0);
        float[] amplitudes = {0.5F, 0.6F, 0.1F, 0.1F, 0.15F, 0.04F};
        this.wobble = new Gradient[amplitudes.length];
        for (int i = 0; i < amplitudes.length; i++)
        {
            Gradient noise = new Gradient(random.nextLong(), 2, 1);
            noise.amplitude = amplitudes[i];
            noise.frequencyX = i < 3 ? 0.025F : 0.8F;
            this.wobble[i] = noise;
        }
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(EntityAstroMiner miner, State state, float partialTick)
    {
        super.extractRenderState(miner, state, partialTick);
        state.active = miner.AIstate > EntityAstroMiner.AISTATE_ATBASE;
        state.scanning = state.active && miner.AIstate < EntityAstroMiner.AISTATE_DOCKING;
        state.yaw = Mth.rotLerp(partialTick, miner.yRotO, miner.getYRot());
        state.pitch = Mth.lerp(partialTick, miner.xRotO, miner.getXRot());
        state.retraction = Mth.lerp(partialTick, miner.previousRetraction, miner.retraction);
        state.lasers = List.of();
        if (state.scanning)
        {
            Direction facing = miner.facing;
            double axisPosition = facing.getAxis().choose(state.x, state.y, state.z);
            state.scanPosition = (float) (axisPosition % 2);
            if (facing == Direction.UP || facing == Direction.SOUTH || facing == Direction.EAST)
            {
                state.scanPosition = 1F - state.scanPosition;
            }
            List<Laser> lasers = new ArrayList<>();
            var ticks = miner.laserTimes.iterator();
            for (var block : miner.laserBlocks)
            {
                if (!ticks.hasNext())
                {
                    break;
                }
                float age = state.ageInTicks - ticks.next();
                if (age < 20F)
                {
                    lasers.add(new Laser(new Vec3(block.x - state.x, block.y - state.y, block.z - state.z), age));
                }
            }
            state.lasers = List.copyOf(lasers);
        }
    }

    @Override
    protected AABB getBoundingBoxForCulling(EntityAstroMiner miner, float partialTick)
    {
        return miner.getBoundingBox().inflate(5);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        pose.pushPose();
        pose.translate(0, 1.4F, 0);
        pose.rotateDegrees(Axis.YP, state.yaw + 180F);
        pose.translate(-0.65F, -0.65F, 0);
        pose.rotateDegrees(Axis.XP, state.pitch / 4F);
        pose.translate(0.65F, 0.65F, 0);
        pose.translate(0F, -0.42F, 0.28F);
        pose.scale(0.0495F, 0.0495F, 0.0495F);
        if (state.active)
        {
            float time = state.ageInTicks;
            pose.translate(this.wobble[0].getNoise(time) + this.wobble[3].getNoise(time),
                this.wobble[1].getNoise(time) + this.wobble[4].getNoise(time),
                this.wobble[2].getNoise(time) + this.wobble[5].getNoise(time));
            this.hull.submit(pose, collector, ACTIVE, state.lightCoords, -1);
            float pulse = (Mth.sin(time / 4F) + 1F) / 4F + 0.5F;
            this.pad.submit(pose, collector, ACTIVE, LightCoordsUtil.FULL_BRIGHT, ARGB.colorFromFloat(1, pulse, pulse, pulse));
            this.glow.submit(pose, collector, GLOW, LightCoordsUtil.FULL_BRIGHT, ARGB.colorFromFloat(0.6F, pulse, pulse, pulse));
            if (state.scanning)
            {
                submitScan(state.scanPosition, pose, collector);
            }
        }
        else
        {
            this.idleHull.submit(pose, collector, INACTIVE, state.lightCoords, -1);
        }
        this.submitLaserModel(state, pose, collector);
        pose.popPose();
        if (state.scanning)
        {
            submitMiningLasers(state, pose, collector);
        }
        super.submit(state, pose, collector, camera);
    }

    private void submitLaserModel(State state, PoseStack pose, SubmitNodeCollector collector)
    {
        float travel = Math.min(state.retraction / 0.8F, 1F) * 5F;
        float rise = Math.min(travel, 0.938F);
        float frontTravel = (travel - rise) * 2.5F + rise;
        float guardTravel = Math.max(0F, (state.retraction - 0.6F) / 0.4F) * 1.875F;

        pose.pushPose();
        pose.translate(0, rise, frontTravel);
        this.front.submit(pose, collector, ACTIVE, state.lightCoords, -1);
        pose.translate(0, 0, rise - frontTravel);
        this.center.submit(pose, collector, ACTIVE, state.lightCoords, -1);
        pose.popPose();

        pose.pushPose();
        pose.translate(guardTravel, 0, 0);
        this.guard.submit(pose, collector, ACTIVE, state.lightCoords, -1);
        pose.translate(8.75F - 2F * guardTravel, 0, 0);
        this.guard.submit(pose, collector, ACTIVE, state.lightCoords, -1);
        pose.popPose();
    }

    private static void submitScan(float position, PoseStack pose, SubmitNodeCollector collector)
    {
        float progress = Mth.cos(position * 0.012F * Mth.TWO_PI / 0.06F) * 0.747F;
        float angle = 0.69866F - progress * progress;
        float x = 38.77F * Mth.sin(angle);
        float z = -20F - 38.77F * Mth.cos(angle);
        int color = ARGB.colorFromFloat(0.2F, 0, 0.6F, 1);
        collector.submitCustomGeometry(pose, SCAN, (transform, out) -> {
            for (int side : new int[] {-1, 1})
            {
                double start = side * 15.6F;
                double end = start + side * x;
                quad(transform, out, color, new Vec3(start, -0.6, -20), new Vec3(end, 31.4, z),
                    new Vec3(end, -32.6, z), new Vec3(start, -0.7, -20));
            }
        });
    }

    private static void submitMiningLasers(State state, PoseStack pose, SubmitNodeCollector collector)
    {
        float yaw = state.yaw * Mth.DEG_TO_RAD;
        float pitch = state.pitch * Mth.DEG_TO_RAD / 4F;
        Vec3 muzzle = new Vec3(1.7F * Mth.sin(yaw) * Mth.cos(pitch), 0.4F + 1.7F * Mth.sin(pitch),
            1.7F * Mth.cos(yaw) * Mth.cos(pitch));
        List<Laser> lasers = state.lasers;
        collector.submitCustomGeometry(pose, BEAM, (transform, out) -> {
            for (Laser laser : lasers)
            {
                float alpha = Math.min(0.2F, (20F - laser.age) / 60F);
                int color = ARGB.colorFromFloat(alpha, 1, 0.7F, 0.7F);
                blockGlow(transform, out, color, laser.offset);
                if (laser.age <= 3F)
                {
                    Vec3 target = laser.offset.add(0.5, 0.5, 0.5);
                    Vec3 direction = target.subtract(muzzle).normalize();
                    Vec3 reference = Math.abs(direction.y) > 0.95 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
                    Vec3 side = direction.cross(reference).normalize();
                    Vec3 up = direction.cross(side).normalize();
                    beam(transform, out, color, muzzle, target, side);
                    beam(transform, out, color, muzzle, target, up);
                }
            }
        });
    }

    private static void beam(PoseStack.Pose pose, VertexConsumer out, int color, Vec3 start, Vec3 end, Vec3 axis)
    {
        Vec3 near = axis.scale(0.01);
        Vec3 far = axis.scale(0.12);
        quad(pose, out, color, start.subtract(near), end.subtract(far), end.add(far), start.add(near));
    }

    private static void blockGlow(PoseStack.Pose pose, VertexConsumer out, int color, Vec3 offset)
    {
        double low = -0.01;
        double high = 1.01;
        Vec3 a = offset.add(low, low, low);
        Vec3 b = offset.add(high, low, low);
        Vec3 c = offset.add(high, low, high);
        Vec3 d = offset.add(low, low, high);
        Vec3 e = offset.add(low, high, low);
        Vec3 f = offset.add(high, high, low);
        Vec3 g = offset.add(high, high, high);
        Vec3 h = offset.add(low, high, high);
        quad(pose, out, color, a, b, c, d);
        quad(pose, out, color, e, h, g, f);
        quad(pose, out, color, a, e, f, b);
        quad(pose, out, color, b, f, g, c);
        quad(pose, out, color, c, g, h, d);
        quad(pose, out, color, d, h, e, a);
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer out, int color, Vec3 a, Vec3 b, Vec3 c, Vec3 d)
    {
        Vec3 normal = b.subtract(a).cross(c.subtract(a)).normalize();
        vertex(pose, out, color, a, normal, 0, 0);
        vertex(pose, out, color, b, normal, 1, 0);
        vertex(pose, out, color, c, normal, 1, 1);
        vertex(pose, out, color, d, normal, 0, 1);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, int color, Vec3 pos, Vec3 normal, float u, float v)
    {
        out.addVertex(pose, (float) pos.x, (float) pos.y, (float) pos.z).setColor(color).setUv(u, v)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT)
            .setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z);
    }

    private static Identifier texture(String name)
    {
        return Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "textures/" + name + ".png");
    }

    private record Laser(Vec3 offset, float age) {}

    public static final class State extends EntityRenderState
    {
        private boolean active;
        private boolean scanning;
        private float yaw;
        private float pitch;
        private float retraction;
        private float scanPosition;
        private List<Laser> lasers = List.of();
    }
}
