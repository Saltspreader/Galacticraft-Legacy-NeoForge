/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.recipe;

import micdoodle8.mods.galacticraft.core.util.GCItemData;
import java.util.Arrays;
import micdoodle8.mods.galacticraft.api.recipe.CircuitFabricatorRecipes;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.planets.venus.VenusItems;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import micdoodle8.mods.galacticraft.core.recipe.RecipeItemTags;

public class RecipeManagerVenus
{

    public static void loadCompatibilityRecipes()
    {
    }

    public static void addUniversalRecipes()
    {
        RecipeItemTags.registerOre("ingotLead", GCItemData.fromLegacyMetadata(VenusItems.basicItem, 1, 1));
        RecipeItemTags.registerOre("waferSolarThin", GCItemData.fromLegacyMetadata(VenusItems.basicItem, 1, 6));

        ItemStack solarPanels = GCItemData.fromLegacyMetadata(VenusItems.basicItem, 3, 6);
        ItemStack silicon = GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 2);
        CircuitFabricatorRecipes.addRecipe(solarPanels, Arrays.asList(new ItemStack(Items.DIAMOND), silicon, silicon, new ItemStack(Items.REDSTONE), GCItemData.fromLegacyMetadata(VenusItems.basicItem, 1, 4)));
    }
}
