/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.render.item;

import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class ItemModelTransforms
{
    private ItemModelTransforms()
    {
    }

    public static Matrix4f mirrorHandGrip(Matrix4f transform, ItemDisplayContext context)
    {
        if (context.leftHand())
        {
            // The item layer subtracts half a block before applying the grip transform.
            transform.scaleLocal(-1F, 1F, 1F).scale(-1F, 1F, 1F).translateLocal(1F, 0F, 0F);
        }
        return transform;
    }

    public static Matrix4f fitGui(Vector3fc[] extents, Matrix4fc rotation)
    {
        return fitGui(extents, rotation, 0.84F);
    }

    static Matrix4f fitGui(Vector3fc[] points, Matrix4fc rotation, float size)
    {
        Vector3f minimum = new Vector3f(Float.POSITIVE_INFINITY);
        Vector3f maximum = new Vector3f(Float.NEGATIVE_INFINITY);
        Vector3f point = new Vector3f();
        for (Vector3fc vertex : points)
        {
            rotation.transformPosition(vertex, point);
            minimum.min(point);
            maximum.max(point);
        }

        // The item layer subtracts half a block on each axis before applying this transform.
        float scale = size / Math.max(maximum.x - minimum.x, maximum.y - minimum.y);
        Vector3f offset = minimum.add(maximum).mul(-0.5F * scale).add(0.5F, 0.5F, 0.5F);
        return new Matrix4f().translation(offset).scale(scale).mul(rotation);
    }
}
