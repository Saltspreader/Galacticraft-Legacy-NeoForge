/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.items;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.items.ItemGC;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.api.item.IItemThermal;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.items.ISortableItem;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.NonNullList;
import net.minecraft.world.level.Level;

public class ItemThermalPaddingTier2 extends ItemGC implements IItemThermal, ISortableItem, GCRarity, CreativeVariants
{

    public static String[] names =
    {"thermal_helm_t2", "thermal_chestplate_t2", "thermal_leggings_t2", "thermal_boots_t2"};

    public ItemThermalPaddingTier2(String assetName)
    {
        super(GCItemData.properties(Constants.MOD_ID_PLANETS, assetName).stacksTo(1));
    }

    @Override
    public void appendHoverText(ItemStack par1ItemStack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn)
    {
        tooltip.accept(Component.translatable("item.tier2.desc"));
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> subItems)
    {
        for (int i = 0; i < ItemThermalPaddingTier2.names.length; i++)
        {
            subItems.add(GCItemData.fromLegacyMetadata(this, 1, i));
        }
    }

    @Override
    public Component getName(ItemStack par1ItemStack)
    {
        if (names.length > GCItemData.variant(par1ItemStack))
        {
            return Component.translatable(("item." + ItemThermalPaddingTier2.names[GCItemData.variant(par1ItemStack)]) + ".name");
        }

        return Component.translatable(("unnamed") + ".name");
    }

    @Override
    public int getThermalStrength()
    {
        return 2;
    }

    @Override
    public boolean isValidForSlot(ItemStack stack, int armorSlot)
    {
        return GCItemData.variant(stack) == armorSlot;
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.ARMOR;
    }

    @Override
    public InteractionResult use(Level worldIn, Player player, InteractionHand hand)
    {
        ItemStack itemStack = player.getItemInHand(hand);

        if (player instanceof ServerPlayer)
        {
            GCPlayerStats stats = GCPlayerStats.get(player);
            ItemStack gear = stats.getExtendedInventory().getItem(6);
            ItemStack gear1 = stats.getExtendedInventory().getItem(7);
            ItemStack gear2 = stats.getExtendedInventory().getItem(8);
            ItemStack gear3 = stats.getExtendedInventory().getItem(9);

            if (GCItemData.variant(itemStack) == 0)
            {
                if (gear.isEmpty())
                {
                    stats.getExtendedInventory().setItem(6, itemStack.copy());
                    itemStack.setCount(0);
                }
            } else if (GCItemData.variant(itemStack) == 1)
            {
                if (gear1.isEmpty())
                {
                    stats.getExtendedInventory().setItem(7, itemStack.copy());
                    itemStack.setCount(0);
                }
            } else if (GCItemData.variant(itemStack) == 2)
            {
                if (gear2.isEmpty())
                {
                    stats.getExtendedInventory().setItem(8, itemStack.copy());
                    itemStack.setCount(0);
                }
            } else if (GCItemData.variant(itemStack) == 3)
            {
                if (gear3.isEmpty())
                {
                    stats.getExtendedInventory().setItem(9, itemStack.copy());
                    itemStack.setCount(0);
                }
            }
        }
        return InteractionResult.SUCCESS;
    }
}
