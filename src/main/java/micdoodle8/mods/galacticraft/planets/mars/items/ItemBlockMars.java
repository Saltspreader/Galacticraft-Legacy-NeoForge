/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.items;

import net.minecraft.network.chat.Component;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.api.item.GCRarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

public class ItemBlockMars extends BlockItem implements GCRarity
{

    public ItemBlockMars(Block block, Properties properties)
    {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack itemstack)
    {
        String name = "";

        switch (GCItemData.variant(itemstack))
        {
            case 0:
            {
                name = "coppermars";
                break;
            }
            case 1:
            {
                name = "tinmars";
                break;
            }
            case 3:
            {
                name = "ironmars";
                break;
            }
            case 2:
            {
                name = "deshmars";
                break;
            }
            case 4:
            {
                name = "marscobblestone";
                break;
            }
            case 5:
            {
                name = "marsgrass";
                break;
            }
            case 6:
            {
                name = "marsdirt";
                break;
            }
            case 7:
            {
                name = "marsdungeon";
                break;
            }
            case 8:
            {
                name = "marsdeco";
                break;
            }
            case 9:
            {
                name = "marsstone";
                break;
            }
            default:
                name = "null";
        }

        return Component.translatable((GCItemData.legacyBlockKey(this.getBlock()) + "." + name) + ".name");
    }

    public String getTranslationKey()
    {
        return GCItemData.legacyBlockKey(this.getBlock()) + ".0";
    }
}
