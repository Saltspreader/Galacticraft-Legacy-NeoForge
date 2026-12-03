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
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.SwellGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

import net.neoforged.neoforge.common.CommonHooks;

import micdoodle8.mods.galacticraft.api.entity.IEntityBreathable;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;

public class EntityEvolvedCreeper extends Creeper implements IEntityBreathable
{

    private static final EntityDataAccessor<Boolean> IS_CHILD = SynchedEntityData.defineId(EntityEvolvedCreeper.class, EntityDataSerializers.BOOLEAN);
    private static final AttributeModifier babySpeedBoostModifier = new AttributeModifier(Identifier.fromNamespaceAndPath("galacticraftcore", "baby_creeper_speed"), 0.5D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);

    public EntityEvolvedCreeper(Level par1World)
    {
        this(GCEntityTypes.EVOLVED_CREEPER.get(), par1World);
    }

    public EntityEvolvedCreeper(EntityType<? extends EntityEvolvedCreeper> type, Level level)
    {
        super(type, level);
        this.goalSelector.removeAllGoals(goal -> true);
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new SwellGoal(this));
        this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Ocelot.class, 6.0F, 1.0D, 1.2D));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
    }

    public static AttributeSupplier.Builder createAttributes()
    {
        return Creeper.createAttributes().add(Attributes.MAX_HEALTH, 25D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
        super.defineSynchedData(builder);
        builder.define(IS_CHILD, false);
    }

    @Override
    public void addAdditionalSaveData(ValueOutput nbt)
    {
        super.addAdditionalSaveData(nbt);

        if (this.isBaby())
        {
            nbt.putBoolean("IsBaby", true);
        }
    }

    @Override
    public void readAdditionalSaveData(ValueInput nbt)
    {
        super.readAdditionalSaveData(nbt);

        this.setBaby(nbt.getBooleanOr("IsBaby", false));
    }

    @Override
    public boolean canBreath()
    {
        return true;
    }

    @Override
    public boolean isBaby()
    {
        return this.getEntityData().get(IS_CHILD);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key)
    {
        super.onSyncedDataUpdated(key);
        if (IS_CHILD.equals(key))
        {
            this.refreshDimensions();
        }
    }

    @Override
    protected int getBaseExperienceReward(ServerLevel level)
    {
        int experience = super.getBaseExperienceReward(level);
        return this.isBaby() ? experience * 5 / 2 : experience;
    }

    @Override
    public void setBaby(boolean baby)
    {
        this.getEntityData().set(IS_CHILD, baby);
        if (!this.level().isClientSide())
        {
            AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
            speed.removeModifier(babySpeedBoostModifier.id());
            if (baby)
            {
                speed.addTransientModifier(babySpeedBoostModifier);
            }
        }
    }

    @Override
    public void jumpFromGround()
    {
        this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, 0.45D / WorldUtil.getGravityFactor(this)));
        if (this.getDeltaMovement().y < 0.22D)
        {
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, 0.22D));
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

    private Item getDropItem()
    {
        if (this.isOnFire())
        {
            return Items.BLAZE_ROD;
        }
        return Items.REDSTONE;
    }

    protected void addRandomDrop()
    {
        switch (this.getRandom().nextInt(12))
        {
            case 0:
            case 1:
            case 2:
            case 3:
                EntityDrops.spawn(this, new ItemStack(Blocks.SAND), 0.0F);
                break;
            case 4:
            case 5:
                // Oxygen tank half empty or less
                EntityDrops.spawn(this, GCItemData.fromLegacyMetadata(GCItems.oxTankMedium, 1, 901 + this.getRandom().nextInt(900)), 0.0F);
                break;
            case 6:
                EntityDrops.spawn(this, new ItemStack(GCItems.oxygenGear, 1), 0);
                break;
            case 7:
            case 8:
                EntityDrops.spawn(this, new ItemStack(Blocks.ICE), 0.0F);
                break;
            default:
                if (ConfigManagerCore.challengeMobDropsAndSpawning)
                    EntityDrops.spawn(this, new ItemStack(Items.SUGAR_CANE, 1), 0);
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
        int count = this.getRandom().nextInt(3) + this.getRandom().nextInt(lootingModifier + 1);
        if (count > 0)
        {
            EntityDrops.spawn(this, new ItemStack(this.getDropItem(), count), 0);
        }

        if (wasRecentlyHit && this.getRandom().nextFloat() < 0.025F + (float) lootingModifier * 0.02F)
        {
            this.addRandomDrop();
        }
    }
}
