/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.GCItemData;

public class ItemPickaxeGC extends ItemGCTool
{
    public ItemPickaxeGC(String name)
    {
        super(GCItemData.properties(Constants.MOD_ID_CORE, name)
            .pickaxe(GCToolMaterials.STEEL, 1.0F, -2.8F));
    }
}
