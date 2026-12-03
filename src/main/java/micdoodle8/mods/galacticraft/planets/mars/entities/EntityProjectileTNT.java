/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.entities;

import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import micdoodle8.mods.galacticraft.core.util.DamageSourceGC;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class EntityProjectileTNT extends Fireball
{
    public EntityProjectileTNT(EntityType<? extends EntityProjectileTNT> type, Level level)
    {
        super(type, level);
    }

    public EntityProjectileTNT(Level level, LivingEntity owner, Vec3 direction)
    {
        super(GCEntityTypes.PROJECTILE_TNT.get(), owner, direction, level);
        this.setItem(new ItemStack(Items.TNT));
    }

    @Override
    public boolean isOnFire()
    {
        return false;
    }

    @Override
    protected void onHit(HitResult hit)
    {
        super.onHit(hit);
        if (this.level() instanceof ServerLevel level)
        {
            if (hit instanceof EntityHitResult target && !(target.getEntity() instanceof Creeper))
            {
                float damage = switch (level.getDifficulty())
                {
                    case HARD -> 12F;
                    case NORMAL -> 9F;
                    default -> 6F;
                };
                // The boss is fire immune, but direct hits from reflected bombs are its intended weakness.
                var damageType = target.getEntity() instanceof EntityCreeperBoss ? DamageTypes.MOB_PROJECTILE : DamageTypes.FIREBALL;
                target.getEntity().hurtServer(level, DamageSourceGC.source(level, damageType, this, this.getOwner()), damage);
            }
            level.explode(null, this.getX(), this.getY(), this.getZ(), 1F, Level.ExplosionInteraction.MOB);
            this.discard();
        }
    }

    @Override
    public boolean isPickable()
    {
        return true;
    }
}
