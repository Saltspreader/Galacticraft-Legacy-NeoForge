/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;

public final class ModelEvolvedSpider extends EntityModel<LivingEntityRenderState>
{
    private static final float[] YAW = {Mth.PI / 4F, Mth.PI / 8F, -Mth.PI / 8F, -Mth.PI / 4F};
    private static final float[] PHASE = {0F, Mth.PI, Mth.HALF_PI, 3F * Mth.HALF_PI};
    private final ModelPart head;
    private final ModelPart[] legs = new ModelPart[8];

    public ModelEvolvedSpider()
    {
        super(createLayer().bakeRoot());
        this.head = this.root().getChild("head");
        for (int i = 0; i < this.legs.length; i++)
        {
            this.legs[i] = this.root().getChild("leg" + (i + 1));
        }
    }

    public static LayerDefinition createLayer()
    {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        var head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(32, 4)
                .addBox(-4F, -4F, -8F, 8, 8, 8), PartPose.offset(0F, 15F, -3F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-3F, -3F, -3F, 6, 6, 6), PartPose.offset(0F, 15F, 0F));
        root.addOrReplaceChild("rearEnd", CubeListBuilder.create().texOffs(0, 12)
                .addBox(-5F, -4F, -6F, 10, 8, 12), PartPose.offset(0F, 15F, 9F));
        root.addOrReplaceChild("leg8", CubeListBuilder.create().texOffs(18, 0)
                .addBox(-1F, -1F, -1F, 16, 2, 2), PartPose.offset(4F, 15F, -1F));
        root.addOrReplaceChild("leg6", CubeListBuilder.create().texOffs(18, 0)
                .addBox(-1F, -1F, -1F, 16, 2, 2), PartPose.offset(4F, 15F, 0F));
        root.addOrReplaceChild("leg4", CubeListBuilder.create().texOffs(18, 0)
                .addBox(-1F, -1F, -1F, 16, 2, 2), PartPose.offset(4F, 15F, 1F));
        root.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(18, 0)
                .addBox(-1F, -1F, -1F, 16, 2, 2), PartPose.offset(4F, 15F, 2F));
        root.addOrReplaceChild("leg7", CubeListBuilder.create().texOffs(18, 0)
                .addBox(-15F, -1F, -1F, 16, 2, 2), PartPose.offset(-4F, 15F, -1F));
        root.addOrReplaceChild("leg5", CubeListBuilder.create().texOffs(18, 0)
                .addBox(-15F, -1F, -1F, 16, 2, 2), PartPose.offset(-4F, 15F, 0F));
        root.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(18, 0)
                .addBox(-15F, -1F, -1F, 16, 2, 2), PartPose.offset(-4F, 15F, 1F));
        root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(18, 0)
                .addBox(-15F, -1F, -1F, 16, 2, 2), PartPose.offset(-4F, 15F, 2F));
        head.addOrReplaceChild("oxygenMask", CubeListBuilder.create().texOffs(0, 32)
                .addBox(-5F, -5F, -9F, 10, 10, 10), PartPose.ZERO);
        root.addOrReplaceChild("tank1", CubeListBuilder.create().texOffs(40, 34)
                .addBox(1F, -3F, 0F, 3, 3, 7), PartPose.offset(0F, 11F, 4F));
        root.addOrReplaceChild("tank2", CubeListBuilder.create().texOffs(40, 34)
                .addBox(-4F, -3F, 0F, 3, 3, 7), PartPose.offset(0F, 11F, 4F));
        root.addOrReplaceChild("tube1", CubeListBuilder.create().texOffs(40, 32)
                .addBox(2F, 0F, -6.5F, 1, 1, 1), PartPose.offset(0F, 11F, 4F));
        root.addOrReplaceChild("tube2", CubeListBuilder.create().texOffs(40, 32)
                .addBox(2F, -1F, -5.5F, 1, 1, 1), PartPose.offset(0F, 11F, 4F));
        root.addOrReplaceChild("tube3", CubeListBuilder.create().texOffs(40, 32)
                .addBox(2F, -1F, -4.5F, 1, 1, 1), PartPose.offset(0F, 11F, 4F));
        root.addOrReplaceChild("tube4", CubeListBuilder.create().texOffs(40, 32)
                .addBox(2F, -2F, -3.5F, 1, 1, 1), PartPose.offset(0F, 11F, 4F));
        root.addOrReplaceChild("tube5", CubeListBuilder.create().texOffs(40, 32)
                .addBox(2F, -3F, -2.5F, 1, 1, 1), PartPose.offset(0F, 11F, 4F));
        root.addOrReplaceChild("tube6", CubeListBuilder.create().texOffs(40, 32)
                .addBox(2F, -4F, -2.5F, 1, 1, 1), PartPose.offset(0F, 11F, 4F));
        root.addOrReplaceChild("tube7", CubeListBuilder.create().texOffs(40, 32)
                .addBox(2F, -5F, -1.5F, 1, 1, 1), PartPose.offset(0F, 11F, 4F));
        root.addOrReplaceChild("tube8", CubeListBuilder.create().texOffs(40, 32)
                .addBox(2F, -5F, -0.5F, 1, 1, 1), PartPose.offset(0F, 11F, 4F));
        root.addOrReplaceChild("tube9", CubeListBuilder.create().texOffs(40, 32)
                .addBox(2F, -4F, 0.5F, 1, 1, 1), PartPose.offset(0F, 11F, 4F));
        root.addOrReplaceChild("tube10", CubeListBuilder.create().texOffs(40, 32)
                .addBox(-3F, 0F, -6.5F, 1, 1, 1), PartPose.offset(0F, 11F, 4F));
        root.addOrReplaceChild("tube11", CubeListBuilder.create().texOffs(40, 32)
                .addBox(-3F, -1F, -5.5F, 1, 1, 1), PartPose.offset(0F, 11F, 4F));
        root.addOrReplaceChild("tube12", CubeListBuilder.create().texOffs(40, 32)
                .addBox(-3F, -1F, -4.5F, 1, 1, 1), PartPose.offset(0F, 11F, 4F));
        root.addOrReplaceChild("tube13", CubeListBuilder.create().texOffs(40, 32)
                .addBox(-3F, -2F, -3.5F, 1, 1, 1), PartPose.offset(0F, 11F, 4F));
        root.addOrReplaceChild("tube15", CubeListBuilder.create().texOffs(40, 32)
                .addBox(-3F, -4F, -2.5F, 1, 1, 1), PartPose.offset(0F, 11F, 4F));
        root.addOrReplaceChild("tube14", CubeListBuilder.create().texOffs(40, 32)
                .addBox(-3F, -3F, -2.5F, 1, 1, 1), PartPose.offset(0F, 11F, 4F));
        root.addOrReplaceChild("tube16", CubeListBuilder.create().texOffs(40, 32)
                .addBox(-3F, -5F, -1.5F, 1, 1, 1), PartPose.offset(0F, 11F, 4F));
        root.addOrReplaceChild("tube17", CubeListBuilder.create().texOffs(40, 32)
                .addBox(-3F, -5F, -0.5F, 1, 1, 1), PartPose.offset(0F, 11F, 4F));
        root.addOrReplaceChild("tube18", CubeListBuilder.create().texOffs(40, 32)
                .addBox(-3F, -4F, 0.5F, 1, 1, 1), PartPose.offset(0F, 11F, 4F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(LivingEntityRenderState state)
    {
        super.setupAnim(state);
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
        float stride = state.walkAnimationPos * 0.6662F;
        float intensity = state.walkAnimationSpeed * 0.4F;
        for (int pair = 0; pair < YAW.length; pair++)
        {
            float yaw = YAW[pair] - Mth.cos(2F * stride + PHASE[pair]) * intensity;
            float baseRoll = pair == 0 || pair == 3 ? Mth.PI / 4F : Mth.PI * 0.74F / 4F;
            float roll = -baseRoll + Math.abs(Mth.sin(stride + PHASE[pair])) * intensity;
            this.legs[pair * 2].yRot = yaw;
            this.legs[pair * 2 + 1].yRot = -yaw;
            this.legs[pair * 2].zRot = roll;
            this.legs[pair * 2 + 1].zRot = -roll;
        }
    }
}
