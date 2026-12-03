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

public class ItemBlockCargoLoader extends ItemBlockDesc implements GCRarity
{

    public ItemBlockCargoLoader(Block block, Properties properties)
    {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack par1ItemStack)
    {
        String name = "";

        if (GCItemData.variant(par1ItemStack) < 4)
        {
            name = "loader";
        } else
        {
            name = "unloader";
        }

        return Component.translatable((GCItemData.legacyBlockKey(this.getBlock()) + "." + name) + ".name");
    }

}
