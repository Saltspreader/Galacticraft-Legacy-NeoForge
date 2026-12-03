/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.monster.enderman.EndermanModel;
import net.minecraft.client.renderer.entity.state.EndermanRenderState;

public final class ModelEvolvedEnderman extends EndermanModel<EndermanRenderState>
{
    public ModelEvolvedEnderman()
    {
        super(createLayer().bakeRoot());
    }

    public static LayerDefinition createLayer()
    {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        var head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4F, -8F, -4F, 8F, 8F, 8F), PartPose.offset(0F, -13F, 0F));
        head.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(0, 16)
                .addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, new CubeDeformation(-0.5F)), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(32, 16)
                .addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4), PartPose.offset(0.0F, -14F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(56, 0)
                .addBox(-1.0F, -2.0F, -1.0F, 2, 30, 2), PartPose.offset(-3.0F, -12F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(56, 0).mirror()
                .addBox(-1.0F, -2.0F, -1.0F, 2, 30, 2), PartPose.offset(5.0F, -12F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(56, 0)
                .addBox(-1.0F, 0.0F, -1.0F, 2, 30, 2), PartPose.offset(-2.0F, -5F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(56, 0).mirror()
                .addBox(-1.0F, 0.0F, -1.0F, 2, 30, 2), PartPose.offset(2.0F, -5F, 0.0F));
        head.addOrReplaceChild("oxygenMask", CubeListBuilder.create().texOffs(0, 44)
                .addBox(-5F, -9F, -5F, 10, 10, 10), PartPose.ZERO);
        root.addOrReplaceChild("tank1", CubeListBuilder.create().texOffs(52, 54)
                .addBox(0F, 0F, 0F, 3, 7, 3), PartPose.offset(0F, -11F, 2F));
        root.addOrReplaceChild("tank2", CubeListBuilder.create().texOffs(52, 54)
                .addBox(0F, 0F, 0F, 3, 7, 3), PartPose.offset(-3F, -11F, 2F));
        root.addOrReplaceChild("tube1", CubeListBuilder.create().texOffs(44, 62)
                .addBox(0F, 0F, 0F, 1, 1, 1), PartPose.offset(-2F, -10.5F, 5F));
        root.addOrReplaceChild("tube2", CubeListBuilder.create().texOffs(44, 62)
                .addBox(0F, 0F, 0F, 1, 1, 1), PartPose.offset(-2F, -11F, 6F));
        root.addOrReplaceChild("tube3", CubeListBuilder.create().texOffs(44, 62)
                .addBox(0F, 0F, 0F, 1, 1, 1), PartPose.offset(-2F, -12F, 7F));
        root.addOrReplaceChild("tube4", CubeListBuilder.create().texOffs(44, 62)
                .addBox(0F, 0F, 0F, 1, 1, 1), PartPose.offset(-2F, -13F, 7F));
        root.addOrReplaceChild("tube5", CubeListBuilder.create().texOffs(44, 62)
                .addBox(0F, 0F, 0F, 1, 1, 1), PartPose.offset(-2F, -14F, 7F));
        root.addOrReplaceChild("tube6", CubeListBuilder.create().texOffs(44, 62)
                .addBox(0F, 0F, 0F, 1, 1, 1), PartPose.offset(-2F, -15F, 6F));
        root.addOrReplaceChild("tube7", CubeListBuilder.create().texOffs(44, 62)
                .addBox(0F, 0F, 0F, 1, 1, 1), PartPose.offset(-2F, -16F, 5F));
        root.addOrReplaceChild("tube8", CubeListBuilder.create().texOffs(44, 62)
                .addBox(0F, 0F, 0F, 1, 1, 1), PartPose.offset(1F, -10.5F, 5F));
        root.addOrReplaceChild("tube9", CubeListBuilder.create().texOffs(44, 62)
                .addBox(0F, 0F, 0F, 1, 1, 1), PartPose.offset(1F, -11F, 6F));
        root.addOrReplaceChild("tube10", CubeListBuilder.create().texOffs(44, 62)
                .addBox(0F, 0F, 0F, 1, 1, 1), PartPose.offset(1F, -12F, 7F));
        root.addOrReplaceChild("tube11", CubeListBuilder.create().texOffs(44, 62)
                .addBox(0F, 0F, 0F, 1, 1, 1), PartPose.offset(1F, -13F, 7F));
        root.addOrReplaceChild("tube12", CubeListBuilder.create().texOffs(44, 62)
                .addBox(0F, 0F, 0F, 1, 1, 1), PartPose.offset(1F, -14F, 7F));
        root.addOrReplaceChild("tube13", CubeListBuilder.create().texOffs(44, 62)
                .addBox(0F, 0F, 0F, 1, 1, 1), PartPose.offset(1F, -15F, 6F));
        root.addOrReplaceChild("tube14", CubeListBuilder.create().texOffs(44, 62)
                .addBox(0F, 0F, 0F, 1, 1, 1), PartPose.offset(1F, -16F, 5F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
