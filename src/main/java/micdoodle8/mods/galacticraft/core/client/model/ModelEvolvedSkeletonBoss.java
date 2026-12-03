/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.HumanoidArm;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.client.render.entities.RenderEvolvedSkeletonBoss;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;

public final class ModelEvolvedSkeletonBoss extends EntityModel<RenderEvolvedSkeletonBoss.State>
{
    private final ModelPart leftArm;
    private final ModelPart leftLeg;
    private final ModelPart rightArm;
    private final ModelPart rightLeg;
    private final ModelPart upperHead;

    public ModelEvolvedSkeletonBoss()
    {
        super(createLayer().bakeRoot());
        this.leftArm = this.root().getChild("leftArm");
        this.leftLeg = this.root().getChild("leftLeg");
        this.rightArm = this.root().getChild("rightArm");
        this.rightLeg = this.root().getChild("rightLeg");
        this.upperHead = this.root().getChild("upperHead");
    }

    public void translateToArm(HumanoidArm arm, PoseStack pose)
    {
        this.root().translateAndRotate(pose);
        (arm == HumanoidArm.LEFT ? this.leftArm : this.rightArm).translateAndRotate(pose);
    }

    public static LayerDefinition createLayer()
    {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("upperHead", CubeListBuilder.create().texOffs(0, 16).addBox(-4F, -8F, -6F, 8, 8, 8),
                PartPose.offsetAndRotation(0F, -24F, 6F, 0.122173F, 0F, 0F));
        root.addOrReplaceChild("pelvis", CubeListBuilder.create().texOffs(32, 19).addBox(-6F, 0F, -3F, 12, 5, 5),
                PartPose.offsetAndRotation(0F, -2F, 5F, 0F, 0F, 0F));
        root.addOrReplaceChild("sternum", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, 0F, -1F, 3, 9, 1),
                PartPose.offsetAndRotation(0F, -21F, 2F, 0F, 0F, 0F));
        root.addOrReplaceChild("rightLeg", CubeListBuilder.create().texOffs(56, 33).mirror().addBox(-2F, 0F, -2F, 3, 26, 3),
                PartPose.offsetAndRotation(-5F, 0F, 5F, 0F, 0F, 0F));
        root.addOrReplaceChild("rightArm", CubeListBuilder.create().texOffs(56, 33).addBox(-2F, -2F, -1.5F, 3, 24, 3),
                PartPose.offsetAndRotation(-8F, -20F, 5F, 0F, 0F, 0F));
        root.addOrReplaceChild("spine", CubeListBuilder.create().texOffs(32, 33).addBox(-1.5F, 0F, -1F, 3, 22, 2),
                PartPose.offsetAndRotation(0F, -24F, 6F, 0F, 0F, 0F));
        root.addOrReplaceChild("leftArm", CubeListBuilder.create().texOffs(56, 33).addBox(-1F, -2F, -1.5F, 3, 24, 3),
                PartPose.offsetAndRotation(8F, -20F, 5F, 0F, 0F, 0F));
        root.addOrReplaceChild("leftLeg", CubeListBuilder.create().texOffs(56, 33).addBox(-2F, 0F, -2F, 3, 26, 3),
                PartPose.offsetAndRotation(6F, 0F, 5F, 0F, 0F, 0F));
        root.addOrReplaceChild("leftFrontBotRib", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, 0F, 0F, 1, 2, 6),
                PartPose.offsetAndRotation(7F, -13F, 2F, 0F, -Constants.halfPI, 0F));
        root.addOrReplaceChild("leftFrontTopRib", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, 0F, 0F, 1, 2, 6),
                PartPose.offsetAndRotation(7F, -22F, 2F, 0F, -Constants.halfPI, 0F));
        root.addOrReplaceChild("leftFront2ndRib", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, 0F, 0F, 1, 2, 6),
                PartPose.offsetAndRotation(7F, -19F, 2F, 0F, -Constants.halfPI, 0F));
        root.addOrReplaceChild("leftFront3rdRib", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, 0F, 0F, 1, 2, 6),
                PartPose.offsetAndRotation(7F, -16F, 2F, 0F, -Constants.halfPI, 0F));
        root.addOrReplaceChild("leftSideBotRib", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, 0F, -6F, 1, 2, 6),
                PartPose.offsetAndRotation(7F, -13F, 7F, 0F, 0F, 0F));
        root.addOrReplaceChild("leftSide3rdRib", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, 0F, -6F, 1, 2, 6),
                PartPose.offsetAndRotation(7F, -16F, 7F, 0F, 0F, 0F));
        root.addOrReplaceChild("leftSide2ndRib", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, 0F, -6F, 1, 2, 6),
                PartPose.offsetAndRotation(7F, -19F, 7F, 0F, 0F, 0F));
        root.addOrReplaceChild("leftSideTopRib", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, 0F, -6F, 1, 2, 6),
                PartPose.offsetAndRotation(7F, -22F, 7F, 0F, 0F, 0F));
        root.addOrReplaceChild("rightSideTopRib", CubeListBuilder.create().texOffs(0, 0).addBox(0F, 0F, -6F, 1, 2, 6),
                PartPose.offsetAndRotation(-7F, -22F, 7F, 0F, 0F, 0F));
        root.addOrReplaceChild("rightSide2ndRib", CubeListBuilder.create().texOffs(0, 0).addBox(0F, 0F, -6F, 1, 2, 6),
                PartPose.offsetAndRotation(-7F, -19F, 7F, 0F, 0F, 0F));
        root.addOrReplaceChild("rightSide3rdRib", CubeListBuilder.create().texOffs(0, 0).addBox(0F, 0F, -6F, 1, 2, 6),
                PartPose.offsetAndRotation(-7F, -16F, 7F, 0F, 0F, 0F));
        root.addOrReplaceChild("rightSideBotRib", CubeListBuilder.create().texOffs(0, 0).addBox(0F, 0F, -6F, 1, 2, 6),
                PartPose.offsetAndRotation(-7F, -13F, 7F, 0F, 0F, 0F));
        root.addOrReplaceChild("rightFrontBotRib", CubeListBuilder.create().texOffs(0, 0).addBox(0F, 0F, 0F, 1, 2, 6),
                PartPose.offsetAndRotation(-7F, -13F, 2F, 0F, Constants.halfPI, 0F));
        root.addOrReplaceChild("rightFront3rdRib", CubeListBuilder.create().texOffs(0, 0).addBox(0F, 0F, 0F, 1, 2, 6),
                PartPose.offsetAndRotation(-7F, -16F, 2F, 0F, Constants.halfPI, 0F));
        root.addOrReplaceChild("rightFront2ndRib", CubeListBuilder.create().texOffs(0, 0).addBox(0F, 0F, 0F, 1, 2, 6),
                PartPose.offsetAndRotation(-7F, -19F, 2F, 0F, Constants.halfPI, 0F));
        root.addOrReplaceChild("rightFrontTopRib", CubeListBuilder.create().texOffs(0, 0).addBox(0F, 0F, 0F, 1, 2, 6),
                PartPose.offsetAndRotation(-7F, -22F, 2F, 0F, Constants.halfPI, 0F));
        root.addOrReplaceChild("leftBackTopRib", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, 0F, 0F, 1, 2, 6),
                PartPose.offsetAndRotation(7F, -22F, 7F, 0F, -Constants.halfPI, 0F));
        root.addOrReplaceChild("leftBack2ndRib", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, 0F, 0F, 1, 2, 6),
                PartPose.offsetAndRotation(7F, -19F, 7F, 0F, -Constants.halfPI, 0F));
        root.addOrReplaceChild("leftBack3rdRib", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, 0F, 0F, 1, 2, 6),
                PartPose.offsetAndRotation(7F, -16F, 7F, 0F, -Constants.halfPI, 0F));
        root.addOrReplaceChild("leftBackBotRib", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, 0F, 0F, 1, 2, 6),
                PartPose.offsetAndRotation(7F, -13F, 7F, 0F, -Constants.halfPI, 0F));
        root.addOrReplaceChild("rightBackBotRib", CubeListBuilder.create().texOffs(0, 0).addBox(0F, 0F, 0F, 1, 2, 6),
                PartPose.offsetAndRotation(-7F, -13F, 7F, 0F, Constants.halfPI, 0F));
        root.addOrReplaceChild("rightBack3rdRib", CubeListBuilder.create().texOffs(0, 0).addBox(0F, 0F, 0F, 1, 2, 6),
                PartPose.offsetAndRotation(-7F, -16F, 7F, 0F, Constants.halfPI, 0F));
        root.addOrReplaceChild("rightBack2ndRib", CubeListBuilder.create().texOffs(0, 0).addBox(0F, 0F, 0F, 1, 2, 6),
                PartPose.offsetAndRotation(-7F, -19F, 7F, 0F, Constants.halfPI, 0F));
        root.addOrReplaceChild("rightBackTopRib", CubeListBuilder.create().texOffs(0, 0).addBox(0F, 0F, 0F, 1, 2, 6),
                PartPose.offsetAndRotation(-7F, -22F, 7F, 0F, Constants.halfPI, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(RenderEvolvedSkeletonBoss.State state)
    {
        super.setupAnim(state);
        final float floatPI = 3.1415927F;

        this.upperHead.yRot = state.yRot / Constants.RADIANS_TO_DEGREES;
        this.upperHead.xRot = state.xRot / Constants.RADIANS_TO_DEGREES;
        this.rightLeg.xRot = Mth.cos(state.walkAnimationPos * 0.6662F) * 1.4F * state.walkAnimationSpeed;
        this.leftLeg.xRot = Mth.cos(state.walkAnimationPos * 0.6662F + floatPI) * 1.4F * state.walkAnimationSpeed;
        this.rightLeg.yRot = 0.0F;
        this.leftLeg.yRot = 0.0F;

        if (state.riding)
        {
            this.rightLeg.xRot = -(floatPI * 2F / 5F);
            this.leftLeg.xRot = -(floatPI * 2F / 5F);
            this.rightLeg.yRot = floatPI / 10F;
            this.leftLeg.yRot = -(floatPI / 10F);
        }

        this.rightArm.x = -5F;
        this.rightArm.z = 0F;
        this.leftArm.x = 5F;
        this.leftArm.z = 0F;
        this.rightArm.zRot = 0.0F;
        this.leftArm.zRot = 0.0F;
        this.rightArm.yRot = 0.5F * (state.yRot / Constants.RADIANS_TO_DEGREES) - 0.1F;
        this.leftArm.yRot = 0.5F * (state.yRot / Constants.RADIANS_TO_DEGREES) + 0.1F;
        this.rightArm.xRot = -(floatPI / 2F);
        this.leftArm.xRot = -(floatPI / 2F);
        this.rightArm.zRot += Mth.cos(state.ageInTicks * 0.09F) * 0.05F + 0.05F;
        this.leftArm.zRot -= Mth.cos(state.ageInTicks * 0.09F) * 0.05F + 0.05F;
        this.rightArm.xRot += Mth.sin(state.ageInTicks * 0.067F) * 0.05F;
        this.leftArm.xRot -= Mth.sin(state.ageInTicks * 0.067F) * 0.05F;

        if (state.bossDeathTicks > 0)
        {
            this.leftArm.xRot = -(floatPI / 2F) + (float) (Math.pow(state.bossDeathTicks, 2) / 5.0F) / 3.0F / Constants.RADIANS_TO_DEGREES;
            this.rightArm.xRot = -(floatPI / 2F) + (float) (Math.pow(state.bossDeathTicks, 2) / 5.0F) / 2.0F / Constants.RADIANS_TO_DEGREES;
        }

        if (state.throwPhase > 0)
        {
            this.rightArm.xRot -= Mth.cos((state.throwPhase) * 0.05F) * 1.2F + 0.05F;
            this.leftArm.xRot -= Mth.cos((state.throwPhase) * 0.05F) * 1.2F + 0.05F;
        }
    }
}
