/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.model.block;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public final class ModelTreasureChest extends Model<ModelTreasureChest.Animation>
{
    private final ModelPart lid;
    private final ModelPart latch;
    private final ModelPart key;

    public ModelTreasureChest()
    {
        super(createLayer().bakeRoot(), RenderTypes::entityCutout);
        this.lid = this.root().getChild("lid");
        this.latch = this.root().getChild("latch");
        this.key = this.root().getChild("key");
    }

    private static LayerDefinition createLayer()
    {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 19)
            .addBox(1, 6, 1, 14, 10, 14), PartPose.ZERO);
        root.addOrReplaceChild("lid", CubeListBuilder.create().texOffs(0, 0)
            .addBox(0, -5, -14, 14, 5, 14), PartPose.offset(1, 7, 15));
        root.addOrReplaceChild("latch", CubeListBuilder.create().texOffs(0, 0)
            .addBox(-1, -2, -15, 2, 4, 1), PartPose.offset(8, 7, 15));
        root.addOrReplaceChild("lock", CubeListBuilder.create().texOffs(0, 0)
            .addBox(-2, -2.05F, -15.1F, 4, 4, 1), PartPose.offset(8, 7, 15));
        root.addOrReplaceChild("key", CubeListBuilder.create().mirror()
            .texOffs(0, 43).addBox(-4.5F, -1, -0.5F, 3, 3, 1)
            .texOffs(9, 43).addBox(-1.5F, -0.5F, -0.5F, 1, 2, 1)
            .texOffs(14, 43).addBox(-0.5F, 0, -0.5F, 11, 1, 1)
            .texOffs(39, 43).addBox(6, 1, -0.5F, 4, 1, 1)
            .texOffs(50, 43).addBox(7, 2, -0.5F, 3, 1, 1),
            PartPose.offsetAndRotation(8, 7, -2, 0, (float) (Math.PI * 1.5), 0));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(Animation animation)
    {
        this.resetPose();
        this.lid.xRot = animation.lidAngle();
        this.latch.xRot = animation.lidAngle();
        this.key.xRot = -animation.lidAngle();
        this.key.visible = !animation.locked();
    }

    public record Animation(float lidAngle, boolean locked)
    {
    }
}
