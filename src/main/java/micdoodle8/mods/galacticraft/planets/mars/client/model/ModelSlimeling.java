/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.client.model;
import micdoodle8.mods.galacticraft.planets.mars.client.render.entity.RenderSlimeling.State;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;

public final class ModelSlimeling extends EntityModel<State>
{
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart tail1;
    private final ModelPart tail2;
    private final ModelPart tail3;

    public ModelSlimeling()
    {
        super(createLayer().bakeRoot());
        ModelPart body = this.root().getChild("body");
        this.neck = body.getChild("neck");
        this.head = this.neck.getChild("head");
        this.tail1 = body.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
        this.tail3 = this.tail2.getChild("tail3");
    }

    private static LayerDefinition createLayer()
    {
        MeshDefinition mesh = new MeshDefinition();
        var body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create().mirror().texOffs(82, 0)
            .addBox(-5F, -5F, -5F, 10, 10, 10), PartPose.offset(0, 17.6F, 0));
        var neck = body.addOrReplaceChild("neck", CubeListBuilder.create().mirror().texOffs(122, 0)
            .addBox(-4.5F, -9.5F, -2F, 9, 9, 8), PartPose.ZERO);
        neck.addOrReplaceChild("head", CubeListBuilder.create().mirror().texOffs(156, 0)
            .addBox(-3.5F, -14.7F, 1.5F, 7, 7, 7), PartPose.ZERO);
        var tail1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().mirror().texOffs(48, 0)
            .addBox(-4.5F, -2F, -10F, 9, 7, 8), PartPose.ZERO);
        var tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create().mirror().texOffs(20, 0)
            .addBox(-3.5F, 0F, -14F, 7, 5, 7), PartPose.ZERO);
        tail2.addOrReplaceChild("tail3", CubeListBuilder.create().mirror().texOffs(0, 0)
            .addBox(-2.5F, 2F, -16F, 5, 3, 5), PartPose.ZERO);
        return LayerDefinition.create(mesh, 256, 128);
    }

    @Override
    public void setupAnim(State state)
    {
        super.setupAnim(state);
        float phase = state.walkAnimationPos * 0.6662F;
        float swing = Mth.cos(phase) * 0.2F * state.walkAnimationSpeed;
        float offset = Mth.cos(phase * 0.5F) * state.walkAnimationSpeed;
        this.tail1.yRot = this.tail2.yRot = this.tail3.yRot = swing;
        this.tail1.z = this.tail2.z = this.tail3.z = offset * 3.2F;
        this.neck.z = this.head.z = offset * -1.6F;
    }
}
