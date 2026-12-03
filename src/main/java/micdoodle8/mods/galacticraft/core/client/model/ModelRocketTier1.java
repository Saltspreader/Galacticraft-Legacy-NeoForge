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

public final class ModelRocketTier1 extends Model<EntityRenderState>
{
    public ModelRocketTier1()
    {
        super(createLayer().bakeRoot(), RenderTypes::entityCutout);
    }

    private static LayerDefinition createLayer()
    {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("insideRoof", CubeListBuilder.create().texOffs(0, 59).addBox(-9F, -45F, -9F, 18, 1, 18),
                PartPose.offsetAndRotation(0F, 23F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("rocketBase1", CubeListBuilder.create().texOffs(0, 0).addBox(-7F, -1F, -7F, 14, 1, 14),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("rocketBase2", CubeListBuilder.create().texOffs(0, 15).addBox(-6F, -2F, -6F, 12, 1, 12),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(248, 144).addBox(-1F, -76F, -1F, 2, 18, 2),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("wing4d", CubeListBuilder.create().texOffs(66, 0).addBox(11F, -14F, -1F, 2, 8, 2),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("wing4c", CubeListBuilder.create().texOffs(66, 0).addBox(13F, -12F, -1F, 2, 8, 2),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("wing4e", CubeListBuilder.create().texOffs(66, 0).addBox(9.1F, -15F, -1F, 2, 8, 2),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("wing4b", CubeListBuilder.create().texOffs(66, 0).addBox(15F, -9F, -1F, 2, 8, 2),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("wing4a", CubeListBuilder.create().texOffs(74, 0).addBox(17F, -14F, -1F, 1, 15, 2),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("wing1a", CubeListBuilder.create().texOffs(60, 0).addBox(-1F, -14F, -18F, 2, 15, 1),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("wing1b", CubeListBuilder.create().texOffs(66, 0).addBox(-1F, -9F, -17F, 2, 8, 2),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("wing1c", CubeListBuilder.create().texOffs(66, 0).addBox(-1F, -12F, -15F, 2, 8, 2),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("wing1e", CubeListBuilder.create().texOffs(66, 0).addBox(-1F, -15F, -11.1F, 2, 8, 2),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("wing1d", CubeListBuilder.create().texOffs(66, 0).addBox(-1F, -14F, -13F, 2, 8, 2),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("wing2e", CubeListBuilder.create().texOffs(66, 0).addBox(-11.1F, -15F, -1F, 2, 8, 2),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("wing2d", CubeListBuilder.create().texOffs(66, 0).addBox(-13F, -14F, -1F, 2, 8, 2),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("wing2c", CubeListBuilder.create().texOffs(66, 0).addBox(-15F, -12F, -1F, 2, 8, 2),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("wing2b", CubeListBuilder.create().texOffs(66, 0).addBox(-17F, -9F, -1F, 2, 8, 2),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("wing2a", CubeListBuilder.create().texOffs(74, 0).addBox(-18F, -14F, -1F, 1, 15, 2),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("wing3e", CubeListBuilder.create().texOffs(66, 0).addBox(-1F, -15F, 9.1F, 2, 8, 2),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("wing3d", CubeListBuilder.create().texOffs(66, 0).addBox(-1F, -14F, 11F, 2, 8, 2),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("wing3c", CubeListBuilder.create().texOffs(66, 0).addBox(-1F, -12F, 13F, 2, 8, 2),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("wing3b", CubeListBuilder.create().texOffs(66, 0).addBox(-1F, -9F, 15F, 2, 8, 2),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("wing3a", CubeListBuilder.create().texOffs(60, 0).addBox(-1F, -14F, 17F, 2, 15, 1),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("top1", CubeListBuilder.create().texOffs(192, 60).addBox(-8F, -48F, -8F, 16, 2, 16),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("top2", CubeListBuilder.create().texOffs(200, 78).addBox(-7F, -50F, -7F, 14, 2, 14),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("top3", CubeListBuilder.create().texOffs(208, 94).addBox(-6F, -52F, -6F, 12, 2, 12),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("top4", CubeListBuilder.create().texOffs(216, 108).addBox(-5F, -54F, -5F, 10, 2, 10),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("top5", CubeListBuilder.create().texOffs(224, 120).addBox(-4F, -56F, -4F, 8, 2, 8),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("top6", CubeListBuilder.create().texOffs(232, 130).addBox(-3F, -58F, -3F, 6, 2, 6),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("top7", CubeListBuilder.create().texOffs(240, 138).addBox(-2F, -60F, -2F, 4, 2, 4),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("insideBottom", CubeListBuilder.create().texOffs(85, 18).addBox(-3.9F, -22F, -8.9F, 8, 17, 1),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("insideLeft", CubeListBuilder.create().texOffs(103, 0).addBox(3.9F, -46F, -8.9F, 5, 41, 1),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("insidetop", CubeListBuilder.create().texOffs(85, 0).addBox(-3.9F, -46F, -8.9F, 8, 17, 1),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("rocketBase3", CubeListBuilder.create().texOffs(0, 28).addBox(-5F, -4F, -5F, 10, 2, 10),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("insideRight", CubeListBuilder.create().texOffs(103, 42).addBox(-8.9F, -46F, -8.9F, 5, 41, 1),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("insideSideLeft", CubeListBuilder.create().texOffs(119, 57).addBox(8.1F, -46F, -7.9F, 1, 41, 17),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("insideSideRight", CubeListBuilder.create().texOffs(120, 0).addBox(-8.9F, -46F, -7.9F, 1, 41, 16),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("insideSideBack", CubeListBuilder.create().texOffs(120, 114).addBox(-8.9F, -46F, 8.1F, 17, 41, 1),
                PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("insideFloor", CubeListBuilder.create().texOffs(0, 40).addBox(-9F, -4F, -9F, 18, 1, 18),
                PartPose.offsetAndRotation(0F, 23F, 0F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
