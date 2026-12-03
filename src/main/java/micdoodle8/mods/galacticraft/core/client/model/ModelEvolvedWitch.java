/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.monster.witch.WitchModel;

public final class ModelEvolvedWitch extends WitchModel
{
    private static final float[] TUBE_Y = {4.5F, 3.5F, 2.5F, 1.5F, 0.5F, -0.5F, -1.5F, -2.5F, -3F};
    private static final float[] TUBE_Z = {6F, 7F, 7.5F, 7.5F, 7.5F, 7F, 6F, 5F, 4F};

    public ModelEvolvedWitch()
    {
        super(createLayer().bakeRoot());
    }

    public static LayerDefinition createLayer()
    {
        return WitchModel.createBodyLayer().apply(mesh -> {
            var root = mesh.getRoot();
            var head = root.getChild("head");
            root.addOrReplaceChild("tank1", CubeListBuilder.create().texOffs(52, 66)
                    .addBox(0F, 0F, 0F, 3, 7, 3), PartPose.offset(0F, 4F, 3F));
            root.addOrReplaceChild("tank2", CubeListBuilder.create().texOffs(52, 66)
                    .addBox(0F, 0F, 0F, 3, 7, 3), PartPose.offset(-3F, 4F, 3F));
            head.addOrReplaceChild("oxygenMask", CubeListBuilder.create().texOffs(24, 90)
                    .addBox(-5F, -9F, -5F, 10, 10, 10), PartPose.offset(0F, 1F, 0F));
            for (int side = 0; side < 2; side++)
            {
                float x = side == 0 ? 1F : -2F;
                for (int segment = 0; segment < TUBE_Y.length; segment++)
                {
                    root.addOrReplaceChild("tube" + (1 + side * TUBE_Y.length + segment),
                            CubeListBuilder.create().texOffs(60, 76).addBox(0F, 0F, 0F, 1F, 1F, 1F),
                            PartPose.offset(x, TUBE_Y[segment], TUBE_Z[segment]));
                }
            }
            return mesh;
        });
    }
}
