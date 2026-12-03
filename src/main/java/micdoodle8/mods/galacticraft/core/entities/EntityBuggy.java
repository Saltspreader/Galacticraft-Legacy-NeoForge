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
import net.neoforged.api.distmarker.Dist;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.network.chat.Component;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.LivingEntity;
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

import net.neoforged.neoforge.fluids.FluidStack;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.templates.FluidTank;
import micdoodle8.mods.galacticraft.core.network.GalacticraftChannelHandler.TargetPoint;
import net.neoforged.api.distmarker.OnlyIn;

import micdoodle8.mods.galacticraft.api.entity.IDockable;
import micdoodle8.mods.galacticraft.api.tile.IFuelDock;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.TransformerHooks;
import micdoodle8.mods.galacticraft.core.network.IPacketReceiver;
import micdoodle8.mods.galacticraft.core.network.NetworkUtil;
import micdoodle8.mods.galacticraft.core.network.PacketDynamic;
import micdoodle8.mods.galacticraft.core.network.PacketEntityUpdate;
import micdoodle8.mods.galacticraft.core.network.PacketEntityUpdate.IEntityFullSync;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.tick.KeyHandlerClient;
import micdoodle8.mods.galacticraft.core.tile.TileEntityBuggyFueler;
import micdoodle8.mods.galacticraft.core.util.FluidUtil;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

import io.netty.buffer.ByteBuf;

