/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.model;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public final class ModelFlag extends Model<EntityRenderState>
{
    public ModelFlag()
    {
        super(createLayer().bakeRoot(), RenderTypes::entityCutout);
    }

    private static LayerDefinition createLayer()
    {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("base", CubeListBuilder.create().texOffs(4, 0)
            .addBox(-1.5F, 0, -1.5F, 3, 1, 3), PartPose.offset(0, 23, 0));
        root.addOrReplaceChild("pole", CubeListBuilder.create().texOffs(0, 0)
            .addBox(-0.5F, -40, -0.5F, 1, 40, 1), PartPose.offset(0, 23, 0));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
