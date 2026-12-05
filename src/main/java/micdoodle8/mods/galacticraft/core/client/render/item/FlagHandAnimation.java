/*
 * Copyright (c) 2023 Team Galacticraft
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.render.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.items.ItemFlag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

public final class FlagHandAnimation implements IClientItemExtensions
{
    // Both first-person display transforms in flag.json resolve to this yaw after hand mirroring.
    private static final float MODEL_YAW = 26F;

    public static void register(IEventBus modBus)
    {
        modBus.addListener(RegisterClientExtensionsEvent.class, event -> event.registerItem(new FlagHandAnimation(), GCItems.FLAG.get()));
    }

    @Override
    public boolean applyForgeHandTransform(PoseStack pose, PlayerRenderState playerState, HumanoidArm arm,
        ItemStack flag, float partialTick, float equipProgress, float swingProgress)
    {
        var player = Minecraft.getInstance().player;
        if (player == null || !player.isUsingItem())
        {
            return false;
        }

        InteractionHand hand = arm == player.getMainArm() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (player.getUsedItemHand() != hand || !ItemStack.isSameItemSameComponents(flag, player.getUseItem()))
        {
            return false;
        }

        int heldTicks = player.getTicksUsingItem();
        float pitch = Mth.lerp(partialTick, windupPitch(heldTicks), windupPitch(heldTicks + 1));

        // Restore the vanilla equip translation before pitching the flag around the hand.
        float armSign = arm == HumanoidArm.RIGHT ? 1F : -1F;
        pose.translate(armSign * 0.56F, -0.52F - equipProgress * 0.6F, -0.72F);
        pose.rotateDegrees(Axis.YP, MODEL_YAW);
        pose.rotateDegrees(Axis.XP, pitch);
        pose.rotateDegrees(Axis.YP, -MODEL_YAW);
        return true;
    }

    private static float windupPitch(int heldTicks)
    {
        float progress = Math.clamp(heldTicks / (float) ItemFlag.PLACEMENT_WINDUP_TICKS, 0F, 1F);
        return 75F * (progress * progress + 2F * progress) / 3F;
    }
}
