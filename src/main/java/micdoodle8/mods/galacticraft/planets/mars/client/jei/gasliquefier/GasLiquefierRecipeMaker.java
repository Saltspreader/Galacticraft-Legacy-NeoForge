/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.client.jei.gasliquefier;

import micdoodle8.mods.galacticraft.core.util.GCItemData;
import java.util.ArrayList;
import java.util.List;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems;
import net.minecraft.world.item.ItemStack;

public class GasLiquefierRecipeMaker
{

    public static List<GasLiquefierRecipeWrapper> getRecipesList()
    {
        List<GasLiquefierRecipeWrapper> recipes = new ArrayList<>();

        recipes.add(new GasLiquefierRecipeWrapper(GCItemData.fromLegacyMetadata(AsteroidsItems.methaneCanister, 1, 1), GCItemData.fromLegacyMetadata(GCItems.fuelCanister, 1, 1)));
        recipes.add(new GasLiquefierRecipeWrapper(new ItemStack(AsteroidsItems.atmosphericValve), GCItemData.fromLegacyMetadata(AsteroidsItems.canisterLN2, 1, 1)));
        recipes.add(new GasLiquefierRecipeWrapper(new ItemStack(AsteroidsItems.atmosphericValve), GCItemData.fromLegacyMetadata(AsteroidsItems.canisterLOX, 1, 1)));
        recipes.add(new GasLiquefierRecipeWrapper(GCItemData.fromLegacyMetadata(AsteroidsItems.canisterLN2, 1, 501), GCItemData.fromLegacyMetadata(AsteroidsItems.canisterLN2, 1, 1)));
        recipes.add(new GasLiquefierRecipeWrapper(GCItemData.fromLegacyMetadata(AsteroidsItems.canisterLOX, 1, 501), GCItemData.fromLegacyMetadata(AsteroidsItems.canisterLOX, 1, 1)));

        return recipes;
    }
}
