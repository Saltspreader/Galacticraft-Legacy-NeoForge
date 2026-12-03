/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.recipe;

import micdoodle8.mods.galacticraft.core.util.GCItemData;
import java.util.List;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import net.minecraft.world.item.ItemStack;

import micdoodle8.mods.galacticraft.core.recipe.RecipeItemTags;

import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.planets.mars.blocks.MarsBlocks;
import micdoodle8.mods.galacticraft.planets.mars.items.MarsItems;


public class CompatModuleActuallyAdditions
{

    public static void addRecipes()
    {
        try
        {
            Class<?> api = Class.forName("de.ellpeck.actuallyadditions.api.ActuallyAdditionsAPI");
            var addBatch = api.getMethod("addCrusherRecipes", List.class, List.class, int.class, List.class, int.class, int.class);
            var addRecipe = api.getMethod("addCrusherRecipe", ItemStack.class, ItemStack.class, ItemStack.class, int.class);

            addBatch.invoke(null, RecipeItemTags.getOres("oreAluminum"), RecipeItemTags.getOres("dustAluminum"), 2, List.of(), 0, 0);
            addRecipe.invoke(null, GCItemData.fromLegacyMetadata(GCBlocks.basicBlock, 1, 8),
                GCItemData.fromLegacyMetadata(GCItems.basicItem, 5, 2), ItemStack.EMPTY, 0);
            addRecipe.invoke(null, GCItemData.fromLegacyMetadata(GCBlocks.blockMoon, 1, 2),
                new ItemStack(GCItems.cheeseCurd, 2), ItemStack.EMPTY, 0);
            addRecipe.invoke(null, GCItemData.fromLegacyMetadata(MarsBlocks.marsBlock, 1, 2),
                new ItemStack(MarsItems.marsItemBasic, 2), ItemStack.EMPTY, 0);
        }
        catch (ClassNotFoundException | NoSuchMethodException unsupported)
        {
            GalacticraftCore.logger.debug("Actually Additions does not expose the legacy crusher recipe API.");
        }
        catch (ReflectiveOperationException | LinkageError failure)
        {
            GalacticraftCore.logger.error(failure, "Could not register Galacticraft crusher recipes.");
        }
    }
}
