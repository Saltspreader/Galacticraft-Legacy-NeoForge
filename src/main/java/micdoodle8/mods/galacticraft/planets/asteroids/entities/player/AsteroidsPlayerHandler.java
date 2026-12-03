/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.entities.player;

import net.neoforged.neoforge.common.NeoForge;

import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import micdoodle8.mods.galacticraft.planets.asteroids.ConfigManagerAsteroids;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntityAstroMiner;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntitySmallAsteroid;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public class AsteroidsPlayerHandler
{
    public static void register()
    {
        AsteroidsPlayerHandler handler = new AsteroidsPlayerHandler();
        NeoForge.EVENT_BUS.addListener(PlayerTickEvent.Post.class, event -> {
            if (event.getEntity() instanceof ServerPlayer player)
            {
                handler.onPlayerUpdate(player);
            }
        });
    }

    public void onPlayerUpdate(ServerPlayer player)
    {
        if (!ConfigManagerAsteroids.disableSmallAsteroids)
        {
            if (EntityAstroMiner.isAsteroids(player.level()))
            {
                final int f = 50;

                if (player.level().getRandom().nextInt(f) == 0 && player.getY() < 260D)
                {
                    final Player closestPlayer = player.level().getNearestPlayer(player, 100);

                    if (closestPlayer == null || closestPlayer.getId() <= player.getId())
                    {
                        double x, y, z;
                        double motX, motY, motZ;
                        double r = player.level().getRandom().nextInt(60) + 30D;
                        double theta = Math.PI * 2.0 * player.level().getRandom().nextDouble();
                        x = player.getX() + Math.cos(theta) * r;
                        y = player.getY() + player.level().getRandom().nextInt(5);
                        z = player.getZ() + Math.sin(theta) * r;
                        motX = (player.getX() - x + (player.level().getRandom().nextDouble() - 0.5) * 40) / 400.0F;
                        motY = (player.level().getRandom().nextDouble() - 0.5) * 0.4;
                        motZ = (player.getZ() - z + (player.level().getRandom().nextDouble() - 0.5) * 40) / 400.0F;

                        final EntitySmallAsteroid smallAsteroid = new EntitySmallAsteroid(player.level());
                        smallAsteroid.setPos(x, y, z);
                        smallAsteroid.setDeltaMovement(smallAsteroid.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, motX));
                        smallAsteroid.setDeltaMovement(smallAsteroid.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, motY));
                        smallAsteroid.setDeltaMovement(smallAsteroid.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, motZ));
                        smallAsteroid.spinYaw = player.level().getRandom().nextFloat() * 4;
                        smallAsteroid.spinPitch = player.level().getRandom().nextFloat() * 2;

                        player.level().addFreshEntity(smallAsteroid);
                    }
                }
            }
        }
    }
}
