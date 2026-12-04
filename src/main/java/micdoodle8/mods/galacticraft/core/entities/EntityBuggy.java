/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities;

import net.minecraft.world.damagesource.DamageTypes;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.IFluidHandler.FluidAction;
import net.minecraft.world.ContainerHelper;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.client.Minecraft;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.network.chat.Component;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LinearInterpolationHandler;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.NonNullList;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import net.neoforged.neoforge.fluids.FluidStack;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.templates.FluidTank;
import micdoodle8.mods.galacticraft.core.network.GalacticraftChannelHandler.TargetPoint;

import micdoodle8.mods.galacticraft.api.entity.IDockable;
import micdoodle8.mods.galacticraft.api.tile.IFuelDock;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.TransformerHooks;
import micdoodle8.mods.galacticraft.core.network.IPacketReceiver;
import micdoodle8.mods.galacticraft.core.network.NetworkUtil;
import micdoodle8.mods.galacticraft.core.network.PacketDynamic;
import micdoodle8.mods.galacticraft.core.tick.KeyHandlerClient;
import micdoodle8.mods.galacticraft.core.tile.TileEntityBuggyFueler;
import micdoodle8.mods.galacticraft.core.util.FluidUtil;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

import io.netty.buffer.ByteBuf;

public class EntityBuggy extends Entity implements Container, IPacketReceiver, IDockable
{

