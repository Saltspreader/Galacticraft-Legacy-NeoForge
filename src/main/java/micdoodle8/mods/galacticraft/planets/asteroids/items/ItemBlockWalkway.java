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
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.items.ItemBlockDesc;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.asteroids.blocks.BlockWalkway;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;

public class ItemBlockWalkway extends ItemBlockDesc
{

    public ItemBlockWalkway(Block block, Properties properties)
    {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack itemStack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn)
    {
        if (GCItemData.variant(itemStack) == BlockWalkway.EnumWalkwayType.WALKWAY_WIRE.getMeta())
        {
            tooltip.accept(Component.literal(EnumColor.AQUA + GCCoreUtil.translate("tile.aluminum_wire.alu_wire.name")));
        } else if (GCItemData.variant(itemStack) == BlockWalkway.EnumWalkwayType.WALKWAY_PIPE.getMeta())
        {
            tooltip.accept(Component.literal(EnumColor.AQUA + GCCoreUtil.translate(GCItemData.legacyBlockKey(GCBlocks.oxygenPipe) + ".name")));
        }

        super.appendHoverText(itemStack, context, display, tooltip, flagIn);
    }

    @Override
    public Component getName(ItemStack itemstack)
    {
        String name = BlockWalkway.EnumWalkwayType.values()[GCItemData.variant(itemstack)].getName();
        return Component.translatable((GCItemData.legacyBlockKey(this.getBlock()) + "." + name) + ".name");
    }

    public String getTranslationKey()
    {
        return GCItemData.legacyBlockKey(this.getBlock()) + ".0";
    }
}
