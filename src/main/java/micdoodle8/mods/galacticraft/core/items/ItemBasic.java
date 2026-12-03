/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.network.chat.Component;


import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.NonNullList;
import net.minecraft.world.level.Level;


import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class ItemBasic extends ItemGC implements ISortableItem, GCRarity, CreativeVariants
{

    public static final String[] names =
    {"solar_module_0", "solar_module_1", "raw_silicon", "ingot_copper", "ingot_tin", "ingot_aluminum", "compressed_copper", "compressed_tin", "compressed_aluminum", "compressed_steel",
            "compressed_bronze", "compressed_iron", "wafer_solar", "wafer_basic", "wafer_advanced", "dehydrated_apple", "dehydrated_carrot", "dehydrated_melon", "dehydrated_potato",
            "frequency_module", "ambient_thermal_controller"};
    public static final int WAFER_BASIC = 13;
    public static final int WAFER_ADVANCED = 14;

    public ItemBasic(String assetName)
    {
        super(GCItemData.properties(Constants.MOD_ID_CORE, assetName));
    }

    @Override
    public Component getName(ItemStack itemStack)
    {
        if (GCItemData.variant(itemStack) > 14 && GCItemData.variant(itemStack) < 19)
        {
            return Component.translatable((GCItemData.legacyItemKey(this) + ".canned_food") + ".name");
        }

        return Component.translatable((GCItemData.legacyItemKey(this) + "." + ItemBasic.names[GCItemData.variant(itemStack)]) + ".name");
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        for (int i = 0; i < 15; i++)
        {
            list.add(GCItemData.fromLegacyMetadata(this, 1, i));
        }
        for (int i = 19; i < ItemBasic.names.length; i++)
        {
            list.add(GCItemData.fromLegacyMetadata(this, 1, i));
        }
    }

    @Override
    public void appendHoverText(ItemStack par1ItemStack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn)
    {
        if (GCItemData.variant(par1ItemStack) > 14 && GCItemData.variant(par1ItemStack) < 19)
        {
            tooltip.accept(Component.literal(EnumColor.BRIGHT_GREEN + GCCoreUtil.translate(GCItemData.legacyItemKey(this) + "." + ItemBasic.names[GCItemData.variant(par1ItemStack)] + ".name")));
        } else if (GCItemData.variant(par1ItemStack) == 19)
        {
            tooltip.accept(Component.literal(EnumColor.AQUA + GCCoreUtil.translate("gui.frequency_module.desc.0")));
            tooltip.accept(Component.literal(EnumColor.AQUA + GCCoreUtil.translate("gui.frequency_module.desc.1")));
        }
    }

    @Override
    public InteractionResult use(Level worldIn, Player playerIn, InteractionHand hand)
    {
        ItemStack itemStackIn = playerIn.getItemInHand(hand);
        if (GCItemData.variant(itemStackIn) == 19)
        {
            if (playerIn instanceof ServerPlayer)
            {
                GCPlayerStats stats = GCPlayerStats.get(playerIn);
                ItemStack gear = stats.getExtendedInventory().getItem(5);

                CompoundTag moduleData = GCItemData.read(itemStackIn);
                if (gear.isEmpty() && !moduleData.contains("linkedUUIDMost") && !moduleData.contains("teDim"))
                {
                    stats.getExtendedInventory().setItem(5, itemStackIn.copy());
                    itemStackIn = ItemStack.EMPTY;
                }
            }
        }

        return InteractionResult.FAIL;
    }

    @Override
    public boolean onLeftClickEntity(ItemStack itemStack, Player player, Entity entity)
    {
        if (GCItemData.variant(itemStack) != 19)
        {
            return false;
        }

        // Frequency module
        if (!player.level().isClientSide() && entity != null && !(entity instanceof Player))
        {
            GCItemData.update(itemStack, data -> {
                data.putLong("linkedUUIDMost", entity.getUUID().getMostSignificantBits());
                data.putLong("linkedUUIDLeast", entity.getUUID().getLeastSignificantBits());
            });

            player.sendSystemMessage(Component.literal(GCCoreUtil.translate("gui.tracking.message")));
            return true;
        }
        return false;
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        switch (meta)
        {
            case 3:
            case 4:
            case 5:
                return EnumSortCategoryItem.INGOT;
            case 6:
            case 7:
            case 8:
            case 9:
            case 10:
            case 11:
                return EnumSortCategoryItem.PLATE;
            case 19:
                return EnumSortCategoryItem.GEAR;
        }
        return EnumSortCategoryItem.GENERAL;
    }

}
