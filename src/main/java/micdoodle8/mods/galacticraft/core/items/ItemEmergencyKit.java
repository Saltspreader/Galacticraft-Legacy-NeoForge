/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;

import micdoodle8.mods.galacticraft.core.compat.transfer.items.ItemHandlerHelper;

import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class ItemEmergencyKit extends ItemDesc implements ISortableItem, GCRarity
{

    private static final int SIZE = 9;

    public ItemEmergencyKit(String assetName)
    {
        super(GCItemData.properties(Constants.MOD_ID_CORE, assetName).stacksTo(1));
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
            for (int i = 0; i < SIZE; i++)
            {
                ItemStack newGear = getContents(i);
                if (newGear.getItem() instanceof IClickableItem)
                {
                    newGear = ((IClickableItem) newGear.getItem()).onItemRightClick(newGear, worldIn, player);
                }
                if (!newGear.isEmpty())
                {
                    ItemHandlerHelper.giveItemToPlayer(player, newGear, 0);
                }
            }

            itemStack.setCount(0);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    public static ItemStack getContents(int slot)
    {
        switch (slot)
        {
            case 0:
                return new ItemStack(GCItems.oxMask);
            case 1:
                return new ItemStack(GCItems.oxygenGear);
            case 2:
                return new ItemStack(GCItems.oxTankLight);
            case 3:
                return new ItemStack(GCItems.oxTankLight);
            case 4:
                return new ItemStack(GCItems.steelPickaxe);
            case 5:
                return GCItemData.fromLegacyMetadata(GCItems.foodItem, 1, 3);
            case 6:
                return PotionContents.createItemStack(Items.POTION, Potions.HEALING);
            case 7:
                return PotionContents.createItemStack(Items.POTION, Potions.LONG_NIGHT_VISION);
            case 8:
                return GCItemData.variantStack(GCItems.parachute, 1, 13);
            default:
                return ItemStack.EMPTY;
        }
    }

    @Override
    public String getShiftDescription(int meta)
    {
        return GCCoreUtil.translate("item.emergency_kit.description");
    }

    @Override
    public boolean showDescription(int meta)
    {
        return true;
    }
}
