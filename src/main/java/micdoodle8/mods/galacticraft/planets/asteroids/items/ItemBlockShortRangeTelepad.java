/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.items;

import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import micdoodle8.mods.galacticraft.core.items.ItemBlockDesc;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;

public class ItemBlockShortRangeTelepad extends ItemBlockDesc
{

    public ItemBlockShortRangeTelepad(Block block, Properties properties)
    {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack par1ItemStack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn)
    {
        super.appendHoverText(par1ItemStack, context, display, tooltip, flagIn);
    }
}
