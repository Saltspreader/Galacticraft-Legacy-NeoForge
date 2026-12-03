/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.ContainerHelper;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.NonNullList;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import micdoodle8.mods.galacticraft.core.util.GCMath;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LinearInterpolationHandler;

import net.neoforged.neoforge.fluids.FluidStack;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.templates.FluidTank;

import micdoodle8.mods.galacticraft.core.GCFluids;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.inventory.IInventorySettable;
import micdoodle8.mods.galacticraft.core.network.PacketDynamicInventory;
import micdoodle8.mods.galacticraft.core.util.FluidUtil;

import io.netty.buffer.ByteBuf;

public abstract class EntityLanderBase extends EntityAdvancedMotion implements IInventorySettable, IScaleableFuelLevel
{

    private final int FUEL_TANK_CAPACITY = 5000;
    public FluidTank fuelTank = new FluidTank(this.FUEL_TANK_CAPACITY);
    protected boolean hasReceivedPacket;
    private UUID persistantRiderUUID;

    protected EntityLanderBase(EntityType<?> type, Level world)
    {
        super(type, world);
    }

    @Override
    public Vec3 getPassengerRidingPosition(Entity passenger)
    {
        return this.position().add(0, this.getMountedYOffset(), 0);
    }

    @Override
    protected boolean usesServerMovement()
    {
        return true;
    }

    @Override
    protected InterpolationHandler createInterpolationHandler()
    {
        return LinearInterpolationHandler.create(this);
    }

    @Override
    public boolean shouldSendAdvancedMotionPacket()
    {
        return false;
    }

    @Override
    public boolean canSetPositionClient()
    {
        return false;
    }

    @Override
    public int getScaledFuelLevel(int i)
    {
        final double fuelLevel = this.fuelTank.isEmpty() ? 0 : this.fuelTank.getFluid().getAmount();

        return (int) (fuelLevel * i / this.FUEL_TANK_CAPACITY);
    }

    @Override
    public boolean canCollideWith(Entity other)
    {
        return false;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location)
    {
        boolean openCargo = this.getPassengers().isEmpty() && this.canOpenCargo();
        if (!openCargo && !this.onGround())
        {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer serverPlayer)
        {
            if (openCargo)
            {
                this.openCargo(serverPlayer);
            }
            else
            {
                this.ejectPassengers();
            }
        }
        return InteractionResult.SUCCESS;
    }

    protected boolean canOpenCargo()
    {
        return true;
    }

    protected void openCargo(ServerPlayer player)
    {
        GCCoreUtil.openParachestInv(player, this);
    }

    protected void loadPlayerCargo(ServerPlayer player)
    {
        GCPlayerStats stats = GCPlayerStats.get(player);
        this.stacks = NonNullList.withSize(stats.getRocketStacks().size() + 1, ItemStack.EMPTY);
        this.fuelTank.setFluid(new FluidStack(GCFluids.FUEL.source.get(), stats.getFuelLevel()));

        for (int i = 0; i < stats.getRocketStacks().size(); i++)
        {
            if (!stats.getRocketStacks().get(i).isEmpty())
            {
                this.stacks.set(i, stats.getRocketStacks().get(i).copy());
            } else
            {
                this.stacks.get(i).setCount(0);
            }
        }

        this.snapTo(player.getX(), player.getY(), player.getZ(), 0, 0);
    }

    @Override
    public void tick()
    {
        super.tick();

        if (!this.level().isClientSide() && !this.stacks.isEmpty())
        {
            this.checkFluidTankTransfer(this.stacks.size() - 1, this.fuelTank);
        }

        AABB box = this.getBoundingBox().inflate(0.2D, 0.4D, 0.2D);

        final List<Entity> var15 = this.level().getEntities(this, box);

        if (var15 != null && !var15.isEmpty())
        {
            for (Entity entity : var15)
            {
                if (!this.getPassengers().contains(entity))
                {
                    this.pushEntityAway(entity);
                }
            }
        }
    }

    private void checkFluidTankTransfer(int slot, FluidTank tank)
    {
        FluidUtil.tryFillContainerFuel(tank, this.stacks, slot);
    }

