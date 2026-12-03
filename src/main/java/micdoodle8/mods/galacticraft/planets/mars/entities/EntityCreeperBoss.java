/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.entities;

import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import micdoodle8.mods.galacticraft.core.util.EntityDrops;
import net.minecraft.server.level.ServerLevel;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.util.RandomSource;
import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.entity.IEntityBreathable;
import micdoodle8.mods.galacticraft.api.recipe.ISchematicPage;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.client.sounds.GCSounds;
import micdoodle8.mods.galacticraft.core.entities.EntityAIArrowAttack;
import micdoodle8.mods.galacticraft.core.entities.EntityBossBase;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.asteroids.ConfigManagerAsteroids;
import micdoodle8.mods.galacticraft.planets.mars.items.MarsItems;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.Entity;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.level.Level;
import micdoodle8.mods.galacticraft.core.network.GalacticraftChannelHandler.TargetPoint;

public class EntityCreeperBoss extends EntityBossBase implements IEntityBreathable, RangedAttackMob
{

    protected long ticks = 0;
    public int headsRemaining = 3;
    private Entity targetEntity;

    public EntityCreeperBoss(Level par1World)
    {
        this(GCEntityTypes.CREEPER_BOSS.get(), par1World);
    }

    public EntityCreeperBoss(EntityType<? extends EntityCreeperBoss> type, Level level)
    {
        super(type, level);
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200.0F * ConfigManagerCore.dungeonBossHealthMod);
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.05F);
        this.setHealth(this.getMaxHealth());
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new EntityAIArrowAttack(this, 1.0D, 25, 20.0F));
        this.goalSelector.addGoal(2, new RandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 0, true, false, null));
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource damageSource, float damage)
    {
        boolean reflectedBomb = damageSource.is(DamageTypes.MOB_PROJECTILE)
            && damageSource.getDirectEntity() instanceof EntityProjectileTNT && damageSource.getEntity() instanceof Player;
        if (reflectedBomb || damageSource.is(DamageTypes.FIREBALL) || damageSource.is(DamageTypes.UNATTRIBUTED_FIREBALL))
        {
            if (this.isInvulnerableTo(level, damageSource))
            {
                return false;
            } else if (super.hurtServer(level, damageSource, damage))
            {
                Entity entity = damageSource.getEntity();

                if (this.getPassengers().contains(entity) && this.getVehicle() != entity)
                {
                    if (entity != this && entity instanceof LivingEntity)
                    {
                        this.setTarget((LivingEntity) entity);
                    }

                    return true;
                } else
                {
                    return true;
                }
            } else
            {
                return false;
            }
        }

        return false;
    }

    @Override
    public void knockback(double strength, double x, double z, DamageSource source, float resistance, boolean support)
    {
    }

    @Override
    public boolean isPushable()
    {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound()
    {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn)
    {
        this.playSound(GCSounds.bossOuch, this.getSoundVolume(), this.getVoicePitch() - 0.15F);
        return null;
    }

    @Override
    protected SoundEvent getDeathSound()
    {
        return null;
    }

    // @Override
//    protected String getHurtSound()
//    {
//        this.playSound(Constants.TEXTURE_PREFIX + "entity.ouch", this.getSoundVolume(), this.getVoicePitch() - 0.15F);
//        return null;
//    }
//
//    @Override
//    protected String getDeathSound()
//    {
//        return null;
//    }

    @Override
    protected void tickDeath()
    {
        super.tickDeath();

        if (!this.level().isClientSide())
        {
            if (this.deathTicks == 1)
            {
                GalacticraftCore.packetPipeline.sendToAllAround(new PacketSimple(EnumSimplePacket.C_PLAY_SOUND_BOSS_DEATH, GCCoreUtil.getDimensionID(this.level()), new Object[]
                {getVoicePitch() - 0.1F}), new TargetPoint(GCCoreUtil.getDimensionID(this.level()), this.getX(), this.getY(), this.getZ(), 40.0D));
            }
        }
    }

    @Override
    public void aiStep()
    {
        this.ticks++;

        if (this.getHealth() <= 0)
        {
            this.headsRemaining = 0;
        } else if (this.getHealth() <= this.getMaxHealth() / 3.0)
        {
            this.headsRemaining = 1;
        } else if (this.getHealth() <= 2 * (this.getMaxHealth() / 3.0))
        {
            this.headsRemaining = 2;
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
    public ItemStack getGuaranteedLoot(RandomSource rand)
    {
        List<ItemStack> stackList = new LinkedList<>();
        stackList.addAll(GalacticraftRegistry.getDungeonLoot(2));
        boolean hasT3Rocket = false;
        boolean hasAstroMiner = false;
        // Check if player seems to have Tier 3 rocket or Astro Miner already -
        // in that case we don't want more
        // (we don't really want him giving powerful schematics to his friends
        // who are still on Overworld)
        final Player player = this.level().getNearestPlayer(this.getX(), this.getY(), this.getZ(), 20.0, false);
        if (player != null)
        {
            GCPlayerStats stats = GCPlayerStats.get(player);
            if (stats != null)
            {
                for (ISchematicPage page : stats.getUnlockedSchematics())
                {
                    if (page.getPageID() == ConfigManagerAsteroids.idSchematicRocketT3)
                    {
                        hasT3Rocket = true;
                    } else if (page.getPageID() == ConfigManagerAsteroids.idSchematicRocketT3 + 1)
                    {
                        hasAstroMiner = true;
                    }
                }
            }
        }
        // The following code assumes the list start is hard coded to: Cargo
        // Rocket, T3 Rocket, Astro Miner in that order
        // (see MarsModule.init())
        //
        // Remove schematics which he already has
        if (hasT3Rocket && hasAstroMiner)
        {
            // (but do not remove both, otherwise the list is too short)
            if (stackList.size() == 3)
            {
                stackList.remove(1 + rand.nextInt(2));
            } else
            {
                stackList.remove(2);
                stackList.remove(1);
            }
        } else if (hasT3Rocket)
        {
            stackList.remove(1);
        } else if (hasAstroMiner)
        {
            stackList.remove(2);
        }
        // If he does not yet have the T3 rocket, limit the list size to 2 so
        // 50% chance of getting it
        // otherwise return the full list (note: addons could have added more
        // schematics to the list)
        int range = (!hasT3Rocket) ? 2 : stackList.size();
        return stackList.get(rand.nextInt(range)).copy();
    }

    @Override
    public void performRangedAttack(LivingEntity entitylivingbase, float f)
    {
        this.playSound(net.minecraft.sounds.SoundEvents.GHAST_SHOOT, 10F, 1F);
        double d3 = this.getX();
        double d4 = this.getY() + 5.5D;
        double d5 = this.getZ();
        double d6 = entitylivingbase.getX() - d3;
        double d7 = entitylivingbase.getY() + entitylivingbase.getEyeHeight() * 0.5D - d4;
        double d8 = entitylivingbase.getZ() - d5;
        EntityProjectileTNT projectileTNT = new EntityProjectileTNT(this.level(), this, new Vec3(d6, d7, d8));
        projectileTNT.setPos(d3, d4, d5);
        this.level().addFreshEntity(projectileTNT);
    }

    @Override
    public int getChestTier()
    {
        return 2;
    }

    @Override
    public void dropKey()
    {
        this.spawnBossDrop(new ItemStack(MarsItems.key, 1), 0.5F);
    }

    @Override
    public BossEvent.BossBarColor getHealthBarColor()
    {
        return BossEvent.BossBarColor.YELLOW;
    }

    @Override
    public void kill(ServerLevel level)
    {
        this.setHealth(0.0F);
    }
}
