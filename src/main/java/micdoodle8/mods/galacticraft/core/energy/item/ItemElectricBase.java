/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.energy.item;

import net.minecraft.core.component.DataComponents;
import micdoodle8.mods.galacticraft.core.items.ItemGC;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import micdoodle8.mods.galacticraft.api.item.ElectricItemHelper;
import micdoodle8.mods.galacticraft.api.item.IItemElectricBase;
import micdoodle8.mods.galacticraft.core.energy.EnergyConfigHandler;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import micdoodle8.mods.galacticraft.core.energy.EnergyDisplayHelper;
import micdoodle8.mods.galacticraft.core.items.ItemBatteryInfinite;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.core.NonNullList;
import net.minecraft.util.Mth;
import net.minecraft.core.Direction;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;

public abstract class ItemElectricBase extends ItemGC implements IItemElectricBase, CreativeVariants
{

    public float transferMax;
    private static final int DAMAGE_RANGE = 100;

    protected ItemElectricBase(Properties properties)
    {
        super(properties);
        this.setMaxTransfer();

    }

    protected void setMaxTransfer()
    {
        this.transferMax = 200;
    }

    @Override
    public float getMaxTransferGC(ItemStack itemStack)
    {
        return this.transferMax;
    }

    @Override
    public void appendHoverText(ItemStack itemStack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn)
    {
        String color = "";
        float joules = this.getElectricityStored(itemStack);

        if (joules <= this.getMaxElectricityStored(itemStack) / 3)
        {
            color = "\u00a74";
        } else if (joules > this.getMaxElectricityStored(itemStack) * 2 / 3)
        {
            color = "\u00a72";
        } else
        {
            color = "\u00a76";
        }

        tooltip.accept(Component.literal(color + EnergyDisplayHelper.getEnergyDisplayS(joules) + "/" + EnergyDisplayHelper.getEnergyDisplayS(this.getMaxElectricityStored(itemStack))));
    }

    /**
     * Makes sure the item is uncharged when it is crafted and not charged.
     * Change this if you do not want this to happen!
     */
    @Override
    public void onCraftedBy(ItemStack itemStack, Player player)
    {
        this.setElectricity(itemStack, 0);
    }

    @Override
    public float recharge(ItemStack itemStack, float energy, boolean doReceive)
    {
        float rejectedElectricity = Math.max(this.getElectricityStored(itemStack) + energy - this.getMaxElectricityStored(itemStack), 0);
        float energyToReceive = energy - rejectedElectricity;
        if (energyToReceive > this.transferMax)
        {
            rejectedElectricity += energyToReceive - this.transferMax;
            energyToReceive = this.transferMax;
        }

        if (doReceive)
        {
            this.setElectricity(itemStack, this.getElectricityStored(itemStack) + energyToReceive);
        }

        return energyToReceive;
    }

    @Override
    public float discharge(ItemStack itemStack, float energy, boolean doTransfer)
    {
        float thisEnergy = this.getElectricityStored(itemStack);
        float energyToTransfer = Math.min(Math.min(thisEnergy, energy), this.transferMax);

        if (doTransfer)
        {
            this.setElectricity(itemStack, thisEnergy - energyToTransfer);
        }

        return energyToTransfer;
    }

    @Override
    public int getTierGC(ItemStack itemStack)
    {
        return 1;
    }

    @Override
    public void setElectricity(ItemStack itemStack, float joules)
    {
        float energy = Mth.clamp(joules, 0, this.getMaxElectricityStored(itemStack));
        GCItemData.setElectricity(itemStack, energy);
    }

    @Override
    public float getTransfer(ItemStack itemStack)
    {
        return Math.min(this.transferMax, this.getMaxElectricityStored(itemStack) - this.getElectricityStored(itemStack));
    }

