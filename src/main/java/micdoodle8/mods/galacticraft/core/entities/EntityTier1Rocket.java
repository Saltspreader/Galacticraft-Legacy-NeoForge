/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import java.util.List;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;

import micdoodle8.mods.galacticraft.api.prefab.entity.EntityTieredRocket;
import micdoodle8.mods.galacticraft.api.tile.IFuelDock;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.tile.TileEntityLandingPad;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;

//import calclavia.api.icbm.IMissile;

public class EntityTier1Rocket extends EntityTieredRocket
{

    public EntityTier1Rocket(EntityType<? extends EntityTier1Rocket> type, Level level)
    {
        super(type, level);
    }

    public EntityTier1Rocket(Level level)
    {
        this(GCEntityTypes.ROCKET_TIER_1.get(), level);
    }

    public EntityTier1Rocket(Level par1World, double par2, double par4, double par6, EnumRocketType rocketType)
    {
        this(par1World);
        this.snapTo(par2, par4, par6, 0, 0);
        this.rocketType = rocketType;
        this.stacks = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
//        this.yOffset = 1.5F;
    }

    @Override
    public double getMountedYOffset()
    {
        return 0.3D;
    }

    @Override
    public float getRotateOffset()
    {
        return -1.5F;
    }

    @Override
    public ItemStack getPickResult()
    {
        return GCItemData.variantStack(GCItems.rocketTier1, 1, this.rocketType.getIndex());
    }

