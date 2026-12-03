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

public class ItemBlockAirLock extends ItemBlockDesc implements GCRarity
{

    public ItemBlockAirLock(Block block, Properties properties)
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
                name = "air_lock_frame";
                break;
            }
            case 1:
            {
                name = "air_lock_controller";
                break;
            }
            default:
                name = "null";
        }

        return Component.translatable(("tile" + "." + name) + ".name");
    }

    public String getTranslationKey()
    {
        return GCItemData.legacyBlockKey(this.getBlock()) + ".0";
    }
}
