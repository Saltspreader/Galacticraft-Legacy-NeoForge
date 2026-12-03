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
import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntityGrapple;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class RenderGrapple extends EntityRenderer<EntityGrapple, RenderGrapple.State>
{
    private static final RenderType HOOK = RenderTypes.entityCutout(
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "textures/blocks/grapple.png"));

    private final VehicleMesh hook;

    private RenderGrapple(EntityRendererProvider.Context context)
    {
        super(context);
        this.hook = VehicleMesh.load(context.getResourceManager(), "grapple", "Grapple");
    }

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
            event.registerEntityRenderer(GCEntityTypes.GRAPPLE.get(), RenderGrapple::new));
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(EntityGrapple grapple, State state, float partialTick)
    {
        super.extractRenderState(grapple, state, partialTick);
        state.yaw = Mth.rotLerp(partialTick, grapple.yRotO, grapple.getYRot());
        state.pitch = Mth.rotLerp(partialTick, grapple.xRotO, grapple.getXRot());
        state.roll = Mth.rotLerp(partialTick, grapple.prevRotationRoll, grapple.rotationRoll);
        Player owner = grapple.getShootingEntity();
        state.rope = null;
        if (owner != null && grapple.getPullingEntity())
        {
            var rope = new EntityRenderState.LeashState();
            rope.offset = new Vec3(0, 0.15, 0);
            rope.start = new Vec3(state.x, state.y, state.z).add(rope.offset);
            rope.end = owner.getPosition(partialTick).add(0, -0.2, 0);
            int hookLight = state.lightCoords;
            int ownerLight = LightCoordsUtil.getLightCoords(owner.level(), BlockPos.containing(rope.end));
            rope.startBlockLight = LightCoordsUtil.block(hookLight);
            rope.startSkyLight = LightCoordsUtil.sky(hookLight);
            rope.endBlockLight = LightCoordsUtil.block(ownerLight);
            rope.endSkyLight = LightCoordsUtil.sky(ownerLight);
            state.rope = rope;
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        if (state.rope != null)
        {
            collector.submitLeash(pose, state.rope);
        }
        pose.pushPose();
        pose.rotateDegrees(Axis.YP, state.yaw - 90F);
        pose.rotateDegrees(Axis.ZP, state.pitch - 180F);
        pose.rotateDegrees(Axis.XP, state.roll);
        this.hook.submit(pose, collector, HOOK, state.lightCoords, -1);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }

    public static final class State extends EntityRenderState
    {
        private float yaw;
        private float pitch;
        private float roll;
        private EntityRenderState.LeashState rope;
    }
}