    @Override
    public void tick()
    {
        super.tick();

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

        if (!this.level().isClientSide() && this.launchPhase >= EnumLaunchPhase.LAUNCHED.ordinal() && this.hasValidFuel())
        {
            if (this.launchPhase == EnumLaunchPhase.LAUNCHED.ordinal())
            {
                double d = this.timeSinceLaunch / 150;

                if (this.isInVacuum())
                {
                    d = Math.min(d * 1.2, 1.6);
                } else
                {
                    d = Math.min(d, 1);
                }

                if (d != 0.0)
                {
                    this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, -d * Math.cos((this.getXRot() - 180) / Constants.RADIANS_TO_DEGREES_D)));
                }
            } else
            {
                this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, this.getDeltaMovement().y - (0.008D)));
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
        } else if (!this.hasValidFuel() && this.getLaunched() && !this.level().isClientSide())
        {
            if (Math.abs(Math.sin(this.timeSinceLaunch / 1000)) / 10 != 0.0)
            {
                this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, this.getDeltaMovement().y - (Math.abs(Math.sin(this.timeSinceLaunch / 1000)) / 20)));
            }
        }
    }

    @Override
    public void onTeleport(ServerPlayer player)
    {
        final ServerPlayer playerBase = PlayerUtil.getPlayerBaseServerFromPlayer(player, false);

        if (playerBase != null)
        {
            GCPlayerStats stats = GCPlayerStats.get(player);

            if (this.stacks == null || this.stacks.isEmpty())
            {
                stats.setRocketStacks(NonNullList.withSize(2, ItemStack.EMPTY));
            } else
            {
                stats.setRocketStacks(this.stacks);
            }

            stats.setRocketType(this.rocketType.getIndex());
            stats.setRocketItem(GCItems.rocketTier1);
            stats.setFuelLevel(this.fuelTank.getFluidAmount());
        }
    }

    protected void spawnParticles(boolean launched)
    {
        if (!this.isRemoved())
        {
            double sinPitch = Math.sin(this.getXRot() / Constants.RADIANS_TO_DEGREES_D);
            double x1 = 2 * Math.cos(this.getYRot() / Constants.RADIANS_TO_DEGREES_D) * sinPitch;
            double z1 = 2 * Math.sin(this.getYRot() / Constants.RADIANS_TO_DEGREES_D) * sinPitch;
            double y1 = 2 * Math.cos((this.getXRot() - 180) / Constants.RADIANS_TO_DEGREES_D);

            if (this.launchPhase == EnumLaunchPhase.LANDING.ordinal() && this.targetVec != null)
            {
                double modifier = this.getY() - this.targetVec.getY();
                modifier = Math.min(Math.max(modifier, 120.0), 300.0);
                x1 *= modifier / 100.0D;
                y1 *= modifier / 100.0D;
                z1 *= modifier / 100.0D;
            }

            double y = this.yo + (this.getY() - this.yo) + y1 - this.getDeltaMovement().y + 1.2D;

            final double x2 = this.getX() + x1 - this.getDeltaMovement().x;
            final double z2 = this.getZ() + z1 - this.getDeltaMovement().z;

            LivingEntity riddenByEntity = !this.getPassengers().isEmpty() && this.getPassengers().get(0) instanceof LivingEntity ? (LivingEntity) this.getPassengers().get(0) : null;

            if (this.getLaunched())
            {
                Vector3 motionVec = new Vector3(x1, y1, z1);
                Object[] rider = {riddenByEntity};
                GalacticraftCore.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2 + 0.4 - this.getRandom().nextDouble() / 10D, y, z2 + 0.4 - this.getRandom().nextDouble() / 10D), motionVec, rider);
                GalacticraftCore.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2 - 0.4 + this.getRandom().nextDouble() / 10D, y, z2 + 0.4 - this.getRandom().nextDouble() / 10D), motionVec, rider);
                GalacticraftCore.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2 - 0.4 + this.getRandom().nextDouble() / 10D, y, z2 - 0.4 + this.getRandom().nextDouble() / 10D), motionVec, rider);
                GalacticraftCore.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2 + 0.4 - this.getRandom().nextDouble() / 10D, y, z2 - 0.4 + this.getRandom().nextDouble() / 10D), motionVec, rider);
                GalacticraftCore.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2, y, z2), motionVec, rider);
                GalacticraftCore.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2 + 0.4, y, z2), motionVec, rider);
                GalacticraftCore.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2 - 0.4, y, z2), motionVec, rider);
                GalacticraftCore.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2, y, z2 + 0.4D), motionVec, rider);
                GalacticraftCore.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2, y, z2 - 0.4D), motionVec, rider);

            } else if (this.tickCount % 2 == 0)
            {
                Object[] rider = {riddenByEntity};
                y += 0.6D;
                GalacticraftCore.proxy.spawnParticle("launchFlameIdle", new Vector3(x2 + 0.4 - this.getRandom().nextDouble() / 10D, y, z2 + 0.4 - this.getRandom().nextDouble() / 10D),
                    new Vector3(this.getRandom().nextDouble() / 2.0 - 0.25, 0.0, this.getRandom().nextDouble() / 2.0 - 0.25), rider);
                GalacticraftCore.proxy.spawnParticle("launchFlameIdle", new Vector3(x2 - 0.4 + this.getRandom().nextDouble() / 10D, y, z2 + 0.4 - this.getRandom().nextDouble() / 10D),
                    new Vector3(this.getRandom().nextDouble() / 2.0 - 0.25, 0.0, this.getRandom().nextDouble() / 2.0 - 0.25), rider);
                GalacticraftCore.proxy.spawnParticle("launchFlameIdle", new Vector3(x2 - 0.4 + this.getRandom().nextDouble() / 10D, y, z2 - 0.4 + this.getRandom().nextDouble() / 10D),
                    new Vector3(this.getRandom().nextDouble() / 2.0 - 0.25, 0.0, this.getRandom().nextDouble() / 2.0 - 0.25), rider);
                GalacticraftCore.proxy.spawnParticle("launchFlameIdle", new Vector3(x2 + 0.4 - this.getRandom().nextDouble() / 10D, y, z2 - 0.4 + this.getRandom().nextDouble() / 10D),
                    new Vector3(this.getRandom().nextDouble() / 2.0 - 0.25, 0.0, this.getRandom().nextDouble() / 2.0 - 0.25), rider);
            }
        }
    }

    @Override
    public boolean stillValid(Player entityPlayer)
    {
        return !this.isRemoved() && entityPlayer.distanceToSqr(this) <= 64.0D;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput par1NBTTagCompound)
    {
        super.addAdditionalSaveData(par1NBTTagCompound);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput par1NBTTagCompound)
    {
        super.readAdditionalSaveData(par1NBTTagCompound);
    }

    @Override
    public int getPreLaunchWait()
    {
        return 400;
    }

    @Override
    public List<ItemStack> getItemsDropped(List<ItemStack> droppedItems)
    {
        super.getItemsDropped(droppedItems);
        ItemStack rocket = GCItemData.variantStack(GCItems.rocketTier1, 1, this.rocketType.getIndex());
        GCItemData.setInt(rocket, "RocketFuel", this.fuelTank.getFluidAmount());
        droppedItems.add(rocket);
        return droppedItems;
    }

    @Override
    public boolean hasCustomName()
    {
        return false;
    }

    @Override
    public boolean canPlaceItem(int i, ItemStack itemstack)
    {
        return false;
    }

    @Override
    public boolean isDockValid(IFuelDock dock)
    {
        return dock instanceof TileEntityLandingPad;
    }

    @Override
    public int getRocketTier()
    {
        return 1;
    }

    public static final int BASE_FUEL_CAPACITY = 1000;

    @Override
    public int getFuelTankCapacity()
    {
        return BASE_FUEL_CAPACITY;
    }

    @Override
    public float getCameraZoom()
    {
        return 15.0F;
    }

    @Override
    public boolean defaultThirdPerson()
    {
        return true;
    }

    @Override
    public double getOnPadYOffset()
    {
        return 0.0D;
    }
}
