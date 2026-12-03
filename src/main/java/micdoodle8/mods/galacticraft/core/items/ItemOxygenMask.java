/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;

import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;

public class ItemOxygenMask extends ItemGC implements ISortableItem, IClickableItem, GCRarity
{

    public ItemOxygenMask(String assetName)
    {
        super(GCItemData.properties(Constants.MOD_ID_CORE, assetName));
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.GEAR;
    }

    @Override
    public InteractionResult use(Level worldIn, Player player, InteractionHand hand)
    {
        ItemStack itemStack = player.getItemInHand(hand);

        if (player instanceof ServerPlayer)
        {
            if (itemStack.getItem() instanceof IClickableItem)
            {
                itemStack = ((IClickableItem) itemStack.getItem()).onItemRightClick(itemStack, worldIn, player);
            }

            if (itemStack.isEmpty())
            {
                return InteractionResult.SUCCESS.heldItemTransformedTo(itemStack);
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack itemStack, Level worldIn, Player player)
    {
        GCPlayerStats stats = GCPlayerStats.get(player);
        ItemStack gear = stats.getExtendedInventory().getItem(0);

        if (gear.isEmpty())
        {
            stats.getExtendedInventory().setItem(0, itemStack.copy());
            itemStack = ItemStack.EMPTY;
        }

        return itemStack;
    }
}
