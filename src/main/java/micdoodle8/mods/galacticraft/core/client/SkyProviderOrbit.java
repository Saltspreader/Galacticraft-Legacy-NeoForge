/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client;

import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.ResourceHandle;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.dimension.SpinManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.client.FramePassManager;
import net.minecraftforge.client.event.AddFramePassEvent;
import org.joml.Matrix4f;

public final class SkyProviderOrbit implements FramePassManager.PassDefinition
{
    private static final Identifier PASS_ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "orbit_sky");
    private static final Identifier EARTH = Identifier.fromNamespaceAndPath(
        Constants.MOD_ID_CORE, "textures/gui/celestialbodies/earth.png");
    private ResourceHandle<RenderTarget> target;
    private ClientLevel previousLevel;
    private double previousTime;
    private float spinAngle;

    private SkyProviderOrbit()
    {
    }

    public static void register()
    {
        CelestialTextureRenderer.register();
        AddFramePassEvent.BUS.addListener(new java.util.function.Consumer<AddFramePassEvent>() {
            private boolean installed;

            @Override
            public void accept(AddFramePassEvent event)
            {
                if (!this.installed)
                {
                    event.addPass(PASS_ID, new SkyProviderOrbit());
                    this.installed = true;
                }
            }
        });
    }

    @Override
    public void extracts(LevelTargetBundle bundle, FramePass pass, LevelRenderState state)
    {
        this.target = null;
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
        this.target = bundle.main = pass.readsAndWrites(bundle.main);
    }

    @Override
    public void executes(LevelRenderState state)
    {
        if (this.target == null)
        {
            return;
        }

        Matrix4f transform = new Matrix4f(state.cameraRenderState.viewRotationMatrix)
            .rotateY((float) Math.toRadians(this.spinAngle));
        CelestialTextureRenderer.draw(this.target.get(), transform, EARTH, 28F, -100F);
    }
}
