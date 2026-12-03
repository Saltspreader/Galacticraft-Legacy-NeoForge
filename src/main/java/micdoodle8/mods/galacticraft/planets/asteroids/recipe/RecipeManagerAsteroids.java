/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.recipe;

import micdoodle8.mods.galacticraft.core.util.GCItemData;
import java.util.HashMap;
import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.recipe.CompressorRecipes;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.recipe.NasaWorkbenchRecipe;
import micdoodle8.mods.galacticraft.planets.asteroids.blocks.AsteroidBlocks;
import micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems;
import micdoodle8.mods.galacticraft.planets.mars.items.MarsItems;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import micdoodle8.mods.galacticraft.core.recipe.RecipeItemTags;

public class RecipeManagerAsteroids
{

    public static void addUniversalRecipes()
    {
        ItemStack titaniumIngot = new ItemStack(AsteroidsItems.basicItem, 1);
        ItemStack platingTier3 = GCItemData.fromLegacyMetadata(AsteroidsItems.basicItem, 1, 5);

        // Cobblestone->Gravel, Gravel->Sand, Sand->Clay
        CompressorRecipes.addRecipeAdventure(new ItemStack(Blocks.GRAVEL, 9), "XXX", "XXX", "XXX", 'X', new ItemStack(Blocks.COBBLESTONE, 1));
        CompressorRecipes.addRecipeAdventure(new ItemStack(Blocks.SAND, 9), "XXX", "XXX", "XXX", 'X', new ItemStack(Blocks.GRAVEL, 1));
        CompressorRecipes.addRecipeAdventure(new ItemStack(Blocks.CLAY, 8), "XXX", "XBX", "XXX", 'X', new ItemStack(Blocks.SAND), 'B', new ItemStack(Items.WATER_BUCKET));
        CompressorRecipes.addRecipeAdventure(new ItemStack(Blocks.SOUL_SAND, 4), "XFX", "FEF", "XFX", 'X', new ItemStack(Blocks.SAND), 'F', new ItemStack(Items.ROTTEN_FLESH), 'E',
            new ItemStack(Items.FERMENTED_SPIDER_EYE));
        CompressorRecipes.addRecipeAdventure(new ItemStack(Blocks.OBSIDIAN, 1), "XXX", "XBX", "XXX", 'X', new ItemStack(Blocks.STONE), 'B', new ItemStack(Items.BLAZE_POWDER));
        // Charcoal into coal
        CompressorRecipes.addShapelessAdventure(new ItemStack(Items.COAL, 2), GCItemData.fromLegacyMetadata(Items.COAL, 1, 1), new ItemStack(AsteroidBlocks.blockBasic, 1), GCItemData.fromLegacyMetadata(Items.COAL, 1, 1));
        CompressorRecipes.addShapelessAdventure(new ItemStack(Items.COAL, 2), GCItemData.fromLegacyMetadata(Items.COAL, 1, 1), GCItemData.fromLegacyMetadata(AsteroidBlocks.blockBasic, 1, 1), GCItemData.fromLegacyMetadata(Items.COAL, 1, 1));
        CompressorRecipes.addShapelessAdventure(new ItemStack(Items.COAL, 2), GCItemData.fromLegacyMetadata(Items.COAL, 1, 1), GCItemData.fromLegacyMetadata(AsteroidBlocks.blockBasic, 1, 2), GCItemData.fromLegacyMetadata(Items.COAL, 1, 1));
        // Splintered ice into Ice
        CompressorRecipes.addShapelessRecipe(new ItemStack(Blocks.ICE), new ItemStack(AsteroidBlocks.blockDenseIce), new ItemStack(AsteroidBlocks.blockDenseIce));

        CompressorRecipes.addShapelessRecipe(GCItemData.fromLegacyMetadata(AsteroidsItems.basicItem, 1, 6), titaniumIngot, titaniumIngot);
        CompressorRecipes.addShapelessRecipe(platingTier3, GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 3), GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 5));


    }
}
