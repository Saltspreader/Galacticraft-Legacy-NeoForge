/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.core.util.ClientUtil;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import micdoodle8.mods.galacticraft.core.util.GCItemData;


import net.minecraft.client.Minecraft;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;


import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public abstract class ItemDesc extends ItemGC implements IShiftDescription
{
    protected ItemDesc(Properties properties)
    {
        super(properties);
    }


    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> info, TooltipFlag flagIn)
    {
        if (this.showDescription(GCItemData.variant(stack)))
        {
            if (ClientUtil.isKeyPressed(Minecraft.getInstance().options.keyShift))
            {
                ClientUtil.appendWrappedTooltip(this.getShiftDescription(GCItemData.variant(stack)), 150, info);
            } else
            {
                info.accept(Component.literal(GCCoreUtil.translateWithFormat("item_desc.shift.name", Minecraft.getInstance().options.keyShift.getTranslatedKeyMessage().getString())));
            }
        }
    }
}
