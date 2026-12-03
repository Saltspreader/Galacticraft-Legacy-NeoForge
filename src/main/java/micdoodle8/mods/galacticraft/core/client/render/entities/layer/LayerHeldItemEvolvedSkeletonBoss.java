/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.render.entities.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import micdoodle8.mods.galacticraft.core.client.model.ModelEvolvedSkeletonBoss;
import micdoodle8.mods.galacticraft.core.client.render.entities.RenderEvolvedSkeletonBoss;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.HumanoidArm;

public final class LayerHeldItemEvolvedSkeletonBoss extends RenderLayer<RenderEvolvedSkeletonBoss.State, ModelEvolvedSkeletonBoss>
{
    public LayerHeldItemEvolvedSkeletonBoss(RenderEvolvedSkeletonBoss renderer)
    {
        super(renderer);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, RenderEvolvedSkeletonBoss.State state,
        float yaw, float pitch)
    {
        if (state.throwPhase != 0 || state.isInvisible)
        {
            return;
        }
        this.getParentModel().setupAnim(state);
        this.submitBow(pose, collector, light, state.leftBow, HumanoidArm.LEFT);
        this.submitBow(pose, collector, light, state.rightBow, HumanoidArm.RIGHT);
    }

    private void submitBow(PoseStack pose, SubmitNodeCollector collector, int light, ItemStackRenderState bow, HumanoidArm arm)
    {
        pose.pushPose();
        try
        {
            this.getParentModel().translateToArm(arm, pose);
            if (arm == HumanoidArm.RIGHT)
            {
                pose.rotateDegrees(Axis.XP, -90F);
                pose.rotateDegrees(Axis.YP, 180F);
                pose.translate(0.05F, 0.125F, -1.525F);
            }
            else
            {
                pose.translate(0.025F, 1.525F, -0.125F);
            }
            bow.submit(pose, collector, light, OverlayTexture.NO_OVERLAY, 0);
        }
        finally
        {
            pose.popPose();
        }
    }
}
