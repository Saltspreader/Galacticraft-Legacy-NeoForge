/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.entities;

import micdoodle8.mods.galacticraft.core.network.GalacticraftChannelHandler.TargetPoint;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraftforge.api.distmarker.Dist;
import java.util.List;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStatsClient;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.asteroids.network.PacketSimpleAsteroids;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import micdoodle8.mods.galacticraft.core.util.SolarEnvironment;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.NumericTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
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
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityGrapple extends Entity
{

    private static final EntityDataAccessor<Integer> PULLING_ENTITY_ID = SynchedEntityData.defineId(EntityGrapple.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> IS_PULLING = SynchedEntityData.defineId(EntityGrapple.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<ItemStack> STRING_ITEM_STACK = SynchedEntityData.defineId(EntityGrapple.class, EntityDataSerializers.ITEM_STACK);
    private BlockPos hitVec;
    private Block hitBlock;
    private int inData;
    private boolean inGround;
    public int canBePickedUp;
    public int arrowShake;
    public Player shootingEntity;
    private int ticksInGround;
    private int ticksInAir;
    public float rotationRoll;
    public float prevRotationRoll;
    public boolean pullingPlayer;

    public EntityGrapple(Level par1World)
    {
        this(GCEntityTypes.GRAPPLE.get(), par1World);
    }

    public EntityGrapple(EntityType<? extends EntityGrapple> type, Level level)
    {
        super(type, level);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount)
    {
        return false;
    }

    public EntityGrapple(Level par1World, Player shootingEntity, float par3, ItemStack stringStack)
    {
        this(par1World);
        this.shootingEntity = shootingEntity;

        if (shootingEntity != null)
        {
            this.canBePickedUp = 1;
            this.snapTo(shootingEntity.getX(), shootingEntity.getY() + shootingEntity.getEyeHeight(), shootingEntity.getZ(), shootingEntity.getYRot(), shootingEntity.getXRot());
        }

        this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, -Mth.sin(this.getYRot() / Constants.RADIANS_TO_DEGREES) * Mth.cos(this.getXRot() / Constants.RADIANS_TO_DEGREES)));
        this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, Mth.cos(this.getYRot() / Constants.RADIANS_TO_DEGREES) * Mth.cos(this.getXRot() / Constants.RADIANS_TO_DEGREES)));
        this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, -Mth.sin(this.getXRot() / Constants.RADIANS_TO_DEGREES)));
        this.setPos(this.position().add(this.getDeltaMovement()));
