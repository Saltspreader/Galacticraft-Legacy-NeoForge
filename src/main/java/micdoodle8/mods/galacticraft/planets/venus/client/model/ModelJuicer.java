/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.client.model;

import micdoodle8.mods.galacticraft.planets.venus.client.render.entity.RenderJuicer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;

public final class ModelJuicer extends EntityModel<RenderJuicer.State>
{
    private static final String[] LEGS = {"Front", "MidFront", "MidBack", "Back"};
    private static final float[] OFFSETS = {0.5F, 0.05F, -0.1F, -0.5F};
    private final ModelPart[] leftLegs = new ModelPart[4];
    private final ModelPart[] rightLegs = new ModelPart[4];
    private final ModelPart[] leftFeet = new ModelPart[4];
    private final ModelPart[] rightFeet = new ModelPart[4];
    private final ModelPart tail;
    private final ModelPart tailTip;
    private final ModelPart stinger;

    public ModelJuicer()
    {
        super(createLayer().bakeRoot());
        for (int i = 0; i < LEGS.length; i++)
        {
            this.leftLegs[i] = this.root().getChild("legLeft" + LEGS[i] + "1");
            this.rightLegs[i] = this.root().getChild("legRight" + LEGS[i] + "1");
            this.leftFeet[i] = this.leftLegs[i].getChild("legLeft" + LEGS[i] + "2");
            this.rightFeet[i] = this.rightLegs[i].getChild("legRight" + LEGS[i] + "2");
        }
        this.tail = this.root().getChild("tail0");
        this.tailTip = this.tail.getChild("tail1");
        this.stinger = this.tailTip.getChild("stinger");
    }

