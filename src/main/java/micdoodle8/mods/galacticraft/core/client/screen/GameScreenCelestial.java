/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.screen;

import com.mojang.blaze3d.vertex.PoseStack;
import micdoodle8.mods.galacticraft.api.client.IGameScreen;
import micdoodle8.mods.galacticraft.api.client.IScreenManager;
import micdoodle8.mods.galacticraft.api.event.client.CelestialBodyRenderEvent;
import micdoodle8.mods.galacticraft.api.galaxies.CelestialBody;
import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.galaxies.Moon;
import micdoodle8.mods.galacticraft.api.galaxies.Planet;
import micdoodle8.mods.galacticraft.api.galaxies.Satellite;
import micdoodle8.mods.galacticraft.api.galaxies.SolarSystem;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

public final class GameScreenCelestial implements IGameScreen
{
    private float frame;

    @Override
    public void setFrameSize(float frameSize)
    {
        this.frame = frameSize;
    }

    @Override
    public void submit(int type, float ticks, float width, float height, IScreenManager screen, PoseStack pose, SubmitNodeCollector collector)
    {
        Bounds bounds = new Bounds(this.frame, width, height);
        GameScreenBasic.quad(pose, collector, GameScreenBasic.BLANK, 0xFF000000,
            this.frame, this.frame, width - this.frame, height - this.frame, 0.005F, 0, 0, 1, 1);
        CelestialBody earth = GalacticraftCore.planetOverworld;
        if (type == 2)
        {
            var level = screen.getLevel();
            CelestialBody local = level == null ? null : GalaxyRegistry.getCelestialBodyFromDimensionID(GCCoreUtil.getDimensionID(level));
            SolarSystem solar = switch (local)
            {
                case Planet planet -> planet.getParentSolarSystem();
                case Moon moon -> moon.getParentPlanet().getParentSolarSystem();
                case Satellite satellite -> satellite.getParentPlanet().getParentSolarSystem();
                case null, default -> GalacticraftCore.solarSystemSol;
            };
            if (solar == null)
            {
                return;
            }
            icon(solar.getMainStar(), bounds, pose, collector, 0, 0, 6F * bounds.scale() / 70F);
            for (Planet planet : GalaxyRegistry.getRegisteredPlanets().values())
            {
                if (planet.getParentSolarSystem() == solar)
                {
                    orbit(planet, bounds, pose, collector, ticks,
                        planet.getRelativeDistanceFromCenter().unScaledDistance < 1.5F ? 2F : 2.8F);
                }
            }
        }
        else if (type == 3)
        {
            icon(earth, bounds, pose, collector, 0, 0, 11F * bounds.scale() / 70F);
            for (Moon moon : GalaxyRegistry.getRegisteredMoons().values())
            {
                if (moon.getParentPlanet() == earth)
                {
                    orbit(moon, bounds, pose, collector, ticks, 4F);
                }
            }
            for (Satellite satellite : GalaxyRegistry.getRegisteredSatellites().values())
            {
                if (satellite.getParentPlanet() == earth)
                {
                    orbit(satellite, bounds, pose, collector, ticks, 3F);
                }
            }
        }
        else if (type == 4)
        {
            // Keep the rotating preview channel while using baked body icons.
            var planets = GalaxyRegistry.getRegisteredPlanets().values().stream()
                .filter(planet -> planet.getBodyIcon() != null).limit(5).toList();
            if (!planets.isEmpty())
            {
                int index = Math.floorMod((int) (ticks / 600F), planets.size());
                icon(planets.get(index), bounds, pose, collector, 0, 0, Math.min(width, height) - 2F * this.frame);
            }
        }
    }

