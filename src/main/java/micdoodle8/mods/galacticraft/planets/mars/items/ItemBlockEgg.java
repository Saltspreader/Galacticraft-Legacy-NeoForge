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
import micdoodle8.mods.galacticraft.core.items.ItemBlockDesc;
import micdoodle8.mods.galacticraft.planets.mars.blocks.BlockSlimelingEgg;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.ItemStack;

public class ItemBlockEgg extends ItemBlockDesc implements GCRarity
{

    public ItemBlockEgg(Block block, Properties properties)
    {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack itemstack)
    {
        String name = BlockSlimelingEgg.EnumEggColor.values()[GCItemData.variant(itemstack) % 3].getName();
        return Component.translatable((GCItemData.legacyBlockKey(this.getBlock()) + "." + name) + ".name");
    }

    public String getTranslationKey()
    {
        return GCItemData.legacyBlockKey(this.getBlock()) + ".0";
    }
}
