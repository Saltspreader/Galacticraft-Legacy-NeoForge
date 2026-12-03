/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import micdoodle8.mods.galacticraft.core.util.GCItemData;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import micdoodle8.mods.galacticraft.api.item.IItemElectric;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;

/**
 * Creates a slot with a specific amount of items that matches the slot's
 * requirements. Allows easy shift right clicking management and slot blocking
 * in classes. In your container you can use this.getSlot(i).isItemValid to
 * justify the player's shift clicking actions to match the slot.
 *
 * @author Calclavia
 */
public class SlotSpecific extends Slot
{

    public ItemStack[] validItemStacks = new ItemStack[0];
    public Class<?>[] validClasses = new Class[0];

    public boolean isInverted = false;
    public boolean isMetadataSensitive = false;

    public SlotSpecific(Container inventory, int par3, int par4, int par5, ItemStack... itemStacks)
    {
        super(inventory, par3, par4, par5);
        this.setItemStacks(itemStacks);
    }

    @SafeVarargs
    public SlotSpecific(Container inventory, int par3, int par4, int par5, Class<?>... validClasses)
    {
        super(inventory, par3, par4, par5);
        this.validClasses = validClasses == null ? new Class<?>[0] : validClasses;
    }

    public SlotSpecific setMetadataSensitive()
    {
        this.isMetadataSensitive = true;
        return this;
    }

    public SlotSpecific setItemStacks(ItemStack... validItemStacks)
    {
        this.validItemStacks = validItemStacks;
        return this;
    }

    public SlotSpecific toggleInverted()
    {
        this.isInverted = !this.isInverted;
        return this;
    }

    /**
     * Check if the stack is a valid item for this slot. Always true beside for
     * the armor slots.
     */
    @Override
    public boolean mayPlace(ItemStack compareStack)
    {
        boolean returnValue = false;

        for (ItemStack itemStack : this.validItemStacks)
        {
            if (GCItemData.sameItemAndMetadata(compareStack, itemStack) || !this.isMetadataSensitive && compareStack.getItem() == itemStack.getItem())
            {
                returnValue = true;
                break;
            }
        }

        if (!returnValue)
        {
            for (Class<?> clazz : this.validClasses)
            {
                if (clazz == IItemElectric.class ? EnergyUtil.isElectricItem(compareStack) : clazz.isInstance(compareStack.getItem()))
                {
                    returnValue = true;
                    break;
                }
            }
        }

        if (this.isInverted)
        {
            return !returnValue;
        }

        return returnValue;
    }
}
