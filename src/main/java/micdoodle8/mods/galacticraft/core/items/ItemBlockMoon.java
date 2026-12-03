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
import net.minecraft.world.item.ItemStack;

import micdoodle8.mods.galacticraft.api.item.GCRarity;

public class ItemBlockMoon extends ItemBlockDesc implements GCRarity
{

    public ItemBlockMoon(Block block, Properties properties)
    {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack itemstack)
    {
        String name;

        switch (GCItemData.variant(itemstack))
        {
            case 0:
            {
                name = "coppermoon";
                break;
            }
            case 1:
            {
                name = "tinmoon";
                break;
            }
            case 2:
            {
                name = "cheesestone";
                break;
            }
            case 3:
            {
                name = "moondirt";
                break;
            }
            case 4:
            {
                name = "moonstone";
                break;
            }
            case 5:
            {
                name = "moongrass";
                break;
            }
            case 6:
            {
                name = "sapphiremoon";
                break;
            }
            case 14:
            {
                name = "bricks";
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
