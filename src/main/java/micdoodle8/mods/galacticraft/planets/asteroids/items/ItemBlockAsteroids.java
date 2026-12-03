/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.items;

import net.minecraft.network.chat.Component;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.planets.asteroids.blocks.BlockBasicAsteroids;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

public class ItemBlockAsteroids extends BlockItem implements GCRarity
{

    public ItemBlockAsteroids(Block block, Properties properties)
    {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack itemstack)
    {
        String name = BlockBasicAsteroids.EnumBlockBasic.values()[GCItemData.variant(itemstack)].getName();

        return Component.translatable((GCItemData.legacyBlockKey(this.getBlock()) + "." + name) + ".name");
    }

    public String getTranslationKey()
    {
        return GCItemData.legacyBlockKey(this.getBlock()) + ".0";
    }
}
