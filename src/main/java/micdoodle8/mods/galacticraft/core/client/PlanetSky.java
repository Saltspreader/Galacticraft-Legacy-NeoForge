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
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.dimension.GCDimensions;
import micdoodle8.mods.galacticraft.planets.GCPlanetDimensions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.client.FramePassManager;
import net.minecraftforge.client.event.AddFramePassEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class PlanetSky implements FramePassManager.PassDefinition
{
    private static final Identifier PASS_ID = texture("planet_sky");
    private static final Identifier EARTH = texture("textures/gui/celestialbodies/earth.png");
    private static final Identifier MARS_SUN = texture("textures/gui/planets/atmosphericsun.png");
    private static final Identifier ASTEROID_SUN = texture("textures/gui/planets/orbitalsun.png");
    private static final Vector3f VENUS_DAY = new Vector3f(1F, 207F / 255F, 81F / 255F);
    private static final Vector3f VENUS_NIGHT = new Vector3f(118F / 255F, 89F / 255F, 21F / 255F);

    private ResourceHandle<RenderTarget> target;
    private Profile profile;
    private float sunAngle;
    private float earthAngle;

    private static Identifier texture(String path)
    {
        return Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, path);
    }

    public static void register()
    {
        AddFramePassEvent.BUS.addListener(new java.util.function.Consumer<AddFramePassEvent>() {
            private boolean installed;

            @Override
            public void accept(AddFramePassEvent event)
            {
                if (!this.installed)
                {
                    event.addPass(PASS_ID, new PlanetSky());
                    this.installed = true;
                }
            }
        });
    }

    @Override
    public void extracts(LevelTargetBundle bundle, FramePass pass, LevelRenderState state)
    {
        this.target = null;
        var level = Minecraft.getInstance().level;
        if (level == null || state.cameraRenderState.fogType == FogType.LAVA
            || state.cameraRenderState.fogType == FogType.POWDER_SNOW
            || state.cameraRenderState.entityRenderState.doesMobEffectBlockSky)
        {
            return;
        }

        this.profile = Profile.forDimension(level.dimension());
        if (this.profile == null)
        {
            return;
        }

        if (this.profile == Profile.MOON && !ClientProxyCore.overworldTextureRequestSent)
        {
            GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(PacketSimple.EnumSimplePacket.S_REQUEST_OVERWORLD_IMAGE,
                GCCoreUtil.getDimensionID(level), new Object[0]));
            ClientProxyCore.overworldTextureRequestSent = true;
        }

        var sky = state.skyRenderState;
        this.sunAngle = this.profile == Profile.ASTEROIDS ? Mth.HALF_PI : sky.sunAngle;
        this.earthAngle = this.profile == Profile.MOON
            ? (float) (level.getRespawnData().pos().getZ() - state.cameraRenderState.pos.z()) * 0.01F : 0F;
        sky.starBrightness = this.profile == Profile.ASTEROIDS ? 0.7F : starBrightness(this.sunAngle, this.profile != Profile.MOON);
        sky.starAngle = this.profile == Profile.VENUS ? -this.sunAngle : this.sunAngle;
        sky.rainBrightness = 0F;
        sky.shouldRenderDarkDisc = this.profile != Profile.ASTEROIDS && state.cameraRenderState.pos.y() < 44D;
        state.cloudColor = 0;
        if (this.profile == Profile.MARS)
        {
            float daylight = 1F - sky.starBrightness;
            sky.skyColor = new Vector3f(154F / 255F, 114F / 255F, 66F / 255F).mul(daylight);
        }
        else if (this.profile == Profile.VENUS)
        {
            sky.skyColor = new Vector3f(VENUS_DAY).lerp(VENUS_NIGHT, sky.starBrightness);
        }
        else if (this.profile == Profile.ASTEROIDS)
        {
            sky.skyColor = new Vector3f();
        }
        if (this.profile == Profile.VENUS)
        {
            return;
        }
        this.target = bundle.main = pass.readsAndWrites(bundle.main);
    }

    static float starBrightness(float sunAngle, boolean mars)
    {
        float darkness = Mth.clamp(1F - (Mth.cos(sunAngle) * 2F + 0.25F), 0F, 1F);
        return mars ? darkness * darkness * 0.75F : darkness * darkness * 0.5F + 0.3F;
    }

    @Override
    public void executes(LevelRenderState state)
    {
        if (this.target == null)
        {
            return;
        }

        var output = this.target.get();
        var view = state.cameraRenderState.viewRotationMatrix;
        Matrix4f sun = new Matrix4f(view).rotateY(-Mth.HALF_PI).rotateX(this.sunAngle);
        CelestialTextureRenderer.drawSun(output, sun, this.profile.sun, this.profile.sunSize,
            this.profile == Profile.ASTEROIDS ? 90F : 100F);

        Matrix4f earth = new Matrix4f(view);
        if (this.profile == Profile.MARS)
        {
            earth.rotateY(-Mth.HALF_PI).rotateX(this.sunAngle);
        }
        if (this.profile != Profile.MOON)
        {
            earth.rotateZ((float) Math.toRadians(40));
        }
        earth.rotateX((float) Math.toRadians(200F + this.earthAngle));
        Identifier texture = this.profile == Profile.MOON && ClientProxyCore.overworldTexturesValid ? ClientProxyCore.OVERWORLD_MAP : EARTH;
        CelestialTextureRenderer.draw(output, earth, texture, this.profile == Profile.MOON ? 10F : 0.5F, -100F);
    }

    enum Profile
    {
        MOON(GCDimensions.MOON, ASTEROID_SUN, 20F),
        MARS(GCPlanetDimensions.MARS, MARS_SUN, 14F),
        VENUS(GCPlanetDimensions.VENUS, null, 0F),
        ASTEROIDS(GCPlanetDimensions.ASTEROIDS, ASTEROID_SUN, 17.5F / 1.375F / 1.2F);

        private final ResourceKey<Level> dimension;
        private final Identifier sun;
        private final float sunSize;

        Profile(ResourceKey<Level> dimension, Identifier sun, float sunSize)
        {
            this.dimension = dimension;
            this.sun = sun;
            this.sunSize = sunSize;
        }

        static Profile forDimension(ResourceKey<Level> dimension)
        {
            for (Profile profile : values())
            {
                if (profile.dimension.equals(dimension))
                {
                    return profile;
                }
            }
            return null;
        }
    }
}
