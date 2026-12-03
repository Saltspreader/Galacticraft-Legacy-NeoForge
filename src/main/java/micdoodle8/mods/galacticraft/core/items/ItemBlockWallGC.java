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

public class ItemBlockWallGC extends BlockItem implements GCRarity
{

    private static final String[] types = new String[]
    {"tin", "tin", "moon", "moon_bricks", "mars", "mars_bricks"};

    public ItemBlockWallGC(Block block, Properties properties)
    {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack itemstack)
    {
        int meta = GCItemData.variant(itemstack);

        if (meta < 0 || meta >= types.length)
        {
            meta = 0;
        }
        return Component.translatable((GCItemData.legacyBlockKey(this.getBlock()) + "." + types[meta]) + ".name");
    }
}
