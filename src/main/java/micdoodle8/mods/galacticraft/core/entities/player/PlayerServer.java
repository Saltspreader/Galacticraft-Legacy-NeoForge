/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities.player;

import net.neoforged.neoforge.common.NeoForge;

import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import micdoodle8.mods.galacticraft.core.util.DamageSourceGC;
import micdoodle8.mods.galacticraft.core.dimension.GCDimensions;
import micdoodle8.mods.galacticraft.core.entities.EntityCelestialFake;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.planets.GCPlanetDimensions;
import micdoodle8.mods.galacticraft.planets.asteroids.items.ItemArmorAsteroids;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

public final class PlayerServer
{
    private PlayerServer()
    {
    }

    public static void register()
    {
        NeoForge.EVENT_BUS.addListener(PlayerTickEvent.Post.class, event -> {
            if (event.getEntity() instanceof ServerPlayer player && player.level().dimension().equals(GCDimensions.MOON)
                && player.getVehicle() == null && GCPlayerStats.get(player) != null)
            {
                GCPlayerHandler.updateFeet(player, player.getX() - player.xo, player.getZ() - player.zo);
            }
        });

        NeoForge.EVENT_BUS.addListener(LivingIncomingDamageEvent.class, event -> {
            if (event.getEntity() instanceof ServerPlayer player)
            {
                float amount = attackEntityFrom(player, event.getSource(), event.getAmount());
                if (amount < 0F)
                {
                    event.setCanceled(true);
                    return;
                }
                event.setAmount(amount);
            }
        });
    }

    private static float attackEntityFrom(ServerPlayer player, DamageSource par1DamageSource, float par2)
    {
        // No damage while in Celestial Selection screen
        if (player.getVehicle() instanceof EntityCelestialFake)
        {
            return -1F;
        }

        if (par1DamageSource.is(DamageTypes.FELL_OUT_OF_WORLD))
        {
            if (player.level().dimension().equals(GCPlanetDimensions.ASTEROIDS))
            {
                if (player.getY() > -120D)
                {
                    return -1F;
                }
                if (player.getY() > -180D)
                {
                    par2 /= 2;
                }
            }
        }
        else if (par1DamageSource.is(DamageTypes.FALL) || par1DamageSource.is(DamageSourceGC.SPACESHIP_CRASH))
        {
            int titaniumCount = 0;
            if (player.getInventory() != null)
            {
                for (ItemStack armorPiece : PlayerUtil.getEquippedArmor(player))
                {
                    if (armorPiece != null && armorPiece.getItem() instanceof ItemArmorAsteroids)
                    {
                        titaniumCount++;
                    }
                }
            }
            if (titaniumCount == 4)
            {
                titaniumCount = 5;
            }

            par2 *= (1 - 0.15D * titaniumCount);
        }

        return (par2 == -1F) ? -0.9999F : par2;
    }
}
