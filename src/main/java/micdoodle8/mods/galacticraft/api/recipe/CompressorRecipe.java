/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.recipe;

import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public interface CompressorRecipe
{
    boolean matches(CraftingContainer input, Level level);

    ItemStack getRecipeOutput();

    boolean canFit(int width, int height);

    default ItemStack getCraftingResult(CraftingContainer input)
    {
        return this.getRecipeOutput().copy();
    }

    default NonNullList<ItemStack> getRemainingItems(CraftingContainer input)
    {
        NonNullList<ItemStack> remaining = NonNullList.withSize(input.getContainerSize(), ItemStack.EMPTY);
        for (int i = 0; i < input.getContainerSize(); i++)
        {
            ItemStack stack = input.getItem(i);
            if (!stack.isEmpty())
            {
                var remainder = stack.getItem().getCraftingRemainder(stack);
                if (remainder != null)
                {
                    remaining.set(i, remainder.create());
                }
            }
        }
        return remaining;
    }
}
