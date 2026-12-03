/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.render.tile;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.blocks.BlockScreen;
import micdoodle8.mods.galacticraft.core.client.screen.DrawGameScreen;
import micdoodle8.mods.galacticraft.core.tile.TileEntityScreen;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class TileEntityScreenRenderer implements BlockEntityRenderer<TileEntityScreen, TileEntityScreenRenderer.State>
{
    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
            event.registerBlockEntityRenderer(GCBlockEntities.VIEW_SCREEN.get(), context -> new TileEntityScreenRenderer()));
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(TileEntityScreen tile, State state, float partialTick, Vec3 camera,
        ModelFeatureRenderer.CrumblingOverlay breaking)
    {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTick, camera, breaking);
        state.screen = tile.connectionsLeft == 0 && tile.connectionsUp == 0 ? tile.screen : null;
        state.facing = tile.getBlockState().getValue(BlockScreen.FACING).get3DDataValue();
        state.channel = tile.imageType;
        state.ticks = tile.getLevel() == null ? 0F : (tile.getLevel().getGameTime() % 240000L) + partialTick;
    }

    @Override
    public boolean shouldRenderOffScreen()
    {
        return true;
    }

    @Override
    public int getViewDistance()
    {
        return (int) Math.sqrt(Constants.RENDERDISTANCE_MEDIUM);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        if (state.screen == null || state.channel < 0 || state.channel >= GalacticraftRegistry.getMaxScreenTypes())
        {
            return;
        }
        int meta = state.facing;
        pose.pushPose();
        switch (meta)
        {
            case 0:
                pose.rotateDegrees(Axis.XP, 180);
                pose.translate(0, -1.0F, -1.0F);
                break;
            case 1:
                break;
            case 2:
                pose.translate(0.0F, 0.0F, -0.87F);
                pose.rotateDegrees(Axis.XP, 90);
                pose.translate(0.0F, 0.0F, -1.0F);
                break;
            case 3:
                pose.translate(0.0F, 0.0F, 0.87F);
                pose.rotateDegrees(Axis.XN, 90);
                pose.translate(1.0F, -1.0F, 1.0F);
                pose.rotateDegrees(Axis.YN, 180);
                break;
            case 4:
                pose.translate(-0.87F, 0.0F, 0.0F);
                pose.rotateDegrees(Axis.ZN, 90);
                pose.translate(-1.0F, 0.0F, 1.0F);
                pose.rotateDegrees(Axis.YP, 90);
                break;
            case 5:
                pose.translate(0.87F, 0.0F, 0.0F);
                pose.rotateDegrees(Axis.ZP, 90);
                pose.translate(1.0F, -1.0F, 0.0F);
                pose.rotateDegrees(Axis.YN, 90);
                break;
            default:
                break;
        }

        pose.translate(0, 0.91F, 0);
        pose.rotateDegrees(Axis.XP, 90);
        pose.rotateDegrees(Axis.YP, 180);
        pose.translate(-state.screen.getScaleX(), 0, 0);
        GalacticraftRegistry.getGameScreen(state.channel).submit(state.channel, state.ticks,
            state.screen.getScaleX(), state.screen.getScaleZ(), state.screen, pose, collector, camera);
        pose.popPose();
    }

    public static final class State extends BlockEntityRenderState
    {
        private DrawGameScreen screen;
        private int facing;
        private int channel;
        private float ticks;
    }
}
