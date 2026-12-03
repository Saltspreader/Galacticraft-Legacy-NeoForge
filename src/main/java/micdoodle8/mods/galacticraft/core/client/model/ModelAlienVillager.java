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
import net.minecraft.client.model.npc.VillagerModel;

public final class ModelAlienVillager extends VillagerModel
{
    public ModelAlienVillager()
    {
        super(createLayer().bakeRoot());
    }

    public static LayerDefinition createLayer()
    {
        var mesh = VillagerModel.createBodyModel();
        var root = mesh.getRoot();
        var head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4F, -10F, -4F, 8F, 10F, 8F, new CubeDeformation(0.001F)), PartPose.ZERO);
        head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(24, 0)
                .addBox(-1F, -1F, -6F, 2F, 4F, 2F, new CubeDeformation(0.002F)), PartPose.offset(0F, -2F, 0F));
        head.addOrReplaceChild("brain", CubeListBuilder.create().texOffs(32, 0)
                .addBox(-4F, -16F, -4F, 8F, 8F, 8F, new CubeDeformation(0.5F)), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 20)
                .addBox(-4F, 0F, -3F, 8F, 12F, 6F, new CubeDeformation(0.003F))
                .texOffs(0, 38).addBox(-4F, 0F, -3F, 8F, 18F, 6F, new CubeDeformation(0.504F)), PartPose.ZERO);
        root.addOrReplaceChild("arms", CubeListBuilder.create().texOffs(44, 22)
                .addBox(-8F, -2F, -2F, 4F, 8F, 4F, new CubeDeformation(0.005F))
                .addBox(4F, -2F, -2F, 4F, 8F, 4F, new CubeDeformation(0.0001F))
                .texOffs(40, 38).addBox(-4F, 2F, -2F, 8F, 4F, 4F, new CubeDeformation(0.0004F)),
                PartPose.offsetAndRotation(0F, 3F, -1F, -0.75F, 0F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 22)
                .addBox(-2F, 0F, -2F, 4F, 12F, 4F, new CubeDeformation(0.0006F)), PartPose.offset(-2F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 22).mirror()
                .addBox(-2F, 0F, -2F, 4F, 12F, 4F, new CubeDeformation(0.0002F)), PartPose.offset(2F, 12F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