public class EntityBuggy extends Entity implements Container, IPacketReceiver, IDockable, IControllableEntity, IEntityFullSync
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
    public double boatX;
    public double boatY;
    public double boatZ;
    public double boatYaw;
    public double boatPitch;
    public int boatPosRotationIncrements;
    private IFuelDock landingPad;
    private int timeClimbing;
    private boolean shouldClimb;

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
    public void setPositionRotationAndMotion(double x, double y, double z, float yaw, float pitch, double motX, double motY, double motZ, boolean onGround)
    {
        if (this.level().isClientSide())
        {
            this.boatX = x;
            this.boatY = y;
            this.boatZ = z;
            this.boatYaw = yaw;
            this.boatPitch = pitch;
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, motX));
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, motY));
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, motZ));
            this.boatPosRotationIncrements = 5;
        } else
        {
            this.setPos(x, y, z);
            this.setRot(yaw, pitch);
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, motX));
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, motY));
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, motZ));
        }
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
        this.ticks++;

        super.tick();

        if (this.level().isClientSide())
        {
            this.wheelRotationX += Math.sqrt(this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().z * this.getDeltaMovement().z) * 150.0F * (this.speed < 0 ? 1 : -1);
            this.wheelRotationX %= 360;
            this.wheelRotationZ = Math.max(-30.0F, Math.min(30.0F, this.wheelRotationZ * 0.9F));
        }

        if (this.level().isClientSide() && GalacticraftCore.proxy.getLocalPlayer() != this.level().getNearestPlayer(this, -1))
        {
            double x;
            double y;
            double var12;
            double z;
            if (this.boatPosRotationIncrements > 0)
            {
                x = this.getX() + (this.boatX - this.getX()) / this.boatPosRotationIncrements;
                y = this.getY() + (this.boatY - this.getY()) / this.boatPosRotationIncrements;
                z = this.getZ() + (this.boatZ - this.getZ()) / this.boatPosRotationIncrements;
                var12 = Mth.wrapDegrees(this.boatYaw - this.getYRot());
                this.setYRot((float) (this.getYRot() + var12 / this.boatPosRotationIncrements));
                this.setXRot((float) (this.getXRot() + (this.boatPitch - this.getXRot()) / this.boatPosRotationIncrements));
                --this.boatPosRotationIncrements;
                this.setPos(x, y, z);
                this.setRot(this.getYRot(), this.getXRot());
            } else
            {
                x = this.getX() + this.getDeltaMovement().x;
                y = this.getY() + this.getDeltaMovement().y;
                z = this.getZ() + this.getDeltaMovement().z;
                if (!this.getPassengers().isEmpty())
                {
                    this.setPos(x, y, z);
                }

                if (this.onGround())
                {
                    this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, this.getDeltaMovement().x * (0.5D)));
                    this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, this.getDeltaMovement().y * (0.5D)));
                    this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, this.getDeltaMovement().z * (0.5D)));
                }

                this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, this.getDeltaMovement().x * (0.9900000095367432D)));
                this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, this.getDeltaMovement().y * (0.949999988079071D)));
                this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, this.getDeltaMovement().z * (0.9900000095367432D)));
            }
            return;
        }

        if (this.getEntityData().get(TIME_SINCE_HIT) > 0)
        {
            this.getEntityData().set(TIME_SINCE_HIT, this.getEntityData().get(TIME_SINCE_HIT) - 1);
        }

        if (this.getEntityData().get(CURRENT_DAMAGE) > 0)
        {
            this.getEntityData().set(CURRENT_DAMAGE, this.getEntityData().get(CURRENT_DAMAGE) - 1);
        }

        if (!this.onGround())
        {
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, this.getDeltaMovement().y - (TransformerHooks.getGravityForEntity(this) * 0.5D)));
        }

        if (this.isInWater() && this.speed > 0.2D)
        {
            this.level().playSound(null, (float) this.getX(), (float) this.getY(), (float) this.getZ(), SoundEvents.GENERIC_BURN, SoundSource.NEUTRAL, 0.5F,
                2.6F + (this.level().getRandom().nextFloat() - this.level().getRandom().nextFloat()) * 0.8F);
        }

        this.speed *= 0.98D;

        if (this.speed > this.maxSpeed)
        {
            this.speed = this.maxSpeed;
        }

        if (this.horizontalCollision && this.shouldClimb)
        {
            this.speed *= 0.9;
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, 0.15D * ((-Math.pow((this.timeClimbing) - 1, 2)) / 250.0F) + 0.15F));
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, Math.max(-0.15, this.getDeltaMovement().y)));
            this.shouldClimb = false;
        }

        if ((this.getDeltaMovement().x == 0 || this.getDeltaMovement().z == 0) && !this.onGround())
        {
            this.timeClimbing++;
        } else
        {
            this.timeClimbing = 0;
        }

        if (this.level().isClientSide() && !this.buggyFuelTank.isEmpty() && this.buggyFuelTank.getFluid().getAmount() > 0)
        {
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, -(this.speed * Math.cos((this.getYRot() - 90F) / Constants.RADIANS_TO_DEGREES_D))));
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, -(this.speed * Math.sin((this.getYRot() - 90F) / Constants.RADIANS_TO_DEGREES_D))));
        }

        if (this.level().isClientSide())
        {
            this.move(MoverType.SELF, this.getDeltaMovement());
        }

        if (!this.level().isClientSide() && Math.abs(this.getDeltaMovement().x * this.getDeltaMovement().z) > 0.000001)
        {
            double d = this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().z * this.getDeltaMovement().z;

            if (d != 0 && this.ticks % (Mth.floor(2 / d) + 1) == 0)
            {
                this.removeFuel(1);
            }
        }

        this.xo = this.getX();
        this.yo = this.getY();
        this.zo = this.getZ();

        if (this.level().isClientSide())
        {
            GalacticraftCore.packetPipeline.sendToServer(new PacketEntityUpdate(this));
        } else if (this.ticks % 5 == 0)
        {
            GalacticraftCore.packetPipeline.sendToAllAround(new PacketEntityUpdate(this), new TargetPoint(GCCoreUtil.getDimensionID(this.level()), this.getX(), this.getY(), this.getZ(), 50.0D));
            GalacticraftCore.packetPipeline.sendToAllAround(new PacketDynamic(this), new TargetPoint(GCCoreUtil.getDimensionID(this.level()), this.getX(), this.getY(), this.getZ(), 50.0D));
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
    public boolean pressKey(int key)
    {
        if (this.level().isClientSide() && (key == 6 || key == 8 || key == 9))
        {
            GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(PacketSimple.EnumSimplePacket.S_CONTROL_ENTITY, GCCoreUtil.getDimensionID(this.level()), new Object[]
            {key}));
            return true;
        }

        switch (key)
        {
            case 0: // Accelerate
                this.speed += this.accel / 20D;
                this.shouldClimb = true;
                return true;
            case 1: // Deccelerate
                this.speed -= this.accel / 20D;
                this.shouldClimb = true;
                return true;
            case 2: // Left
                this.setYRot(this.getYRot() - 0.5F * this.turnFactor);
                this.wheelRotationZ = Math.max(-30.0F, Math.min(30.0F, this.wheelRotationZ + 0.5F));
                return true;
            case 3: // Right
                this.setYRot(this.getYRot() + 0.5F * this.turnFactor);
                this.wheelRotationZ = Math.max(-30.0F, Math.min(30.0F, this.wheelRotationZ - 0.5F));
                return true;
        }

        return false;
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
    public UUID getOwnerUUID()
    {
        if (!this.getPassengers().isEmpty() && !(this.getPassengers().get(0) instanceof Player))
        {
            return null;
        }

        return !this.getPassengers().isEmpty() ? this.getPassengers().get(0).getUUID() : null;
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