    private static void orbit(CelestialBody body, Bounds bounds, PoseStack pose, SubmitNodeCollector collector, float ticks, float size)
    {
        if (body.getBodyIcon() == null)
        {
            return;
        }
        float distance = body.getRelativeDistanceFromCenter().unScaledDistance;
        if (distance >= 1.375F)
        {
            distance = distance >= 1.5F ? distance * 1.15F : distance + 0.075F;
        }
        float relative = distance * (body instanceof Planet ? 25F : 3.5F) / 140F;
        float radius = relative * bounds.scale();
        float timeScale = body instanceof Planet ? 200F : 2F;
        float angle = ticks / Math.max(0.001F, timeScale * body.getRelativeOrbitTime()) + body.getPhaseShift();
        var ring = new CelestialBodyRenderEvent.CelestialRingRenderEvent.Pre(body, new Vector3f());
        if (!CelestialBodyRenderEvent.CelestialRingRenderEvent.Pre.BUS.post(ring) && radius > 0F)
        {
            float grey = 0.1F + 0.65F * Math.max(0, 0.5F - relative);
            int color = ARGB.colorFromFloat(1, grey, grey, grey);
            collector.submitCustomGeometry(pose, GameScreenBasic.BLANK, (transform, out) -> {
                for (int segment = 0; segment < 90; segment++)
                {
                    float a = segment * Mth.TWO_PI / 90F;
                    float b = (segment + 1) * Mth.TWO_PI / 90F;
                    float x1 = bounds.x() + Mth.cos(a) * radius;
                    float y1 = bounds.y() + Mth.sin(a) * radius;
                    float x2 = bounds.x() + Mth.cos(b) * radius;
                    float y2 = bounds.y() + Mth.sin(b) * radius;
                    if (!bounds.contains(x1, y1) || !bounds.contains(x2, y2))
                    {
                        continue;
                    }

                    float edgeX = Mth.cos(b) * 0.003F;
                    float edgeY = Mth.sin(b) * 0.003F;
                    GameScreenBasic.vertex(transform, out, color, x1, y1, 0.002F, 0, 0);
                    GameScreenBasic.vertex(transform, out, color, x2, y2, 0.002F, 0, 0);
                    GameScreenBasic.vertex(transform, out, color, x2 + edgeX, y2 + edgeY, 0.002F, 0, 0);
                    GameScreenBasic.vertex(transform, out, color, x1 + edgeX, y1 + edgeY, 0.002F, 0, 0);
                }
            });
        }
        CelestialBodyRenderEvent.CelestialRingRenderEvent.Post.BUS.post(new CelestialBodyRenderEvent.CelestialRingRenderEvent.Post(body));
        icon(body, bounds, pose, collector, Mth.sin(angle) * radius, Mth.cos(angle) * radius, size * bounds.scale() / 70F);
    }

    private static void icon(CelestialBody body, Bounds bounds, PoseStack pose, SubmitNodeCollector collector, float x, float y, float size)
    {
        if (body == null || body.getBodyIcon() == null || size <= 0)
        {
            return;
        }
        x += bounds.x();
        y += bounds.y();
        if (!bounds.contains(x, y))
        {
            return;
        }
        var pre = new CelestialBodyRenderEvent.Pre(body, body.getBodyIcon(), 12);
        if (!CelestialBodyRenderEvent.Pre.BUS.post(pre) && pre.celestialBodyTexture != null)
        {
            float x0 = x - size / 2F;
            float y0 = y - size / 2F;
            float left = Math.max(bounds.edge(), x0);
            float top = Math.max(bounds.edge(), y0);
            float right = Math.min(bounds.width() - bounds.edge(), x0 + size);
            float bottom = Math.min(bounds.height() - bounds.edge(), y0 + size);
            GameScreenBasic.quad(pose, collector, RenderTypes.entityCutout(pre.celestialBodyTexture), -1,
                left, top, right, bottom, 0F, (left - x0) / size, (top - y0) / size, (right - x0) / size, (bottom - y0) / size);
        }
        CelestialBodyRenderEvent.Post.BUS.post(new CelestialBodyRenderEvent.Post(body));
    }

    private record Bounds(float edge, float width, float height)
    {
        float x() { return this.width / 2F; }
        float y() { return this.height / 2F; }
        float scale() { return Math.max(this.width, this.height) - 2F * this.edge; }
        boolean contains(float x, float y)
        {
            return x >= this.edge && y >= this.edge && x <= this.width - this.edge && y <= this.height - this.edge;
        }
    }
}
