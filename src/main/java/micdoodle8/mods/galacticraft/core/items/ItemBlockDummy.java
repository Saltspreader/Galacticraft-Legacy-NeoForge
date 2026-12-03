/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import net.minecraft.network.chat.Component;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

import micdoodle8.mods.galacticraft.api.item.GCRarity;

public class ItemBlockDummy extends BlockItem implements GCRarity
{

    public ItemBlockDummy(Block block, Properties properties)
    {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack itemstack)
    {
        int metadata = GCItemData.variant(itemstack);
        String blockName = "";

        switch (metadata)
        {
            case 1:
                blockName = "spaceStationBase";
                break;
            case 2:
                blockName = "launchPad";
                break;
            case 3:
                blockName = "nasaWorkbench";
                break;
            case 4:
                blockName = "solar";
                break;
            case 5:
                blockName = "cryogenicChamber";
                break;
            default:
                blockName = null;
                break;
        }

        return Component.translatable((GCItemData.legacyBlockKey(this.getBlock()) + "." + blockName) + ".name");
    }

    public String getTranslationKey()
    {
        return GCItemData.legacyBlockKey(this.getBlock()) + ".0";
    }
}
