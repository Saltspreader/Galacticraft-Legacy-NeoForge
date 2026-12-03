/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.client.model;

import micdoodle8.mods.galacticraft.planets.mars.client.render.entity.RenderSludgeling.State;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;

public final class ModelSludgeling extends EntityModel<State>
{
    private final ModelPart[] tail = new ModelPart[4];

    public ModelSludgeling()
    {
        super(createLayer().bakeRoot());
        for (int i = 0; i < this.tail.length; i++)
        {
            this.tail[i] = this.root().getChild("tail" + i);
        }
    }

    private static LayerDefinition createLayer()
    {
        MeshDefinition mesh = new MeshDefinition();
        PartPose pivot = PartPose.offset(0F, 23.5F, -2F);
        mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create().mirror().texOffs(4, 0)
            .addBox(-1F, -0.5F, -1.5F, 2, 1, 3), pivot);
        for (int i = 0; i < 4; i++)
        {
            mesh.getRoot().addOrReplaceChild("tail" + i, CubeListBuilder.create().mirror().texOffs(0, 0)
                .addBox(-0.5F, -0.3F + i * 0.2F, 1.5F + i, 1, 1, 1), pivot);
        }
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(State state)
    {
        super.setupAnim(state);
        for (int i = 0; i < this.tail.length; i++)
        {
            int amplitude = i == 0 ? 3 : 2;
            this.tail[i].yRot = Mth.cos(state.ageInTicks * 0.3F + i * 0.15F * Mth.PI) * Mth.PI * 0.025F * amplitude;
        }
    }
}
