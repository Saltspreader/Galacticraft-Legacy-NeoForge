/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.entities;

import micdoodle8.mods.galacticraft.core.util.EntityDrops;
import micdoodle8.mods.galacticraft.core.util.DamageSourceGC;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.server.level.ServerLevel;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.network.chat.Component;
import micdoodle8.mods.galacticraft.api.entity.IEntityBreathable;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.client.sounds.GCSounds;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.util.ColorUtil;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import micdoodle8.mods.galacticraft.planets.mars.MarsModuleClient;
import micdoodle8.mods.galacticraft.planets.mars.inventory.InventorySlimeling;
import micdoodle8.mods.galacticraft.planets.mars.items.MarsItems;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.NonTameRandomTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.CommonHooks;

public class EntitySlimeling extends TamableAnimal implements IEntityBreathable
{

    public InventorySlimeling slimelingInventory = new InventorySlimeling(this);

    private static final EntityDataAccessor<Float> HEALTH = SynchedEntityData.defineId(EntitySlimeling.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> COLOR_RED = SynchedEntityData.defineId(EntitySlimeling.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> COLOR_GREEN = SynchedEntityData.defineId(EntitySlimeling.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> COLOR_BLUE = SynchedEntityData.defineId(EntitySlimeling.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> AGE = SynchedEntityData.defineId(EntitySlimeling.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> NAME = SynchedEntityData.defineId(EntitySlimeling.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> FAV_FOOD_ID = SynchedEntityData.defineId(EntitySlimeling.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> ATTACK_DAMAGE = SynchedEntityData.defineId(EntitySlimeling.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> KILLS = SynchedEntityData.defineId(EntitySlimeling.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> OWNER_USERNAME = SynchedEntityData.defineId(EntitySlimeling.class, EntityDataSerializers.STRING);

    public float colorRed;
    public float colorGreen;
    public float colorBlue;
    public long ticksAlive;
    public int age = 0;
    public final int MAX_AGE = 100000;
    public String slimelingName = GCCoreUtil.translate("gui.message.unnamed.name");
    public int favFoodID = 1;
    public float attackDamage = 0.05F;
    public int kills;

    public EntitySlimeling(EntityType<? extends EntitySlimeling> type, Level level)
    {
        super(type, level);
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.30000001192092896D);
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(this.getMaxHealthSlimeling());
        this.setHealth(this.getMaxHealth());
        this.setTame(false, false);

        switch (this.getRandom().nextInt(3))
        {
            case 0:
                this.colorRed = 1.0F;
                break;
            case 1:
                this.colorBlue = 1.0F;
                break;
            case 2:
                this.colorRed = 1.0F;
                this.colorGreen = 1.0F;
                break;
        }

        this.setRandomFavFood();
    }

    @Override
    protected void registerGoals()
    {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new EntityAISitGC(this));
        this.goalSelector.addGoal(3, new LeapAtTargetGoal(this, 0.4F));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.0D, 10.0F, 2.0F));
        this.goalSelector.addGoal(6, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(7, new RandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(4, new NonTameRandomTargetGoal<>(this, EntitySludgeling.class, false, null));
    }

    @Override
    public LivingEntity getOwner()
    {
        LivingEntity owner = super.getOwner();
        if (owner == null)
        {
            String ownerName = getOwnerUsername();
            if (ownerName != null)
            {
                return this.level().players().stream().filter(player -> player.getName().getString().equals(ownerName)).findFirst().orElse(null);
            }
        }
        return owner;
    }

    @Override
    public boolean isOwnedBy(LivingEntity entityLivingBase)
    {
        return entityLivingBase == this.getOwner();
    }

    @Override
    public boolean canBreatheUnderwater()
    {
        return true;
    }

    public float getSlimelingSize()
    {
        return this.getAgeScale() * 2.0F;
    }

    public boolean isChild()
    {
        return this.getSlimelingAge() / (float) this.MAX_AGE < 0.33F;
    }

    private void setRandomFavFood()
    {
        switch (this.getRandom().nextInt(10))
        {
            case 0:
                this.favFoodID = Item.getId(Items.GOLD_INGOT);
                break;
            case 1:
                this.favFoodID = Item.getId(Items.FLINT_AND_STEEL);
                break;
            case 2:
                this.favFoodID = Item.getId(Items.BAKED_POTATO);
                break;
            case 3:
                this.favFoodID = Item.getId(Items.STONE_SWORD);
                break;
            case 4:
                this.favFoodID = Item.getId(Items.GUNPOWDER);
                break;
            case 5:
                this.favFoodID = Item.getId(Items.WOODEN_HOE);
                break;
            case 6:
                this.favFoodID = Item.getId(Items.EMERALD);
                break;
            case 7:
                this.favFoodID = Item.getId(Items.COD);
                break;
            case 8:
                this.favFoodID = Item.getId(Items.REPEATER);
                break;
            case 9:
                this.favFoodID = Item.getId(Items.OAK_BOAT);
                break;
        }
    }

    public EntitySlimeling(Level par1World, float red, float green, float blue)
    {
        this(GCEntityTypes.SLIMELING.get(), par1World);
        this.colorRed = red;
        this.colorGreen = green;
        this.colorBlue = blue;
    }

//    @Override
//    public boolean isAIEnabled()
//    {
//        return true;
//    }

    @Override
    protected void customServerAiStep(ServerLevel level)
    {
        this.getEntityData().set(HEALTH, this.getHealth());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
        super.defineSynchedData(builder);
        builder.define(HEALTH, 0.0F);
        builder.define(COLOR_RED, this.colorRed);
        builder.define(COLOR_GREEN, this.colorGreen);
        builder.define(COLOR_BLUE, this.colorBlue);
        builder.define(AGE, this.age);
        builder.define(NAME, "");
        builder.define(FAV_FOOD_ID, this.favFoodID);
        builder.define(ATTACK_DAMAGE, this.attackDamage);
        builder.define(KILLS, this.kills);
        builder.define(OWNER_USERNAME, "");
    }

    @Override
    public void addAdditionalSaveData(ValueOutput nbt)
    {
        super.addAdditionalSaveData(nbt);
        this.slimelingInventory.save(nbt);
        nbt.putFloat("SlimeRed", this.colorRed);
        nbt.putFloat("SlimeGreen", this.colorGreen);
        nbt.putFloat("SlimeBlue", this.colorBlue);
        nbt.putInt("SlimelingAge", this.age);
        nbt.putString("SlimelingName", this.slimelingName);
        nbt.putInt("FavFoodID", this.favFoodID);
        nbt.putFloat("SlimelingDamage", this.attackDamage);
        nbt.putInt("SlimelingKills", this.kills);
        nbt.putString("OwnerUsername", this.getOwnerUsername());
    }

    @Override
    public void readAdditionalSaveData(ValueInput nbt)
    {
        super.readAdditionalSaveData(nbt);
        this.slimelingInventory.load(nbt, this.level().registryAccess());
        this.colorRed = nbt.getFloatOr("SlimeRed", 0.0F);
        this.colorGreen = nbt.getFloatOr("SlimeGreen", 0.0F);
        this.colorBlue = nbt.getFloatOr("SlimeBlue", 0.0F);
        this.age = nbt.getIntOr("SlimelingAge", 0);
        this.slimelingName = nbt.getStringOr("SlimelingName", "");
        this.favFoodID = nbt.getIntOr("FavFoodID", 0);
        this.attackDamage = nbt.getFloatOr("SlimelingDamage", 0.0F);
        this.kills = nbt.getIntOr("SlimelingKills", 0);
        this.setOwnerUsername(nbt.getStringOr("OwnerUsername", ""));
        this.setColorRed(this.colorRed);
        this.setColorGreen(this.colorGreen);
        this.setColorBlue(this.colorBlue);
        this.setSlimelingAge(this.age);
        this.setSlimelingName(this.slimelingName);
        this.setKillCount(this.kills);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn)
    {
        this.playSound(SoundEvents.SLIME_BLOCK_STEP, this.getSoundVolume(), 1.1F);
        return null;
    }

    @Override
    protected SoundEvent getDeathSound()
    {
        this.playSound(GCSounds.slimeDeath, this.getSoundVolume(), 0.8F);
        return null;
    }

    @Override
    protected void dropFromLootTable(ServerLevel level, DamageSource source, boolean recentlyHit)
    {
        int looting = EntityDrops.lootingLevel(level, this, source);
        int count = this.getRandom().nextInt(3) + this.getRandom().nextInt(looting + 1);
        if (count > 0)
        {
            this.spawnAtLocation(level, new ItemStack(Items.SLIME_BALL, count));
        }
    }

    @Override
    public void aiStep()
    {
        super.aiStep();

        if (!this.level().isClientSide())
        {
            if (this.ticksAlive <= 0)
            {
                this.setColorRed(this.colorRed);
                this.setColorGreen(this.colorGreen);
                this.setColorBlue(this.colorBlue);
            }

            this.ticksAlive++;

            if (this.ticksAlive % 2 == 0)
            {
                if (this.age < this.MAX_AGE)
                {
                    this.age++;
                }

                this.setSlimelingAge(Math.min(this.age, this.MAX_AGE));
            }

            this.setFavoriteFood(this.favFoodID);
            this.setAttackDamage(this.attackDamage);
            this.setKillCount(this.kills);
//            this.setCargoSlot(this.slimelingInventory.getItem(1));
        }

        if (!this.level().isClientSide())
        {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(this.getMaxHealthSlimeling());

            if (this.getOwnerUsername().isEmpty())
            {
                Entity owner = this.getOwner();

                if (owner != null)
                {
                    this.setOwnerUsername(owner.getName().getString());
                }
            }
        }
    }

    private double getMaxHealthSlimeling()
    {
        if (this.isTame())
        {
            return 20.001D + 30.0 * ((double) this.age / (double) this.MAX_AGE);
        } else
        {
            return 8.0D;
        }
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose)
    {
        return EntityDimensions.scalable(0.45F, 0.7F).withEyeHeight(0.56F).scale(this.getSlimelingSize());
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource par1DamageSource, float par2)
    {
        if (this.isInvulnerableTo(level, par1DamageSource))
        {
            return false;
        } else
        {
            Entity entity = par1DamageSource.getEntity();
            this.setSittingAI(false);

            if (entity != null && !(entity instanceof Player))
            {
                par2 = (par2 + 1.0F) / 2.0F;
            }

            return super.hurtServer(level, par1DamageSource, par2);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target)
    {
        return target.hurtServer(level, DamageSourceGC.source(level, DamageSourceGC.SLIMELING, this, this), this.getDamage());
    }

    public float getDamage()
    {
        int i = this.isTame() ? 5 : 2;
        return i * this.getAttackDamage();
    }

    @Override
    public void setTame(boolean tame, boolean applySideEffects)
    {
        super.setTame(tame, applySideEffects);
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(this.getMaxHealthSlimeling());
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand)
    {
        ItemStack itemstack = player.getItemInHand(hand);

        if (this.isTame())
        {
            if (!itemstack.isEmpty())
            {
                if (itemstack.getItem() == this.getFavoriteFood())
                {
                    if (this.isOwnedBy(player))
                    {
                        itemstack.shrink(1);

                        if (itemstack.isEmpty())
                        {
                            player.setItemInHand(hand, ItemStack.EMPTY);
                        }

                        if (this.level().isClientSide())
                        {
                            MarsModuleClient.openSlimelingGui(this, 1);
                        }

                        if (this.getRandom().nextInt(3) == 0)
                        {
                            this.setRandomFavFood();
                        }
                    } else
                    {
                        if (player instanceof ServerPlayer)
                        {
                            GCPlayerStats stats = GCPlayerStats.get(player);
                            if (stats.getChatCooldown() == 0)
                            {
                                player.sendSystemMessage(Component.literal(GCCoreUtil.translate("gui.slimeling.chat.wrong_player")));
                                stats.setChatCooldown(100);
                            }
                        }
                    }
                } else
                {
                    if (this.level().isClientSide())
                    {
                        MarsModuleClient.openSlimelingGui(this, 0);
                    }
                }
            } else
            {
                if (this.level().isClientSide())
                {
                    MarsModuleClient.openSlimelingGui(this, 0);
                }
            }

            return InteractionResult.SUCCESS;
        } else if (!itemstack.isEmpty() && itemstack.getItem() == Items.SLIME_BALL)
        {
            if (!player.isCreative())
            {
                itemstack.shrink(1);
            }

            if (itemstack.isEmpty())
            {
                player.setItemInHand(hand, ItemStack.EMPTY);
            }

            if (!this.level().isClientSide())
            {
                if (this.getRandom().nextInt(3) == 0)
                {
                    this.setTame(true, true);
                    this.getNavigation().stop();
                    this.setTarget(null);
                    this.setSittingAI(true);
                    this.setHealth(20.0F);
                    this.setOwner(player);
                    this.setOwnerUsername(player.getName().getString());
                    this.level().broadcastEntityEvent(this, (byte) 7);
                } else
                {
                    this.level().broadcastEntityEvent(this, (byte) 6);
                }
            }

            return InteractionResult.SUCCESS;
        }

        return super.mobInteract(player, hand);
    }

    public void setSittingAI(boolean sitting)
    {
        this.setOrderedToSit(sitting);
    }

    public String getOwnerUsername()
    {
        String s = this.getEntityData().get(OWNER_USERNAME);
        return s == null || s.length() == 0 ? "" : s;
    }

    public void setOwnerUsername(String username)
    {
        this.getEntityData().set(OWNER_USERNAME, username);
    }

    @Override
    public boolean isFood(ItemStack par1ItemStack)
    {
        return false;
    }

    @Override
    public EntitySlimeling getBreedOffspring(ServerLevel level, AgeableMob par1EntityAgeable)
    {
        if (par1EntityAgeable instanceof EntitySlimeling)
        {
            EntitySlimeling otherSlimeling = (EntitySlimeling) par1EntityAgeable;

            Vector3 colorParentA = new Vector3(this.getColorRed(), this.getColorGreen(), this.getColorBlue());
            Vector3 colorParentB = new Vector3(otherSlimeling.getColorRed(), otherSlimeling.getColorGreen(), otherSlimeling.getColorBlue());
            Vector3 newColor = ColorUtil.addColorsRealistically(colorParentA, colorParentB);
            newColor.x = Math.max(Math.min(newColor.x, 1.0F), 0);
            newColor.y = Math.max(Math.min(newColor.y, 1.0F), 0);
            newColor.z = Math.max(Math.min(newColor.z, 1.0F), 0);
            EntitySlimeling newSlimeling = new EntitySlimeling(level, (float) newColor.x, (float) newColor.y, (float) newColor.z);

            EntityReference<LivingEntity> owner = this.getOwnerReference();

            if (owner != null)
            {
                newSlimeling.setOwnerReference(owner);
                newSlimeling.setTame(true, true);
            }

            return newSlimeling;
        }

        return null;
    }

    @Override
    public boolean canMate(Animal par1EntityAnimal)
    {
        if (par1EntityAnimal == this)
        {
            return false;
        } else if (!this.isTame())
        {
            return false;
        } else if (!(par1EntityAnimal instanceof EntitySlimeling))
        {
            return false;
        } else
        {
            EntitySlimeling slimeling = (EntitySlimeling) par1EntityAnimal;
            return slimeling.isTame() && !slimeling.isInSittingPose() && this.isInLove() && slimeling.isInLove();
        }
    }

    @Override
    public boolean wantsToAttack(LivingEntity toAttack, LivingEntity owner)
    {
        if (!(toAttack instanceof Creeper) && !(toAttack instanceof Ghast))
        {
            if (toAttack instanceof EntitySlimeling)
            {
                EntitySlimeling slimeling = (EntitySlimeling) toAttack;

                if (slimeling.isTame() && slimeling.getOwner() == owner)
                {
                    return false;
                }
            }

            return !(toAttack instanceof Player && owner instanceof Player && !((Player) owner).canHarmPlayer((Player) toAttack))
                && (!(toAttack instanceof Horse) || !((Horse) toAttack).isTamed());
        } else
        {
            return false;
        }
    }

    public float getColorRed()
    {
        return this.getEntityData().get(COLOR_RED);
    }

    public void setColorRed(float color)
    {
        this.getEntityData().set(COLOR_RED, color);
    }

    public float getColorGreen()
    {
        return this.getEntityData().get(COLOR_GREEN);
    }

    public void setColorGreen(float color)
    {
        this.getEntityData().set(COLOR_GREEN, color);
    }

    public float getColorBlue()
    {
        return this.getEntityData().get(COLOR_BLUE);
    }

    public void setColorBlue(float color)
    {
        this.getEntityData().set(COLOR_BLUE, color);
    }

    public int getSlimelingAge()
    {
        return this.getEntityData().get(AGE);
    }

    public void setSlimelingAge(int age)
    {
        this.getEntityData().set(AGE, age);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key)
    {
        super.onSyncedDataUpdated(key);
        if (AGE.equals(key))
        {
            this.refreshDimensions();
        }
    }

    public String getSlimelingName()
    {
        String name = this.getEntityData().get(NAME);
        return name.isEmpty() ? GCCoreUtil.translate("gui.message.unnamed.name") : name;
    }

    public void setSlimelingName(String name)
    {
        this.getEntityData().set(NAME, name);
    }

    public Item getFavoriteFood()
    {
        return Item.byId(this.getEntityData().get(FAV_FOOD_ID));
    }

    public void setFavoriteFood(int foodID)
    {
        this.getEntityData().set(FAV_FOOD_ID, foodID);
    }

    public float getAttackDamage()
    {
        return this.getEntityData().get(ATTACK_DAMAGE);
    }

    public void setAttackDamage(float damage)
    {
        this.getEntityData().set(ATTACK_DAMAGE, damage);
    }

    public int getKillCount()
    {
        return this.getEntityData().get(KILLS);
    }

    public void setKillCount(int damage)
    {
        this.getEntityData().set(KILLS, damage);
    }

    @Override
    public boolean canBreath()
    {
        return true;
    }

    @Override
    public float getAgeScale()
    {
        return this.getSlimelingAge() / (float) this.MAX_AGE * 0.5F + 0.5F;
    }

    @Override
    public void die(DamageSource damage)
    {
        super.die(damage);

        if (!this.level().isClientSide())
        {
            ItemStack bag = this.slimelingInventory.getItem(1);
            if (bag != null && bag.getItem() == MarsItems.marsItemBasic && GCItemData.variant(bag) == 4)
            {
                this.slimelingInventory.removeItem(1, 64);
                EntityDrops.spawn(this, bag, 0.5F);
            }
        }
    }

    private static class EntityAISitGC extends Goal
    {
        private final EntitySlimeling slimeling;

        EntityAISitGC(EntitySlimeling slimeling)
        {
            this.slimeling = slimeling;
            this.setFlags(java.util.EnumSet.of(Flag.MOVE, Flag.JUMP));
        }

        @Override
        public boolean canUse()
        {
            if (!this.slimeling.isTame() || this.slimeling.isInWater() || !this.slimeling.isOrderedToSit())
            {
                return false;
            }

            LivingEntity owner = this.slimeling.getOwner();
            return owner != null && (this.slimeling.distanceToSqr(owner) >= 144.0D || owner.getLastHurtByMob() == null);
        }

        @Override
        public void start()
        {
            this.slimeling.getNavigation().stop();
            this.slimeling.setInSittingPose(true);
        }

        @Override
        public void stop()
        {
            this.slimeling.setInSittingPose(false);
        }
    }

    @Override
    public void jumpFromGround()
    {
        this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, 0.48D / WorldUtil.getGravityFactor(this)));
        if (this.getDeltaMovement().y < 0.28D)
        {
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, 0.28D));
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
}