    private void pushEntityAway(Entity entityToPush)
    {
        if (!this.getPassengers().contains(entityToPush) && this.getVehicle() != entityToPush)
        {
            double d0 = this.getX() - entityToPush.getX();
            double d1 = this.getZ() - entityToPush.getZ();
            double d2 = Mth.absMax(d0, d1);

            if (d2 >= 0.009999999776482582D)
            {
                d2 = GCMath.sqrt(d2);
                d0 /= d2;
                d1 /= d2;
                double d3 = 1.0D / d2;

                if (d3 > 1.0D)
                {
                    d3 = 1.0D;
                }

                d0 *= d3;
                d1 *= d3;
                d0 *= 0.05000000074505806D;
                d1 *= 0.05000000074505806D;
                entityToPush.push(-d0, 0.0D, -d1);
            }
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput nbt)
    {
        int invSize = nbt.getIntOr("rocketStacksLength", 0);
        if (invSize < 3)
        {
            invSize = 3;
        }
        this.stacks = NonNullList.withSize(invSize, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(nbt, this.stacks);

        if (nbt.read("fuelTank", ExtraCodecs.NBT).isPresent())
        {
            this.fuelTank.readFromNBT(nbt.read("fuelTank", CompoundTag.CODEC).orElseGet(CompoundTag::new));
        }

        if (nbt.read("RiderUUID_LSB", ExtraCodecs.NBT).isPresent())
        {
            this.persistantRiderUUID = new UUID(nbt.getLongOr("RiderUUID_LSB", 0L), nbt.getLongOr("RiderUUID_MSB", 0L));
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput nbt)
    {
        if (this.level().isClientSide())
            return;
        nbt.putInt("rocketStacksLength", this.stacks.size());

        ContainerHelper.saveAllItems(nbt, this.stacks);

        if (!this.fuelTank.isEmpty())
        {
            nbt.store("fuelTank", ExtraCodecs.NBT, this.fuelTank.writeToNBT(new CompoundTag()));
        }

        UUID id = this.getOwnerUUID();

        if (id != null)
        {
            nbt.putLong("RiderUUID_LSB", id.getLeastSignificantBits());
            nbt.putLong("RiderUUID_MSB", id.getMostSignificantBits());
        }
    }

    @Override
    public boolean shouldMove()
    {
        return this.ticks >= 40 && !this.onGround();
    }

    public abstract double getInitialMotionY();

    @Override
    public void tickInAir()
    {
    }

    @Override
    public ArrayList<Object> getNetworkedData()
    {
        var data = new ArrayList<Object>();
        if (!this.level().isClientSide())
        {
            data.add(this.stacks.size());
            data.add(this.fuelTank.getFluidAmount());
            data.add(this.onGround());
        }
        return data;
    }

    @Override
    public boolean networkedDataChanged()
    {
        return !this.level().isClientSide() && (this.ticks == 1 || this.ticks % this.getPacketTickSpacing() == 0);
    }

    @Override
    public boolean canRiderInteract()
    {
        return true;
    }

    @Override
    public int getPacketTickSpacing()
    {
        return 2;
    }

    @Override
    public double getPacketSendDistance()
    {
        return 250.0D;
    }

    @Override
    public void readNetworkedData(ByteBuf buffer)
    {
        if (this.level().isClientSide())
        {
            int cargoLength = buffer.readInt();
            if (!this.hasReceivedPacket || this.stacks.size() != cargoLength)
            {
                this.stacks = NonNullList.withSize(cargoLength, ItemStack.EMPTY);
                GalacticraftCore.packetPipeline.sendToServer(new PacketDynamicInventory(this));
            }
            this.hasReceivedPacket = true;
            this.fuelTank.setFluid(new FluidStack(GCFluids.FUEL.source.get(), buffer.readInt()));
            this.setOnGround(buffer.readBoolean());
        }
    }

    @Override
    public boolean allowDamageSource(DamageSource damageSource)
    {
        return !damageSource.is(DamageTypeTags.IS_EXPLOSION);
    }

    @Override
    public List<ItemStack> getItemsDropped()
    {
        return this.stacks;
    }

    @Override
    public int getContainerSize()
    {
        return this.stacks.size();
    }

    @Override
    public void setSizeInventory(int size)
    {
        this.stacks = NonNullList.withSize(size, ItemStack.EMPTY);
    }

    @Override
    public boolean canPlaceItem(int var1, ItemStack var2)
    {
        return false;
    }

    @Override
    public double getPacketRange()
    {
        return 50.0D;
    }

    @Override
    public UUID getOwnerUUID()
    {
        if (!this.getPassengers().isEmpty() && !(this.getPassengers().get(0) instanceof Player))
        {
            return null;
        }

        UUID id;

        if (!this.getPassengers().isEmpty())
        {
            id = this.getPassengers().get(0).getUUID();

            this.persistantRiderUUID = id;
        } else
        {
            id = this.persistantRiderUUID;
        }

        return id;
    }
}
