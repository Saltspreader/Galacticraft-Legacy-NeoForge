/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.model;

import java.util.Set;
import micdoodle8.mods.galacticraft.core.client.render.entities.RenderEvolvedZombie;
import net.minecraft.client.model.BabyModelTransform;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.monster.zombie.ZombieModel;
import net.minecraft.util.Mth;

public final class ModelEvolvedZombie extends ZombieModel<RenderEvolvedZombie.State>
{
    public ModelEvolvedZombie(boolean baby)
    {
        super((baby ? createLayer().apply(new BabyModelTransform(true, 16F, 0F, 2F, 2F, 24F, Set.of("head")))
                : createLayer()).bakeRoot());
    }

    public static LayerDefinition createLayer()
    {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        var head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4F, -8F, -4F, 8F, 8F, 8F), PartPose.ZERO);
        head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("leftOxygenTank", CubeListBuilder.create().texOffs(56, 20)
                .addBox(-1.5F, 0F, -1.5F, 3, 7, 3), PartPose.offset(2F, 2F, 3.8F));
        root.addOrReplaceChild("rightOxygenTank", CubeListBuilder.create().texOffs(56, 20)
                .addBox(-1.5F, 0F, -1.5F, 3, 7, 3), PartPose.offset(-2F, 2F, 3.8F));
        root.addOrReplaceChild("tubeRight2", CubeListBuilder.create().texOffs(56, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(-2F, 2F, 6.8F));
        root.addOrReplaceChild("tubeLeft1", CubeListBuilder.create().texOffs(56, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(2F, 3F, 5.8F));
        root.addOrReplaceChild("tubeRight3", CubeListBuilder.create().texOffs(56, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(-2F, 1F, 6.8F));
        root.addOrReplaceChild("tubeRight4", CubeListBuilder.create().texOffs(56, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(-2F, 0F, 6.8F));
        root.addOrReplaceChild("tubeRight5", CubeListBuilder.create().texOffs(56, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(-2F, -1F, 6.8F));
        root.addOrReplaceChild("tubeLeft6", CubeListBuilder.create().texOffs(56, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(2F, -2F, 5.8F));
        root.addOrReplaceChild("tubeRight7", CubeListBuilder.create().texOffs(56, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(-2F, -3F, 4.8F));
        root.addOrReplaceChild("tubeRight1", CubeListBuilder.create().texOffs(56, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(-2F, 3F, 5.8F));
        root.addOrReplaceChild("tubeLeft2", CubeListBuilder.create().texOffs(56, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(2F, 2F, 6.8F));
        root.addOrReplaceChild("tubeLeft3", CubeListBuilder.create().texOffs(56, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(2F, 1F, 6.8F));
        root.addOrReplaceChild("tubeLeft4", CubeListBuilder.create().texOffs(56, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(2F, 0F, 6.8F));
        root.addOrReplaceChild("tubeLeft5", CubeListBuilder.create().texOffs(56, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(2F, -1F, 6.8F));
        root.addOrReplaceChild("tubeLeft7", CubeListBuilder.create().texOffs(56, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(2F, -3F, 4.8F));
        root.addOrReplaceChild("tubeRight6", CubeListBuilder.create().texOffs(56, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1), PartPose.offset(-2F, -2F, 5.8F));
        root.addOrReplaceChild("tubeLeft8", CubeListBuilder.create().texOffs(56, 30)
                .addBox(0F, 0F, 0F, 1, 1, 1), PartPose.offset(0F, -5F, 0F));
        head.addOrReplaceChild("oxygenMask", CubeListBuilder.create().texOffs(56, 0)
                .addBox(-5F, -9F, -5F, 10, 10, 10), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16)
                .addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4), PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16)
                .addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4), PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror()
                .addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4), PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16)
                .addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4), PartPose.offset(-2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).mirror()
                .addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4), PartPose.offset(2.0F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    protected void setupAttackAnimation(RenderEvolvedZombie.State state)
    {
        super.setupAttackAnimation(state);
        float swing = Mth.sin(state.swingAnimation * Mth.PI);
        float ease = 1F - state.swingAnimation;
        float recovery = Mth.sin((1F - ease * ease) * Mth.PI);
        this.rightArm.yRot = -0.1F + swing * 0.6F;
        this.leftArm.yRot = -this.rightArm.yRot;

        float reach = -Mth.HALF_PI - swing * 1.2F + recovery * 0.4F;
        float pitch = Mth.sin(state.ageInTicks * 0.067F) * 0.05F;
        this.rightArm.xRot = reach + pitch;
        this.leftArm.xRot = reach - pitch;
        this.rightArm.zRot = Mth.cos(state.ageInTicks * 0.09F) * 0.05F + 0.05F;
        this.leftArm.zRot = -this.rightArm.zRot;
    }
}
