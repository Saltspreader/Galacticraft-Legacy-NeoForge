/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.model;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public final class ModelLander extends Model<EntityRenderState>
{
    public ModelLander()
    {
        super(createLayer().bakeRoot(), RenderTypes::entityCutout);
    }

    private static LayerDefinition createLayer()
    {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("bodyMain1", CubeListBuilder.create().texOffs(125, 128).addBox(-24F, 0F, -24F, 48, 12, 48),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.3926991F, 0F));
        root.addOrReplaceChild("bodyMain2", CubeListBuilder.create().texOffs(125, 128).addBox(-24F, -0.1F, -24F, 48, 12, 48),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.3926991F, 0F));
        root.addOrReplaceChild("bodyAux1", CubeListBuilder.create().texOffs(125, 192).addBox(-13F, -5F, -34F, 26, 15, 34),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.0698132F, 0.7853982F, 0F));
        root.addOrReplaceChild("bodyAux2", CubeListBuilder.create().texOffs(125, 192).addBox(-13F, -5F, -34F, 26, 15, 34),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.0698132F, -0.7853982F, 0F));
        root.addOrReplaceChild("bodyAux3", CubeListBuilder.create().texOffs(125, 192).addBox(-13F, -5F, -34F, 26, 15, 34),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.0698132F, -2.356194F, 0F));
        root.addOrReplaceChild("bodyAux4", CubeListBuilder.create().texOffs(125, 192).addBox(-13F, -5F, -34F, 26, 15, 34),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.0698132F, 2.356194F, 0F));
        root.addOrReplaceChild("bodySupportMain1", CubeListBuilder.create().texOffs(125, 243).addBox(-19F, -7F, -19F, 38, 10, 38),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("bodySupportMain2", CubeListBuilder.create().texOffs(125, 293).addBox(-12F, -15F, -12F, 24, 15, 24),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("legStructureAux1e", CubeListBuilder.create().texOffs(0, 81).addBox(-26F, 28F, -2F, 3, 24, 3),
                PartPose.offsetAndRotation(0F, 0F, 0F, -2.551885725F, -0.553282708F, 2.236522495F));
        root.addOrReplaceChild("footBaseg", CubeListBuilder.create().texOffs(125, 81).addBox(-64F, 18.9F, -2F, 11, 6, 2),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -2.356194F, 0F));
        root.addOrReplaceChild("legStructure1i", CubeListBuilder.create().texOffs(0, 0).addBox(-27F, 33F, -3F, 5, 14, 5),
                PartPose.offsetAndRotation(0F, 0F, 0F, -2.551885725F, -0.553282708F, 2.236522495F));
        root.addOrReplaceChild("legBase1j", CubeListBuilder.create().texOffs(16, 81).addBox(-29F, 20F, -5F, 9, 10, 9),
                PartPose.offsetAndRotation(0F, 0F, 0F, -2.551885725F, -0.553282708F, 2.236522495F));
        root.addOrReplaceChild("footJointk", CubeListBuilder.create().texOffs(64, 104).addBox(-58F, 20F, -6.5F, 7, 5, 11),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -2.356194F, 0F));
        root.addOrReplaceChild("footBasel", CubeListBuilder.create().texOffs(64, 81).addBox(-62F, 23F, -8.5F, 10, 2, 15),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -2.356194F, 0F));
        root.addOrReplaceChild("legBase1n", CubeListBuilder.create().texOffs(16, 81).addBox(-29F, 20F, -5F, 9, 10, 9),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.589706510F, -0.553282427F, 0.905069939F));
        root.addOrReplaceChild("legStructureAux1s", CubeListBuilder.create().texOffs(0, 81).addBox(-26F, 28F, -2F, 3, 24, 3),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.589706510F, -0.553282427F, 0.905069939F));
        root.addOrReplaceChild("legStructure1u", CubeListBuilder.create().texOffs(0, 0).addBox(-27F, 33F, -3F, 5, 14, 5),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.589706510F, -0.553282427F, 0.905069939F));
        root.addOrReplaceChild("footJointv", CubeListBuilder.create().texOffs(64, 104).addBox(-58F, 20F, -6.5F, 7, 5, 11),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.7853982F, 0F));
        root.addOrReplaceChild("footBasew", CubeListBuilder.create().texOffs(64, 81).addBox(-62F, 23F, -8.5F, 10, 2, 15),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.7853982F, 0F));
        root.addOrReplaceChild("footBasex", CubeListBuilder.create().texOffs(125, 81).addBox(-64F, 18.9F, -2F, 11, 6, 2),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.7853982F, 0F));
        root.addOrReplaceChild("legBase1z", CubeListBuilder.create().texOffs(16, 81).addBox(-29F, 20F, -5F, 9, 10, 9),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.589706510F, 0.553282427F, 0.905069939F));
        root.addOrReplaceChild("legStructureAux1f", CubeListBuilder.create().texOffs(0, 81).addBox(-26F, 28F, -2F, 3, 24, 3),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.589706510F, 0.553282427F, 0.905069939F));
        root.addOrReplaceChild("legStructure1g", CubeListBuilder.create().texOffs(0, 0).addBox(-27F, 33F, -3F, 5, 14, 5),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.589706510F, 0.553282427F, 0.905069939F));
        root.addOrReplaceChild("footJointh", CubeListBuilder.create().texOffs(64, 104).addBox(-58F, 20F, -6.5F, 7, 5, 11),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7853982F, 0F));
        root.addOrReplaceChild("footBasei", CubeListBuilder.create().texOffs(64, 81).addBox(-62F, 23F, -8.5F, 10, 2, 15),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7853982F, 0F));
        root.addOrReplaceChild("footBasej", CubeListBuilder.create().texOffs(125, 81).addBox(-64F, 18.9F, -2F, 11, 6, 2),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7853982F, 0F));
        root.addOrReplaceChild("legBase1l", CubeListBuilder.create().texOffs(16, 81).addBox(-29F, 20F, -5F, 9, 10, 9),
                PartPose.offsetAndRotation(0F, 0F, 0F, 2.551885725F, 0.553282708F, 2.236522495F));
        root.addOrReplaceChild("legStructureAux1q", CubeListBuilder.create().texOffs(0, 81).addBox(-26F, 28F, -2F, 3, 24, 3),
                PartPose.offsetAndRotation(0F, 0F, 0F, 2.551885725F, 0.553282708F, 2.236522495F));
        root.addOrReplaceChild("legStructure1s", CubeListBuilder.create().texOffs(0, 0).addBox(-27F, 33F, -3F, 5, 14, 5),
                PartPose.offsetAndRotation(0F, 0F, 0F, 2.551885725F, 0.553282708F, 2.236522495F));
        root.addOrReplaceChild("footJointt", CubeListBuilder.create().texOffs(64, 104).addBox(-58F, 20F, -6.5F, 7, 5, 11),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.356194F, 0F));
        root.addOrReplaceChild("footBaseu", CubeListBuilder.create().texOffs(64, 81).addBox(-62F, 23F, -8.5F, 10, 2, 15),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.356194F, 0F));
        root.addOrReplaceChild("footBasev", CubeListBuilder.create().texOffs(125, 81).addBox(-64F, 18.9F, -2F, 11, 6, 2),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.356194F, 0F));
        root.addOrReplaceChild("moduleMain1", CubeListBuilder.create().texOffs(289, 166).addBox(-6F, -44F, -16F, 32, 32, 32),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("moduleMain2", CubeListBuilder.create().texOffs(249, 234).addBox(-16F, -30F, -13F, 32, 16, 26),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("moduleMainDeco", CubeListBuilder.create().texOffs(70, 300).addBox(16F, -46F, -20.9F, 5, 30, 37),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("moduleCore1", CubeListBuilder.create().texOffs(197, 293).mirror().addBox(-20F, -48F, -25F, 5, 36, 42),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("moduleCore2", CubeListBuilder.create().texOffs(197, 293).addBox(-30F, -48F, -25F, 5, 36, 42),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("moduleCore3", CubeListBuilder.create().texOffs(295, 300).addBox(-25F, -44F, -21F, 5, 28, 34),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("moduleAux1", CubeListBuilder.create().texOffs(85, 238).addBox(26F, -34F, -13F, 4, 16, 26),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("moduleAux2", CubeListBuilder.create().texOffs(0, 110).addBox(26.1F, -60F, 9F, 1, 28, 1),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("moduleAux3", CubeListBuilder.create().texOffs(17, 110).addBox(27F, -57F, -12F, 1, 23, 1),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("moduleAux4", CubeListBuilder.create().texOffs(5, 110).addBox(28F, -48F, -8F, 1, 14, 1),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("moduleAux5", CubeListBuilder.create().texOffs(5, 110).addBox(28F, -48F, -6F, 1, 14, 1),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("moduleAux6", CubeListBuilder.create().texOffs(5, 110).addBox(28F, -48F, -4F, 1, 14, 1),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("moduleAux7", CubeListBuilder.create().texOffs(11, 110).addBox(27F, -53F, 2F, 1, 19, 1),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("moduleAux8", CubeListBuilder.create().texOffs(0, 110).addBox(28.9F, -60F, 9F, 1, 28, 1),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("moduleThrusterBase1", CubeListBuilder.create().texOffs(21, 19).addBox(30F, -28F, -5F, 3, 6, 10),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("moduleThrusterBase2", CubeListBuilder.create().texOffs(50, 0).addBox(5F, -39F, -5F, 3, 5, 10),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.7853982F));
        root.addOrReplaceChild("moduleThrusterBase3", CubeListBuilder.create().texOffs(50, 0).addBox(-43F, -4F, -5F, 3, 6, 10),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.356194F));
        root.addOrReplaceChild("moduleThrusterBase4", CubeListBuilder.create().texOffs(0, 23).addBox(24F, -28F, 13.7F, 3, 6, 6),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7853982F, 0F));
        root.addOrReplaceChild("moduleThrusterBase5", CubeListBuilder.create().texOffs(0, 23).mirror().addBox(24F, -28F, -19.5F, 3, 6, 6),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.7853982F, 0F));
        root.addOrReplaceChild("moduleThrusterConeTop1", CubeListBuilder.create().texOffs(40, 9).addBox(-44F, -3F, -1F, 1, 2, 2),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.356194F));
        root.addOrReplaceChild("moduleThrusterConeTop2", CubeListBuilder.create().texOffs(30, 9).addBox(-45F, -3.5F, -1.5F, 1, 3, 3),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.356194F));
        root.addOrReplaceChild("moduleThrusterConeTop3", CubeListBuilder.create().texOffs(29, 0).addBox(-46F, -4F, -2F, 1, 4, 4),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.356194F));
        root.addOrReplaceChild("moduleThrusterConeBack1", CubeListBuilder.create().texOffs(40, 9).addBox(27F, -26F, -18.5F, 1, 2, 2),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.7853982F, 0F));
        root.addOrReplaceChild("moduleThrusterConeBack2", CubeListBuilder.create().texOffs(30, 9).addBox(28F, -26.5F, -19F, 1, 3, 3),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.7853982F, 0F));
        root.addOrReplaceChild("moduleThrusterConeBack3", CubeListBuilder.create().texOffs(29, 0).addBox(29F, -27F, -19.5F, 1, 4, 4),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.7853982F, 0F));
        root.addOrReplaceChild("moduleThrusterConeBot1", CubeListBuilder.create().texOffs(40, 9).addBox(8F, -38F, -1F, 1, 2, 2),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.7853982F));
        root.addOrReplaceChild("moduleThrusterConeBot2", CubeListBuilder.create().texOffs(30, 9).addBox(9F, -38.5F, -1.5F, 1, 3, 3),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.7853982F));
        root.addOrReplaceChild("moduleThrusterConeBot3", CubeListBuilder.create().texOffs(29, 0).addBox(10F, -39F, -2F, 1, 4, 4),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.7853982F));
        root.addOrReplaceChild("moduleThrusterConeFront1", CubeListBuilder.create().texOffs(40, 9).addBox(27F, -26F, 16.5F, 1, 2, 2),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7853982F, 0F));
        root.addOrReplaceChild("moduleThrusterConeFront2", CubeListBuilder.create().texOffs(30, 9).addBox(28F, -26.5F, 16F, 1, 3, 3),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7853982F, 0F));
        root.addOrReplaceChild("moduleThrusterConeFront3", CubeListBuilder.create().texOffs(29, 0).addBox(29F, -27F, 15.5F, 1, 4, 4),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7853982F, 0F));
        return LayerDefinition.create(mesh, 512, 512);
    }
}
