/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.BlockItem;

import micdoodle8.mods.galacticraft.api.item.GCRarity;

public class ItemBlockGC extends BlockItem implements GCRarity
{

    public ItemBlockGC(Block block, Properties properties)
    {
        super(block, properties);
    }

}
