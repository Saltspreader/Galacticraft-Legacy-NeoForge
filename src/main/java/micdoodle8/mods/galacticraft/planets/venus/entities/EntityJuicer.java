/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.entities;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import micdoodle8.mods.galacticraft.api.entity.IEntityBreathable;
import micdoodle8.mods.galacticraft.planets.venus.VenusBlocks;
import micdoodle8.mods.galacticraft.planets.venus.blocks.BlockBasicVenus;
import micdoodle8.mods.galacticraft.planets.venus.entities.ai.EntityMoveHelperCeiling;
import micdoodle8.mods.galacticraft.planets.venus.entities.ai.PathNavigateCeiling;
import net.minecraft.world.level.block.state.BlockState;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

public class EntityJuicer extends Monster implements IEntityBreathable
{

    private static final EntityDataAccessor<Boolean> IS_FALLING = SynchedEntityData.defineId(EntityJuicer.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_HANGING = SynchedEntityData.defineId(EntityJuicer.class, EntityDataSerializers.BOOLEAN);
    private BlockPos jumpTarget;
    private boolean jumpingToCeiling;
    private int jumpTicks;
    private int timeSinceLastJump = 0;

    public EntityJuicer(Level world)
    {
        this(GCEntityTypes.JUICER.get(), world);
    }

    public EntityJuicer(EntityType<? extends EntityJuicer> type, Level level)
    {
        super(type, level);
        this.moveControl = new EntityMoveHelperCeiling(this);
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0, true));
        this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.timeSinceLastJump = this.getRandom().nextInt(200) + 50;
    }

    public static AttributeSupplier.Builder createAttributes()
    {
        return Monster.createMonsterAttributes().add(Attributes.MOVEMENT_SPEED, 0.3D);
    }

    public static boolean checkSpawnRules(EntityType<EntityJuicer> type, ServerLevelAccessor level,
            EntitySpawnReason reason, BlockPos pos, RandomSource random)
    {
        return Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random)
                && level.getLevel().getNearestPlayer(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 5, false) == null;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
        super.defineSynchedData(builder);
        builder.define(IS_FALLING, false);
        builder.define(IS_HANGING, false);
    }

    public boolean isHanging()
    {
        return this.getEntityData().get(IS_HANGING);
    }

    public void setHanging(boolean hanging)
    {
        this.getEntityData().set(IS_HANGING, hanging);
        this.setNoGravity(hanging);
    }

    public boolean isFalling()
    {
        return this.getEntityData().get(IS_FALLING);
    }

    public void setFalling(boolean falling)
    {
        this.getEntityData().set(IS_FALLING, falling);
    }

    @Override
    public boolean canBreatheUnderwater()
    {
        return true;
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
        this.playSound(SoundEvents.SPIDER_STEP, 0.15F, 1.0F);
    }

    @Override
    protected MovementEmission getMovementEmission()
    {
        return MovementEmission.NONE;
    }

    @Override
    public float getVoicePitch()
    {
        return super.getVoicePitch() + 0.4F;
    }

    @Override
    public void aiStep()
    {
        if (this.isHanging())
        {
            BlockPos ceiling = BlockPos.containing(this.getX(), this.getBoundingBox().maxY + 0.2, this.getZ());
            if (!this.level().isClientSide() && this.level().getBlockState(ceiling).getCollisionShape(this.level(), ceiling).isEmpty())
            {
                this.finishJump(false);
            }
            else
            {
                this.setOnGround(true);
            }
        }

        super.aiStep();

        if (!this.level().isClientSide())
        {
            if (this.jumpTarget == null)
            {
                if (this.timeSinceLastJump <= 0 && (this.onGround() || this.isHanging()))
                {
                    BlockPos posAbove = BlockPos.containing(this.getX(), this.getY() + (this.isHanging() ? 1.0 : -0.5), this.getZ());
                    BlockState blockAbove = this.level().getBlockState(posAbove);

                    if (blockAbove.getBlock() == VenusBlocks.venusBlock && (blockAbove.getValue(BlockBasicVenus.BASIC_TYPE_VENUS) == BlockBasicVenus.EnumBlockBasicVenus.DUNGEON_BRICK_2
                        || blockAbove.getValue(BlockBasicVenus.BASIC_TYPE_VENUS) == BlockBasicVenus.EnumBlockBasicVenus.DUNGEON_BRICK_1))
                    {
                        Vec3 start = this.position();
                        Vec3 end = start.add(0, this.isHanging() ? -10 : 10, 0);
                        BlockHitResult hit = this.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));

                        if (hit.getType() == HitResult.Type.BLOCK)
                        {
                            BlockState blockBelow = this.level().getBlockState(hit.getBlockPos());
                            if (blockBelow.getBlock() == VenusBlocks.venusBlock && (blockBelow.getValue(BlockBasicVenus.BASIC_TYPE_VENUS) == BlockBasicVenus.EnumBlockBasicVenus.DUNGEON_BRICK_2
                                || blockBelow.getValue(BlockBasicVenus.BASIC_TYPE_VENUS) == BlockBasicVenus.EnumBlockBasicVenus.DUNGEON_BRICK_1))
                            {
                                this.jumpingToCeiling = !this.isHanging();
                                this.jumpTarget = this.jumpingToCeiling ? hit.getBlockPos().below() : hit.getBlockPos();
                                this.jumpTicks = 0;
                                this.setHanging(false);
                                this.setOnGround(false);
                                this.setFalling(true);
                                this.setNoGravity(this.jumpingToCeiling);
                            }
                        }
                    }
                } else if (this.timeSinceLastJump > 0)
                {
                    this.timeSinceLastJump--;
                }
            }
        }

        if (this.isHanging())
        {
            this.setDeltaMovement(this.getDeltaMovement().with(Direction.Axis.Y, 0.0F));
        }
    }

    @Override
    public void move(MoverType type, Vec3 movement)
    {
        super.move(type, movement);
        if (this.isHanging())
        {
            this.setOnGround(true);
        }
    }

    @Override
    public void tick()
    {
        super.tick();

        if (this.level().isClientSide() || this.jumpTarget == null)
        {
            return;
        }

        if (++this.jumpTicks >= 100)
        {
            this.finishJump(false);
            return;
        }

        if (!this.jumpingToCeiling)
        {
            if (this.onGround())
            {
                this.finishJump(false);
            }
            return;
        }

        double targetY = this.jumpTarget.getY() + 1 - this.getBbHeight();
        double dy = targetY - this.getY();
        if (Math.abs(dy) < 0.05)
        {
            BlockPos ceiling = this.jumpTarget.above();
            boolean supported = !this.level().getBlockState(ceiling).getCollisionShape(this.level(), ceiling).isEmpty();
            this.finishJump(supported);
        }
        else
        {
            double dx = this.jumpTarget.getX() + 0.5 - this.getX();
            double dz = this.jumpTarget.getZ() + 0.5 - this.getZ();
            this.setDeltaMovement(Mth.clamp(dx / 2, -0.21, 0.21), Mth.clamp(dy, -0.21, 0.21), Mth.clamp(dz / 2, -0.21, 0.21));
        }
    }

    private void finishJump(boolean hanging)
    {
        this.jumpTarget = null;
        this.setFalling(false);
        this.timeSinceLastJump = this.getRandom().nextInt(180) + 60;
        this.setHanging(hanging);
    }

    @Override
    public boolean canBreath()
    {
        return true;
    }

    @Override
    protected PathNavigation createNavigation(Level worldIn)
    {
        return new PathNavigateCeiling(this, worldIn);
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
    public void addAdditionalSaveData(ValueOutput tagCompound)
    {
        super.addAdditionalSaveData(tagCompound);

        tagCompound.putBoolean("hanging", this.isHanging());
        tagCompound.putInt("timeSinceLastJump", this.timeSinceLastJump);
        tagCompound.putBoolean("jumpTargetNull", this.jumpTarget == null);
        if (this.jumpTarget != null)
        {
            tagCompound.putInt("jumpTargetX", this.jumpTarget.getX());
            tagCompound.putInt("jumpTargetY", this.jumpTarget.getY());
            tagCompound.putInt("jumpTargetZ", this.jumpTarget.getZ());
            tagCompound.putBoolean("jumpingToCeiling", this.jumpingToCeiling);
        }
    }

    @Override
    public void readAdditionalSaveData(ValueInput tagCompund)
    {
        super.readAdditionalSaveData(tagCompund);

        this.timeSinceLastJump = tagCompund.getIntOr("timeSinceLastJump", 0);
        if (tagCompund.getBooleanOr("jumpTargetNull", true))
        {
            this.jumpTarget = null;
        } else
        {
            this.jumpTarget = new BlockPos(tagCompund.getIntOr("jumpTargetX", 0), tagCompund.getIntOr("jumpTargetY", 0), tagCompund.getIntOr("jumpTargetZ", 0));
        }

        this.setHanging(tagCompund.getBooleanOr("hanging", false));
        this.setFalling(this.jumpTarget != null);
        this.jumpingToCeiling = this.jumpTarget != null
            && tagCompund.getBooleanOr("jumpingToCeiling", this.jumpTarget.getY() > this.getY());
        if (this.jumpingToCeiling)
        {
            this.setNoGravity(true);
        }
    }
}