    public static LayerDefinition createLayer()
    {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("body1", CubeListBuilder.create().texOffs(24, 22).addBox(-3F, -1F, -4F, 6, 2, 8),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("body2", CubeListBuilder.create().texOffs(0, 22).addBox(-2.5F, -1.5F, -3.5F, 5, 3, 7),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(52, 0).addBox(-1.5F, -1.5F, -1.5F, 3, 3, 3),
                PartPose.offsetAndRotation(0F, -1F, -4F, -0.3717861F, 0F, 0F));
        var legRightFront1 = root.addOrReplaceChild("legRightFront1", CubeListBuilder.create().texOffs(44, 0).addBox(0F, -0.5F, -0.5F, 3, 1, 1),
                PartPose.offsetAndRotation(-2.5F, 0F, -3F, 0F, 2.453788F, 1.115358F));
        legRightFront1.addOrReplaceChild("legRightFront2", CubeListBuilder.create().texOffs(30, 0).addBox(0F, -0.5F, -0.5F, 6, 1, 1),
                PartPose.offsetAndRotation(-1F, -3F, -1F, 0F, 0.371786F, -1.9704661F));
        var legLeftFront1 = root.addOrReplaceChild("legLeftFront1", CubeListBuilder.create().texOffs(44, 0).addBox(0F, -0.5F, -0.5F, 3, 1, 1),
                PartPose.offsetAndRotation(2.5F, 0F, -3F, 0F, 0.7807508F, -1.115358F));
        legLeftFront1.addOrReplaceChild("legLeftFront2", CubeListBuilder.create().texOffs(30, 0).addBox(0F, -0.5F, -0.5F, 6, 1, 1),
                PartPose.offsetAndRotation(1F, -3F, -1F, 0F, -0.0743572F, 1.9704661F));
        var legRightMidFront1 = root.addOrReplaceChild("legRightMidFront1", CubeListBuilder.create().texOffs(44, 0).addBox(0F, -0.5F, -0.5F, 3, 1, 1),
                PartPose.offsetAndRotation(-2.5F, 0F, -1F, 0F, 2.93711F, 1.115358F));
        legRightMidFront1.addOrReplaceChild("legRightMidFront2", CubeListBuilder.create().texOffs(30, 0).addBox(0F, -0.5F, -0.5F, 6, 1, 1),
                PartPose.offsetAndRotation(-1F, -3F, 0F, 0F, 0.074357F, -1.9704661F));
        var legLeftMidFront1 = root.addOrReplaceChild("legLeftMidFront1", CubeListBuilder.create().texOffs(44, 0).addBox(0F, -0.5F, -0.5F, 3, 1, 1),
                PartPose.offsetAndRotation(2.5F, 0F, -1F, 0F, 0.1858931F, -1.115358F));
        legLeftMidFront1.addOrReplaceChild("legLeftMidFront2", CubeListBuilder.create().texOffs(30, 0).addBox(0F, -0.5F, -0.5F, 6, 1, 1),
                PartPose.offsetAndRotation(1F, -3F, 0F, 0F, 0.1487144F, 1.9704661F));
        var legRightMidBack1 = root.addOrReplaceChild("legRightMidBack1", CubeListBuilder.create().texOffs(44, 0).addBox(0F, -0.5F, -0.5F, 3, 1, 1),
                PartPose.offsetAndRotation(-2.5F, 0F, 1F, 0F, -3.030057F, 1.115358F));
        legRightMidBack1.addOrReplaceChild("legRightMidBack2", CubeListBuilder.create().texOffs(30, 0).addBox(0F, -0.5F, -0.5F, 6, 1, 1),
                PartPose.offsetAndRotation(-1F, -3F, 0F, 0F, 0.055768F, -1.9704661F));
        var legLeftMidBack1 = root.addOrReplaceChild("legLeftMidBack1", CubeListBuilder.create().texOffs(44, 0).addBox(0F, -0.5F, -0.5F, 3, 1, 1),
                PartPose.offsetAndRotation(2.5F, 0F, 1F, 0F, -0.0371786F, -1.115358F));
        legLeftMidBack1.addOrReplaceChild("legLeftMidBack2", CubeListBuilder.create().texOffs(30, 0).addBox(0F, -0.5F, -0.5F, 6, 1, 1),
                PartPose.offsetAndRotation(1F, -3F, 0F, 0F, -0.1115358F, 1.9704661F));
        var legRightBack1 = root.addOrReplaceChild("legRightBack1", CubeListBuilder.create().texOffs(44, 0).addBox(0F, -0.5F, -0.5F, 3, 1, 1),
                PartPose.offsetAndRotation(-2.5F, 0F, 3F, 0F, -2.658271F, 1.115358F));
        legRightBack1.addOrReplaceChild("legRightBack2", CubeListBuilder.create().texOffs(30, 0).addBox(0F, -0.5F, -0.5F, 6, 1, 1),
                PartPose.offsetAndRotation(-1F, -3F, 1F, 0F, -0.130125F, -1.9704661F));
        var legLeftBack1 = root.addOrReplaceChild("legLeftBack1", CubeListBuilder.create().texOffs(44, 0).addBox(0F, -0.5F, -0.5F, 3, 1, 1),
                PartPose.offsetAndRotation(2.5F, 0F, 3F, 0F, -0.3346075F, -1.115358F));
        legLeftBack1.addOrReplaceChild("legLeftBack2", CubeListBuilder.create().texOffs(30, 0).addBox(0F, -0.5F, -0.5F, 6, 1, 1),
                PartPose.offsetAndRotation(1F, -3F, 0F, 0F, -0.1858931F, 1.9704661F));
        root.addOrReplaceChild("back", CubeListBuilder.create().texOffs(0, 16).addBox(-1.5F, -0.5F, -2.5F, 3, 1, 5),
                PartPose.offsetAndRotation(0F, -1.5F, 0F, 0F, 0F, 0F));
        var tail0 = root.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(42, 17).addBox(-0.5F, -0.5F, 0F, 1, 1, 4),
                PartPose.offsetAndRotation(0F, -2F, 0F, 0.5205006F, 0F, 0F));
        var tail1 = tail0.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(42, 12).addBox(-0.5F, 0F, 0F, 1, 1, 4),
                PartPose.offsetAndRotation(0F, -1F, 3F, 2.1389064F, 0F, 0F));
        tail1.addOrReplaceChild("stinger", CubeListBuilder.create().texOffs(48, 9).addBox(-0.5F, -1F, -0.5F, 1, 2, 1),
                PartPose.offsetAndRotation(0F, -2.2F, -4.133333F, -1.172263F, 0F, 0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(RenderJuicer.State state)
    {
        super.setupAnim(state);
        for (int i = 0; i < LEGS.length; i++)
        {
            float stride = Mth.cos(state.walkAnimationPos - i);
            ModelPart left = this.leftLegs[i];
            ModelPart right = this.rightLegs[i];
            left.yRot = stride * 0.2F + OFFSETS[i];
            left.zRot = -Mth.PI / 3F;
            right.yRot = Mth.PI - left.yRot;
            right.zRot = -left.zRot;

            ModelPart leftFoot = this.leftFeet[i];
            ModelPart rightFoot = this.rightFeet[i];
            leftFoot.yRot = stride * 0.5F + OFFSETS[i];
            rightFoot.yRot = -leftFoot.yRot;
            leftFoot.zRot = rightFoot.zRot = 2F * Mth.PI / 3F;
            leftFoot.setPos(3F * Mth.cos(left.yRot), 0F, 0F);
            rightFoot.setPos(-3F * Mth.cos(right.yRot), 0F, 0F);
        }
        this.tail.y = -1.5F;
        this.tail.xRot = state.alert ? 0.52F : 0.1F;
        this.tailTip.xRot = state.alert ? 2.659407F : 2.7F;
        this.tailTip.setPos(0F, 0.5F, 4F);
        this.stinger.xRot = 2.659407F - 2F * this.tail.xRot - 0.5205006F;
        this.stinger.setPos(0F, 0.5F, 4F);
    }
}
