/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.model.block;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public final class ModelSolarPanel extends Model<Void>
{
    public ModelSolarPanel(boolean pole)
    {
        super(createLayer(pole).bakeRoot(), RenderTypes::entityCutout);
    }

    private static LayerDefinition createLayer(boolean pole)
    {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        if (pole)
        {
            root.addOrReplaceChild("pole", CubeListBuilder.create().mirror().texOffs(94, 50)
                .addBox(-1.5F, 0, -1.5F, 3, 24, 3), PartPose.ZERO);
        }
        else
        {
            CubeListBuilder panel = CubeListBuilder.create().mirror().texOffs(0, 0)
                .addBox(-23, -0.5F, -23, 46, 1, 46);
            for (int x : new int[] {-24, -9, 8, 23})
            {
                panel.texOffs(0, 48).addBox(x, -1.111F, -23, 1, 1, 46);
            }
            for (float z : new float[] {-24, -0.5F, 23})
            {
                panel.texOffs(94, 48).addBox(-24, -1.1F, z, 48, 1, 1);
            }
            root.addOrReplaceChild("panel", panel, PartPose.ZERO);
        }
        return LayerDefinition.create(mesh, 256, 128);
    }
}
