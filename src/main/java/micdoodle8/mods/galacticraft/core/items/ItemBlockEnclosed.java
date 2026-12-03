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
import micdoodle8.mods.galacticraft.core.blocks.BlockEnclosed.EnumEnclosedBlockType;


public class ItemBlockEnclosed extends ItemBlockDesc implements GCRarity
{

    public ItemBlockEnclosed(Block block, Properties properties)
    {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack par1ItemStack)
    {
        String name;

        try
        {
            name = EnumEnclosedBlockType.byMetadata(GCItemData.variant(par1ItemStack)).getName();
            name = name.substring(9, name.length()); // Remove "enclosed_"
        } catch (Exception e)
        {
            name = "null";
        }

        return Component.translatable((GCItemData.legacyBlockKey(this.getBlock()) + "." + name) + ".name");
    }
}
