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
import micdoodle8.mods.galacticraft.core.blocks.BlockOxygenCompressor;

public class ItemBlockOxygenCompressor extends ItemBlockDesc implements GCRarity
{

    public ItemBlockOxygenCompressor(Block block, Properties properties)
    {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack itemstack)
    {
        int metadata = 0;

        if (GCItemData.variant(itemstack) >= BlockOxygenCompressor.OXYGEN_DECOMPRESSOR_METADATA)
        {
            metadata = 1;
        } else if (GCItemData.variant(itemstack) >= BlockOxygenCompressor.OXYGEN_COMPRESSOR_METADATA)
        {
            metadata = 0;
        }

        return Component.translatable((GCItemData.legacyBlockKey(this.getBlock()) + "." + metadata) + ".name");
    }

    public String getTranslationKey()
    {
        return GCItemData.legacyBlockKey(this.getBlock()) + ".0";
    }
}
