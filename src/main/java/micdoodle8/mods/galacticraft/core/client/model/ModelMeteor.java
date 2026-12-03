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

public final class ModelMeteor extends Model<EntityRenderState>
{
    public ModelMeteor()
    {
        super(createLayer().bakeRoot(), RenderTypes::entityCutout);
    }

    private static LayerDefinition createLayer()
    {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("piece0", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, -7F, -13F, 2, 4, 4),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("piece1", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-10F, -10F, -10F, 20, 20, 20),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("piece2", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-5F, -8F, -12F, 5, 9, 1),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("piece3", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, -6F, 11F, 4, 13, 1),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("piece4", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-9F, 10F, -9F, 18, 1, 18),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("piece5", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(11F, 3F, -8F, 1, 5, 5),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("piece6", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-7F, -8F, 10F, 7, 12, 2),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("piece7", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-9F, -9F, 10F, 18, 18, 1),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("piece8", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-11F, -9F, -9F, 1, 18, 18),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("piece9", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(10F, -9F, -9F, 1, 18, 18),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("piece10", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-9F, -9F, -11F, 18, 18, 1),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("piece11", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-9F, -9F, -11F, 18, 18, 1),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("piece12", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-9F, -11F, -9F, 18, 1, 18),
                PartPose.offset(0F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
