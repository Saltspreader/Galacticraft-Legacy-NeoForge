/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import net.minecraft.world.level.block.Block;

import micdoodle8.mods.galacticraft.api.item.GCRarity;

public class ItemBlockCheese extends ItemBlockDesc implements GCRarity
{

    public ItemBlockCheese(Block par2Block, Properties properties)
    {
        super(par2Block, properties.stacksTo(1));
    }

}
