/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.client.model;

import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public final class ModelBalloonParachute extends Model<EntityRenderState>
{
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/model/parachute/gray.png");

    public ModelBalloonParachute()
    {
        super(createLayer().bakeRoot(), RenderTypes::entityCutout);
    }

    private static LayerDefinition createLayer()
    {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("left_panel", CubeListBuilder.create().texOffs(0, 0).addBox(-20, -45, -20, 10, 2, 40),
                PartPose.offsetAndRotation(-5.85F, -11, 2, 0, 0, radians(210)));
        root.addOrReplaceChild("center_panel", CubeListBuilder.create().texOffs(0, 42).addBox(-20, -45, -20, 40, 2, 40),
                PartPose.offsetAndRotation(9, -7, 2, 0, 0, radians(180)));
        root.addOrReplaceChild("right_panel", CubeListBuilder.create().texOffs(0, 0).addBox(-20, -45, -20, 10, 2, 40),
                PartPose.offsetAndRotation(-2.15F, 4, 2, 0, 0, radians(-210)));
        for (int i = 0; i < 4; i++)
        {
            root.addOrReplaceChild("cord_" + i, CubeListBuilder.create().texOffs(100, 0).addBox(-0.5F, 0, -0.5F, 1, 40, 1),
                    PartPose.offsetAndRotation(9, 3, 2, radians(i % 2 == 0 ? 23 : -23), 0, radians(i < 2 ? 335 : -335)));
        }
        return LayerDefinition.create(mesh, 512, 256);
    }

    private static float radians(float degrees)
    {
        return (float) Math.toRadians(degrees);
    }
}
