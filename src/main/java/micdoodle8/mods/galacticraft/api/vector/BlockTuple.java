/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.vector;

import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;

public class BlockTuple
{

    public Block block;
    public int meta;

    public BlockTuple(Block b, int m)
    {
        this.block = b;
        this.meta = m;
    }

    @Override
    public String toString()
    {
        return displayName().getString();
    }

    public Component displayName()
    {
        Item item = Item.byBlock(this.block);
        return item == Items.AIR ? this.block.getName()
            : GCItemData.fromLegacyMetadata(item, 1, this.meta).getHoverName();
    }
}
