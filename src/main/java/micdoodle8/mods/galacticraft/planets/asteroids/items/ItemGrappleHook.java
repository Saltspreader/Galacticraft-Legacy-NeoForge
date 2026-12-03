/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.items;

import net.minecraft.network.chat.Component;
import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.items.ISortableItem;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntityGrapple;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BowItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.NonNullList;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import micdoodle8.mods.galacticraft.core.recipe.RecipeItemTags;

public class ItemGrappleHook extends BowItem implements ISortableItem, GCRarity
{

    public ItemGrappleHook(String assetName)
    {
        super(new Properties().durability(384).setId(
            ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, assetName))));
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft)
    {
        if (!(entity instanceof Player player) || level.isClientSide())
        {
            return false;
        }

        var infinity = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.INFINITY);
        boolean needsString = !player.isCreative() &&
            infinity.map(enchantment -> EnchantmentHelper.getItemEnchantmentLevel(enchantment, stack) == 0).orElse(true);
        ItemStack string = ItemStack.EMPTY;
        if (needsString)
        {
            NonNullList<ItemStack> stringEntries = RecipeItemTags.getOres("string");
            for (ItemStack candidate : player.getInventory().getNonEquipmentItems())
            {
                if (RecipeItemTags.containsMatch(false, stringEntries, candidate))
                {
                    string = candidate;
                    break;
                }
            }
            if (string.isEmpty())
            {
                player.sendSystemMessage(Component.translatable("gui.message.grapple.fail"));
                return false;
            }
        }

        EntityGrapple grapple = new EntityGrapple(level, player, 2.0F, string.copyWithCount(1));
        grapple.canBePickedUp = player.isCreative() ? 2 : 1;
        if (!level.addFreshEntity(grapple))
        {
            return false;
        }

        float pitch = 1.0F / (player.getRandom().nextFloat() * 0.4F + 1.2F) + 0.5F;
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.NEUTRAL, 1.0F, pitch);
        stack.hurtAndBreak(1, player, player.getUsedItemHand());
        if (needsString)
        {
            string.shrink(1);
        }
        return true;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand)
    {
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.GENERAL;
    }
}
