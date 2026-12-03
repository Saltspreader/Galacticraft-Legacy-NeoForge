/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.entities;

import micdoodle8.mods.galacticraft.core.util.EntityDrops;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.util.RandomSource;
import java.util.UUID;
import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.entity.IEntityBreathable;
import micdoodle8.mods.galacticraft.core.entities.EntityBossBase;
import micdoodle8.mods.galacticraft.core.entities.IBoss;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.planets.venus.VenusItems;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.Mth;
import micdoodle8.mods.galacticraft.core.util.GCMath;
import net.minecraft.world.BossEvent;
import net.minecraft.world.level.Level;

public class EntitySpiderQueen extends EntityBossBase implements IEntityBreathable, IBoss, RangedAttackMob
{

    private static final EntityDataAccessor<Byte> BURROWED_COUNT = SynchedEntityData.defineId(EntitySpiderQueen.class, EntityDataSerializers.BYTE);
    public boolean shouldEvade;
    private List<EntityJuicer> juicersSpawned = Lists.newArrayList();
    private List<UUID> spawnedPreload;

    private int rangedAttackTime;
    private int minRangedAttackTime;
    private int maxRangedAttackTime;

    public EntitySpiderQueen(Level worldIn)
    {
        this(GCEntityTypes.SPIDER_QUEEN.get(), worldIn);
    }

