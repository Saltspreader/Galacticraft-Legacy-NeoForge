/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities;

import micdoodle8.mods.galacticraft.core.util.DamageSourceGC;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import java.util.List;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.server.level.ServerLevel;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import micdoodle8.mods.galacticraft.core.util.GCMath;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;


import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.TransformerHooks;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;

public class EntityMeteorChunk extends Entity
{

    private static final EntityDataAccessor<Boolean> IS_HOT = SynchedEntityData.defineId(EntityMeteorChunk.class, EntityDataSerializers.BOOLEAN);
    private int xTile = -1;
    private int yTile = -1;
    private int zTile = -1;
    private Block inTile;
    private int inData;

    public int canBePickedUp;
    public Entity shootingEntity;
    private int ticksInGround;
    private int ticksInAir;
    private boolean inGround;
    private float randYawInc;
    private float randPitchInc;

    private int knockbackStrength;


    public EntityMeteorChunk(Level world)
    {
        this(GCEntityTypes.METEOR_CHUNK.get(), world);
    }

    public EntityMeteorChunk(EntityType<? extends EntityMeteorChunk> type, Level world)
    {
        super(type, world);
        this.randPitchInc = this.getRandom().nextFloat() * 20 - 10;
        this.randYawInc = this.getRandom().nextFloat() * 20 - 10;
    }

