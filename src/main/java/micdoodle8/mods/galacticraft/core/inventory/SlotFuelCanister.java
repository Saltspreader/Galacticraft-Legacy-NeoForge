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

import micdoodle8.mods.galacticraft.core.items.ItemFuelCanister;

public class SlotFuelCanister extends Slot
{

    public SlotFuelCanister(Container par1iInventory, int par2, int par3, int par4)
    {
        super(par1iInventory, par2, par3, par4);
    }

    @Override
    public boolean mayPlace(ItemStack par1ItemStack)
    {
        return par1ItemStack.getItem() instanceof ItemFuelCanister && GCItemData.variant(par1ItemStack) > 0;

    }
}
