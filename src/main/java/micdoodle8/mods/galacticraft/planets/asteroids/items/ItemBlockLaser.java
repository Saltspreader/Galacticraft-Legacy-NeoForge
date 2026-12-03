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
import net.minecraft.ChatFormatting;

public class ItemBlockLaser extends ItemBlockDesc
{

    public ItemBlockLaser(Block block, Properties properties)
    {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> info, TooltipFlag flagIn)
    {
        super.appendHoverText(stack, context, display, info, flagIn);

        info.accept(Component.literal(ChatFormatting.DARK_RED + "BETA Testing Phase"));
        info.accept(Component.literal(ChatFormatting.DARK_RED + "Please Report Bugs"));
    }
}
