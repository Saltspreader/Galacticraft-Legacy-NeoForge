/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.recipe;

import micdoodle8.mods.galacticraft.core.util.GCItemData;
import java.util.HashMap;
import micdoodle8.mods.galacticraft.api.recipe.CompressorRecipes;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.planets.mars.blocks.MarsBlocks;
import micdoodle8.mods.galacticraft.planets.mars.items.MarsItems;
import micdoodle8.mods.galacticraft.planets.mars.util.MarsUtil;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import micdoodle8.mods.galacticraft.core.recipe.RecipeItemTags;

public class RecipeManagerMars
{

    public static void loadCompatibilityRecipes()
    {
    }

    public static void addUniversalRecipes()
    {
        RecipeItemTags.registerOre("ingotDesh", GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 2));
        RecipeItemTags.registerOre("compressedDesh", GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 5));

        CompressorRecipes.addShapelessRecipe(GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 3), new ItemStack(GCItems.heavyPlatingTier1), GCItemData.fromLegacyMetadata(GCItems.itemBasicMoon, 1, 1));
        CompressorRecipes.addShapelessRecipe(GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 5), GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 2));

        // Schematic

    }
}
