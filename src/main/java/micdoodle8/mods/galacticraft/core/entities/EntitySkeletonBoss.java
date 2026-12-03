/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities;

import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import net.minecraft.world.entity.EntityType;
import micdoodle8.mods.galacticraft.core.util.EntityDrops;
import net.minecraft.server.level.ServerLevel;
import java.util.List;
import net.minecraft.util.RandomSource;

import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.Items;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import micdoodle8.mods.galacticraft.core.util.GCMath;
import net.minecraft.world.BossEvent;
import net.minecraft.world.level.Level;

import micdoodle8.mods.galacticraft.core.network.GalacticraftChannelHandler.TargetPoint;

import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.entity.IEntityBreathable;
import micdoodle8.mods.galacticraft.api.entity.IIgnoreShift;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.advancement.GCTriggers;
import micdoodle8.mods.galacticraft.core.client.sounds.GCSounds;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class EntitySkeletonBoss extends EntityBossBase implements IEntityBreathable, RangedAttackMob, IIgnoreShift
{

    protected long ticks = 0;
    private static final ItemStack defaultHeldItem = new ItemStack(Items.BOW, 1);

    public int throwTimer;
    public int postThrowDelay = 20;
    public Entity thrownEntity;
    public Entity targetEntity;

    public EntitySkeletonBoss(Level par1World)
    {
        this(GCEntityTypes.SKELETON_BOSS.get(), par1World);
    }

    public EntitySkeletonBoss(EntityType<? extends EntitySkeletonBoss> type, Level level)
    {
        super(type, level);
        double difficulty = 0;
        switch (this.level().getDifficulty())
        {
            case HARD:
                difficulty = 2D;
                break;
            case NORMAL:
                difficulty = 1D;
                break;
        }
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(150.0F * ConfigManagerCore.dungeonBossHealthMod);
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.25D + 0.075 * difficulty);
        this.setHealth(this.getMaxHealth());
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new EntityAIArrowAttack(this, 1.0D, 25, 10.0F));
        this.goalSelector.addGoal(2, new RandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false, true));
    }

    @Override
    protected void tickDeath()
    {
        super.tickDeath();

        if (!this.level().isClientSide())
        {
            if (this.deathTicks == 100)
            {
                GalacticraftCore.packetPipeline.sendToAllAround(new PacketSimple(PacketSimple.EnumSimplePacket.C_PLAY_SOUND_BOSS_DEATH, GCCoreUtil.getDimensionID(this.level()), new Object[]
                {1.5F}), new TargetPoint(GCCoreUtil.getDimensionID(this.level()), this.getX(), this.getY(), this.getZ(), 40.0D));
            }
        }
    }

    @Override
    public boolean isInWater()
    {
        return false;
    }

    @Override
    public Vec3 getPassengerRidingPosition(Entity passenger)
    {
        final double offsetX = Math.sin(-this.getYHeadRot() / Constants.RADIANS_TO_DEGREES_D);
        final double offsetZ = Math.cos(this.getYHeadRot() / Constants.RADIANS_TO_DEGREES_D);
        final double offsetY = 2 * Math.cos((this.throwTimer + this.postThrowDelay) * 0.05F);

        return this.position().add(offsetX, this.getBbHeight() * 0.75D + offsetY, offsetZ);
    }

    @Override
    public void knockback(double strength, double x, double z, DamageSource source, float resistance, boolean support)
    {
    }

    @Override
    public void playerTouch(Player entityPlayer)
    {
        if (!this.isNoAi() && this.getPassengers().isEmpty() && this.postThrowDelay == 0 && this.throwTimer == 0 && entityPlayer.equals(this.targetEntity) && this.deathTicks == 0)
        {
            if (!this.level().isClientSide())
            {
                GalacticraftCore.packetPipeline.sendToAllAround(new PacketSimple(EnumSimplePacket.C_PLAY_SOUND_BOSS_LAUGH, GCCoreUtil.getDimensionID(this.level()), new Object[]
                {}), new TargetPoint(GCCoreUtil.getDimensionID(this.level()), this.getX(), this.getY(), this.getZ(), 40.0D));
                entityPlayer.startRiding(this);
            }

            this.throwTimer = 40;
        }

        super.playerTouch(entityPlayer);
    }

    @Override
    public boolean isPushable()
    {
        return false;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn)
    {
        this.playSound(GCSounds.bossOoh, this.getSoundVolume(), this.getVoicePitch() + 1.0F);
        return null;
    }

    @Override
    protected SoundEvent getDeathSound()
    {
        return null;
    }

