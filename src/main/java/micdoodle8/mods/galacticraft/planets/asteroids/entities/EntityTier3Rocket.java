/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.entities;

import micdoodle8.mods.galacticraft.core.entities.ExhaustHeat;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.network.syncher.SynchedEntityData;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import java.util.List;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntityTieredRocket;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import net.minecraft.world.entity.EntityType;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

public class EntityTier3Rocket extends EntityTieredRocket
{

    public EntityTier3Rocket(EntityType<? extends EntityTier3Rocket> type, Level level)
    {
        super(type, level);
    }

    public EntityTier3Rocket(Level level)
    {
        this(GCEntityTypes.ROCKET_TIER_3.get(), level);
    }

    public EntityTier3Rocket(Level par1World, double par2, double par4, double par6, EnumRocketType rocketType)
    {
        this(par1World);
        this.snapTo(par2, par4, par6, 0, 0);
        this.rocketType = rocketType;
        this.stacks = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
    }

    public EntityTier3Rocket(Level par1World, double par2, double par4, double par6, boolean reversed, EnumRocketType rocketType, NonNullList<ItemStack> inv)
    {
        this(par1World, par2, par4, par6, rocketType);
        this.stacks = inv;
    }

    public double getYOffset()
    {
        return 1.5F;
    }

    @Override
    public ItemStack getPickResult()
    {
        return GCItemData.variantStack(AsteroidsItems.tier3Rocket, 1, this.rocketType.getIndex());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
        super.defineSynchedData(builder);
    }

    @Override
    public double getMountedYOffset()
    {
        return 1.75D;
    }

    @Override
    public float getRotateOffset()
    {
        return 1.5F;
    }

