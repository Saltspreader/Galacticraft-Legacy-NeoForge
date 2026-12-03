/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities;

import micdoodle8.mods.galacticraft.core.util.EntityDrops;
import net.minecraft.server.level.ServerLevel;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;

import micdoodle8.mods.galacticraft.api.entity.IEntityBreathable;
import micdoodle8.mods.galacticraft.core.GCItems;

public class EntityEvolvedEnderman extends Enderman implements IEntityBreathable
{

    public EntityEvolvedEnderman(EntityType<? extends EntityEvolvedEnderman> type, Level world)
    {
        super(type, world);
    }

    @Override
    public boolean canBreath()
    {
        return true;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean wasRecentlyHit)
    {
        int lootingModifier = EntityDrops.lootingLevel(level, this, source);
        super.dropCustomDeathLoot(level, source, wasRecentlyHit);
        if (wasRecentlyHit && this.getRandom().nextFloat() < 0.025F + (float) lootingModifier * 0.015F)
        {
            this.addRandomDrop();
        }
    }

    protected void addRandomDrop()
    {
        switch (this.getRandom().nextInt(10))
        {
            case 0:
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
                EntityDrops.spawn(this, new ItemStack(Items.ENDER_PEARL, 1), 0);
                break;
            case 6:
                // Oxygen tank half empty or less
                EntityDrops.spawn(this, GCItemData.fromLegacyMetadata(GCItems.oxTankMedium, 1, 901 + this.getRandom().nextInt(900)), 0.0F);
                break;
            case 7:
            case 8:
                EntityDrops.spawn(this, new ItemStack(Items.ENDER_EYE, 1), 0);
                break;
            case 9:
                EntityDrops.spawn(this, new ItemStack(GCItems.oxygenConcentrator, 1), 0);
                break;
            case 10:
                EntityDrops.spawn(this, new ItemStack(GCItems.oxMask, 1), 0);
                break;
        }
    }
}
