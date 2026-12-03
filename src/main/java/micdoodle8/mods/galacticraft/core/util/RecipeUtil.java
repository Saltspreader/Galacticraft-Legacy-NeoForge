/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.util;

import java.util.HashMap;

import javax.annotation.Nonnull;

import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;


import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.recipe.INasaWorkbenchRecipe;
import micdoodle8.mods.galacticraft.core.inventory.InventoryBuggyBench;
import micdoodle8.mods.galacticraft.core.inventory.InventoryRocketBench;
import micdoodle8.mods.galacticraft.core.recipe.NasaWorkbenchRecipe;


public class RecipeUtil
{

    @Nonnull
    public static ItemStack findMatchingBuggy(InventoryBuggyBench benchStacks)
    {
        for (INasaWorkbenchRecipe recipe : GalacticraftRegistry.getBuggyBenchRecipes())
        {
            if (recipe.matches(benchStacks))
            {
                return recipe.getRecipeOutput();
            }
        }

        return ItemStack.EMPTY;
    }

    @Nonnull
    public static ItemStack findMatchingSpaceshipRecipe(InventoryRocketBench inventoryRocketBench)
    {
        for (INasaWorkbenchRecipe recipe : GalacticraftRegistry.getRocketT1Recipes())
        {
            if (recipe.matches(inventoryRocketBench))
            {
                return recipe.getRecipeOutput();
            }
        }

        return ItemStack.EMPTY;
    }

    public static void addRocketBenchRecipe(ItemStack result, HashMap<Integer, ItemStack> input)
    {
        GalacticraftRegistry.addT1RocketRecipe(new NasaWorkbenchRecipe(result, input));
    }

    public static void addBuggyBenchRecipe(ItemStack result, HashMap<Integer, ItemStack> input)
    {
        GalacticraftRegistry.addMoonBuggyRecipe(new NasaWorkbenchRecipe(result, input));
    }

    /**
     * An extended version of areItemStackTagsEqual which ignores LevelUp's
     * "NoPlacing" tag on mined blocks
     */
    public static boolean areItemStackTagsEqual(ItemStack stackA, ItemStack stackB)
    {
        CompoundTag first = GCItemData.read(stackA);
        CompoundTag second = GCItemData.read(stackB);
        if (first.equals(second))
        {
            return true;
        }
        first.remove("NoPlacing");
        second.remove("NoPlacing");
        return first.equals(second);
    }

    public static boolean stacksMatch(ItemStack first, ItemStack second)
    {
        if (first.isEmpty() || second.isEmpty() || !GCItemData.sameItemAndMetadata(first, second))
        {
            return false;
        }
        if (ItemStack.isSameItemSameComponents(first, second))
        {
            return true;
        }
        if (!areItemStackTagsEqual(first, second))
        {
            return false;
        }

        ItemStack normalizedFirst = first.copy();
        ItemStack normalizedSecond = second.copy();
        CompoundTag firstData = GCItemData.read(first);
        CompoundTag secondData = GCItemData.read(second);
        firstData.remove("NoPlacing");
        secondData.remove("NoPlacing");
        GCItemData.setData(normalizedFirst, firstData);
        GCItemData.setData(normalizedSecond, secondData);
        return ItemStack.isSameItemSameComponents(normalizedFirst, normalizedSecond);
    }
}
