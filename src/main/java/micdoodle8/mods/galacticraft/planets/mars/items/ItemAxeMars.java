/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.items;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.items.GCToolMaterials;
import micdoodle8.mods.galacticraft.core.items.ItemGCTool;
import micdoodle8.mods.galacticraft.core.util.GCItemData;

public class ItemAxeMars extends ItemGCTool
{
    public ItemAxeMars(String name)
    {
        super(GCItemData.properties(Constants.MOD_ID_PLANETS, name)
            .axe(GCToolMaterials.DESH, 6.0F - GCToolMaterials.DESH.attackDamageBonus(), -3.0F));
    }
}
