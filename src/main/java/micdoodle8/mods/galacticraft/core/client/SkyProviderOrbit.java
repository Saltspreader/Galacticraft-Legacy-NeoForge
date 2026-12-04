/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.dimension.SpinManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.neoforged.neoforge.client.CustomSkyboxRenderer;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.RegisterCustomEnvironmentEffectRendererEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4fc;

public final class SkyProviderOrbit implements CustomSkyboxRenderer
{
    private static final Identifier SKYBOX = Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "orbit");
    private static final ContextKey<Float> SKY_YAW = new ContextKey<>(SKYBOX);
    private static final Identifier EARTH = Identifier.fromNamespaceAndPath(
        Constants.MOD_ID_CORE, "textures/gui/celestialbodies/earth.png");
    private ClientLevel previousLevel;
    private double previousTime;
    private float spinAngle;

    private SkyProviderOrbit()
    {
    }

    public static void register()
    {
        CelestialTextureRenderer.register();
        SkyProviderOrbit sky = new SkyProviderOrbit();
        GalacticraftCore.modEventBus().addListener(RegisterCustomEnvironmentEffectRendererEvent.class,
                event -> event.registerSkyboxRenderer(SKYBOX, sky));
        NeoForge.EVENT_BUS.addListener(ExtractLevelRenderStateEvent.class, sky::extract);
    }

    private void extract(ExtractLevelRenderStateEvent event)
    {
        LevelRenderState state = event.getRenderState();
        ClientLevel level = event.getLevel();
        double time = state.gameTime + (double) state.worldPartialTicks;
        if (level != this.previousLevel)
        {
            this.previousLevel = level;
            this.spinAngle = 0;
            this.previousTime = time;
        }
        if (state.customSkyboxRenderer != this)
        {
            return;
        }
        SpinManager spin = SpinManager.get(level);
        if (spin == null)
        {
            return;
        }

        double elapsed = time - this.previousTime;
        this.previousTime = time;
        if (elapsed > 0 && elapsed < 20)
        {
            this.spinAngle = (this.spinAngle - spin.getSpinRate() * (float) elapsed) % 360F;
        }

        state.skyRenderState.starBrightness = 1F;
        state.skyRenderState.shouldRenderDarkDisc = false;
        state.setRenderData(SKY_YAW, (float) Math.toRadians(this.spinAngle));
    }

    @Override
    public boolean renderSky(LevelRenderState state, SkyRenderState skyState, Matrix4fc view, GpuBufferSlice skyFog)
    {
        Float yaw = state.getRenderData(SKY_YAW);
        Minecraft minecraft = Minecraft.getInstance();
        var renderer = minecraft.levelRenderer.skyRenderer();
        if (yaw == null || renderer == null)
        {
            return false;
        }

        // Apply world-space yaw before the vanilla sky renderer applies its celestial angles.
        var modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix();
        try
        {
            modelView.rotateY(yaw);
            renderer.render(skyFog, skyState);
            CelestialTextureRenderer.draw(minecraft.gameRenderer.mainRenderTarget(), modelView, EARTH, 28F, -100F);
        }
        finally
        {
            modelView.popMatrix();
        }
        return true;
    }
}
