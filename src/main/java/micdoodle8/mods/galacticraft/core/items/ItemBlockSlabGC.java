/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.blocks.BlockSlabGC;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class ItemBlockSlabGC extends BlockItem implements GCRarity
{
    public ItemBlockSlabGC(Block block, Properties properties)
    {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack stack)
    {
        String variant = BlockSlabGC.BlockType.byMetadata(GCItemData.variant(stack) & 7).getLangName();
        return Component.translatable(GCItemData.legacyBlockKey(this.getBlock()) + "." + variant + ".name");
    }
}
