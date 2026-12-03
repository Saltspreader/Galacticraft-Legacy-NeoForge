/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.GCItemData;

public class ItemSpadeGC extends ItemGCTool
{
    public ItemSpadeGC(String name)
    {
        super(GCItemData.properties(Constants.MOD_ID_CORE, name)
            .shovel(GCToolMaterials.STEEL, 1.5F, -3.0F));
    }
}
