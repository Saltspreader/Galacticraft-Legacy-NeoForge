/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.EntityDrops;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.component.Consumables;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import micdoodle8.mods.galacticraft.core.util.GCItemData;


import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.world.level.Level;


import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class ItemFood extends Item implements ISortableItem, GCRarity, CreativeVariants
{

    public static final String[] names =
    {"dehydrated_apple", "dehydrated_carrot", "dehydrated_melon", "dehydrated_potato", "cheese_slice", "burger_bun", "beef_patty_raw", "beef_patty_cooked", "cheeseburger", "canned_beef"};

    public ItemFood(String assetName)
    {
        super(GCItemData.properties(Constants.MOD_ID_CORE, assetName)
            .component(DataComponents.CONSUMABLE, Consumables.DEFAULT_FOOD));
    }

    @Override
    public Component getName(ItemStack itemStack)
    {
        int variant = foodVariant(itemStack);
        if (variant < 4)
        {
            return Component.translatable(("item.basic_item.canned_food") + ".name");
        } else
        {
            return Component.translatable(("item.food." + ItemFood.names[variant]) + ".name");
        }
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        for (int i = 0; i < 4; i++)
        {
            list.add(GCItemData.fromLegacyMetadata(this, 1, i));
        }
        list.add(GCItemData.fromLegacyMetadata(this, 1, 9));
        for (int i = 4; i < 9; i++)
        {
            list.add(GCItemData.fromLegacyMetadata(this, 1, i));
        }
    }

    @Override
    public void appendHoverText(ItemStack par1ItemStack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn)
    {
        int variant = foodVariant(par1ItemStack);
        if (variant < 4)
        {
            tooltip.accept(Component.literal(EnumColor.BRIGHT_GREEN + GCCoreUtil.translate("item.basic_item." + ItemFood.names[variant] + ".name")));
        } else if (variant == 8)
        {
            tooltip.accept(Component.literal(EnumColor.BRIGHT_GREEN + GCCoreUtil.translate("item.food.cheeseburger.desc")));
        }
    }

    public int getHealAmount(ItemStack par1ItemStack)
    {
        switch (foodVariant(par1ItemStack))
        {
            case 0:
                return 8;
            case 1:
                return 8;
            case 2:
                return 4;
            case 3:
                return 2;
            case 4:
                return 2;
            case 5:
                return 4;
            case 6:
                return 2;
            case 7:
                return 4;
            case 8:
                return 14;
            case 9:
                return 8;
            default:
                return 0;
        }
    }

    public float getSaturationModifier(ItemStack par1ItemStack)
    {
        switch (foodVariant(par1ItemStack))
        {
            case 0:
                return 0.3F;
            case 1:
                return 0.6F;
            case 2:
                return 0.3F;
            case 3:
                return 0.3F;
            case 4:
                return 0.1F;
            case 5:
                return 0.8F;
            case 6:
                return 0.3F;
            case 7:
                return 0.6F;
            case 8:
                return 1.0F;
            case 9:
                return 0.6F;
            default:
                return 0.0F;
        }
    }

    private static int foodVariant(ItemStack stack)
    {
        int variant = GCItemData.variant(stack);
        return variant >= 0 && variant < names.length ? variant : 0;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand)
    {
        return player.canEat(false) ? super.use(level, player, hand) : InteractionResult.FAIL;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity consumer)
    {
        if (!level.isClientSide())
        {
            int variant = foodVariant(stack);
            if (consumer instanceof Player player)
            {
                player.getFoodData().eat(this.getHealAmount(stack), this.getSaturationModifier(stack));
            }
            if ((variant < 4 || variant == 9) && !(consumer instanceof Player player && player.isCreative()))
            {
                EntityDrops.spawn(consumer, new ItemStack(GCItems.canister), 0);
            }
        }
        return super.finishUsingItem(stack, level, consumer);
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.GENERAL;
    }
}
