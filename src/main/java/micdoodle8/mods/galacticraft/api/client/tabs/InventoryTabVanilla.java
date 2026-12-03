/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.client.tabs;

import net.minecraft.world.level.block.Blocks;

public class InventoryTabVanilla extends AbstractTab
{

    public InventoryTabVanilla()
    {
        super(0, 0, 0, Blocks.CRAFTING_TABLE);
    }

    @Override
    public void onTabClicked()
    {
        TabRegistry.openInventoryGui();
    }

    @Override
    public boolean shouldAddToList()
    {
        return true;
    }
}
