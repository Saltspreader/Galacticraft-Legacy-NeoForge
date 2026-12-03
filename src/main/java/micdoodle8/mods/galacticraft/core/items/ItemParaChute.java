/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.core.util.GCDyeColors;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import java.util.function.Consumer;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;

import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;

import static net.minecraft.world.item.DyeColor.BLACK;
import static net.minecraft.world.item.DyeColor.BLUE;
import static net.minecraft.world.item.DyeColor.BROWN;
import static net.minecraft.world.item.DyeColor.CYAN;
import static net.minecraft.world.item.DyeColor.GRAY;
import static net.minecraft.world.item.DyeColor.GREEN;
import static net.minecraft.world.item.DyeColor.LIGHT_BLUE;
import static net.minecraft.world.item.DyeColor.LIME;
import static net.minecraft.world.item.DyeColor.MAGENTA;
import static net.minecraft.world.item.DyeColor.ORANGE;
import static net.minecraft.world.item.DyeColor.PINK;
import static net.minecraft.world.item.DyeColor.PURPLE;
import static net.minecraft.world.item.DyeColor.RED;
import static net.minecraft.world.item.DyeColor.LIGHT_GRAY;
import static net.minecraft.world.item.DyeColor.WHITE;
import static net.minecraft.world.item.DyeColor.YELLOW;

public class ItemParaChute extends Item implements ISortableItem, IClickableItem, GCRarity
{

    public static final String[] names =
    {"plain", // 0
            "black", // 1
            "blue", // 2
            "lime", // 3
            "brown", // 4
            "darkblue", // 5
            "darkgray", // 6
            "darkgreen", // 7
            "gray", // 8
            "magenta", // 9
            "orange", // 10
            "pink", // 11
            "purple", // 12
            "red", // 13
            "teal", // 14
            "yellow"}; // 15

    public ItemParaChute(String assetName)
    {
        super(new Item.Properties().stacksTo(1).setId(ResourceKey.create(Registries.ITEM,
            Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, assetName))));
    }

    public void addVariants(Consumer<ItemStack> output)
    {
        for (int variant = 0; variant < names.length; variant++)
        {
            output.accept(GCItemData.variantStack(this, 1, variant));
        }
    }

    @Override
    public Component getName(ItemStack stack)
    {
        int variant = GCItemData.variant(stack);
        if (variant < 0 || variant >= names.length)
        {
            variant = 0;
        }
        return Component.translatable("item.parachute_" + names[variant] + ".name");
    }

    public static DyeColor getDyeEnumFromParachuteDamage(int damage)
    {
        switch (damage)
        {
            case 1:
                return BLACK;
            case 13:
                return RED;
            case 7:
                return GREEN;
            case 4:
                return BROWN;
            case 5:
                return BLUE;
            case 12:
                return PURPLE;
            case 14:
                return CYAN;
            case 8:
                return LIGHT_GRAY;
            case 6:
                return GRAY;
            case 11:
                return PINK;
            case 3:
                return LIME;
            case 15:
                return YELLOW;
            case 2:
                return LIGHT_BLUE;
            case 9:
                return MAGENTA;
            case 10:
                return ORANGE;
            case 0:
                return WHITE;
        }

        return WHITE;
    }

    public static int getParachuteDamageValueFromDyeEnum(DyeColor color)
    {
        switch (color)
        {
            case BLACK:
                return 1;
            case RED:
                return 13;
            case GREEN:
                return 7;
            case BROWN:
                return 4;
            case BLUE:
                return 5;
            case PURPLE:
                return 12;
            case CYAN:
                return 14;
            case LIGHT_GRAY:
                return 8;
            case GRAY:
                return 6;
            case PINK:
                return 11;
            case LIME:
                return 3;
            case YELLOW:
                return 15;
            case LIGHT_BLUE:
                return 2;
            case MAGENTA:
                return 9;
            case ORANGE:
                return 10;
            case WHITE:
                return 0;
        }

        return -1;
    }

    public static int getParachuteDamageValueFromDye(int meta)
    {
        return getParachuteDamageValueFromDyeEnum(GCDyeColors.fromLegacyDamage(meta));
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.GEAR;
    }

    @Override
    public InteractionResult use(Level world, Player player, InteractionHand hand)
    {
        if (!(player instanceof ServerPlayer))
        {
            return InteractionResult.PASS;
        }

        ItemStack remaining = this.onItemRightClick(player.getItemInHand(hand), world, player);
        return remaining.isEmpty()
            ? InteractionResult.SUCCESS_SERVER.heldItemTransformedTo(ItemStack.EMPTY)
            : InteractionResult.PASS;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack itemStack, Level worldIn, Player player)
    {
        GCPlayerStats stats = GCPlayerStats.get(player);
        if (stats == null || itemStack.isEmpty())
        {
            return itemStack;
        }
        ItemStack gear = stats.getExtendedInventory().getItem(4);

        if (gear.isEmpty())
        {
            stats.getExtendedInventory().setItem(4, itemStack.copy());
            itemStack = ItemStack.EMPTY;
        }

        return itemStack;
    }
}
