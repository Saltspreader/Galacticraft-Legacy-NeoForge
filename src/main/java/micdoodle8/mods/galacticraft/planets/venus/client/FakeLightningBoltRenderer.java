/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.client;

import java.util.Random;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public final class FakeLightningBoltRenderer
{
    private FakeLightningBoltRenderer()
    {
    }

    public static void submit(SubmitNodeCollector collector, long seed, double x, double y, double z)
    {
        PoseStack pose = new PoseStack();
        pose.translate(x + 0.5D, y, z + 0.5D);
        collector.submitCustomGeometry(pose, RenderTypes.lightning(), (transform, out) -> emit(transform, out, seed));
    }

    private static void emit(PoseStack.Pose transform, VertexConsumer out, long seed)
    {
        float[] pathX = new float[8];
        float[] pathZ = new float[8];
        float endX = 0F;
        float endZ = 0F;
        Random path = new Random(seed);
        for (int segment = 7; segment >= 0; segment--)
        {
            pathX[segment] = endX;
            pathZ[segment] = endZ;
            endX += path.nextInt(11) - 5;
            endZ += path.nextInt(11) - 5;
        }

        for (int layer = 0; layer < 4; layer++)
        {
            Random branchPath = new Random(seed);
            for (int branch = 0; branch < 3; branch++)
            {
                int top = 7 - branch;
                int bottom = branch == 0 ? 0 : top - 2;
                float x = pathX[top] - endX;
                float z = pathZ[top] - endZ;
                int spread = branch == 0 ? 5 : 15;
                for (int segment = top; segment >= bottom; segment--)
                {
                    float previousX = x;
                    float previousZ = z;
                    x += branchPath.nextInt(2 * spread + 1) - spread;
                    z += branchPath.nextInt(2 * spread + 1) - spread;
                    float radius = 0.1F + layer * 0.2F;
                    float topRadius = branch == 0 ? radius * (1F + segment * 0.1F) : radius;
                    float bottomRadius = branch == 0 ? radius * (1F + (segment - 1) * 0.1F) : radius;
                    for (int side = 0; side < 4; side++)
                    {
                        int next = (side + 1) % 4;
                        corner(transform, out, x, segment * 16F, z, bottomRadius, side);
                        corner(transform, out, previousX, (segment + 1) * 16F, previousZ, topRadius, side);
                        corner(transform, out, previousX, (segment + 1) * 16F, previousZ, topRadius, next);
                        corner(transform, out, x, segment * 16F, z, bottomRadius, next);
                    }
                }
            }
        }
    }

    private static void corner(PoseStack.Pose transform, VertexConsumer out, float x, float y, float z, float radius, int index)
    {
        float dx = index == 1 || index == 2 ? radius : -radius;
        float dz = index == 2 || index == 3 ? radius : -radius;
        out.addVertex(transform, x + dx, y, z + dz).setColor(0.45F, 0.45F, 0.5F, 0.3F);
    }
}
