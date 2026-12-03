/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.util;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.event.ForgeEventFactory;

public final class EntityDrops
{
    private EntityDrops()
    {
    }

    public static ItemEntity spawn(Entity entity, ItemStack stack, float yOffset)
    {
        return entity.level() instanceof ServerLevel level ? entity.spawnAtLocation(level, stack, yOffset) : null;
    }

    public static int lootingLevel(ServerLevel level, LivingEntity victim, DamageSource source)
    {
        int looting = 0;
        if (source.getEntity() instanceof LivingEntity attacker)
        {
            var enchantment = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.LOOTING);
            looting = enchantment.map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, attacker.getMainHandItem())).orElse(0);
        }
        return Math.max(0, ForgeEventFactory.fireLootingLevel(victim, source, looting).getLootingLevel());
    }
}