    public EntitySpiderQueen(EntityType<? extends EntitySpiderQueen> type, Level level)
    {
        super(type, level);
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(150F * ConfigManagerCore.dungeonBossHealthMod);
        this.setHealth(this.getMaxHealth());
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0, true));
        this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.maxRangedAttackTime = 60;
        this.minRangedAttackTime = 20;
    }

    public static AttributeSupplier.Builder createAttributes()
    {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 150F)
                .add(Attributes.MOVEMENT_SPEED, 0.25D);
    }

    @Override
    public boolean isPushable()
    {
        return false;
    }

    @Override
    public Vec3 getPassengerRidingPosition(Entity passenger)
    {
        return this.position().add(0, this.getMountedYOffset(), 0);
    }

    public double getMountedYOffset()
    {
        return (double) (this.getBbHeight() * 0.5F);
    }

    @Override
    protected PathNavigation createNavigation(Level worldIn)
    {
        return new GroundPathNavigation(this, worldIn);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
        super.defineSynchedData(builder);
        builder.define(BURROWED_COUNT, (byte) -1);
    }

    public byte getBurrowedCount()
    {
        return this.getEntityData().get(BURROWED_COUNT);
    }

    public void setBurrowedCount(byte count)
    {
        this.getEntityData().set(BURROWED_COUNT, count);
    }

    @Override
    public void tick()
    {
        super.tick();

        if (!this.level().isClientSide())
        {
            if (!this.shouldEvade && this.deathTicks <= 0)
            {
                LivingEntity attackTarget = this.getTarget();

                if (attackTarget != null)
                {
                    double dX = attackTarget.getX() - this.getX();
                    double dY = attackTarget.getBoundingBox().minY + (double) (attackTarget.getBbHeight() / 3.0F) - this.getY();
                    double dZ = attackTarget.getZ() - this.getZ();

                    float distance = 5.0F;
                    double d0 = this.distanceToSqr(attackTarget.getX(), attackTarget.getBoundingBox().minY, attackTarget.getZ());

                    this.getLookControl().setLookAt(attackTarget, 30.0F, 30.0F);

                    if (--this.rangedAttackTime == 0)
                    {
                        if (dX * dX + dY * dY + dZ * dZ > distance * distance)
                        {
                            float f = GCMath.sqrt(d0) / distance;
                            this.performRangedAttack(attackTarget, 0.0F);
                            this.rangedAttackTime = Mth.floor(f * (float) (this.maxRangedAttackTime - this.minRangedAttackTime) + (float) this.minRangedAttackTime);
                        }
                    } else if (this.rangedAttackTime < 0)
                    {
                        float f2 = GCMath.sqrt(d0) / distance;
                        this.rangedAttackTime = Mth.floor(f2 * (float) (this.maxRangedAttackTime - this.minRangedAttackTime) + (float) this.minRangedAttackTime);
                    }
                }
            }
        }

        if (!this.level().isClientSide() && this.spawnedPreload != null)
        {
            for (UUID id : this.spawnedPreload)
            {
                Entity entity = this.level().getEntity(id);
                if (entity instanceof EntityJuicer)
                {
                    EntityJuicer juicer = (EntityJuicer) entity;
                    if (!this.juicersSpawned.contains(juicer))
                    {
                        this.juicersSpawned.add(juicer);
                    }
                }
            }
            if (this.juicersSpawned.size() == this.spawnedPreload.size())
            {
                this.spawnedPreload.clear();
                this.spawnedPreload = null;
            }
        }

        if (!this.level().isClientSide() && this.shouldEvade)
        {
            if (this.spawner != null)
            {
                AABB roomBounds = this.spawner.getRangeBounds();
                double tarX = (roomBounds.minX + roomBounds.maxX) / 2.0;
                double tarZ = (roomBounds.minZ + roomBounds.maxZ) / 2.0;
                double dX = tarX - this.getX();
                double dY = roomBounds.maxY - this.getY();
                double dZ = tarZ - this.getZ();

                double movespeed = 1.0 * this.getAttributeValue(Attributes.MOVEMENT_SPEED);
                this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, Math.min(Math.max(dX / 2.0F, -movespeed), movespeed)));
                this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, Math.min(Math.max(dZ / 2.0F, -movespeed), movespeed)));
                this.getNavigation().moveTo(tarX, this.getY(), tarZ, movespeed);

                if (Math.abs(dX) < 0.1 && Math.abs(dZ) < 0.1)
                {
                    this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, Math.min(dY, 0.2)));

                    if (Math.abs(dY) - this.getBbHeight() < 1.1 && Math.abs(this.getY() - this.yOld) < 0.05)
                    {
                        if (this.getBurrowedCount() >= 0)
                        {
                            if (this.tickCount % 20 == 0)
                            {
                                if (this.juicersSpawned.size() < 6)
                                {
                                    EntityJuicer juicer = new EntityJuicer(this.level());
                                    double angle = Math.random() * 2 * Math.PI;
                                    double dist = 3.0F;
                                    juicer.setPos(this.getX() + dist * Math.sin(angle), this.getY() + 0.2F, this.getZ() + dist * Math.cos(angle));
                                    if (this.level().noCollision(juicer) && this.level().addFreshEntity(juicer))
                                    {
                                        this.juicersSpawned.add(juicer);
                                    }
                                }
                            }

                            if (this.getBurrowedCount() < 20)
                            {
                                this.setBurrowedCount((byte) (this.getBurrowedCount() + 1));
                            }
                        } else
                        {
                            this.setBurrowedCount((byte) 0);
                        }
                    }
                }
            }

            if (!this.juicersSpawned.isEmpty())
            {
                boolean allDead = true;
                for (EntityJuicer juicer : this.juicersSpawned)
                {
                    if (!juicer.isRemoved())
                    {
                        allDead = false;
                    }
                }
                if (allDead)
                {
                    this.juicersSpawned.clear();
                    this.shouldEvade = false;
                    this.setBurrowedCount((byte) -1);
                }
            }
        }
    }

    @Override
    public ItemStack getGuaranteedLoot(RandomSource rand)
    {
        List<ItemStack> stackList = GalacticraftRegistry.getDungeonLoot(3);
        return stackList.get(rand.nextInt(stackList.size())).copy();
    }

    @Override
    public void knockback(double strength, double x, double z, DamageSource source, float resistance, boolean support)
    {
    }

    @Override
    public float getVoicePitch()
    {
        return (this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 0.1F + 0.4F;
    }

    @Override
    protected float getSoundVolume()
    {
        return 5.0F;
    }

    @Override
    protected SoundEvent getAmbientSound()
    {
        return SoundEvents.SPIDER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn)
    {
        return SoundEvents.SPIDER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound()
    {
        return SoundEvents.SPIDER_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state)
    {
        this.playSound(SoundEvents.SPIDER_STEP, 0.5F, 0.5F);
    }

    @Override
    protected void dropFromLootTable(ServerLevel level, DamageSource source, boolean playerKill)
    {
        int par2 = EntityDrops.lootingLevel(level, this, source);
        int count = this.getRandom().nextInt(3) + this.getRandom().nextInt(par2 + 1);
        if (count > 0)
        {
            this.spawnBossDrop(new ItemStack(Items.STRING, count), 0);
        }

        if (playerKill && (this.getRandom().nextInt(3) == 0 || this.getRandom().nextInt(1 + par2) > 0))
        {
            this.spawnBossDrop(new ItemStack(Items.SPIDER_EYE, 1), 0);
        }
    }

    @Override
    public void makeStuckInBlock(BlockState state, Vec3 multiplier)
    {
        if (!state.is(Blocks.COBWEB))
        {
            super.makeStuckInBlock(state, multiplier);
        }
    }

    @Override
    public boolean canBeAffected(MobEffectInstance potioneffectIn)
    {
        return !potioneffectIn.getEffect().equals(MobEffects.POISON) && super.canBeAffected(potioneffectIn);
    }

    @Override
    public boolean canBreath()
    {
        return true;
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source)
    {
        if (this.getBurrowedCount() >= 0)
        {
            return true;
        }

        return super.isInvulnerableTo(level, source);
    }

    @Override
    protected void actuallyHurt(ServerLevel level, DamageSource damageSrc, float damageAmount)
    {
        float healthLast = this.getHealth();
        super.actuallyHurt(level, damageSrc, damageAmount);
        float health = this.getHealth();

        float thirdHealth = this.getMaxHealth() / 3.0F;

        if (health < thirdHealth && healthLast >= thirdHealth)
        {
            shouldEvade = true;
        } else if (health < 2 * thirdHealth && healthLast >= 2 * thirdHealth)
        {
            shouldEvade = true;
        }
    }

    @Override
    public void performRangedAttack(LivingEntity target, float damage)
    {
        EntityWebShot entityarrow = new EntityWebShot(this.level(), this, target, 0.8F, (float) (14 - this.level().getDifficulty().getId() * 4));
        this.playSound(SoundEvents.ARROW_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.level().addFreshEntity(entityarrow);
    }

    @Override
    public void addAdditionalSaveData(ValueOutput tagCompound)
    {
        super.addAdditionalSaveData(tagCompound);

        tagCompound.putBoolean("should_evade", this.shouldEvade);

        ListTag list = new ListTag();
        for (EntityJuicer juicer : this.juicersSpawned)
        {
            list.add(LongTag.valueOf(juicer.getUUID().getMostSignificantBits()));
            list.add(LongTag.valueOf(juicer.getUUID().getLeastSignificantBits()));
        }
        tagCompound.store("spawned_children", ExtraCodecs.NBT, list);
    }

    @Override
    public void readAdditionalSaveData(ValueInput tagCompound)
    {
        super.readAdditionalSaveData(tagCompound);

        this.shouldEvade = tagCompound.getBooleanOr("should_evade", false);

        if (tagCompound.read("spawned_children", ExtraCodecs.NBT).isPresent())
        {
            this.spawnedPreload = Lists.newArrayList();
            ListTag list = tagCompound.read("spawned_children", ExtraCodecs.NBT).filter(ListTag.class::isInstance).map(ListTag.class::cast).orElseGet(ListTag::new);
            for (int i = 0; i + 1 < list.size(); i += 2)
            {
                if (list.get(i) instanceof LongTag most && list.get(i + 1) instanceof LongTag least)
                {
                    this.spawnedPreload.add(new UUID(most.longValue(), least.longValue()));
                }
            }
        }
    }

    @Override
    public int getChestTier()
    {
        return 3;
    }

    @Override
    public void dropKey()
    {
        this.spawnBossDrop(new ItemStack(VenusItems.key, 1), 0.5F);
    }

    @Override
    public BossEvent.BossBarColor getHealthBarColor()
    {
        return BossEvent.BossBarColor.PURPLE;
    }

}
