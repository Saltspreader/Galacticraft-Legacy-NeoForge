/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;


public class EntityAIThrowPlayer extends Goal
{

    EntitySkeletonBoss skeletonBoss;

    Player targetPlayer;

    public EntityAIThrowPlayer(EntitySkeletonBoss boss)
    {
        this.skeletonBoss = boss;
        this.setFlags(java.util.EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse()
    {
        final Player player = this.skeletonBoss.level().getNearestPlayer(this.skeletonBoss, 5.0F);

        if (player == null)
        {
            return false;
        } else
        {
            this.targetPlayer = player;
            return true;
        }
    }

    @Override
    public void start()
    {
        this.skeletonBoss.setTarget(this.targetPlayer);

        // if (this.skeletonBoss.getDistanceToEntity(this.targetPlayer) <= 5.0F)
        {
            double d0 = this.skeletonBoss.getX() - this.targetPlayer.getX();
            double d1;

            for (d1 = this.skeletonBoss.getZ() - this.targetPlayer.getZ(); d0 * d0 + d1 * d1 < 1.0E-4D; d1 = (Math.random() - Math.random()) * 0.01D)
            {
                d0 = (Math.random() - Math.random()) * 0.01D;
            }

            this.targetPlayer.indicateDamage(d0, d1);

            this.targetPlayer.knockback(20, d0, d1, this.skeletonBoss.damageSources().mobAttack(this.skeletonBoss), 0F);
        }

        super.start();
    }
}
