/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.dimension.SpinManager;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.FogType;
import org.joml.Matrix4f;

public final class SkyProviderOrbit
{
    private static final Identifier EARTH = Identifier.fromNamespaceAndPath(
        Constants.MOD_ID_CORE, "textures/gui/celestialbodies/earth.png");
    private boolean renderCelestialTexture;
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
        NeoForge.EVENT_BUS.addListener(ExtractLevelRenderStateEvent.class,
                event -> sky.extract(event.getRenderState()));
        NeoForge.EVENT_BUS.addListener(RenderLevelStageEvent.AfterSky.class,
                event -> sky.render(event.getLevelRenderState(), Minecraft.getInstance().gameRenderer.mainRenderTarget()));
    }

    private void extract(LevelRenderState state)
    {
        this.renderCelestialTexture = false;
        ClientLevel level = Minecraft.getInstance().level;
        SpinManager spin = SpinManager.get(level);
        if (level != this.previousLevel)
        {
            this.previousLevel = level;
            this.spinAngle = 0;
            this.previousTime = state.gameTime + (double) state.worldPartialTicks;
        }
        if (spin == null)
        {
            return;
        }

        double time = state.gameTime + (double) state.worldPartialTicks;
        double elapsed = time - this.previousTime;
        this.previousTime = time;
        if (elapsed > 0 && elapsed < 20)
        {
            this.spinAngle = (this.spinAngle - spin.getSpinRate() * (float) elapsed) % 360F;
        }

        if (state.cameraRenderState.fogType == FogType.LAVA || state.cameraRenderState.fogType == FogType.POWDER_SNOW
            || state.cameraRenderState.entityRenderState.doesMobEffectBlockSky)
        {
            return;
        }

        state.skyRenderState.starBrightness = 1F;
        state.skyRenderState.starAngle += (float) Math.toRadians(this.spinAngle);
        state.skyRenderState.shouldRenderDarkDisc = false;
        this.renderCelestialTexture = true;
    }

    private void render(LevelRenderState state, RenderTarget target)
    {
        if (!this.renderCelestialTexture)
        {
            return;
        }

        Matrix4f transform = new Matrix4f(state.cameraRenderState.viewRotationMatrix)
            .rotateY((float) Math.toRadians(this.spinAngle));
        CelestialTextureRenderer.draw(target, transform, EARTH, 28F, -100F);
    }
}
