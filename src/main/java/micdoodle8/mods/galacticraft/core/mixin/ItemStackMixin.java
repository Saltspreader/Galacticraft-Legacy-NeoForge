/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.mixin;

import java.util.function.Consumer;

import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerHandler;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
abstract class ItemStackMixin
{
    @Inject(method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V",
        at = @At("HEAD"), cancellable = true)
    private void galacticraft$protectEquippedArmor(int amount, ServerLevel level, LivingEntity owner,
        Consumer<ItemStack> onBreak, CallbackInfo callback)
    {
        if (amount <= 0 || !(owner instanceof ServerPlayer player) || !GCPlayerHandler.hasShieldController(GCPlayerStats.get(player)))
        {
            return;
        }

        for (EquipmentSlot slot : EquipmentSlot.values())
        {
            if (slot.isArmor() && player.getItemBySlot(slot) == (Object) this)
            {
                callback.cancel();
                return;
            }
        }
    }
}
