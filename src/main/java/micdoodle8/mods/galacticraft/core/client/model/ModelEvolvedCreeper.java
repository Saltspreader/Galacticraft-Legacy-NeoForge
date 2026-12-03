/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.model;

import java.util.Set;
import net.minecraft.client.model.BabyModelTransform;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.util.Mth;

public final class ModelEvolvedCreeper extends EntityModel<CreeperRenderState>
{
    private final ModelPart head;
    private final ModelPart[] legs = new ModelPart[4];

    public ModelEvolvedCreeper(boolean baby, CubeDeformation deformation)
    {
        super((baby ? createLayer(deformation).apply(new BabyModelTransform(true, 16F, 0F, 2F, 2F, 24F, Set.of("head")))
                : createLayer(deformation)).bakeRoot());
        this.head = this.root().getChild("head");
        for (int i = 0; i < this.legs.length; i++)
        {
            this.legs[i] = this.root().getChild("leg" + (i + 1));
        }
    }

    public static LayerDefinition createLayer(CubeDeformation deformation)
    {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("leftOxygenTank", CubeListBuilder.create().texOffs(40, 20)
                .addBox(-1.5F, 0F, -1.5F, 3, 7, 3, deformation), PartPose.offset(2F, 5F, 3.8F));
        root.addOrReplaceChild("rightOxygenTank", CubeListBuilder.create().texOffs(40, 20)
                .addBox(-1.5F, 0F, -1.5F, 3, 7, 3, deformation), PartPose.offset(-2F, 5F, 3.8F));
        root.addOrReplaceChild("tubeRight2", CubeListBuilder.create().texOffs(40, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, deformation), PartPose.offset(-2F, 5F, 6.8F));
        root.addOrReplaceChild("tubeLeft1", CubeListBuilder.create().texOffs(40, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, deformation), PartPose.offset(2F, 6F, 5.8F));
        root.addOrReplaceChild("tubeRight3", CubeListBuilder.create().texOffs(40, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, deformation), PartPose.offset(-2F, 4F, 6.8F));
        root.addOrReplaceChild("tubeRight4", CubeListBuilder.create().texOffs(40, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, deformation), PartPose.offset(-2F, 3F, 6.8F));
        root.addOrReplaceChild("tubeRight5", CubeListBuilder.create().texOffs(40, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, deformation), PartPose.offset(-2F, 2F, 6.8F));
        root.addOrReplaceChild("tubeLeft6", CubeListBuilder.create().texOffs(40, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, deformation), PartPose.offset(2F, 1F, 5.8F));
        root.addOrReplaceChild("tubeRight7", CubeListBuilder.create().texOffs(40, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, deformation), PartPose.offset(-2F, 0F, 4.8F));
        root.addOrReplaceChild("tubeRight1", CubeListBuilder.create().texOffs(40, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, deformation), PartPose.offset(-2F, 6F, 5.8F));
        root.addOrReplaceChild("tubeLeft2", CubeListBuilder.create().texOffs(40, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, deformation), PartPose.offset(2F, 5F, 6.8F));
        root.addOrReplaceChild("tubeLeft3", CubeListBuilder.create().texOffs(40, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, deformation), PartPose.offset(2F, 4F, 6.8F));
        root.addOrReplaceChild("tubeLeft4", CubeListBuilder.create().texOffs(40, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, deformation), PartPose.offset(2F, 3F, 6.8F));
        root.addOrReplaceChild("tubeLeft5", CubeListBuilder.create().texOffs(40, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, deformation), PartPose.offset(2F, 2F, 6.8F));
        root.addOrReplaceChild("tubeLeft7", CubeListBuilder.create().texOffs(40, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, deformation), PartPose.offset(2F, 0F, 4.8F));
        root.addOrReplaceChild("tubeRight6", CubeListBuilder.create().texOffs(40, 30)
                .addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, deformation), PartPose.offset(-2F, 1F, 5.8F));
        root.addOrReplaceChild("tubeLeft8", CubeListBuilder.create().texOffs(40, 30)
                .addBox(0F, 0F, 0F, 1, 1, 1, deformation), PartPose.offset(0F, -2F, 0F));
        var head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, deformation), PartPose.offset(0.0F, 4F, 0.0F));
        head.addOrReplaceChild("oxygenMask", CubeListBuilder.create().texOffs(40, 0)
                .addBox(-5F, -9F, -5F, 10, 10, 10, deformation), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16)
                .addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, deformation), PartPose.offset(0.0F, 4F, 0.0F));
        root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(0, 16)
                .addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, deformation), PartPose.offset(-2.0F, 16F, 4.0F));
        root.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(0, 16)
                .addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, deformation), PartPose.offset(2.0F, 16F, 4.0F));
        root.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(0, 16)
                .addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, deformation), PartPose.offset(-2.0F, 16F, -4.0F));
        root.addOrReplaceChild("leg4", CubeListBuilder.create().texOffs(0, 16)
                .addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, deformation), PartPose.offset(2.0F, 16F, -4.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(CreeperRenderState state)
    {
        super.setupAnim(state);
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
        float angle = state.walkAnimationPos * 0.6662F;
        float amplitude = 1.4F * state.walkAnimationSpeed;
        this.legs[0].xRot = this.legs[3].xRot = Mth.cos(angle) * amplitude;
        this.legs[1].xRot = this.legs[2].xRot = Mth.cos(angle + Mth.PI) * amplitude;
    }
}
