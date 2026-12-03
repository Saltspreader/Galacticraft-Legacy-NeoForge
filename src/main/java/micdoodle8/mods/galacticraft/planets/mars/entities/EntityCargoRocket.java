/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.entities;

import micdoodle8.mods.galacticraft.core.entities.ExhaustHeat;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import micdoodle8.mods.galacticraft.api.entity.IRocketType;
import micdoodle8.mods.galacticraft.api.entity.IWorldTransferCallback;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntityAutoRocket;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.mars.items.MarsItems;
import micdoodle8.mods.galacticraft.planets.mars.util.MarsUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.NonNullList;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import net.minecraft.server.level.ServerLevel;

public class EntityCargoRocket extends EntityAutoRocket implements IRocketType, Container, IWorldTransferCallback
{

    public EnumRocketType rocketType;
    public float rumble;

    public EntityCargoRocket(EntityType<? extends EntityCargoRocket> type, Level level)
    {
        super(type, level);
    }

    public EntityCargoRocket(Level level)
    {
        this(GCEntityTypes.CARGO_ROCKET.get(), level);
    }

    public EntityCargoRocket(Level par1World, double par2, double par4, double par6, EnumRocketType rocketType)
    {
        this(par1World);
        this.snapTo(par2, par4, par6, 0, 0);
        this.rocketType = rocketType;
        this.stacks = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
    }

    public static final int BASE_FUEL_CAPACITY = 2000;

    @Override
    public int getFuelTankCapacity()
    {
        return BASE_FUEL_CAPACITY;
    }

    public float getCargoFilledAmount()
    {
        float weight = 1;

        for (ItemStack stack : this.stacks)
        {
            if (stack != null && !stack.isEmpty())
            {
                weight += 0.1D;
            }
        }

        return weight;
    }

    @Override
    public ItemStack getPickResult()
    {
        return GCItemData.variantStack(MarsItems.rocketMars, 1, this.rocketType.getIndex() + 10);
    }

    @Override
    public void tick()
    {
        if (!this.level().isClientSide() && this.launchPhase >= EnumLaunchPhase.LAUNCHED.ordinal() && this.hasValidFuel())
        {
            double motionScalar = this.timeSinceLaunch / 250;

            motionScalar = Math.min(motionScalar, 1);

            double modifier = this.getCargoFilledAmount();
            motionScalar *= 5.0D / modifier;

            if (this.launchPhase != EnumLaunchPhase.LANDING.ordinal())
            {
                if (motionScalar != 0.0)
                {
                    this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, -motionScalar * Math.cos((this.getXRot() - 180) / Constants.RADIANS_TO_DEGREES_D)));
                }
            }

            double multiplier = this.getFuelUseMultiplier();