    public EntityMeteorChunk(Level par1World, LivingEntity par2EntityLivingBase, float speed)
    {
        this(par1World);
        this.shootingEntity = par2EntityLivingBase;

        if (par2EntityLivingBase instanceof Player)
        {
            this.canBePickedUp = 1;
        }

        this.snapTo(par2EntityLivingBase.getX(), par2EntityLivingBase.getY() + par2EntityLivingBase.getEyeHeight(), par2EntityLivingBase.getZ(), par2EntityLivingBase.getYRot(),
            par2EntityLivingBase.getXRot());
        this.setPos(this.getX() - Mth.cos(this.getYRot() / Constants.RADIANS_TO_DEGREES) * 0.16F,
            this.getY() - 0.1D, this.getZ() - Mth.sin(this.getYRot() / Constants.RADIANS_TO_DEGREES) * 0.16F);
        this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, -Mth.sin(this.getYRot() / Constants.RADIANS_TO_DEGREES) * Mth.cos(this.getXRot() / Constants.RADIANS_TO_DEGREES)));
        this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, Mth.cos(this.getYRot() / Constants.RADIANS_TO_DEGREES) * Mth.cos(this.getXRot() / Constants.RADIANS_TO_DEGREES)));
        this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, -Mth.sin(this.getXRot() / Constants.RADIANS_TO_DEGREES)));
        this.shoot(this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z, speed * 1.5F, 1.0F);
    }

    public void shoot(double headingX, double headingY, double headingZ, float speed, float randMod)
    {
        float f2 = GCMath.sqrt(headingX * headingX + headingY * headingY + headingZ * headingZ);
        headingX /= f2;
        headingY /= f2;
        headingZ /= f2;
        headingX += this.getRandom().nextGaussian() * (this.getRandom().nextBoolean() ? -1 : 1) * 0.007499999832361937D * randMod;
        headingY += this.getRandom().nextGaussian() * (this.getRandom().nextBoolean() ? -1 : 1) * 0.007499999832361937D * randMod;
        headingZ += this.getRandom().nextGaussian() * (this.getRandom().nextBoolean() ? -1 : 1) * 0.007499999832361937D * randMod;
        headingX *= speed;
        headingY *= speed;
        headingZ *= speed;
        this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, headingX));
        this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, headingY));
        this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, headingZ));
        float f3 = GCMath.sqrt(headingX * headingX + headingZ * headingZ);
        this.setYRot((float) Math.atan2(headingX, headingZ) * Constants.RADIANS_TO_DEGREES);
        this.yRotO = this.getYRot();
        this.setXRot((float) Math.atan2(headingY, f3) * Constants.RADIANS_TO_DEGREES);
        this.xRotO = this.getXRot();
        this.ticksInGround = 0;
    }

    @Override
    public void lerpMotion(Vec3 velocity)
    {
        double par1 = velocity.x;
        double par3 = velocity.y;
        double par5 = velocity.z;
        super.lerpMotion(velocity);

        if (this.xRotO == 0.0F && this.yRotO == 0.0F)
        {
            float f = GCMath.sqrt(par1 * par1 + par5 * par5);
            this.setYRot((float) Math.atan2(par1, par5) * Constants.RADIANS_TO_DEGREES);
            this.yRotO = this.getYRot();
            this.setXRot((float) Math.atan2(par3, f) * Constants.RADIANS_TO_DEGREES);
            this.xRotO = this.getXRot();
            this.snapTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
            this.ticksInGround = 0;
        }
    }

    @Override
    public void tick()
    {
        super.tick();

        if (!this.level().isClientSide() && this.tickCount > 400 && this.isHot())
        {
            this.setHot(false);
        }

        if (this.xRotO == 0.0F && this.yRotO == 0.0F)
        {
            float f = GCMath.sqrt(this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().z * this.getDeltaMovement().z);
            this.setYRot((float) Math.atan2(this.getDeltaMovement().x, this.getDeltaMovement().z) * Constants.RADIANS_TO_DEGREES);
            this.yRotO = this.getYRot();
            this.setXRot((float) Math.atan2(this.getDeltaMovement().y, f) * Constants.RADIANS_TO_DEGREES);
            this.xRotO = this.getXRot();
        }

        BlockPos pos = new BlockPos(this.xTile, this.yTile, this.zTile);
        BlockState stateIn = this.level().getBlockState(pos);

        if (!this.level().getBlockState(pos).isAir())
        {
            boolean inside = stateIn.getCollisionShape(this.level(), pos).toAabbs().stream()
                .anyMatch(box -> box.move(pos).contains(this.position()));
            if (inside)
            {
                this.inGround = true;
            }
        }

        if (this.inGround)
        {
            Block j = this.level().getBlockState(pos).getBlock();
            int k = LegacyBlockMetadata.metadata(j, this.level().getBlockState(pos));

            if (j == this.inTile && k == this.inData)
            {
                ++this.ticksInGround;

                if (this.ticksInGround == 1200)
                {
                    this.discard();
                }
            } else
            {
                this.inGround = false;
                this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, this.getDeltaMovement().x * (this.getRandom().nextFloat() * 0.2F)));
                this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, this.getDeltaMovement().y * (this.getRandom().nextFloat() * 0.2F)));
                this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, this.getDeltaMovement().z * (this.getRandom().nextFloat() * 0.2F)));
                this.ticksInGround = 0;
                this.ticksInAir = 0;
            }
        } else
        {
            ++this.ticksInAir;
            Vec3 vec3 = new Vec3(this.getX(), this.getY(), this.getZ());
            Vec3 vec31 = new Vec3(this.getX() + this.getDeltaMovement().x, this.getY() + this.getDeltaMovement().y, this.getZ() + this.getDeltaMovement().z);
            BlockHitResult blockHit = this.level().clip(new ClipContext(vec3, vec31, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            HitResult movingobjectposition = blockHit.getType() == HitResult.Type.BLOCK ? blockHit : null;
            vec3 = new Vec3(this.getX(), this.getY(), this.getZ());
            vec31 = new Vec3(this.getX() + this.getDeltaMovement().x, this.getY() + this.getDeltaMovement().y, this.getZ() + this.getDeltaMovement().z);

            if (movingobjectposition != null)
            {
                vec31 = blockHit.getLocation();
            }

            this.setXRot(this.getXRot() + 1F);

            Entity entity = null;
            List<Entity> list = this.level().getEntities(this, this.getBoundingBox().expandTowards(this.getDeltaMovement()).inflate(1.0D, 1.0D, 1.0D));
            double d0 = 0.0D;
            int l;
            final double border = 0.3D;

            for (l = 0; l < list.size(); ++l)
            {
                Entity entity1 = list.get(l);

                if (entity1.isPickable() && (entity1 != this.shootingEntity || this.ticksInAir >= 5))
                {
                    AABB axisalignedbb1 = entity1.getBoundingBox().inflate(border, border, border);
                    var intercept = axisalignedbb1.clip(vec3, vec31);

                    if (intercept.isPresent())
                    {
                        double d1 = vec3.distanceTo(intercept.get());

                        if (d1 < d0 || d0 == 0.0D)
                        {
                            entity = entity1;
                            d0 = d1;
                        }
                    }
                }
            }

            if (entity != null)
            {
                movingobjectposition = new EntityHitResult(entity);
            }

            if (movingobjectposition instanceof EntityHitResult playerHit && playerHit.getEntity() instanceof Player entityplayer)
            {

                if (entityplayer.getAbilities().invulnerable || this.shootingEntity instanceof Player && !((Player) this.shootingEntity).canHarmPlayer(entityplayer))
                {
                    movingobjectposition = null;
                }
            }

            float f2;
            float f3;
            double damage = ConfigManagerCore.hardMode ? 3.2D : 1.6D;

            if (movingobjectposition != null)
            {
                if (movingobjectposition instanceof EntityHitResult entityHit)
                {
                    f2 = GCMath.sqrt(this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().y * this.getDeltaMovement().y + this.getDeltaMovement().z * this.getDeltaMovement().z);
                    int i1 = Mth.ceil(f2 * damage);

                    DamageSource damagesource = DamageSourceGC.source(this.level(), DamageSourceGC.METEOR_CHUNK,
                        this, this.shootingEntity == null ? this : this.shootingEntity);

                    if (this.isOnFire() && !(entityHit.getEntity() instanceof Enderman))
                    {
                        entityHit.getEntity().igniteForSeconds(2);
                    }

                    if (entityHit.getEntity().hurtOrSimulate(damagesource, i1))
                    {
                        if (entityHit.getEntity() instanceof LivingEntity)
                        {
                            LivingEntity entitylivingbase = (LivingEntity) entityHit.getEntity();

                            if (!this.level().isClientSide())
                            {
                                entitylivingbase.setArrowCount(entitylivingbase.getArrowCount() + 1);
                            }

                            if (this.knockbackStrength > 0)
                            {
                                f3 = GCMath.sqrt(this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().z * this.getDeltaMovement().z);

                                if (f3 > 0.0F)
                                {
                                    entityHit.getEntity().addDeltaMovement(new Vec3(this.getDeltaMovement().x * this.knockbackStrength * 0.6000000238418579D / f3, 0.1D,
                                        this.getDeltaMovement().z * this.knockbackStrength * 0.6000000238418579D / f3));
                                }
                            }

                            if (this.shootingEntity != null && this.level() instanceof ServerLevel server)
                            {
                                EnchantmentHelper.doPostAttackEffects(server, entitylivingbase, damagesource);
                            }

                            if (this.shootingEntity != null && entityHit.getEntity() != this.shootingEntity && entityHit.getEntity() instanceof Player
                                && this.shootingEntity instanceof ServerPlayer)
                            {
                                ((ServerPlayer) this.shootingEntity).connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.PLAY_ARROW_HIT_SOUND, 0F));
                            }
                        }

                        if (!(entityHit.getEntity() instanceof Enderman))
                        {
                            this.discard();
                            return;
                        }
                    } else
                    {
                        this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, this.getDeltaMovement().x * (-0.10000000149011612D)));
                        this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, this.getDeltaMovement().y * (-0.10000000149011612D)));
                        this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, this.getDeltaMovement().z * (-0.10000000149011612D)));
                        this.setYRot(this.getYRot() + 180.0F);
                        this.yRotO += 180.0F;
                        this.ticksInAir = 0;
                    }
                } else
                {
                    this.xTile = blockHit.getBlockPos().getX();
                    this.yTile = blockHit.getBlockPos().getY();
                    this.zTile = blockHit.getBlockPos().getZ();
                    BlockState state = this.level().getBlockState(blockHit.getBlockPos());
                    this.inTile = state.getBlock();
                    this.inData = LegacyBlockMetadata.metadata(this.inTile, state);
                    this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, (float) (blockHit.getLocation().x - this.getX())));
                    this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, (float) (blockHit.getLocation().y - this.getY())));
                    this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, (float) (blockHit.getLocation().z - this.getZ())));
                    Vec3 contactOffset = this.getDeltaMovement().normalize().scale(0.05D);
                    this.setPos(this.position().subtract(contactOffset));
                    this.inGround = true;

                    BlockState hitState = this.level().getBlockState(blockHit.getBlockPos());
                    if (!hitState.isAir())
                    {
                        hitState.entityInside(this.level(), blockHit.getBlockPos(), this, InsideBlockEffectApplier.NOOP, true);
                    }
                }
            }

            this.setPos(this.position().add(this.getDeltaMovement()));

            if (!this.onGround())
            {
                this.setXRot(this.getXRot() + this.randPitchInc);
                this.setYRot(this.getYRot() + this.randYawInc);
            }

            float f4 = 0.99F;

            if (this.isInWater())
            {
                for (int j1 = 0; j1 < 4; ++j1)
                {
                    f3 = 0.25F;
                    this.level().addParticle(ParticleTypes.BUBBLE, this.getX() - this.getDeltaMovement().x * f3, this.getY() - this.getDeltaMovement().y * f3, this.getZ() - this.getDeltaMovement().z * f3, this.getDeltaMovement().x, this.getDeltaMovement().y,
                        this.getDeltaMovement().z);
                }
                if (!this.level().isClientSide() && this.isHot())
                {
                    this.setHot(false);
                }
                f4 = 0.8F;
            }

            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, this.getDeltaMovement().x * (f4)));
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, this.getDeltaMovement().y * (f4)));
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, this.getDeltaMovement().z * (f4)));
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, this.getDeltaMovement().y - (TransformerHooks.getGravityForEntity(this))));
            this.applyEffectsFromBlocks();
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
        builder.define(IS_HOT, false);
    }

    public boolean isHot()
    {
        return this.getEntityData().get(IS_HOT);
    }

    public void setHot(boolean isHot)
    {
        this.getEntityData().set(IS_HOT, isHot);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput nbttagcompound)
    {

    }

    @Override
    protected void addAdditionalSaveData(ValueOutput nbttagcompound)
    {

    }

    @Override
    public void playerTouch(Player entityPlayer)
    {
        if (!this.level().isClientSide() && this.inGround)
        {
            boolean flag = this.canBePickedUp == 1 || this.canBePickedUp == 2 && entityPlayer.isCreative();

            if (this.canBePickedUp == 1 && !entityPlayer.getInventory().add(new ItemStack(GCItems.METEOR_CHUNK.get())))
            {
                flag = false;
            }

            if (flag)
            {
                this.playSound(SoundEvents.ITEM_PICKUP, 0.2F, ((this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F);
                entityPlayer.take(this, 1);
                this.discard();
            }
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount)
    {
        return false;
    }

    @Override
    public boolean isAttackable()
    {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance)
    {
        double d0 = this.getBoundingBox().getSize();

        if (Double.isNaN(d0))
        {
            d0 = 1.0D;
        }

        d0 = d0 * 64.0D * 10.0;
        return distance < d0 * d0;
    }
}
