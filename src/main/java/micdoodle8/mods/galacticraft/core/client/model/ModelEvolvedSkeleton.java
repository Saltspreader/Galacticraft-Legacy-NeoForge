/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.model;

import micdoodle8.mods.galacticraft.core.client.render.entities.RenderEvolvedSkeleton;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;

public final class ModelEvolvedSkeleton extends SkeletonModel<RenderEvolvedSkeleton.State>
{

    public ModelEvolvedSkeleton()
    {
        super(createLayer().bakeRoot());
    }

    public static LayerDefinition createLayer()
    {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        var head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("leftOxygenTank", CubeListBuilder.create().texOffs(48, 20)
                .addBox(-1.5F, 0F, -1.5F, 3, 7, 3), PartPose.offset(2F, 2F, 3.8F));
        root.addOrReplaceChild("rightOxygenTank", CubeListBuilder.create().texOffs(48, 20)
                .addBox(-1.5F, 0F, -1.5F, 3, 7, 3), PartPose.offset(-2F, 2F, 3.8F));
        root.addOrReplaceChild("tubeRight2", CubeListBuilder.create().texOffs(48, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(-2F, 2F, 6.8F));
        root.addOrReplaceChild("tubeLeft1", CubeListBuilder.create().texOffs(48, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(2F, 3F, 5.8F));
        root.addOrReplaceChild("tubeRight3", CubeListBuilder.create().texOffs(48, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(-2F, 1F, 6.8F));
        root.addOrReplaceChild("tubeRight4", CubeListBuilder.create().texOffs(48, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(-2F, 0F, 6.8F));
        root.addOrReplaceChild("tubeRight5", CubeListBuilder.create().texOffs(48, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(-2F, -1F, 6.8F));
        root.addOrReplaceChild("tubeLeft6", CubeListBuilder.create().texOffs(48, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(2F, -2F, 5.8F));
        root.addOrReplaceChild("tubeRight7", CubeListBuilder.create().texOffs(48, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(-2F, -3F, 4.8F));
        root.addOrReplaceChild("tubeRight1", CubeListBuilder.create().texOffs(48, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(-2F, 3F, 5.8F));
        root.addOrReplaceChild("tubeLeft2", CubeListBuilder.create().texOffs(48, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(2F, 2F, 6.8F));
        root.addOrReplaceChild("tubeLeft3", CubeListBuilder.create().texOffs(48, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(2F, 1F, 6.8F));
        root.addOrReplaceChild("tubeLeft4", CubeListBuilder.create().texOffs(48, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(2F, 0F, 6.8F));
        root.addOrReplaceChild("tubeLeft5", CubeListBuilder.create().texOffs(48, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(2F, -1F, 6.8F));
        root.addOrReplaceChild("tubeLeft7", CubeListBuilder.create().texOffs(48, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(2F, -3F, 4.8F));
        root.addOrReplaceChild("tubeRight6", CubeListBuilder.create().texOffs(48, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(-2F, -2F, 5.8F));
        head.addOrReplaceChild("oxygenMask", CubeListBuilder.create().texOffs(48, 0)
                .addBox(-5F, -9F, -5F, 10, 10, 10), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16)
                .addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16)
                .addBox(-1.0F, -2.0F, -1.0F, 2, 12, 2), PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror()
                .addBox(-1.0F, -2.0F, -1.0F, 2, 12, 2), PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16)
                .addBox(-1.0F, 0.0F, -1.0F, 2, 12, 2), PartPose.offset(-2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).mirror()
                .addBox(-1.0F, 0.0F, -1.0F, 2, 12, 2), PartPose.offset(2.0F, 12.0F, 0.0F));
        head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 64);
    }
}