    private static final EntityDataAccessor<Integer> CURRENT_DAMAGE = SynchedEntityData.defineId(EntityBuggy.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TIME_SINCE_HIT = SynchedEntityData.defineId(EntityBuggy.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ROCK_DIRECTION = SynchedEntityData.defineId(EntityBuggy.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CARGO_MODULES = SynchedEntityData.defineId(EntityBuggy.class, EntityDataSerializers.INT);
    public static final int tankCapacity = 1000;
    public FluidTank buggyFuelTank = new FluidTank(EntityBuggy.tankCapacity);
    protected long ticks = 0;
    public int buggyType;
    public int currentDamage;
    public int timeSinceHit;
    public int rockDirection;
    public double speed;
    public float wheelRotationZ;
    public float wheelRotationX;
    float maxSpeed = 0.5F;
    float accel = 0.2F;
    float turnFactor = 3.0F;
    public String texture;
    private NonNullList<ItemStack> stacks = NonNullList.withSize(60, ItemStack.EMPTY);
    private IFuelDock landingPad;
    private int timeClimbing;

    public EntityBuggy(EntityType<? extends EntityBuggy> type, Level level)
    {
        super(type, level);
        this.blocksBuilding = true;
    }

    public EntityBuggy(Level var1, double var2, double var4, double var6, int type)
    {
        this(GCEntityTypes.BUGGY.get(), var1);
        this.setPos(var2, var4, var6);
        this.setBuggyType(type);
        this.stacks = NonNullList.withSize(this.buggyType * 18, ItemStack.EMPTY);
    }

    public int getScaledFuelLevel(int i)
    {
        final double fuelLevel = this.buggyFuelTank.isEmpty() ? 0 : this.buggyFuelTank.getFluid().getAmount();

        return (int) (fuelLevel * i / EntityBuggy.tankCapacity);
    }

    @Override
    public ItemStack getPickResult()
    {
        return GCItemData.variantStack(GCItems.buggy, 1, this.buggyType);
    }

    public int getBuggyType()
    {
        return this.getEntityData().get(CARGO_MODULES);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
        builder.define(CURRENT_DAMAGE, 0);
        builder.define(TIME_SINCE_HIT, 0);
        builder.define(ROCK_DIRECTION, 1);
        builder.define(CARGO_MODULES, 0);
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

    public double getMountedYOffset()
    {
        return this.getBbHeight() - 3.0D;
    }

    @Override
    public boolean isPickable()
    {
        return !this.isRemoved();
    }

    public void setBuggyType(int par1)
    {
        this.buggyType = Mth.clamp(par1, 0, 3);
        this.getEntityData().set(CARGO_MODULES, this.buggyType);
    }

    @Override
    public Vec3 getPassengerRidingPosition(Entity passenger)
    {
        final double offsetX = Math.cos(this.getYRot() / Constants.RADIANS_TO_DEGREES_D + 114.8) * -0.5D;
        final double offsetZ = Math.sin(this.getYRot() / Constants.RADIANS_TO_DEGREES_D + 114.8) * -0.5D;
        return this.position().add(offsetX, 0.4F, offsetZ);
    }

    @Override
    protected InterpolationHandler createInterpolationHandler()
    {
        return LinearInterpolationHandler.create(this, 2);
    }

    @Override
    public void animateHurt(float yaw)
    {
        this.getEntityData().set(ROCK_DIRECTION, -this.getEntityData().get(ROCK_DIRECTION));
        this.getEntityData().set(TIME_SINCE_HIT, 10);
        this.getEntityData().set(CURRENT_DAMAGE, this.getEntityData().get(CURRENT_DAMAGE) * 5);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource var1, float var2)
    {
        if (this.isRemoved() || var1.is(DamageTypes.CACTUS))
        {
            return true;
        } else
        {
            Entity e = var1.getEntity();
            boolean flag = e instanceof Player && ((Player) e).isCreative();

            if (this.isInvulnerableToBase(var1) || (e instanceof LivingEntity && !(e instanceof Player)))
            {
                return false;
            } else
            {
                this.getEntityData().set(ROCK_DIRECTION, -this.getEntityData().get(ROCK_DIRECTION));
                this.getEntityData().set(TIME_SINCE_HIT, 10);
                this.getEntityData().set(CURRENT_DAMAGE, (int) (this.getEntityData().get(CURRENT_DAMAGE) + var2 * 10));
                this.syncVelocity = true;

                if (e instanceof Player && ((Player) e).isCreative())
                {
                    this.getEntityData().set(CURRENT_DAMAGE, 100);
                }

                if (flag || this.getEntityData().get(CURRENT_DAMAGE) > 2)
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
                        if (!this.level().isClientSide())
                        {
                            this.dropBuggyAsItem();
                        }
                    }
                    this.discard();
                }

                return true;
            }
        }
    }

    public void dropBuggyAsItem()
    {
        if (this.level() instanceof ServerLevel serverLevel)
        {
            List<ItemStack> dropped = this.getItemsDropped();
            if (dropped != null)
            {
                for (ItemStack item : dropped)
                {
                    this.spawnAtLocation(serverLevel, item.copy(), 0);
                }
            }
        }
    }

    public List<ItemStack> getItemsDropped()
    {
        final List<ItemStack> items = new ArrayList<ItemStack>();

        ItemStack buggy = GCItemData.variantStack(GCItems.buggy, 1, this.buggyType);
        GCItemData.setInt(buggy, "BuggyFuel", this.buggyFuelTank.getFluidAmount());
        items.add(buggy);

        for (ItemStack item : this.stacks)
        {
            if (!item.isEmpty())
            {
                items.add(item);
            }
        }

        return items;
    }

    @Override
    public void tick()
    {
        super.tick();

        if (this.level().isClientSide())
        {
            Vec3 movement = this.position().subtract(this.xo, this.yo, this.zo);
            double yaw = this.getYRot() / Constants.RADIANS_TO_DEGREES_D;
            double forward = movement.z * Math.cos(yaw) - movement.x * Math.sin(yaw);
            this.wheelRotationX = (this.wheelRotationX - (float) forward * 150F) % 360F;
            float turn = Mth.wrapDegrees(this.getYRot() - this.yRotO);
            this.wheelRotationZ = Mth.clamp(this.wheelRotationZ * 0.9F - turn / this.turnFactor, -30F, 30F);
            return;
        }

        this.ticks++;
        if (this.getEntityData().get(TIME_SINCE_HIT) > 0)
        {
            this.getEntityData().set(TIME_SINCE_HIT, this.getEntityData().get(TIME_SINCE_HIT) - 1);
        }
        if (this.getEntityData().get(CURRENT_DAMAGE) > 0)
        {
            this.getEntityData().set(CURRENT_DAMAGE, this.getEntityData().get(CURRENT_DAMAGE) - 1);
        }

        boolean fueled = !this.buggyFuelTank.isEmpty();
        boolean applyingThrottle = false;
        if (this.getFirstPassenger() instanceof ServerPlayer driver)
        {
            var input = driver.getLastClientInput();
            int throttle = (input.forward() ? 1 : 0) - (input.backward() ? 1 : 0);
            int steering = (input.right() ? 1 : 0) - (input.left() ? 1 : 0);
            this.setYRot(this.getYRot() + steering * 0.5F * this.turnFactor);
            if (fueled && throttle != 0)
            {
                this.speed += throttle * this.accel / 20D;
                applyingThrottle = true;
            }
        }

        this.speed = fueled ? Mth.clamp(this.speed * 0.98D, -this.maxSpeed, this.maxSpeed) : 0D;
        double vertical = this.getDeltaMovement().y;
        if (!this.isNoGravity())
        {
            vertical -= TransformerHooks.getGravityForEntity(this) * 0.5D;
        }
        if (this.horizontalCollision && applyingThrottle)
        {
            this.speed *= 0.9D;
            vertical = Math.max(-0.15D, 0.15D - 0.15D * Math.pow(this.timeClimbing - 1, 2) / 250D);
        }
        this.timeClimbing = this.horizontalCollision && !this.onGround() ? this.timeClimbing + 1 : 0;

        double yaw = this.getYRot() / Constants.RADIANS_TO_DEGREES_D;
        this.setDeltaMovement(-this.speed * Math.sin(yaw), vertical, this.speed * Math.cos(yaw));
        Vec3 previousPosition = this.position();
        this.move(MoverType.SELF, this.getDeltaMovement());
        if (this.verticalCollision)
        {
            this.setDeltaMovement(this.getDeltaMovement().multiply(1, 0, 1));
        }

        double traveled = this.position().subtract(previousPosition).horizontalDistanceSqr();
        if (fueled && traveled > 0.000001D && this.ticks % (Mth.floor(2D / traveled) + 1) == 0)
        {
            this.removeFuel(1);
        }
        if (this.isInWater() && this.speed > 0.2D)
        {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_BURN, SoundSource.NEUTRAL, 0.5F,
                2.6F + (this.level().getRandom().nextFloat() - this.level().getRandom().nextFloat()) * 0.8F);
        }
        if (this.ticks % 5 == 0)
        {
            GalacticraftCore.packetPipeline.sendToAllAround(new PacketDynamic(this),
                new TargetPoint(GCCoreUtil.getDimensionID(this.level()), this.getX(), this.getY(), this.getZ(), 50.0D));
        }
    }

    @Override
    public void getNetworkedData(ArrayList<Object> sendData)
    {
        if (this.level().isClientSide())
        {
            return;
        }
        sendData.add(this.buggyType);
        sendData.add(this.buggyFuelTank);
    }

    @Override
    public void decodePacketdata(ByteBuf buffer)
    {
        this.setBuggyType(buffer.readInt());

        try
        {
            this.buggyFuelTank = NetworkUtil.readFluidTank(buffer);
        } catch (IOException e)
        {
            e.printStackTrace();
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput nbt)
    {
        this.setBuggyType(nbt.getIntOr("buggyType", 0));
        ContainerHelper.loadAllItems(nbt, this.stacks);

        if (nbt.read("fuelTank", ExtraCodecs.NBT).isPresent())
        {
            this.buggyFuelTank.readFromNBT(nbt.read("fuelTank", CompoundTag.CODEC).orElseGet(CompoundTag::new));
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput nbt)
    {
        if (this.level().isClientSide())
            return;
        nbt.putInt("buggyType", this.buggyType);
        final ListTag var2 = new ListTag();

        if (!this.buggyFuelTank.isEmpty())
        {
            nbt.store("fuelTank", ExtraCodecs.NBT, this.buggyFuelTank.writeToNBT(new CompoundTag()));
        }

        ContainerHelper.saveAllItems(nbt, stacks);
    }

    @Override
    public int getContainerSize()
    {
        return this.buggyType * 18;
    }

    @Override
    public ItemStack getItem(int index)
    {
        return this.stacks.get(index);
    }

    @Override
    public ItemStack removeItem(int index, int count)
    {
        ItemStack itemstack = ContainerHelper.removeItem(this.stacks, index, count);

        if (!itemstack.isEmpty())
        {
            this.setChanged();
        }

        return itemstack;
    }

    @Override
    public ItemStack removeItemNoUpdate(int index)
    {
        return ContainerHelper.takeItem(this.stacks, index);
    }

    @Override
    public void setItem(int index, ItemStack stack)
    {
        this.stacks.set(index, stack);

        if (stack.getCount() > this.getMaxStackSize())
        {
            stack.setCount(this.getMaxStackSize());
        }

        this.setChanged();
    }

    @Override
    protected Component getTypeName()
    {
        return Component.literal("Buggy");
    }

    @Override
    public int getMaxStackSize()
    {
        return 64;
    }

    @Override
    public boolean stillValid(Player var1)
    {
        return !this.isRemoved() && var1.distanceToSqr(this) <= 64.0D;
    }

    @Override
    public void setChanged()
    {
    }

    // We don't use these because we use forge containers
    @Override
    public void startOpen(ContainerUser player)
    {
    }

    // We don't use these because we use forge containers
    @Override
    public void stopOpen(ContainerUser player)
    {
    }

    public int getField(int id)
    {
        return 0;
    }

    public void setField(int id, int value)
    {
    }

    public int getFieldCount()
    {
        return 0;
    }

    @Override
    public void clearContent()
    {

    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 hit)
    {
        if (hand != InteractionHand.MAIN_HAND)
        {
            return InteractionResult.PASS;
        }
        if (this.level().isClientSide())
        {
            if (this.getPassengers().isEmpty())
            {
                player.sendSystemMessage(Component.literal(Minecraft.getInstance().options.keyLeft.getTranslatedKeyMessage().getString() + " / "
                    + Minecraft.getInstance().options.keyRight.getTranslatedKeyMessage().getString() + "  - " + GCCoreUtil.translate("gui.buggy.turn.name")));
                player.sendSystemMessage(Component.literal(Minecraft.getInstance().options.keyUp.getTranslatedKeyMessage().getString() + "       - " + GCCoreUtil.translate("gui.buggy.accel.name")));
                player.sendSystemMessage(Component.literal(Minecraft.getInstance().options.keyDown.getTranslatedKeyMessage().getString() + "       - " + GCCoreUtil.translate("gui.buggy.decel.name")));
                player.sendSystemMessage(Component.literal(KeyHandlerClient.openFuelGui.getTranslatedKeyMessage().getString() + "       - " + GCCoreUtil.translate("gui.buggy.inv.name")));
            }

            return InteractionResult.SUCCESS;
        } else
        {
            if (this.getPassengers().contains(player))
            {
                player.stopRiding();

                return InteractionResult.SUCCESS;
            } else
            {
                return player.startRiding(this) ? InteractionResult.SUCCESS : InteractionResult.PASS;
            }
        }
    }

    @Override
    public boolean canPlaceItem(int i, ItemStack itemstack)
    {
        return false;
    }

    @Override
    public int addFuel(FluidStack liquid, boolean doDrain)
    {
        if (this.landingPad != null)
        {
            return FluidUtil.fillWithGCFuel(this.buggyFuelTank, liquid, doDrain);
        }

        return 0;
    }

    @Override
    public FluidStack removeFuel(int amount)
    {
        return this.buggyFuelTank.drain(amount, FluidAction.EXECUTE);
    }

    @Override
    public EnumCargoLoadingState addCargo(ItemStack stack, boolean doAdd)
    {
        if (this.buggyType == 0)
        {
            return EnumCargoLoadingState.NOINVENTORY;
        }

        int count = 0;

        for (count = 0; count < this.stacks.size(); count++)
        {
            ItemStack stackAt = this.stacks.get(count);

            if (stackAt != null && ItemStack.isSameItemSameComponents(stackAt, stack) && stackAt.getCount() < stackAt.getMaxStackSize())
            {
                if (stackAt.getCount() + stack.getCount() <= stackAt.getMaxStackSize())
                {
                    if (doAdd)
                    {
                        stackAt.grow(stack.getCount());
                        this.setChanged();
                    }

                    return EnumCargoLoadingState.SUCCESS;
                } else
                {
                    // Part of the stack can fill this slot but there will be
                    // some left over
                    int origSize = stackAt.getCount();
                    int surplus = origSize + stack.getCount() - stackAt.getMaxStackSize();

                    if (doAdd)
                    {
                        stackAt.setCount(stackAt.getMaxStackSize());
                        this.setChanged();
                    }

                    stack.setCount(surplus);
                    if (this.addCargo(stack, doAdd) == EnumCargoLoadingState.SUCCESS)
                    {
                        return EnumCargoLoadingState.SUCCESS;
                    }

                    stackAt.setCount(origSize);
                    return EnumCargoLoadingState.FULL;
                }
            }
        }

        for (count = 0; count < this.stacks.size(); count++)
        {
            ItemStack stackAt = this.stacks.get(count);

            if (!stackAt.isEmpty())
            {
                if (doAdd)
                {
                    this.stacks.set(count, stack);
                    this.setChanged();
                }

                return EnumCargoLoadingState.SUCCESS;
            }
        }

        return EnumCargoLoadingState.FULL;
    }

    @Override
    public RemovalResult removeCargo(boolean doRemove)
    {
        for (int i = 0; i < this.stacks.size(); i++)
        {
            ItemStack stackAt = this.getItem(i);

            if (stackAt != null)
            {
                ItemStack resultStack = stackAt.copy();
                resultStack.setCount(1);

                if (doRemove)
                {
                    stackAt.shrink(1);
                    this.setChanged();
                }

                return new RemovalResult(EnumCargoLoadingState.SUCCESS, resultStack);
            }
        }

        return new RemovalResult(EnumCargoLoadingState.EMPTY, ItemStack.EMPTY);
    }

    @Override
    public void setPad(IFuelDock pad)
    {
        this.landingPad = pad;
    }

    @Override
    public IFuelDock getLandingPad()
    {
        return this.landingPad;
    }

    @Override
    public void onPadDestroyed()
    {

    }

    @Override
    public boolean isDockValid(IFuelDock dock)
    {
        return dock instanceof TileEntityBuggyFueler;
    }

    @Override
    public boolean isEmpty()
    {
        for (ItemStack itemstack : this.stacks)
        {
            if (!itemstack.isEmpty())
            {
                return false;
            }
        }

        return true;
    }

    public boolean inFlight()
    {
        return false;
    }
}