//        this.yOffset = -1.5F;
        this.setPos(this.getX(), this.getY(), this.getZ());
        this.shoot(this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z, par3 * 1.5F, 1.0F);
        this.updateStringStack(stringStack);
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

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
        builder.define(PULLING_ENTITY_ID, 0);
        builder.define(IS_PULLING, false);
        builder.define(STRING_ITEM_STACK, new ItemStack(Items.STRING));
    }

    public void shoot(double par1, double par3, double par5, float par7, float par8)
    {
        float f2 = GCMath.sqrt(par1 * par1 + par3 * par3 + par5 * par5);
        par1 /= f2;
        par3 /= f2;
        par5 /= f2;
        par1 += this.getRandom().nextGaussian() * (this.getRandom().nextBoolean() ? -1 : 1) * 0.007499999832361937D * par8;
        par3 += this.getRandom().nextGaussian() * (this.getRandom().nextBoolean() ? -1 : 1) * 0.007499999832361937D * par8;
        par5 += this.getRandom().nextGaussian() * (this.getRandom().nextBoolean() ? -1 : 1) * 0.007499999832361937D * par8;
        par1 *= par7;
        par3 *= par7;
        par5 *= par7;
        this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, par1));
        this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, par3));
        this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, par5));
        float f3 = GCMath.sqrt(par1 * par1 + par5 * par5);
        this.setYRot((float) Math.atan2(par1, par5) * Constants.RADIANS_TO_DEGREES);
        this.yRotO = this.getYRot();
        this.setXRot((float) Math.atan2(par3, f3) * Constants.RADIANS_TO_DEGREES);
        this.xRotO = this.getXRot();
        this.ticksInGround = 0;
    }

    @Override
    public void lerpMotion(Vec3 velocity)
    {
        double par1 = velocity.x;
        double par3 = velocity.y;
        double par5 = velocity.z;
        this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, par1));
        this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, par3));
        this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, par5));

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

        this.prevRotationRoll = this.rotationRoll;

        if (!this.level().isClientSide())
        {
            this.updateShootingEntity();

            if (this.getPullingEntity())
            {
                Player shootingEntity = this.getShootingEntity();
                if (shootingEntity != null)
                {
                    double deltaPosition = this.distanceToSqr(shootingEntity);

                    Vector3 mot = new Vector3(shootingEntity.getDeltaMovement().x, shootingEntity.getDeltaMovement().y, shootingEntity.getDeltaMovement().z);

                    if (mot.getMagnitudeSquared() < 0.01 && this.pullingPlayer)
                    {
                        if (deltaPosition < 10)
                        {
                            this.playerTouch(shootingEntity);
                        }
                        this.updatePullingEntity(false);
                        this.discard();
                    }

                    this.pullingPlayer = true;
                }
            }
        } else
        {
            if (this.getPullingEntity())
            {
                Player shootingEntity = this.getShootingEntity();
                if (shootingEntity != null)
                {
                    shootingEntity.setDeltaMovement((this.getX() - shootingEntity.getX()) / 12.0F, (this.getY() - shootingEntity.getY()) / 12.0F, (this.getZ() - shootingEntity.getZ()) / 12.0F);
                    if (shootingEntity.level().isClientSide() && SolarEnvironment.isOrbitLevel(shootingEntity.level()))
                    {
                        GCPlayerStatsClient stats = GCPlayerStatsClient.get(shootingEntity);
                        if (stats != null)
                        {
                            stats.getFreefallHandler().updateFreefall(shootingEntity);
                        }
                    }
                }
            }
        }

        if (this.xRotO == 0.0F && this.yRotO == 0.0F)
        {
            float f = GCMath.sqrt(this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().z * this.getDeltaMovement().z);
            this.setYRot((float) Math.atan2(this.getDeltaMovement().x, this.getDeltaMovement().z) * Constants.RADIANS_TO_DEGREES);
            this.yRotO = this.getYRot();
            this.setXRot((float) Math.atan2(this.getDeltaMovement().y, f) * Constants.RADIANS_TO_DEGREES);
            this.xRotO = this.getXRot();
        }

        if (this.hitVec != null)
        {
            BlockState state = this.level().getBlockState(this.hitVec);

            if (!state.isAir())
            {
                boolean inside = state.getCollisionShape(this.level(), this.hitVec).toAabbs().stream()
                    .anyMatch(box -> box.move(this.hitVec).contains(this.position()));
                if (inside)
                {
                    this.inGround = true;
                }
            }
        }

        if (this.arrowShake > 0)
        {
            --this.arrowShake;
        }

        if (this.inGround)
        {
            if (this.hitVec != null)
            {
                BlockState state = this.level().getBlockState(this.hitVec);
                Block block = state.getBlock();
                int j = LegacyBlockMetadata.metadata(block, state);

                if (block == this.hitBlock && j == this.inData)
                {
                    if (this.shootingEntity != null)
                    {
                        this.shootingEntity.setDeltaMovement((this.getX() - this.shootingEntity.getX()) / 16.0F,
                            (this.getY() - this.shootingEntity.getY()) / 16.0F, (this.getZ() - this.shootingEntity.getZ()) / 16.0F);
                        if (this.shootingEntity instanceof ServerPlayer)
                            GalacticraftCore.handler.preventFlyingKicks((ServerPlayer) this.shootingEntity);
                    }

                    if (!this.level().isClientSide() && this.ticksInGround < 5)
                    {
                        this.updatePullingEntity(true);
                    }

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
            }
        } else
        {
            this.rotationRoll += 5;
            ++this.ticksInAir;

            if (!this.level().isClientSide())
            {
                this.updatePullingEntity(false);
            }

            if (this.shootingEntity != null && this.distanceToSqr(this.shootingEntity) >= 40 * 40)
            {
                this.discard();
            }

            Vec3 vec31 = new Vec3(this.getX(), this.getY(), this.getZ());
            Vec3 vec3 = new Vec3(this.getX() + this.getDeltaMovement().x, this.getY() + this.getDeltaMovement().y, this.getZ() + this.getDeltaMovement().z);
            BlockHitResult blockHit = this.level().clip(new ClipContext(vec31, vec3, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            HitResult movingobjectposition = blockHit.getType() == HitResult.Type.BLOCK ? blockHit : null;
            vec31 = new Vec3(this.getX(), this.getY(), this.getZ());
            vec3 = new Vec3(this.getX() + this.getDeltaMovement().x, this.getY() + this.getDeltaMovement().y, this.getZ() + this.getDeltaMovement().z);

            if (movingobjectposition != null)
            {
                vec3 = blockHit.getLocation();
            }

            Entity entity = null;
            List<Entity> list = this.level().getEntities(this, this.getBoundingBox().expandTowards(this.getDeltaMovement()).inflate(1.0D, 1.0D, 1.0D));
            double d0 = 0.0D;
            int i;
            final double border = 0.3D;

            for (i = 0; i < list.size(); ++i)
            {
                Entity entity1 = list.get(i);

                if (entity1.isPickable() && (entity1 != this.shootingEntity || this.ticksInAir >= 5))
                {
                    AABB axisalignedbb1 = entity1.getBoundingBox().inflate(border, border, border);
                    var intercept = axisalignedbb1.clip(vec31, vec3);

                    if (intercept.isPresent())
                    {
                        double d1 = vec31.distanceTo(intercept.get());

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

                if (entityplayer.getAbilities().invulnerable || this.shootingEntity != null && !this.shootingEntity.canHarmPlayer(entityplayer))
                {
                    movingobjectposition = null;
                }
            }

            float motion;

            if (movingobjectposition != null)
            {
                if (movingobjectposition instanceof BlockHitResult)
                {
                    this.hitVec = blockHit.getBlockPos();
                    BlockState state = this.level().getBlockState(this.hitVec);
                    this.hitBlock = state.getBlock();
                    this.inData = LegacyBlockMetadata.metadata(state.getBlock(), state);
                    this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, (float) (blockHit.getLocation().x - this.getX())));
                    this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, (float) (blockHit.getLocation().y - this.getY())));
                    this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, (float) (blockHit.getLocation().z - this.getZ())));
                    motion = GCMath.sqrt(this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().y * this.getDeltaMovement().y + this.getDeltaMovement().z * this.getDeltaMovement().z);
                    if (motion > 0)
                    {
                        this.setPos(this.position().subtract(this.getDeltaMovement().scale(0.05D / motion)));
                    }
                    this.playSound(SoundEvents.ARROW_HIT, 1.0F, 1.2F / (this.getRandom().nextFloat() * 0.2F + 0.9F));
                    this.inGround = true;
                    this.arrowShake = 7;

                    if (!state.isAir())
                    {
                        state.entityInside(this.level(), this.hitVec, this, InsideBlockEffectApplier.NOOP, true);
                    }
                }
            }

            this.setPos(this.position().add(this.getDeltaMovement()));
            motion = GCMath.sqrt(this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().z * this.getDeltaMovement().z);
            this.setYRot((float) Math.atan2(this.getDeltaMovement().x, this.getDeltaMovement().z) * Constants.RADIANS_TO_DEGREES);
            this.setXRot((float) Math.atan2(this.getDeltaMovement().y, motion) * Constants.RADIANS_TO_DEGREES);

            while (this.getXRot() - this.xRotO < -180.0F)
            {
                this.xRotO -= 360.0F;
            }

            while (this.getXRot() - this.xRotO >= 180.0F)
            {
                this.xRotO += 360.0F;
            }

            while (this.getYRot() - this.yRotO < -180.0F)
            {
                this.yRotO -= 360.0F;
            }

            while (this.getYRot() - this.yRotO >= 180.0F)
            {
                this.yRotO += 360.0F;
            }

            this.setXRot(this.xRotO + (this.getXRot() - this.xRotO) * 0.2F);
            this.setYRot(this.yRotO + (this.getYRot() - this.yRotO) * 0.2F);

            if (this.isInWater())
            {
                float f4 = 0.25F;
                for (int l = 0; l < 4; ++l)
                {
                    this.level().addParticle(ParticleTypes.BUBBLE, this.getX() - this.getDeltaMovement().x * f4, this.getY() - this.getDeltaMovement().y * f4, this.getZ() - this.getDeltaMovement().z * f4, this.getDeltaMovement().x, this.getDeltaMovement().y,
                        this.getDeltaMovement().z);
                }

            }

            if (this.isInWaterOrRain())
            {
                this.extinguishFire();
            }

            this.setPos(this.getX(), this.getY(), this.getZ());
            this.applyEffectsFromBlocks();
        }

        if (!this.level().isClientSide() && (this.ticksInGround - 1) % 10 == 0)
        {
            GalacticraftCore.packetPipeline
                .sendToAllAround(new PacketSimpleAsteroids(PacketSimpleAsteroids.EnumSimplePacketAsteroids.C_UPDATE_GRAPPLE_POS, GCCoreUtil.getDimensionID(this.level()), new Object[]
                {this.getId(), new Vector3(this)}), new TargetPoint(GCCoreUtil.getDimensionID(this.level()), this.getX(), this.getY(), this.getZ(), 150));
        }
    }

    @Override
    public void addAdditionalSaveData(ValueOutput par1NBTTagCompound)
    {
        if (this.hitVec != null)
        {
            par1NBTTagCompound.putInt("xTile", this.hitVec.getX());
            par1NBTTagCompound.putInt("yTile", this.hitVec.getY());
            par1NBTTagCompound.putInt("zTile", this.hitVec.getZ());
        }
        par1NBTTagCompound.putShort("life", (short) this.ticksInGround);
        if (this.hitBlock != null)
        {
            par1NBTTagCompound.putString("hitBlock", BuiltInRegistries.BLOCK.getKey(this.hitBlock).toString());
        }
        par1NBTTagCompound.putByte("inData", (byte) this.inData);
        par1NBTTagCompound.putByte("shake", (byte) this.arrowShake);
        par1NBTTagCompound.putByte("inGround", (byte) (this.inGround ? 1 : 0));
        par1NBTTagCompound.putByte("pickup", (byte) this.canBePickedUp);
        ItemStack rope = this.getStringItemStack();
        if (!rope.isEmpty())
        {
            par1NBTTagCompound.store("StringItem", ItemStack.CODEC, rope);
        }
    }

    @Override
    public void readAdditionalSaveData(ValueInput par1NBTTagCompound)
    {
        if (par1NBTTagCompound.read("xTile", ExtraCodecs.NBT).isPresent())
        {
            this.hitVec = new BlockPos(par1NBTTagCompound.getIntOr("xTile", 0), par1NBTTagCompound.getIntOr("yTile", 0), par1NBTTagCompound.getIntOr("zTile", 0));
        }

        this.ticksInGround = par1NBTTagCompound.getShortOr("life", (short) 0);
        this.hitBlock = par1NBTTagCompound.getString("hitBlock").map(Identifier::tryParse)
            .flatMap(BuiltInRegistries.BLOCK::getOptional)
            .orElseGet(() -> this.hitVec == null ? null : this.level().getBlockState(this.hitVec).getBlock());
        this.inData = par1NBTTagCompound.getByteOr("inData", (byte) 0) & 255;
        this.arrowShake = par1NBTTagCompound.getByteOr("shake", (byte) 0) & 255;
        this.inGround = par1NBTTagCompound.getByteOr("inGround", (byte) 0) == 1;

        if ((par1NBTTagCompound.read("pickup", ExtraCodecs.NBT).orElse(null) instanceof NumericTag))
        {
            this.canBePickedUp = par1NBTTagCompound.getByteOr("pickup", (byte) 0);
        } else if ((par1NBTTagCompound.read("player", ExtraCodecs.NBT).orElse(null) instanceof NumericTag))
        {
            this.canBePickedUp = par1NBTTagCompound.getBooleanOr("player", false) ? 1 : 0;
        }

        ItemStack stringStack = par1NBTTagCompound.read("StringItem", ItemStack.CODEC).orElseGet(() ->
            par1NBTTagCompound.getString("stringStack").map(Identifier::tryParse)
                .flatMap(BuiltInRegistries.ITEM::getOptional)
                .map(ItemStack::new).orElseGet(() -> new ItemStack(Items.STRING)));
        this.updateStringStack(stringStack);
    }

    @Override
    public void playerTouch(Player entityPlayer)
    {
        if (!this.level().isClientSide() && this.inGround && this.arrowShake <= 0)
        {
            boolean flag = this.canBePickedUp == 1 || this.canBePickedUp == 2 && entityPlayer.isCreative();

            if (this.canBePickedUp == 1 && !getStringItemStack().isEmpty() && !entityPlayer.getInventory().add(getStringItemStack().copy()))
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
    protected MovementEmission getMovementEmission()
    {
        return MovementEmission.NONE;
    }

//    @Override
//    @OnlyIn(Dist.CLIENT)
//    public float getShadowSize()
//    {
//        return 0.0F;
//    }

    @Override
    public boolean isAttackable()
    {
        return false;
    }

    private void updateShootingEntity()
    {
        if (this.shootingEntity != null)
        {
            this.getEntityData().set(PULLING_ENTITY_ID, this.shootingEntity.getId());
        }
    }

    public Player getShootingEntity()
    {
        Entity entity = this.level().getEntity(this.getEntityData().get(PULLING_ENTITY_ID));

        if (entity instanceof Player)
        {
            return (Player) entity;
        }

        return null;
    }

    public void updatePullingEntity(boolean pulling)
    {
        this.getEntityData().set(IS_PULLING, pulling);
    }

    public void updateStringStack(ItemStack stringStack)
    {
        this.getEntityData().set(STRING_ITEM_STACK, stringStack);
    }

    public boolean getPullingEntity()
    {
        return this.getEntityData().get(IS_PULLING);
    }

    public ItemStack getStringItemStack()
    {
        return this.getEntityData().get(STRING_ITEM_STACK);
    }
}
