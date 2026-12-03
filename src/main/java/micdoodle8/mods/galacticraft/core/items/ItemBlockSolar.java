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
import micdoodle8.mods.galacticraft.core.blocks.BlockSolar;

public class ItemBlockSolar extends ItemBlockDesc implements GCRarity
{

    public ItemBlockSolar(Block block, Properties properties)
    {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack par1ItemStack)
    {
        int index = Math.min(Math.max(GCItemData.variant(par1ItemStack) / 4, 0), BlockSolar.EnumSolarType.values().length);

        String name = BlockSolar.EnumSolarType.values()[index].getName();

        return Component.translatable((GCItemData.legacyBlockKey(this.getBlock()) + "." + name) + ".name");
    }

}