    @Override
    public double getOnPadYOffset()
    {
        return 0.0D;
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
                ExhaustHeat.igniteRocket(this, 5.5D);
            }
        }

        if (!this.level().isClientSide() && this.launchPhase >= EnumLaunchPhase.LAUNCHED.ordinal() && this.hasValidFuel())
        {
            if (this.launchPhase == EnumLaunchPhase.LAUNCHED.ordinal())
            {
                double d = this.timeSinceLaunch / 150;

                if (this.isInVacuum())
                {
                    d = Math.min(d * 1.2, 2);
                } else
                {
                    d = Math.min(d, 1.4);
                }

                if (d != 0.0)
                {
                    this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, -d * 2.5D * Math.cos((this.getXRot() - 180) / Constants.RADIANS_TO_DEGREES)));
                }
            } else
            {
                this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, this.getDeltaMovement().y - (0.008D)));
            }

            double multiplier = this.getFuelUseMultiplier();

            if (this.timeSinceLaunch % Mth.floor(2 * (1 / multiplier)) == 0)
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
        ServerPlayer playerBase = PlayerUtil.getPlayerBaseServerFromPlayer(player, false);

        if (playerBase != null)
        {
            GCPlayerStats stats = GCPlayerStats.get(playerBase);

            if (this.stacks == null || this.stacks.isEmpty())
            {
                stats.setRocketStacks(NonNullList.withSize(2, ItemStack.EMPTY));
            } else
            {
                stats.setRocketStacks(this.stacks);
            }

            stats.setRocketType(this.rocketType.getIndex());
            stats.setRocketItem(AsteroidsItems.tier3Rocket);
            stats.setFuelLevel(this.fuelTank.getFluidAmount());
        }
    }

    protected void spawnParticles(boolean launched)
    {
        if (!this.isRemoved())
        {
            double sinPitch = Math.sin(this.getXRot() / Constants.RADIANS_TO_DEGREES_D);
            double x1 = 3.2 * Math.cos(this.getYRot() / Constants.RADIANS_TO_DEGREES_D) * sinPitch;
            double z1 = 3.2 * Math.sin(this.getYRot() / Constants.RADIANS_TO_DEGREES_D) * sinPitch;
            double y1 = 3.2 * Math.cos((this.getXRot() - 180) / Constants.RADIANS_TO_DEGREES_D);
            if (this.launchPhase == EnumLaunchPhase.LANDING.ordinal() && this.targetVec != null)
            {
                double modifier = this.getY() - this.targetVec.getY();
                modifier = Math.max(modifier, 180.0);
                x1 *= modifier / 200.0D;
                y1 *= Math.min(modifier / 200.0D, 2.5D);
                z1 *= modifier / 200.0D;
            }

            final double y2 = this.yo + (this.getY() - this.yo) + y1 - 0.75 * this.getDeltaMovement().y - 0.3 + 1.2D;

            final double x2 = this.getX() + x1 + this.getDeltaMovement().x;
            final double z2 = this.getZ() + z1 + this.getDeltaMovement().z;
            Vector3 motionVec = new Vector3(x1 + this.getDeltaMovement().x, y1 + this.getDeltaMovement().y, z1 + this.getDeltaMovement().z);
            Vector3 d1 = new Vector3(y1 * 0.1D, -x1 * 0.1D, z1 * 0.1D).rotate(315 - this.getYRot(), motionVec);
            Vector3 d2 = new Vector3(x1 * 0.1D, -z1 * 0.1D, y1 * 0.1D).rotate(315 - this.getYRot(), motionVec);
            Vector3 d3 = new Vector3(-y1 * 0.1D, x1 * 0.1D, z1 * 0.1D).rotate(315 - this.getYRot(), motionVec);
            Vector3 d4 = new Vector3(x1 * 0.1D, z1 * 0.1D, -y1 * 0.1D).rotate(315 - this.getYRot(), motionVec);
            Vector3 mv1 = motionVec.clone().translate(d1);
            Vector3 mv2 = motionVec.clone().translate(d2);
            Vector3 mv3 = motionVec.clone().translate(d3);
            Vector3 mv4 = motionVec.clone().translate(d4);
            // T3 - Four flameballs which spread
            LivingEntity riddenByEntity = this.getPassengers().isEmpty() || !(this.getPassengers().get(0) instanceof LivingEntity) ? null : (LivingEntity) this.getPassengers().get(0);
            Object[] rider = new Object[]
            {riddenByEntity};
            makeFlame(x2 + d1.x, y2 + d1.y, z2 + d1.z, mv1, this.getLaunched(), rider);
            makeFlame(x2 + d2.x, y2 + d2.y, z2 + d2.z, mv2, this.getLaunched(), rider);
            makeFlame(x2 + d3.x, y2 + d3.y, z2 + d3.z, mv3, this.getLaunched(), rider);
            makeFlame(x2 + d4.x, y2 + d4.y, z2 + d4.z, mv4, this.getLaunched(), rider);
        }
    }

    private void makeFlame(double x2, double y2, double z2, Vector3 motionVec, boolean getLaunched, Object[] rider)
    {
        if (getLaunched)
        {
            GalacticraftCore.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2 + 0.4 - this.getRandom().nextDouble() / 10D, y2, z2 + 0.4 - this.getRandom().nextDouble() / 10D), motionVec, rider);
            GalacticraftCore.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2 - 0.4 + this.getRandom().nextDouble() / 10D, y2, z2 + 0.4 - this.getRandom().nextDouble() / 10D), motionVec, rider);
            GalacticraftCore.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2 - 0.4 + this.getRandom().nextDouble() / 10D, y2, z2 - 0.4 + this.getRandom().nextDouble() / 10D), motionVec, rider);
            GalacticraftCore.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2 + 0.4 - this.getRandom().nextDouble() / 10D, y2, z2 - 0.4 + this.getRandom().nextDouble() / 10D), motionVec, rider);
            GalacticraftCore.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2, y2, z2), motionVec, rider);
            GalacticraftCore.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2 + 0.4, y2, z2), motionVec, rider);
            GalacticraftCore.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2 - 0.4, y2, z2), motionVec, rider);
            GalacticraftCore.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2, y2, z2 + 0.4D), motionVec, rider);
            GalacticraftCore.proxy.spawnParticle("launchFlameLaunched", new Vector3(x2, y2, z2 - 0.4D), motionVec, rider);
            return;
        }

        if (this.tickCount % 2 == 0)
            return;

        y2 += 1.6D;
        double x1 = motionVec.x;
        double y1 = motionVec.y;
        double z1 = motionVec.z;
        GalacticraftCore.proxy.spawnParticle("launchFlameIdle", new Vector3(x2 + 0.4 - this.getRandom().nextDouble() / 10D, y2, z2 + 0.4 - this.getRandom().nextDouble() / 10D),
            new Vector3(x1 + 0.1D + this.getRandom().nextDouble() / 10D, y1 - 0.3D, z1 + 0.1D + this.getRandom().nextDouble() / 10D), rider);
        GalacticraftCore.proxy.spawnParticle("launchFlameIdle", new Vector3(x2 - 0.4 + this.getRandom().nextDouble() / 10D, y2, z2 + 0.4 - this.getRandom().nextDouble() / 10D),
            new Vector3(x1 - 0.1D - this.getRandom().nextDouble() / 10D, y1 - 0.3D, z1 + 0.1D + this.getRandom().nextDouble() / 10D), rider);
        GalacticraftCore.proxy.spawnParticle("launchFlameIdle", new Vector3(x2 - 0.4 + this.getRandom().nextDouble() / 10D, y2, z2 - 0.4 + this.getRandom().nextDouble() / 10D),
            new Vector3(x1 - 0.1D - this.getRandom().nextDouble() / 10D, y1 - 0.3D, z1 - 0.1D - this.getRandom().nextDouble() / 10D), rider);
        GalacticraftCore.proxy.spawnParticle("launchFlameIdle", new Vector3(x2 + 0.4 - this.getRandom().nextDouble() / 10D, y2, z2 - 0.4 + this.getRandom().nextDouble() / 10D),
            new Vector3(x1 + 0.1D + this.getRandom().nextDouble() / 10D, y1 - 0.3D, z1 - 0.1D - this.getRandom().nextDouble() / 10D), rider);
        GalacticraftCore.proxy.spawnParticle("launchFlameIdle", new Vector3(x2 + 0.4, y2, z2), new Vector3(x1 + 0.3D, y1 - 0.3D, z1), rider);
        GalacticraftCore.proxy.spawnParticle("launchFlameIdle", new Vector3(x2 - 0.4, y2, z2), new Vector3(x1 - 0.3D, y1 - 0.3D, z1), rider);
        GalacticraftCore.proxy.spawnParticle("launchFlameIdle", new Vector3(x2, y2, z2 + 0.4D), new Vector3(x1, y1 - 0.3D, z1 + 0.3D), rider);
        GalacticraftCore.proxy.spawnParticle("launchFlameIdle", new Vector3(x2, y2, z2 - 0.4D), new Vector3(x1, y1 - 0.3D, z1 - 0.3D), rider);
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
    public int getRocketTier()
    {
        return 3;
    }

    public static final int BASE_FUEL_CAPACITY = 1500;

    @Override
    public int getFuelTankCapacity()
    {
        return BASE_FUEL_CAPACITY;
    }

    @Override
    public int getPreLaunchWait()
    {
        return 400;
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
    public List<ItemStack> getItemsDropped(List<ItemStack> droppedItems)
    {
        super.getItemsDropped(droppedItems);
        ItemStack rocket = GCItemData.variantStack(AsteroidsItems.tier3Rocket, 1, this.rocketType.getIndex());
        GCItemData.setInt(rocket, "RocketFuel", this.fuelTank.getFluidAmount());
        droppedItems.add(rocket);
        return droppedItems;
    }

    @Override
    public float getRenderOffsetY()
    {
        return -1F;
    }
}
