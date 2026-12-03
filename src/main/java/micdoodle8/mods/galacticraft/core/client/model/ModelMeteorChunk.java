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

public final class ModelMeteorChunk extends Model<EntityRenderState>
{
    public ModelMeteorChunk()
    {
        super(createLayer().bakeRoot(), RenderTypes::entityCutout);
    }

    private static LayerDefinition createLayer()
    {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("piece0", CubeListBuilder.create().texOffs(0, 0).addBox(0F, 0F, 0F, 1, 8, 6),
                PartPose.offset(4F, 0.0F, -5F));
        root.addOrReplaceChild("piece1", CubeListBuilder.create().texOffs(0, 0).addBox(0F, 0F, 0F, 5, 8, 1),
                PartPose.offset(-3F, 1.0F, -7F));
        root.addOrReplaceChild("piece2", CubeListBuilder.create().texOffs(0, 0).addBox(0F, 0F, 0F, 1, 8, 6),
                PartPose.offset(-6F, -1.0F, -5F));
        root.addOrReplaceChild("piece3", CubeListBuilder.create().texOffs(0, 0).addBox(0F, 0F, 0F, 6, 1, 5),
                PartPose.offset(-3F, -3.0F, -4F));
        root.addOrReplaceChild("piece4", CubeListBuilder.create().texOffs(0, 0).addBox(0F, 0F, 0F, 5, 8, 1),
                PartPose.offset(-3F, 0.0F, 3F));
        root.addOrReplaceChild("piece5", CubeListBuilder.create().texOffs(0, 0).addBox(0F, 0F, 0F, 9, 12, 9),
                PartPose.offset(-5F, -2.0F, -6F));
        return LayerDefinition.create(mesh, 16, 16);
    }
}
