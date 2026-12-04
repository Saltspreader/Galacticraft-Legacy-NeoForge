/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.client.model;

import micdoodle8.mods.galacticraft.planets.venus.client.render.entity.RenderSpiderQueen;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class ModelSpiderQueen extends EntityModel<RenderSpiderQueen.State>
{
    private static final float[] LEG_YAW = {-0.4903446F, -0.1936386F, 0.3648668F, 0.6615727F};
    private static final float HIP_ROLL = -0.7330383F;
    private final ModelPart[][] legs = new ModelPart[8][3];

    public ModelSpiderQueen()
    {
        super(createLayer().bakeRoot());
        for (int leg = 0; leg < this.legs.length; leg++)
        {
            for (int segment = 0; segment < this.legs[leg].length; segment++)
            {
                this.legs[leg][segment] = this.root().getChild("leg" + (leg + 1) + "_" + segment);
            }
        }
    }

    public static LayerDefinition createLayer()
    {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(32, 4).addBox(-4F, -4F, -8F, 8, 8, 8),
                PartPose.offsetAndRotation(0F, 20F, -3F, 0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3F, -3F, -3F, 6, 6, 10),
                PartPose.offsetAndRotation(0F, 20F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("leg1_0", CubeListBuilder.create().texOffs(28, 0).addBox(0F, -1F, -1F, 10, 2, 2),
                PartPose.offsetAndRotation(-3F, 20F, 4F, 0F, 3.631943F, -0.7330383F));
        root.addOrReplaceChild("leg1_1", CubeListBuilder.create().texOffs(28, 0).addBox(0F, -1F, -1F, 8, 2, 2),
                PartPose.offsetAndRotation(-9.7F, 13.2F, 7.6F, 0F, 3.631937F, 0.3823201F));
        root.addOrReplaceChild("leg1_2", CubeListBuilder.create().texOffs(28, 0).addBox(0F, -1F, -1F, 8, 2, 2),
                PartPose.offsetAndRotation(-16.4F, 16.2F, 11.1F, 0F, 3.631937F, 1.461656F));
        root.addOrReplaceChild("leg2_0", CubeListBuilder.create().texOffs(28, 0).addBox(0F, -1F, -1F, 10, 2, 2),
                PartPose.offsetAndRotation(3F, 20F, 4F, 0F, -0.4903446F, -0.7330383F));
        root.addOrReplaceChild("leg2_1", CubeListBuilder.create().texOffs(28, 0).addBox(0F, -1F, -1F, 8, 2, 2),
                PartPose.offsetAndRotation(9.666667F, 13.2F, 7.6F, 0F, -0.4903503F, 0.3823201F));
        root.addOrReplaceChild("leg2_2", CubeListBuilder.create().texOffs(28, 0).addBox(0F, -1F, -1F, 8, 2, 2),
                PartPose.offsetAndRotation(16.4F, 16.2F, 11.1F, 0F, -0.4903503F, 1.461656F));
        root.addOrReplaceChild("leg3_0", CubeListBuilder.create().texOffs(28, 0).addBox(0F, -1F, -1F, 10, 2, 2),
                PartPose.offsetAndRotation(-3F, 20F, 2F, 0F, 3.335237F, -0.7330383F));
        root.addOrReplaceChild("leg3_1", CubeListBuilder.create().texOffs(28, 0).addBox(0F, -1F, -1F, 8, 2, 2),
                PartPose.offsetAndRotation(-10.7F, 13.2F, 3.6F, 0F, 3.335231F, 0.3823201F));
        root.addOrReplaceChild("leg3_2", CubeListBuilder.create().texOffs(28, 0).addBox(0F, -1F, -1F, 8, 2, 2),
                PartPose.offsetAndRotation(-17.6F, 16.2F, 4.9F, 0F, 3.335231F, 1.461656F));
        root.addOrReplaceChild("leg4_0", CubeListBuilder.create().texOffs(28, 0).addBox(0F, -1F, -1F, 10, 2, 2),
                PartPose.offsetAndRotation(3F, 20F, 2F, 0F, -0.1936386F, -0.7330383F));
        root.addOrReplaceChild("leg4_1", CubeListBuilder.create().texOffs(28, 0).addBox(0F, -1F, -1F, 8, 2, 2),
                PartPose.offsetAndRotation(10.66667F, 13.2F, 3.6F, 0F, -0.1936443F, 0.3823201F));
        root.addOrReplaceChild("leg4_2", CubeListBuilder.create().texOffs(28, 0).addBox(0F, -1F, -1F, 8, 2, 2),
                PartPose.offsetAndRotation(17.6F, 16.2F, 4.9F, 0F, -0.1936443F, 1.461656F));
        root.addOrReplaceChild("leg5_0", CubeListBuilder.create().texOffs(28, 0).addBox(0F, -1F, -1F, 10, 2, 2),
                PartPose.offsetAndRotation(-3F, 20F, 0.5F, 0F, 2.7838F, -0.7330383F));
        root.addOrReplaceChild("leg5_1", CubeListBuilder.create().texOffs(28, 0).addBox(0F, -1F, -1F, 8, 2, 2),
                PartPose.offsetAndRotation(-10F, 13.2F, -2.2F, 0F, 2.783794F, 0.3823201F));
        root.addOrReplaceChild("leg5_2", CubeListBuilder.create().texOffs(28, 0).addBox(0F, -1F, -1F, 8, 2, 2),
                PartPose.offsetAndRotation(-16.5F, 16.2F, -4.7F, 0F, 2.783794F, 1.461656F));
        root.addOrReplaceChild("leg6_0", CubeListBuilder.create().texOffs(28, 0).addBox(0F, -1F, -1F, 10, 2, 2),
                PartPose.offsetAndRotation(3F, 20F, 0.5F, 0F, 0.3648668F, -0.7330383F));
        root.addOrReplaceChild("leg6_1", CubeListBuilder.create().texOffs(28, 0).addBox(0F, -1F, -1F, 8, 2, 2),
                PartPose.offsetAndRotation(10F, 13.2F, -2.2F, 0F, 0.3648611F, 0.3823201F));
        root.addOrReplaceChild("leg6_2", CubeListBuilder.create().texOffs(28, 0).addBox(0F, -1F, -1F, 8, 2, 2),
                PartPose.offsetAndRotation(16.53333F, 16.2F, -4.7F, 0F, 0.3648611F, 1.461656F));
        root.addOrReplaceChild("leg7_0", CubeListBuilder.create().texOffs(28, 0).addBox(0F, -1F, -1F, 10, 2, 2),
                PartPose.offsetAndRotation(-3F, 20F, -2F, 0F, 2.495821F, -0.7330383F));
        root.addOrReplaceChild("leg7_1", CubeListBuilder.create().texOffs(28, 0).addBox(0F, -1F, -1F, 8, 2, 2),
                PartPose.offsetAndRotation(-8.8F, 13.33333F, -6.466667F, 0F, 2.495821F, 0.4206553F));
        root.addOrReplaceChild("leg7_2", CubeListBuilder.create().texOffs(28, 0).addBox(0F, -1F, -1F, 8, 2, 2),
                PartPose.offsetAndRotation(-14.5F, 16.66667F, -10.9F, 0F, 2.495821F, 1.201406F));
        root.addOrReplaceChild("leg8_0", CubeListBuilder.create().texOffs(28, 0).addBox(0F, -1F, -1F, 10, 2, 2),
                PartPose.offsetAndRotation(3F, 20F, -2F, 0F, 0.6615727F, -0.7330383F));
        root.addOrReplaceChild("leg8_1", CubeListBuilder.create().texOffs(28, 0).addBox(0F, -1F, -1F, 8, 2, 2),
                PartPose.offsetAndRotation(8.8F, 13.33333F, -6.466667F, 0F, 0.6368846F, 0.4206553F));
        root.addOrReplaceChild("leg8_2", CubeListBuilder.create().texOffs(28, 0).addBox(0F, -1F, -1F, 8, 2, 2),
                PartPose.offsetAndRotation(14.53333F, 16.66667F, -10.9F, 0F, 0.6615671F, 1.201406F));
        root.addOrReplaceChild("rearEnd", CubeListBuilder.create().texOffs(0, 41).addBox(-6F, -7F, -6F, 12, 11, 12),
                PartPose.offsetAndRotation(0F, 20F, 13F, 0F, 0F, 0F));
        root.addOrReplaceChild("rearBack", CubeListBuilder.create().texOffs(26, 31).addBox(-5F, -6F, 6F, 10, 9, 1),
                PartPose.offsetAndRotation(0F, 20F, 13F, 0F, 0F, 0F));
        root.addOrReplaceChild("rearLeft", CubeListBuilder.create().texOffs(0, 22).addBox(6F, -6F, -5F, 1, 9, 10),
                PartPose.offsetAndRotation(0F, 20F, 13F, 0F, 0F, 0F));
        root.addOrReplaceChild("rearRight", CubeListBuilder.create().texOffs(0, 22).addBox(-7F, -6F, -5F, 1, 9, 10),
                PartPose.offsetAndRotation(0F, 20F, 13F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(RenderSpiderQueen.State state)
    {
        super.setupAnim(state);
        for (int pair = 0; pair < LEG_YAW.length; pair++)
        {
            ModelPart[] opposite = this.legs[pair * 2];
            ModelPart[] animated = this.legs[pair * 2 + 1];
            float phase = state.walkAnimationPos - pair;
            animated[0].yRot = LEG_YAW[pair] + Mth.cos(phase) * 0.2F;
            animated[0].zRot = HIP_ROLL + Math.min(0F, Mth.sin(phase)) * 0.5F;
            opposite[0].yRot = Mth.PI - animated[0].yRot;
            for (int segment = 0; segment < animated.length; segment++)
            {
                opposite[segment].zRot = -animated[segment].zRot;
            }
            positionSegments(animated);
            positionSegments(opposite);
        }
    }

    private static void positionSegments(ModelPart[] leg)
    {
        Quaternionf rotation = new Quaternionf();
        Vector3f endpoint = new Vector3f();
        for (int segment = 1; segment < leg.length; segment++)
        {
            leg[segment].xRot = leg[0].xRot;
            leg[segment].yRot = leg[0].yRot;
            ModelPart parent = leg[segment - 1];
            float length = segment == 1 ? 10F : 8F;
            // Follow the same rotation order as ModelPart when finding the rendered joint.
            rotation.rotationZYX(parent.zRot, parent.yRot, parent.xRot).transform(endpoint.set(length, 0F, 0F));
            leg[segment].setPos(parent.x + endpoint.x, parent.y + endpoint.y, parent.z + endpoint.z);
        }
    }
}
