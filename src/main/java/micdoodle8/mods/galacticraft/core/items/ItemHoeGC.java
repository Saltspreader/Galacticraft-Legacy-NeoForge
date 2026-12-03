/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.GCItemData;

public class ItemHoeGC extends ItemGCTool
{
    public ItemHoeGC(String name)
    {
        super(GCItemData.properties(Constants.MOD_ID_CORE, name)
            .hoe(GCToolMaterials.STEEL, -GCToolMaterials.STEEL.attackDamageBonus(), GCToolMaterials.STEEL.attackDamageBonus() - 3.0F));
    }
}
