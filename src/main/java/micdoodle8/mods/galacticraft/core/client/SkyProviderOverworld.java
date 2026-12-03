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
import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.client.FramePassManager;
import net.minecraftforge.client.event.AddFramePassEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class SkyProviderOverworld implements FramePassManager.PassDefinition
{
    private static final Identifier PASS_ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "overworld_sky");
    private static final Identifier EARTH = Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/gui/celestialbodies/earth.png");
    private static final Vector3f SPACE_COLOR = new Vector3f(31F / 255F, 8F / 255F, 99F / 255F);
    private ClientLevel previousLevel;
    private ResourceHandle<RenderTarget> target;
    private boolean active;
    private float earthSize;
    private float earthBrightness;

    public static void register()
    {
        AddFramePassEvent.BUS.addListener(new java.util.function.Consumer<AddFramePassEvent>() {
            private boolean installed;

            @Override
            public void accept(AddFramePassEvent event)
            {
                if (!this.installed)
                {
                    event.addPass(PASS_ID, new SkyProviderOverworld());
                    this.installed = true;
                }
            }
        });
    }

    @Override
    public void extracts(LevelTargetBundle bundle, FramePass pass, LevelRenderState state)
    {
        this.target = null;
        this.earthSize = 0;
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level != this.previousLevel)
        {
            this.active = false;
            this.previousLevel = level;
        }
        if (level == null || !level.dimension().equals(Level.OVERWORLD) || minecraft.player == null)
        {
            return;
        }

        var vehicle = minecraft.player.getVehicle();
        double altitude = state.cameraRenderState.pos.y();
        this.active = isSpaceSkyActive(this.active, vehicle instanceof EntitySpaceshipBase,
            vehicle == null ? minecraft.player.getY() : vehicle.getY(), minecraft.player.getY());
        if (state.cameraRenderState.fogType == FogType.LAVA || state.cameraRenderState.fogType == FogType.POWDER_SNOW
            || state.cameraRenderState.fogType == FogType.WATER || state.cameraRenderState.entityRenderState.doesMobEffectBlockSky)
        {
            return;
        }

        if (altitude > Constants.OVERWORLD_CLOUD_HEIGHT && (this.active || vehicle instanceof EntitySpaceshipBase))
        {
            state.cloudColor = 0;
        }
        if (!this.active || state.skyRenderState.skybox != DimensionType.Skybox.OVERWORLD)
        {
            return;
        }

        var sky = state.skyRenderState;
        float heightFactor = altitudeFactor(altitude);
        sky.starBrightness = Math.max(sky.starBrightness, Math.min(0.9F, heightFactor * 3F));
        sky.skyColor = new Vector3f(sky.skyColor).lerp(SPACE_COLOR,
            Mth.clamp((float) (altitude - Constants.OVERWORLD_SKYPROVIDER_STARTHEIGHT) / 300F, 0F, 1F));
        sky.rainBrightness = 1F;
        sky.shouldRenderDarkDisc = false;
        state.weatherRenderState.rainColumns.clear();
        state.weatherRenderState.snowColumns.clear();

        if (altitude - 64D > minecraft.options.getEffectiveRenderDistance() * 16D)
        {
            this.earthSize = Math.max(850F * (0.25F - heightFactor * 0.04F), 0.2F);
            this.earthBrightness = Mth.clamp(heightFactor * 4F - 0.2F, 0F, 0.5F);
            this.target = bundle.main = pass.readsAndWrites(bundle.main);
        }
    }

    static boolean isSpaceSkyActive(boolean active, boolean inRocket, double rocketAltitude, double playerAltitude)
    {
        double threshold = Constants.OVERWORLD_SKYPROVIDER_STARTHEIGHT;
        return inRocket && rocketAltitude > threshold || active && playerAltitude > threshold;
    }

    static float altitudeFactor(double altitude)
    {
        return (float) Math.sqrt(Math.max(altitude - Constants.OVERWORLD_SKYPROVIDER_STARTHEIGHT, 0D) / 1000D);
    }

    @Override
    public void executes(LevelRenderState state)
    {
        if (this.target != null)
        {
            Matrix4f view = new Matrix4f(state.cameraRenderState.viewRotationMatrix);
            float angularSize = this.earthSize * 100F / (float) state.cameraRenderState.pos.y();
            CelestialTextureRenderer.draw(this.target.get(), view, EARTH, angularSize, -100F, this.earthBrightness);
        }
    }
}