    /**
     * Gets the energy stored in the item. Energy is stored using item NBT
     */
    @Override
    public float getElectricityStored(ItemStack itemStack)
    {
        CompoundTag data = GCItemData.read(itemStack);
        if (data.contains("electricity"))
        {
            var energy = data.get("electricity");
            return energy instanceof FloatTag || energy instanceof DoubleTag ? data.getFloatOr("electricity", 0F) : 0F;
        }

        int damage = Mth.clamp(itemStack.getOrDefault(DataComponents.DAMAGE, GCItemData.variant(itemStack)), 0, DAMAGE_RANGE);
        return this.getMaxElectricityStored(itemStack) * (DAMAGE_RANGE - damage) / DAMAGE_RANGE;
    }

    @Override
    public boolean isBarVisible(ItemStack stack)
    {
        return this.getElectricityStored(stack) < this.getMaxElectricityStored(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack)
    {
        return Math.round(this.chargeFraction(stack) * 13F);
    }

    @Override
    public int getBarColor(ItemStack stack)
    {
        return Mth.hsvToRgb(this.chargeFraction(stack) / 3F, 1F, 1F);
    }

    private float chargeFraction(ItemStack stack)
    {
        float capacity = this.getMaxElectricityStored(stack);
        return capacity <= 0F ? 0F : Mth.clamp(this.getElectricityStored(stack) / capacity, 0F, 1F);
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        list.add(ElectricItemHelper.getUncharged(new ItemStack(this)));
        list.add(ElectricItemHelper.getWithCharge(new ItemStack(this), this.getMaxElectricityStored(new ItemStack(this))));
    }

    public static boolean isElectricItem(ItemStack stack)
    {
        return EnergyUtil.isElectricItem(stack);
    }

    public static boolean isElectricItemEmpty(ItemStack stack)
    {
        return EnergyUtil.isElectricItem(stack) && !EnergyUtil.isChargedElectricItem(stack);
    }

    public static boolean isElectricItemCharged(ItemStack stack)
    {
        return EnergyUtil.isChargedElectricItem(stack);
    }

    @Override
    public ICapabilityProvider getCapabilityProvider(ItemStack stack)
    {
        return new BatteryEnergy(stack);
    }

    private class BatteryEnergy implements ICapabilityProvider, IEnergyStorage
    {
        private final ItemStack stack;
        private final LazyOptional<IEnergyStorage> capability = LazyOptional.of(() -> this);

        private BatteryEnergy(ItemStack stack)
        {
            this.stack = stack;
        }

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> requested, Direction side)
        {
            return ForgeCapabilities.ENERGY.orEmpty(requested, this.capability);
        }

        @Override
        public int receiveEnergy(int maxReceive, boolean simulate)
        {
            if (!this.canReceive() || maxReceive <= 0)
            {
                return 0;
            }

            float ratio = EnergyConfigHandler.RF_RATIO;
            int accepted = (int) (recharge(this.stack, maxReceive * ratio, false) / ratio);
            if (!simulate && accepted > 0)
            {
                recharge(this.stack, accepted * ratio, true);
            }
            return accepted;
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate)
        {
            if (!this.canExtract() || maxExtract <= 0)
            {
                return 0;
            }

            float ratio = EnergyConfigHandler.TO_RF_RATIO;
            int extracted = (int) (discharge(this.stack, maxExtract / ratio, false) * ratio);
            if (!simulate && extracted > 0)
            {
                discharge(this.stack, extracted / ratio, true);
            }
            return extracted;
        }

        @Override
        public int getEnergyStored()
        {
            return (int) (getElectricityStored(this.stack) * EnergyConfigHandler.TO_RF_RATIO);
        }

        @Override
        public int getMaxEnergyStored()
        {
            return (int) (getMaxElectricityStored(this.stack) * EnergyConfigHandler.TO_RF_RATIO);
        }

        @Override
        public boolean canReceive()
        {
            return !this.stack.isEmpty() && !(ItemElectricBase.this instanceof ItemBatteryInfinite)
                && !EnergyConfigHandler.disableFEInput;
        }

        @Override
        public boolean canExtract()
        {
            return !this.stack.isEmpty() && !EnergyConfigHandler.disableFEOutput;
        }
    }
}