//    @Override
//    @SideOnly(Side.CLIENT)
//    public ItemStack getHeldItem()
//    {
//        return EntitySkeletonBoss.defaultHeldItem;
//    }

    @Override
    public void aiStep()
    {
        this.ticks++;

        if (this.level() instanceof ServerLevel level)
        {
            for (ServerPlayer player : level.players())
            {
                if (!player.isSpectator() && this.distanceToSqr(player) < 400)
                {
                    GCTriggers.FIND_MOON_BOSS.get().trigger(player);
                }
            }
        }

        final Player player = this.level().getNearestPlayer(this.getX(), this.getY(), this.getZ(), 20.0, false);

        if (player != null && !player.equals(this.targetEntity))
        {
            if (this.distanceToSqr(player) < 400.0D)
            {
                this.getNavigation().createPath(player, 0);
                this.targetEntity = player;
            }
        } else
        {
            this.targetEntity = null;
        }

        if (this.throwTimer > 0)
        {
            this.throwTimer--;
        }

        if (this.postThrowDelay > 0)
        {
            this.postThrowDelay--;
        }

        if (!this.getPassengers().isEmpty() && this.throwTimer == 0)
        {
            this.postThrowDelay = 20;

            this.thrownEntity = this.getPassengers().get(0);

            if (!this.level().isClientSide())
            {
                this.ejectPassengers();
            }
        }

        if (this.thrownEntity != null && this.postThrowDelay == 18)
        {
            double d0 = this.getX() - this.thrownEntity.getX();
            double d1;

            for (d1 = this.getZ() - this.thrownEntity.getZ(); d0 * d0 + d1 * d1 < 1.0E-4D; d1 = (Math.random() - Math.random()) * 0.01D)
            {
                d0 = (Math.random() - Math.random()) * 0.01D;
            }

            if (!this.level().isClientSide())
            {
                GalacticraftCore.packetPipeline.sendToAllAround(new PacketSimple(EnumSimplePacket.C_PLAY_SOUND_BOW, GCCoreUtil.getDimensionID(this.level()), new Object[]
                {}), new TargetPoint(GCCoreUtil.getDimensionID(this.level()), this.getX(), this.getY(), this.getZ(), 40.0D));
            }
            Vec3 movement = this.thrownEntity.getDeltaMovement().scale(0.5);
            float distance = GCMath.sqrt(d0 * d0 + d1 * d1);
            this.thrownEntity.setDeltaMovement(movement.x - d0 / distance * 2.4,
                    Math.min(0.4, movement.y + 0.48), movement.z - d1 / distance * 2.4);
            this.thrownEntity.needsSync = true;
        }

        super.aiStep();
    }

    @Override
    protected void dropFromLootTable(ServerLevel level, DamageSource source, boolean playerKill)
    {
        int i = EntityDrops.lootingLevel(level, this, source);
        if (this.getRandom().nextInt(200) - i >= 5)
        {
            return;
        }

        if (i > 0)
        {
            final ItemStack var2 = EnchantmentHelper.enchantItem(this.getRandom(), new ItemStack(Items.BOW), 5, level.registryAccess(), java.util.Optional.empty());
            this.spawnBossDrop(var2, 0.0F);
        } else
        {
            this.spawnBossDrop(new ItemStack(Items.BOW, 1), 0);
        }
    }

    @Override
    public boolean canBreath()
    {
        return true;
    }

    @Override
    public void performRangedAttack(LivingEntity target, float f)
    {
        if (!this.getPassengers().isEmpty())
        {
            return;
        }

        Arrow arrow = new Arrow(this.level(), this, new ItemStack(Items.ARROW), defaultHeldItem);
        double d0 = target.getX() - this.getX();
        double d1 = target.getBoundingBox().minY + (double) (target.getBbHeight() / 3.0F) - arrow.getY();
        double d2 = target.getZ() - this.getZ();
        double d3 = GCMath.sqrt(d0 * d0 + d2 * d2);
        arrow.shoot(d0, d1 + d3 * 0.20000000298023224D, d2, 1.6F, (float) (14 - this.level().getDifficulty().getId() * 4));

        this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.level().addFreshEntity(arrow);
    }

    @Override
    public boolean shouldIgnoreShiftExit()
    {
        return true;
    }

    @Override
    public ItemStack getGuaranteedLoot(RandomSource rand)
    {
        List<ItemStack> stackList = GalacticraftRegistry.getDungeonLoot(1);
        return stackList.get(rand.nextInt(stackList.size())).copy();
    }

    @Override
    public int getChestTier()
    {
        return 1;
    }

    @Override
    public void dropKey()
    {
        this.spawnBossDrop(new ItemStack(GCItems.key, 1), 0.5F);
    }

    @Override
    public BossEvent.BossBarColor getHealthBarColor()
    {
        return BossEvent.BossBarColor.GREEN;
    }

}
