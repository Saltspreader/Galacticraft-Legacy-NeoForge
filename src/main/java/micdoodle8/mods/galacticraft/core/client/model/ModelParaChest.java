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
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public final class ModelParaChest extends Model<EntityRenderState>
{
    public ModelParaChest()
    {
        super(canopyLayer().bakeRoot(), RenderTypes::entityCutout);
    }

    private static LayerDefinition canopyLayer()
    {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("left", CubeListBuilder.create().texOffs(0, 0).addBox(-20, -45, -20, 10, 2, 40),
            PartPose.offsetAndRotation(-5.85F, -11, 2, 0, 0, radians(210)));
        root.addOrReplaceChild("center", CubeListBuilder.create().texOffs(0, 42).addBox(-20, -45, -20, 40, 2, 40),
            PartPose.offsetAndRotation(9, -7, 2, 0, 0, radians(180)));
        root.addOrReplaceChild("right", CubeListBuilder.create().texOffs(0, 0).addBox(-20, -45, -20, 10, 2, 40),
            PartPose.offsetAndRotation(-2.15F, 4, 2, 0, 0, radians(-210)));
        addCord(root, "leftFront", 23, 335);
        addCord(root, "leftBack", -23, 335);
        addCord(root, "rightFront", 23, -335);
        addCord(root, "rightBack", -23, -335);
        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void addCord(PartDefinition root, String name, float pitch, float roll)
    {
        root.addOrReplaceChild(name, CubeListBuilder.create().texOffs(100, 0).addBox(-0.5F, 0, -0.5F, 1, 40, 1),
            PartPose.offsetAndRotation(9, 3, 2, radians(pitch), 0, radians(roll)));
    }

    public static Model<EntityRenderState> chestModel()
    {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 19).addBox(0, 0, 0, 14, 10, 14),
            PartPose.offsetAndRotation(2, 8, 8, radians(180), 0, 0));
        root.addOrReplaceChild("lid", CubeListBuilder.create().texOffs(0, 0).addBox(0, -5, -14, 14, 5, 14),
            PartPose.offsetAndRotation(2, 7, -6, radians(180), 0, 0));
        root.addOrReplaceChild("latch", CubeListBuilder.create().texOffs(0, 0).addBox(-1, -2, -15, 2, 4, 1),
            PartPose.offsetAndRotation(9, 7, -6, radians(180), 0, 0));
        return new Model<>(LayerDefinition.create(mesh, 64, 64).bakeRoot(), RenderTypes::entityCutout) {};
    }

    private static float radians(float degrees)
    {
        return (float) Math.toRadians(degrees);
    }
}
