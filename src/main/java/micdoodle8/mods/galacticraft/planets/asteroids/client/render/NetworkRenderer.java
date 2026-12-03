/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityBeamOutput;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.Direction;
import org.joml.Quaternionf;

public final class NetworkRenderer
{
    private NetworkRenderer()
    {
    }

    public static Beam extractBeam(TileEntityBeamOutput tile, float partialTick)
    {
        var target = tile.getTarget();
        if (target == null)
        {
            return null;
        }

        var start = tile.getOutputPoint(true);
        var end = target.getInputPoint();
        var color = tile.getColor();
        var pos = tile.getBlockPos();
        return new Beam((float) (start.x - pos.getX()), (float) (start.y - pos.getY()), (float) (start.z - pos.getZ()),
            (float) (end.x - start.x), (float) (end.y - start.y), (float) (end.z - start.z),
            color.floatX(), color.floatY(), color.floatZ(), ((tile.ticks % 36) + partialTick) * 10F);
    }

    public static void submitBeam(Beam beam, PoseStack pose, SubmitNodeCollector collector)
    {
        if (beam == null)
        {
            return;
        }

        float length = (float) Math.sqrt(beam.dx * beam.dx + beam.dy * beam.dy + beam.dz * beam.dz);
        if (length < 0.0001F)
        {
            return;
        }

        pose.pushPose();
        try
        {
            pose.translate(beam.x, beam.y, beam.z);
            pose.rotate(new Quaternionf().rotationTo(0F, 0F, 1F, beam.dx / length, beam.dy / length, beam.dz / length));
            pose.rotateDegrees(Axis.ZP, beam.spin);
            collector.submitCustomGeometry(pose, RenderTypes.lines(), (transform, out) ->
            {
                for (Direction side : Direction.values())
                {
                    float x = side.getStepX() / 40F;
                    float y = side.getStepY() / 40F;
                    float z = side.getStepZ() / 40F;
                    out.addVertex(transform, x, y, z).setColor(beam.red, beam.green, beam.blue, 1F)
                        .setNormal(transform, 0F, 0F, 1F).setLineWidth(1F);
                    out.addVertex(transform, x, y, z + length).setColor(beam.red, beam.green, beam.blue, 1F)
                        .setNormal(transform, 0F, 0F, 1F).setLineWidth(1F);
                }
            });
        }
        finally
        {
            pose.popPose();
        }
    }

    public record Beam(float x, float y, float z, float dx, float dy, float dz,
        float red, float green, float blue, float spin)
    {
    }
}
