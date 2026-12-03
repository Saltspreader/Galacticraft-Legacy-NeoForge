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
import micdoodle8.mods.galacticraft.core.blocks.BlockBasic;

public class ItemBlockBase extends ItemBlockDesc implements GCRarity
{

    public ItemBlockBase(Block block, Properties properties)
    {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack itemstack)
    {
        String name = BlockBasic.EnumBlockBasic.values()[Math.min(Math.max(GCItemData.variant(itemstack) - 3, 0), 10)].getName();

        return Component.translatable((GCItemData.legacyBlockKey(this.getBlock()) + "." + name) + ".name");
    }

    public String getTranslationKey()
    {
        return GCItemData.legacyBlockKey(this.getBlock()) + ".0";
    }
}
