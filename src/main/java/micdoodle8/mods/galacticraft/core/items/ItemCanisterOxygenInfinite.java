/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import net.minecraft.world.item.ItemStackTemplate;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;


import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;

import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.api.item.IItemOxygenSupply;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class ItemCanisterOxygenInfinite extends ItemGC implements IItemOxygenSupply, ISortableItem, GCRarity
{

    public ItemCanisterOxygenInfinite(String assetName)
    {
        super(GCItemData.properties(Constants.MOD_ID_CORE, assetName).durability(ItemCanisterGeneric.EMPTY));
    }

    @Override
    public boolean isFoil(ItemStack stack)
    {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack par1ItemStack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn)
    {
        tooltip.accept(Component.literal(EnumColor.DARK_GREEN + GCCoreUtil.translate("gui.infinite_item.desc")));
        tooltip.accept(Component.literal(EnumColor.RED + GCCoreUtil.translate("gui.creative_only.desc")));
    }

    @Override
    public ItemStackTemplate getCraftingRemainder(net.minecraft.world.item.ItemInstance stack)
    {
        if (GCItems.oilCanister == null)
        {
            return null;
        }
        return stack instanceof ItemStack itemStack
                ? ItemStackTemplate.fromNonEmptyStack(itemStack.copyWithCount(1))
                : new ItemStackTemplate(stack.typeHolder());
    }

    @Override
    public int discharge(ItemStack itemStack, int amount)
    {
        return amount;
    }

    @Override
    public int getOxygenStored(ItemStack par1ItemStack)
    {
        return par1ItemStack.getMaxDamage();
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
            GCPlayerStats stats = GCPlayerStats.get(player);
            ItemStack gear = stats.getExtendedInventory().getItem(2);
            ItemStack gear1 = stats.getExtendedInventory().getItem(3);

            if (gear.isEmpty())
            {
                stats.getExtendedInventory().setItem(2, itemStack.copy());
                itemStack = ItemStack.EMPTY;
            } else if (gear1.isEmpty())
            {
                stats.getExtendedInventory().setItem(3, itemStack.copy());
                itemStack = ItemStack.EMPTY;
            }
        }
        return InteractionResult.SUCCESS.heldItemTransformedTo(itemStack);
    }
}
