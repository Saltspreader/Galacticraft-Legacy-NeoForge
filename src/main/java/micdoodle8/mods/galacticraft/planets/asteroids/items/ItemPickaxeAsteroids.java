/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.items;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.items.GCToolMaterials;
import micdoodle8.mods.galacticraft.core.items.ItemGCTool;
import micdoodle8.mods.galacticraft.core.util.GCItemData;

public class ItemPickaxeAsteroids extends ItemGCTool
{
    public ItemPickaxeAsteroids(String name)
    {
        super(GCItemData.properties(Constants.MOD_ID_PLANETS, name)
            .pickaxe(GCToolMaterials.TITANIUM, 1.0F, -2.8F));
    }
}
