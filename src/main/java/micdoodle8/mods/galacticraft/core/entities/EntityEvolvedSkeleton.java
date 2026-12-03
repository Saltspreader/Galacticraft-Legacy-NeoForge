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
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Items;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import micdoodle8.mods.galacticraft.core.util.GCMath;
import net.minecraft.world.level.Level;

import net.neoforged.neoforge.common.CommonHooks;

import micdoodle8.mods.galacticraft.api.entity.IEntityBreathable;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;

public class EntityEvolvedSkeleton extends Skeleton implements IEntityBreathable, ITumblable
{

    private static final EntityDataAccessor<Float> SPIN_PITCH = SynchedEntityData.defineId(EntityEvolvedSkeleton.class, EntityDataSerializers.FLOAT);
    private float tumbling = 0F;
    private float tumbleAngle = 0F;

    public EntityEvolvedSkeleton(EntityType<? extends EntityEvolvedSkeleton> type, Level level)
    {
        super(type, level);
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(25);
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.35F);
        this.setHealth(this.getMaxHealth());
    }

    @Override
    public boolean canBreath()
    {
        return true;
    }

    @Override
    public void jumpFromGround()
    {
        this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, 0.45D / WorldUtil.getGravityFactor(this)));
        if (this.getDeltaMovement().y < 0.24D)
        {
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, 0.24D));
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
        CommonHooks.onLivingJump(this);
    }

    protected void addRandomDrop()
    {
        int r = this.getRandom().nextInt(12);
        switch (r)
        {
            case 0:
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
                EntityDrops.spawn(this, new ItemStack(GCBlocks.oxygenPipe), 0.0F);
                break;
            case 6:
                // Oxygen tank half empty or less
                EntityDrops.spawn(this, GCItemData.fromLegacyMetadata(GCItems.oxTankMedium, 1, 901 + this.getRandom().nextInt(900)), 0.0F);
                break;
            case 7:
            case 8:
                EntityDrops.spawn(this, new ItemStack(GCItems.canister, 1), 0);
                break;
            default:
                if (ConfigManagerCore.challengeMobDropsAndSpawning)
                    EntityDrops.spawn(this, new ItemStack(Items.PUMPKIN_SEEDS, 1), 0);
                break;
        }
    }

    @Override
    protected void dropFromLootTable(ServerLevel level, DamageSource source, boolean wasRecentlyHit)
    {
        int lootingModifier = EntityDrops.lootingLevel(level, this, source);
        this.dropFewItems(wasRecentlyHit, lootingModifier);
    }

    private void dropFewItems(boolean wasRecentlyHit, int lootingModifier)
    {
        Item item = Items.BONE;

        int j = this.getRandom().nextInt(3);

        if (item != null)
        {
            if (lootingModifier > 0)
            {
                j += this.getRandom().nextInt(lootingModifier + 1);
            }

            for (int k = 1; k < j; ++k)
            {
                EntityDrops.spawn(this, new ItemStack(item, 1), 0);
            }
        }

        j = this.getRandom().nextInt(3 + lootingModifier);
        if (j > 1)
            EntityDrops.spawn(this, new ItemStack(Items.BONE, 1), 0);

        // Drop lapis as semi-rare drop if player hit and if dropping bones
        if (wasRecentlyHit && (ConfigManagerCore.challengeMobDropsAndSpawning) && j > 1 && this.getRandom().nextInt(12) <= lootingModifier)
            EntityDrops.spawn(this, new ItemStack(Items.LAPIS_LAZULI), 0.0F);

        if (wasRecentlyHit && this.getRandom().nextFloat() < 0.025F + (float) lootingModifier * 0.02F)
        {
            this.addRandomDrop();
        }
    }

    @Override
    public void setTumbling(float value)
    {
        if (value != 0F)
        {
            if (this.tumbling == 0F)
                this.tumbling = (this.level().getRandom().nextFloat() + 0.5F) * value;
        } else
            this.tumbling = 0F;
    }

    @Override
    public void baseTick()
    {
        super.baseTick();
        if (!this.isRemoved())
        {
            if (this.tumbling != 0F)
            {
                if (this.onGround())
                {
                    this.tumbling = 0F;
                }
            }

            if (!this.level().isClientSide())
            {
                this.setSpinPitch(this.tumbling);
            } else
            {
                this.tumbling = this.getSpinPitch();
                this.tumbleAngle -= this.tumbling;
                if (this.tumbling == 0F && this.tumbleAngle != 0F)
                {
                    this.tumbleAngle *= 0.8F;
                    if (Math.abs(this.tumbleAngle) < 1F)
                        this.tumbleAngle = 0F;
                }
            }
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
        super.defineSynchedData(builder);
        builder.define(SPIN_PITCH, 0.0F);
    }

    @Override
    public void readAdditionalSaveData(ValueInput nbt)
    {
        super.readAdditionalSaveData(nbt);
        this.tumbling = nbt.getFloatOr("tumbling", 0.0F);
    }

    @Override
    public void addAdditionalSaveData(ValueOutput nbt)
    {
        super.addAdditionalSaveData(nbt);
        nbt.putFloat("tumbling", this.tumbling);
    }

    public float getSpinPitch()
    {
        return this.getEntityData().get(SPIN_PITCH);
    }

    public void setSpinPitch(float pitch)
    {
        this.getEntityData().set(SPIN_PITCH, pitch);
    }

    @Override
    public float getTumbleAngle(float partial)
    {
        float angle = this.tumbleAngle - partial * this.tumbling;
        if (angle > 360F)
        {
            this.tumbleAngle -= 360F;
            angle -= 360F;
        }
        if (angle < 0F)
        {
            this.tumbleAngle += 360F;
            angle += 360F;
        }
        return angle;
    }

    @Override
    public float getTumbleAxisX()
    {
        double velocity2 = this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().z * this.getDeltaMovement().z;
        if (velocity2 == 0D)
            return 1F;
        return (float) (this.getDeltaMovement().z / GCMath.sqrt(velocity2));
    }

    @Override
    public float getTumbleAxisZ()
    {
        double velocity2 = this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().z * this.getDeltaMovement().z;
        if (velocity2 == 0D)
            return 0F;
        return (float) (this.getDeltaMovement().x / GCMath.sqrt(velocity2));
    }
}
