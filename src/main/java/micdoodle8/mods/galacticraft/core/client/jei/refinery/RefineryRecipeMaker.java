/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.jei.refinery;

import micdoodle8.mods.galacticraft.core.GCFluids;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import java.util.ArrayList;
import java.util.List;
import micdoodle8.mods.galacticraft.core.GCItems;
import net.minecraft.world.item.ItemStack;

public class RefineryRecipeMaker
{

    public static List<RefineryRecipeWrapper> getRecipesList()
    {
        List<RefineryRecipeWrapper> recipes = new ArrayList<>();

        recipes.add(new RefineryRecipeWrapper(GCItemData.fromLegacyMetadata(GCItems.oilCanister, 1, 1), GCItemData.fromLegacyMetadata(GCItems.fuelCanister, 1, 1)));
        recipes.add(new RefineryRecipeWrapper(new ItemStack(GCFluids.OIL.bucket.get()), GCItemData.fromLegacyMetadata(GCItems.fuelCanister, 1, 1)));
        recipes.add(new RefineryRecipeWrapper(GCItemData.fromLegacyMetadata(GCItems.oilCanister, 1, 1), new ItemStack(GCFluids.FUEL.bucket.get())));
        recipes.add(new RefineryRecipeWrapper(new ItemStack(GCFluids.OIL.bucket.get()), new ItemStack(GCFluids.FUEL.bucket.get())));

        return recipes;
    }
}
