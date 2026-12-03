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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraftforge.event.ForgeEventFactory;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.item.Items;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.Level;

import net.minecraftforge.common.ForgeHooks;

import micdoodle8.mods.galacticraft.api.entity.IEntityBreathable;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;

public class EntityEvolvedSpider extends Spider implements IEntityBreathable
{

    public EntityEvolvedSpider(EntityType<? extends EntityEvolvedSpider> type, Level level)
    {
        super(type, level);
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(22.0D);
        double difficulty = 0;
        switch (this.level().getDifficulty())
        {
            case HARD:
                difficulty = 2D;
                break;
            case NORMAL:
                difficulty = 1D;
                break;
            default:
                break;
        }
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.3 + 0.05 * difficulty);
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(2D + difficulty);
        this.setHealth(this.getMaxHealth());
    }

    @Override
    public boolean canBreath()
    {
        return true;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            EntitySpawnReason reason, SpawnGroupData group)
    {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, group);
        for (Entity passenger : this.getPassengers())
        {
            if (passenger.getClass() == Skeleton.class)
            {
                passenger.stopRiding();
                passenger.discard();
                EntityEvolvedSkeleton rider = GCEntityTypes.EVOLVED_SKELETON.get().create(this.level(), EntitySpawnReason.JOCKEY);
                if (rider != null)
                {
                    rider.snapTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0F);
                    ForgeEventFactory.onFinalizeSpawn(rider, level, difficulty, EntitySpawnReason.JOCKEY, null);
                    if (!rider.isSpawnCancelled())
                    {
                        rider.startRiding(this, false, false);
                    }
                }
            }
        }
        return data;
    }

    @Override
    public void jumpFromGround()
    {
        this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, 0.52D / WorldUtil.getGravityFactor(this)));

        if (this.getDeltaMovement().y < 0.26D)
        {
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, 0.26D));
        }

        if (this.hasEffect(MobEffects.JUMP_BOOST))
        {
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, this.getDeltaMovement().y + ((this.getEffect(MobEffects.JUMP_BOOST).getAmplifier() + 1) * 0.1F)));
        }

        if (this.isSprinting())
        {
            float f = this.getYRot() / Constants.RADIANS_TO_DEGREES;
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, this.getDeltaMovement().x - (Mth.sin(f) * 0.2F)));
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, this.getDeltaMovement().z + (Mth.cos(f) * 0.2F)));
        }

        this.needsSync = true;
        ForgeHooks.onLivingJump(this);
    }

    protected void addRandomDrop()
    {
        switch (this.getRandom().nextInt(14))
        {
            case 0:
            case 1:
            case 2:
                EntityDrops.spawn(this, new ItemStack(GCItems.cheeseCurd, 1), 0);
                break;
            case 3:
            case 4:
            case 5:
                EntityDrops.spawn(this, new ItemStack(Items.FERMENTED_SPIDER_EYE, 1), 0);
                break;
            case 6:
            case 7:
                // Oxygen tank half empty or less
                EntityDrops.spawn(this, GCItemData.fromLegacyMetadata(GCItems.oxTankMedium, 1, 901 + this.getRandom().nextInt(900)), 0.0F);
                break;
            case 8:
                EntityDrops.spawn(this, new ItemStack(GCItems.oxygenGear, 1), 0);
                break;
            case 9:
                EntityDrops.spawn(this, new ItemStack(GCItems.oxygenConcentrator, 1), 0);
                break;
            default:
                if (ConfigManagerCore.challengeMobDropsAndSpawning)
                {
                    EntityDrops.spawn(this, new ItemStack(Items.NETHER_WART, 1), 0);
                }
                break;
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean wasRecentlyHit)
    {
        int lootingModifier = EntityDrops.lootingLevel(level, this, source);
        super.dropCustomDeathLoot(level, source, wasRecentlyHit);
        if (wasRecentlyHit && this.getRandom().nextFloat() < 0.025F + (float) lootingModifier * 0.02F)
        {
            this.addRandomDrop();
        }
    }
}
