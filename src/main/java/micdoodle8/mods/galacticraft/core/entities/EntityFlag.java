/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.util.EntityDrops;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.util.ClientUtil;
import micdoodle8.mods.galacticraft.core.wrappers.FlagData;

public class EntityFlag extends Entity
{

    private static final EntityDataAccessor<String> OWNER = SynchedEntityData.defineId(EntityFlag.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(EntityFlag.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> TYPE = SynchedEntityData.defineId(EntityFlag.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FACING_ANGLE = SynchedEntityData.defineId(EntityFlag.class, EntityDataSerializers.INT);
    public double xPosition;
    public double yPosition;
    public double zPosition;
    public boolean indestructable = false;
    public FlagData flagData;

    public EntityFlag(EntityType<? extends EntityFlag> type, Level world)
    {
        super(type, world);
    }

    public EntityFlag(Level world, double x, double y, double z, int dir)
    {
        this(GCEntityTypes.FLAG.get(), world);
        this.setFacingAngle(dir);
        this.setPos(x, y, z);
        this.xPosition = x;
        this.yPosition = y;
        this.zPosition = z;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource par1DamageSource, float par2)
    {
        Entity e = par1DamageSource.getEntity();
        boolean flag = e instanceof Player && ((Player) e).isCreative();

        if (!this.level().isClientSide() && !this.isRemoved() && !this.indestructable)
        {
            if (this.isInvulnerableToBase(par1DamageSource))
            {
                return false;
            } else
            {
                this.syncVelocity = true;
                this.setDamage(this.getDamage() + par2 * 10);
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundType.METAL.getBreakSound(), SoundSource.BLOCKS, SoundType.METAL.getVolume(), SoundType.METAL.getPitch() + 1.0F);

                if (e instanceof Player && ((Player) e).isCreative())
                {
                    this.setDamage(100.0F);
                }

                if (flag || this.getDamage() > 40)
                {
                    if (!this.getPassengers().isEmpty())
                    {
                        this.ejectPassengers();
                    }

                    if (flag)
                    {
                        this.discard();
                    } else
                    {
                        this.discard();
                        this.dropItemStack();
                    }
                }

                return true;
            }
        } else
        {
            return true;
        }
    }

    @Override
    public ItemStack getPickResult()
    {
        return GCItemData.variantStack(GCItems.FLAG.get(), 1, this.getFlagType());
    }

    public int getWidth()
    {
        return 25;
    }

    public int getHeight()
    {
        return 40;
    }

    @Override
    public boolean isPickable()
    {
        return true;
    }

    @Override
    protected MovementEmission getMovementEmission()
    {
        return MovementEmission.NONE;
    }

    @Override
    public boolean isPushable()
    {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
        builder.define(OWNER, "");
        builder.define(DAMAGE, 0.0F);
        builder.define(TYPE, -1);
        builder.define(FACING_ANGLE, -1);
    }

    @Override
    public void readAdditionalSaveData(ValueInput par1NBTTagCompound)
    {
        this.setOwner(par1NBTTagCompound.getStringOr("Owner", ""));
        this.setFlagType(par1NBTTagCompound.getIntOr("Type", 0));
        this.indestructable = par1NBTTagCompound.getBooleanOr("Indestructable", false);

        this.xPosition = par1NBTTagCompound.getDoubleOr("TileX", 0.0D);
        this.yPosition = par1NBTTagCompound.getDoubleOr("TileY", 0.0D);
        this.zPosition = par1NBTTagCompound.getDoubleOr("TileZ", 0.0D);
        this.setFacingAngle(par1NBTTagCompound.getIntOr("AngleI", 0));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput par1NBTTagCompound)
    {
        par1NBTTagCompound.putString("Owner", String.valueOf(this.getOwner()));
        par1NBTTagCompound.putInt("Type", Integer.valueOf(this.getFlagType()));
        par1NBTTagCompound.putBoolean("Indestructable", this.indestructable);
        par1NBTTagCompound.putInt("AngleI", this.getFacingAngle());
        par1NBTTagCompound.putDouble("TileX", this.xPosition);
        par1NBTTagCompound.putDouble("TileY", this.yPosition);
        par1NBTTagCompound.putDouble("TileZ", this.zPosition);
    }

    public void dropItemStack()
    {
        EntityDrops.spawn(this, GCItemData.variantStack(GCItems.FLAG.get(), 1, this.getFlagType()), 0.0F);
    }

    @Override
    public void tick()
    {
        super.tick();

        if (this.level().isClientSide() && (this.tickCount - 1) % 20 == 0)
        {
            Player viewer = GalacticraftCore.proxy.getLocalPlayer();
            if (viewer != null)
            {
                this.flagData = ClientUtil.updateFlagData(this.getOwner(), viewer.distanceToSqr(this) < 2500D);
            }
        }

        BlockPos support = BlockPos.containing(this.getX(), this.getY() - 1, this.getZ());
        if (this.level().getBlockState(support).isAir())
        {
            this.setDeltaMovement(this.getDeltaMovement().add(0, -0.02D, 0));
        }

        this.move(MoverType.SELF, this.getDeltaMovement());
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 hitPos)
    {
        if (!this.level().isClientSide())
        {
            this.setFacingAngle(this.getFacingAngle() + 3);
        }

        return InteractionResult.SUCCESS;
    }

    public void setOwner(String par1)
    {
        this.getEntityData().set(OWNER, String.valueOf(par1));
    }

    public String getOwner()
    {
        return this.getEntityData().get(OWNER);
    }

    public void setDamage(float par1)
    {
        this.getEntityData().set(DAMAGE, Float.valueOf(par1));
    }

    public float getDamage()
    {
        return this.getEntityData().get(DAMAGE);
    }

    public void setFlagType(int par1)
    {
        this.getEntityData().set(TYPE, Integer.valueOf(par1));
    }

    public int getFlagType()
    {
        return this.getEntityData().get(TYPE);
    }

    public void setFacingAngle(int par1)
    {
        this.getEntityData().set(FACING_ANGLE, Integer.valueOf(par1));
    }

    public int getFacingAngle()
    {
        return this.getEntityData().get(FACING_ANGLE);
    }
}
