/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client;

import net.minecraft.client.Minecraft;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;


import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.client.gui.overlay.OverlaySensorGlasses;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.wrappers.Footprint;


public class FootprintRenderer
{

    private static final Map<Long, List<Footprint>> footprints = new ConcurrentHashMap<>();
    private static final Identifier footprintTexture = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/misc/footprint.png");

    public static void submit(SubmitNodeCollector collector, Vec3 camera)
    {
        var level = Minecraft.getInstance().level;
        if (level == null)
        {
            return;
        }

        int dimension = GCCoreUtil.getDimensionID(level);
        double distance = Minecraft.getInstance().options.getEffectiveRenderDistance() * 16D;
        int maxDistanceSquared = (int) (distance * distance);
        boolean fullBright = OverlaySensorGlasses.overrideMobTexture();
        List<Decal> visible = new ArrayList<>();
        for (List<Footprint> chunk : footprints.values())
        {
            for (Footprint footprint : chunk)
            {
                if (footprint.dimension != dimension || footprint.age >= Footprint.MAX_AGE)
                {
                    continue;
                }
                double dx = footprint.position.x - camera.x;
                double dy = footprint.position.y - camera.y;
                double dz = footprint.position.z - camera.z;
                if (dx * dx + dy * dy + dz * dz <= maxDistanceSquared)
                {
                    int tone = Math.clamp(Math.round(255F * (1F - footprint.age / (float) Footprint.MAX_AGE)), 0, 255);
                    int color = tone * 0x01010101;
                    int light = fullBright ? LightCoordsUtil.FULL_BRIGHT : footprint.lightmapVal;
                    visible.add(new Decal((float) dx, (float) dy + 0.001F, (float) dz, footprint.rotation, color, light));
                }
            }
        }
        if (visible.isEmpty())
        {
            return;
        }

        collector.submitCustomGeometry(new PoseStack(), RenderTypes.entityTranslucent(footprintTexture), (pose, out) ->
        {
            for (Decal decal : visible)
            {
                vertex(pose, out, decal, 45, 1, 1);
                vertex(pose, out, decal, 135, 1, 0);
                vertex(pose, out, decal, 225, 0, 0);
                vertex(pose, out, decal, 315, 0, 1);
            }
        });
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, Decal decal, int angle, float u, float v)
    {
        double radians = Math.toRadians(angle - decal.rotation());
        float x = decal.x() + (float) Math.sin(radians) * 0.5F;
        float z = decal.z() + (float) Math.cos(radians) * 0.5F;
        out.addVertex(pose, x, decal.y(), z).setColor(decal.color()).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(decal.light()).setNormal(pose, 0F, 1F, 0F);
    }

    private record Decal(float x, float y, float z, float rotation, int color, int light)
    {
    }

    public static void addFootprint(long chunkKey, Footprint footprint)
    {
        footprints.compute(chunkKey, (key, existing) ->
        {
            List<Footprint> updated = existing == null ? new ArrayList<>() : new ArrayList<>(existing);
            updated.add(new Footprint(footprint.dimension, footprint.position, footprint.rotation, footprint.owner, footprint.lightmapVal));
            return List.copyOf(updated);
        });
    }

    public static void addFootprint(long chunkKey, int dimension, Vector3 position, float rotation, String owner, int lightmapVal)
    {
        addFootprint(chunkKey, new Footprint(dimension, position, rotation, owner, lightmapVal));
    }

    public static void setFootprints(long chunkKey, List<Footprint> prints)
    {
        var player = Minecraft.getInstance().player;
        String localOwner = player == null ? null : PlayerUtil.getName(player);
        footprints.compute(chunkKey, (key, existing) ->
        {
            List<Footprint> updated = new ArrayList<>();
            if (localOwner != null && existing != null)
            {
                existing.stream().filter(print -> localOwner.equals(print.owner)).forEach(updated::add);
            }
            updated.addAll(prints);
            return updated.isEmpty() ? null : List.copyOf(updated);
        });
    }

    public static void removeAt(long chunkKey, int dimension, int x, int z)
    {
        footprints.computeIfPresent(chunkKey, (key, existing) ->
        {
            List<Footprint> updated = existing.stream().filter(print -> !(print.dimension == dimension
                && print.position.x > x && print.position.x < x + 1
                && print.position.z > z && print.position.z < z + 1)).toList();
            return updated.isEmpty() ? null : updated;
        });
    }

    public static void age(Level level)
    {
        int dimension = GCCoreUtil.getDimensionID(level);
        for (Long key : footprints.keySet())
        {
            footprints.computeIfPresent(key, (chunk, existing) ->
            {
                List<Footprint> updated = new ArrayList<>(existing.size());
                for (Footprint print : existing)
                {
                    int age = print.age + 20;
                    if (age < Footprint.MAX_AGE)
                    {
                        int light = print.dimension == dimension
                            ? BlockUtil.packedLight(level, BlockPos.containing(print.position.x, print.position.y, print.position.z))
                            : print.lightmapVal;
                        updated.add(new Footprint(print.dimension, print.position, print.rotation, (short) age, print.owner, light));
                    }
                }
                return updated.isEmpty() ? null : List.copyOf(updated);
            });
        }
    }

    public static void clear()
    {
        footprints.clear();
    }
}