            if (this.timeSinceLaunch % Mth.floor(3 * (1 / multiplier)) == 0)
            {
                this.removeFuel(1);
                if (!this.hasValidFuel())
                {
                    this.stopRocketSound();
                }
            }
        } else if (!this.level().isClientSide() && !this.hasValidFuel() && this.getLaunched())
        {
            if (Math.abs(Math.sin(this.timeSinceLaunch / 1000)) / 10 != 0.0)
            {
                this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, this.getDeltaMovement().y - (Math.abs(Math.sin(this.timeSinceLaunch / 1000)) / 20)));
            }
        }

        super.tick();

        if (this.rumble > 0)
        {
            this.rumble--;
        }

        if (this.rumble < 0)
        {
            this.rumble++;
        }

        if (this.launchPhase >= EnumLaunchPhase.IGNITED.ordinal())
        {
            this.performHurtAnimation();

            this.rumble = (float) this.getRandom().nextInt(3) - 3;
        }

        int i;

        if (this.timeUntilLaunch >= 100)
        {
            i = Math.abs(this.timeUntilLaunch / 100);
        } else
        {
            i = 1;
        }

        if ((this.getLaunched() || this.launchPhase == EnumLaunchPhase.IGNITED.ordinal() && this.getRandom().nextInt(i) == 0) && !ConfigManagerCore.disableSpaceshipParticles && this.hasValidFuel())
        {
            if (this.level().isClientSide())
            {
                this.spawnParticles(this.getLaunched());
            }
            else
            {
                ExhaustHeat.igniteRocket(this, 4.0D);
            }
        }
    }

    protected void spawnParticles(boolean launched)
    {
        double sinPitch = Math.sin(this.getXRot() / Constants.RADIANS_TO_DEGREES_D);
        double x1 = 2 * Math.cos(this.getYRot() / Constants.RADIANS_TO_DEGREES_D) * sinPitch;
        double z1 = 2 * Math.sin(this.getYRot() / Constants.RADIANS_TO_DEGREES_D) * sinPitch;
        double y1 = 2 * Math.cos((this.getXRot() - 180) / Constants.RADIANS_TO_DEGREES_D);

        if (this.launchPhase == EnumLaunchPhase.LANDING.ordinal() && this.targetVec != null)
        {
            double modifier = this.getY() - this.targetVec.getY();
            modifier = Math.max(modifier, 1.0);
            x1 *= modifier / 60.0D;
            y1 *= modifier / 60.0D;
            z1 *= modifier / 60.0D;
        }

        final double y = this.yo + (this.getY() - this.yo) - 0.4;

        if (!this.isRemoved())
        {
            LivingEntity riddenByEntity = this.getPassengers().isEmpty() || !(this.getPassengers().get(0) instanceof LivingEntity) ? null : (LivingEntity) this.getPassengers().get(0);
            GalacticraftCore.proxy.spawnParticle(this.getLaunched() ? "launchFlameLaunched" : "launchFlameIdle",
                new Vector3(this.getX() + 0.2 - this.getRandom().nextDouble() / 10 + x1, y, this.getZ() + 0.2 - this.getRandom().nextDouble() / 10 + z1), new Vector3(x1, y1, z1), new Object[]
                {riddenByEntity});
            GalacticraftCore.proxy.spawnParticle(this.getLaunched() ? "launchFlameLaunched" : "launchFlameIdle",
                new Vector3(this.getX() - 0.2 + this.getRandom().nextDouble() / 10 + x1, y, this.getZ() + 0.2 - this.getRandom().nextDouble() / 10 + z1), new Vector3(x1, y1, z1), new Object[]
                {riddenByEntity});
            GalacticraftCore.proxy.spawnParticle(this.getLaunched() ? "launchFlameLaunched" : "launchFlameIdle",
                new Vector3(this.getX() - 0.2 + this.getRandom().nextDouble() / 10 + x1, y, this.getZ() - 0.2 + this.getRandom().nextDouble() / 10 + z1), new Vector3(x1, y1, z1), new Object[]
                {riddenByEntity});
            GalacticraftCore.proxy.spawnParticle(this.getLaunched() ? "launchFlameLaunched" : "launchFlameIdle",
                new Vector3(this.getX() + 0.2 - this.getRandom().nextDouble() / 10 + x1, y, this.getZ() - 0.2 + this.getRandom().nextDouble() / 10 + z1), new Vector3(x1, y1, z1), new Object[]
                {riddenByEntity});
            GalacticraftCore.proxy.spawnParticle(this.getLaunched() ? "launchFlameLaunched" : "launchFlameIdle", new Vector3(this.getX() + x1, y, this.getZ() + z1), new Vector3(x1, y1, z1), new Object[]
            {riddenByEntity});
            GalacticraftCore.proxy.spawnParticle(this.getLaunched() ? "launchFlameLaunched" : "launchFlameIdle", new Vector3(this.getX() + 0.2 + x1, y, this.getZ() + z1), new Vector3(x1, y1, z1),
                new Object[]
                {riddenByEntity});
            GalacticraftCore.proxy.spawnParticle(this.getLaunched() ? "launchFlameLaunched" : "launchFlameIdle", new Vector3(this.getX() - 0.2 + x1, y, this.getZ() + z1), new Vector3(x1, y1, z1),
                new Object[]
                {riddenByEntity});
            GalacticraftCore.proxy.spawnParticle(this.getLaunched() ? "launchFlameLaunched" : "launchFlameIdle", new Vector3(this.getX() + x1, y, this.getZ() + 0.2D + z1), new Vector3(x1, y1, z1),
                new Object[]
                {riddenByEntity});
            GalacticraftCore.proxy.spawnParticle(this.getLaunched() ? "launchFlameLaunched" : "launchFlameIdle", new Vector3(this.getX() + x1, y, this.getZ() - 0.2D + z1), new Vector3(x1, y1, z1),
                new Object[]
                {riddenByEntity});
        }
    }

    @Override
    public void decodePacketdata(ByteBuf buffer)
    {
        this.rocketType = EnumRocketType.values()[buffer.readInt()];
        super.decodePacketdata(buffer);
        this.setPos(buffer.readDouble() / 8000.0D, buffer.readDouble() / 8000.0D, buffer.readDouble() / 8000.0D);
    }

    @Override
    public void getNetworkedData(ArrayList<Object> list)
    {
        if (this.level().isClientSide())
        {
            return;
        }
        list.add(this.rocketType != null ? this.rocketType.getIndex() : 0);
        super.getNetworkedData(list);
        list.add(this.getX() * 8000.0D);
        list.add(this.getY() * 8000.0D);
        list.add(this.getZ() * 8000.0D);
    }

    @Override
    public void onReachAtmosphere()
    {
        if (this.level().isClientSide())
        {
            // stop the sounds on the client - but do not reset, the rocket may
            // start again
            this.stopRocketSound();
            return;
        }

        GalacticraftPlanets.logger.debug("[Serverside] Cargo rocket reached space, heading to " + this.destinationFrequency);
        this.setTarget(true, this.destinationFrequency);

        if (this.targetVec != null)
        {
            GalacticraftPlanets.logger.debug("Destination location = " + this.targetVec.toString());
            if (this.targetDimension != GCCoreUtil.getDimensionID(this.level()))
            {
                GalacticraftPlanets.logger.debug("Destination is in different dimension: " + this.targetDimension);
                ServerLevel target = WorldUtil.getWorldForDimensionServer(this.targetDimension);
                if (target != null)
                {
                    GalacticraftPlanets.logger.debug("Loaded destination dimension " + this.targetDimension);
                    this.setPos(this.targetVec.getX() + 0.5F, this.targetVec.getY() + 800, this.targetVec.getZ() + 0.5F);
                    Entity e = WorldUtil.transferEntityToDimension(this, this.targetDimension, target, false, null);

                    if (e instanceof EntityCargoRocket)
                    {
                        GalacticraftPlanets.logger.debug("Cargo rocket arrived at destination dimension, going into landing mode.");
                        e.setPos(this.targetVec.getX() + 0.5F, this.targetVec.getY() + 800, this.targetVec.getZ() + 0.5F);
                        ((EntityCargoRocket) e).setLaunchPhase(EnumLaunchPhase.LANDING);
                        // No discard() following successful
                        // transferEntityToDimension() - see javadoc on that
                    } else
                    {
                        GalacticraftPlanets.logger.info("Error: failed to recreate the cargo rocket in landing mode on target planet.");
                        if (e != null)
                        {
                            e.discard();
                        }
                        this.discard();
                    }
                    return;
                }
                GalacticraftPlanets.logger.info("Error: the server failed to load the dimension the cargo rocket is supposed to land in. Destroying rocket!");
                this.discard();
                return;
            } else
            {
                GalacticraftPlanets.logger.debug("Cargo rocket going into landing mode in same destination.");
                this.setPos(this.targetVec.getX() + 0.5F, this.targetVec.getY() + 800, this.targetVec.getZ() + 0.5F);
                this.setLaunchPhase(EnumLaunchPhase.LANDING);
                return;
            }
        } else
        {
            GalacticraftPlanets.logger.info("Error: the cargo rocket failed to find a valid landing spot when it reached space.");
            this.discard();
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location)
    {
        if (hand != InteractionHand.MAIN_HAND)
        {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer serverPlayer)
        {
            MarsUtil.openCargoRocketInventory(serverPlayer, this);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput nbt)
    {
        if (this.level().isClientSide())
            return;
        nbt.putInt("Type", this.rocketType.getIndex());

        super.addAdditionalSaveData(nbt);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput nbt)
    {
        this.rocketType = EnumRocketType.values()[nbt.getIntOr("Type", 0)];

        super.readAdditionalSaveData(nbt);
    }

    @Override
    public EnumRocketType getRocketType()
    {
        return this.rocketType;
    }

    @Override
    public int getContainerSize()
    {
        if (this.rocketType == null)
        {
            return 0;
        }
        return this.rocketType.getInventorySpace();
    }

    @Override
    public void onWorldTransferred(Level world)
    {
        if (this.targetVec != null)
        {
            this.setPos(this.targetVec.getX() + 0.5F, this.targetVec.getY() + 800, this.targetVec.getZ() + 0.5F);
            this.setLaunchPhase(EnumLaunchPhase.LANDING);
        } else
        {
            this.discard();
        }
    }

    @Override
    public int getRocketTier()
    {
        return Integer.MAX_VALUE;
    }

    @Override
    public int getPreLaunchWait()
    {
        return 20;
    }

    @Override
    public List<ItemStack> getItemsDropped(List<ItemStack> droppedItemList)
    {
        super.getItemsDropped(droppedItemList);
        ItemStack rocket = GCItemData.variantStack(MarsItems.rocketMars, 1, this.rocketType.getIndex() + 10);
        GCItemData.setInt(rocket, "RocketFuel", this.fuelTank.getFluidAmount());
        droppedItemList.add(rocket);
        return droppedItemList;
    }

    @Override
    public boolean isPlayerRocket()
    {
        return false;
    }

    @Override
    public double getOnPadYOffset()
    {
        return -0.05D;
    }

    @Override
    public float getRenderOffsetY()
    {
        return -0.1F;
    }
}
