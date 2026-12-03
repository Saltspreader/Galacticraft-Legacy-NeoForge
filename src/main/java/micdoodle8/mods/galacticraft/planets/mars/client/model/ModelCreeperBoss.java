/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.client.model;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.planets.mars.client.render.entity.RenderCreeperBoss;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;

public final class ModelCreeperBoss extends EntityModel<RenderCreeperBoss.State>
{
    private final ModelPart headMain;
    private final ModelPart leftLeg;
    private final ModelPart leftLegFront;
    private final ModelPart oxygenTank;
    private final ModelPart rightLeg;
    private final ModelPart rightLegFront;

    public ModelCreeperBoss()
    {
        super(createLayer().bakeRoot());
        this.headMain = this.root().getChild("headMain");
        this.leftLeg = this.root().getChild("leftLeg");
        this.leftLegFront = this.root().getChild("leftLegFront");
        this.oxygenTank = this.root().getChild("oxygenTank");
        this.rightLeg = this.root().getChild("rightLeg");
        this.rightLegFront = this.root().getChild("rightLegFront");
    }

    public static LayerDefinition createLayer()
    {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("neckRight", CubeListBuilder.create().texOffs(16, 20).mirror().addBox(-2.5F, -9F, -1.5F, 5, 9, 3),
                PartPose.offsetAndRotation(-3F, 10F, 0F, 0F, 0F, -1.169371F));
        root.addOrReplaceChild("neckLeft", CubeListBuilder.create().texOffs(16, 20).addBox(-2.5F, -9F, -1.5F, 5, 9, 3),
                PartPose.offsetAndRotation(3F, 10F, 0F, 0F, 0F, 1.169371F));
        root.addOrReplaceChild("headMain", CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -8F, -4F, 8, 8, 8),
                PartPose.offsetAndRotation(0F, 6F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("bodyMain", CubeListBuilder.create().texOffs(16, 16).addBox(-4F, 0F, -2F, 8, 12, 4),
                PartPose.offsetAndRotation(0F, 6F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("rightLegFront", CubeListBuilder.create().texOffs(0, 16).addBox(-2F, 0F, -2F, 4, 6, 4),
                PartPose.offsetAndRotation(-2F, 18F, -4F, 0F, 0F, 0F));
        root.addOrReplaceChild("leftLegFront", CubeListBuilder.create().texOffs(0, 16).addBox(-2F, 0F, -2F, 4, 6, 4),
                PartPose.offsetAndRotation(2F, 18F, -4F, 0F, 0F, 0F));
        root.addOrReplaceChild("rightLeg", CubeListBuilder.create().texOffs(0, 16).addBox(0F, 0F, -2F, 4, 6, 4),
                PartPose.offsetAndRotation(-4F, 18F, 4F, 0F, 0F, 0F));
        root.addOrReplaceChild("leftLeg", CubeListBuilder.create().texOffs(0, 16).addBox(-2F, 0F, -2F, 4, 6, 4),
                PartPose.offsetAndRotation(2F, 18F, 4F, 0F, 0F, 0F));
        root.addOrReplaceChild("oxygenTank", CubeListBuilder.create().texOffs(40, 0).addBox(-5F, -9F, -5F, 10, 10, 10),
                PartPose.offsetAndRotation(0F, 6F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("headLeft", CubeListBuilder.create().texOffs(0, 0).addBox(1F, -9F, -4F, 8, 8, 8),
                PartPose.offsetAndRotation(3F, 6F, 0.1F, 0F, 0F, 0.7853982F));
        root.addOrReplaceChild("headRight", CubeListBuilder.create().texOffs(0, 0).addBox(-9F, -9F, -4F, 8, 8, 8),
                PartPose.offsetAndRotation(-3F, 6F, -0.1F, 0F, 0F, -0.7853982F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(RenderCreeperBoss.State state)
    {
        super.setupAnim(state);
        this.headMain.yRot = state.yRot / Constants.RADIANS_TO_DEGREES;
        this.headMain.xRot = state.xRot / Constants.RADIANS_TO_DEGREES;
        this.oxygenTank.yRot = state.yRot / Constants.RADIANS_TO_DEGREES;
        this.oxygenTank.xRot = state.xRot / Constants.RADIANS_TO_DEGREES;
        this.rightLegFront.xRot = Mth.cos(state.walkAnimationPos * 0.6662F) * 1.4F * state.walkAnimationSpeed;
        this.leftLegFront.xRot = Mth.cos(state.walkAnimationPos * 0.6662F + (float) Math.PI) * 2F * state.walkAnimationSpeed;
        this.leftLeg.xRot = Mth.cos(state.walkAnimationPos * 0.6662F + (float) Math.PI) * 2F * state.walkAnimationSpeed;
        this.rightLeg.xRot = Mth.cos(state.walkAnimationPos * 0.6662F) * 2F * state.walkAnimationSpeed;
        this.headMain.visible = state.heads > 0;
        this.oxygenTank.visible = state.heads > 0;
        this.root().getChild("headLeft").visible = state.heads >= 3;
        this.root().getChild("neckLeft").visible = state.heads >= 3;
        this.root().getChild("headRight").visible = state.heads >= 2;
        this.root().getChild("neckRight").visible = state.heads >= 2;
    }
}
