/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import micdoodle8.mods.galacticraft.core.util.GCItemData;


import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.NonNullList;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;


import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.entities.EntityMeteorChunk;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class ItemMeteorChunk extends ItemGC implements ISortableItem, GCRarity, CreativeVariants
{

    public static final String[] names =
    {"meteor_chunk", "meteor_chunk_hot"};

    public static final int METEOR_BURN_TIME = 45 * 20;

    public ItemMeteorChunk(String assetName)
    {
        super(GCItemData.properties(Constants.MOD_ID_CORE, assetName).stacksTo(16));
    }

    @Override
    public void inventoryTick(ItemStack itemstack, ServerLevel level, Entity entity, EquipmentSlot slot)
    {
        if (GCItemData.variant(itemstack) == 1)
        {
            CompoundTag data = GCItemData.read(itemstack);
            if (!data.contains("MeteorBurnTimeF"))
            {
                GCItemData.update(itemstack, tag -> tag.putFloat("MeteorBurnTimeF", METEOR_BURN_TIME));
                return;
            }

            float remaining = data.getFloatOr("MeteorBurnTimeF", 0.0F);
            if (remaining >= 0.5F)
            {
                GCItemData.update(itemstack, tag -> tag.putFloat("MeteorBurnTimeF", remaining - 0.5F));
            }
            else
            {
                GCItemData.setLegacyMetadata(itemstack, 0);
                GCItemData.update(itemstack, tag -> tag.remove("MeteorBurnTimeF"));
            }
        }
    }

    @Override
    public void onCraftedBy(ItemStack itemstack, Player player)
    {
        super.onCraftedBy(itemstack, player);

        if (GCItemData.variant(itemstack) == 1)
        {
            GCItemData.update(itemstack, tag -> tag.putFloat("MeteorBurnTimeF", METEOR_BURN_TIME));
        }
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        list.add(new ItemStack(this, 1));
        list.add(GCItemData.fromLegacyMetadata(this, 1, 1));
    }

    @Override
    public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn)
    {
        if (GCItemData.variant(itemstack) > 0)
        {
            float burnTime = 0.0F;

            if (GCItemData.read(itemstack).contains("MeteorBurnTimeF"))
            {
                float meteorBurnTime = GCItemData.read(itemstack).getFloatOr("MeteorBurnTimeF", 0.0F);
                burnTime = Math.round(meteorBurnTime / 10.0F) / 2.0F;
            } else
            {
                burnTime = 45.0F;
            }

            tooltip.accept(Component.literal(GCCoreUtil.translate("item.hot_description.name") + " " + burnTime + GCCoreUtil.translate("gui.seconds")));
        }
    }

    @Override
    public Component getName(ItemStack itemStack)
    {
        return Component.translatable(("item." + ItemMeteorChunk.names[GCItemData.variant(itemStack) > 0 ? 1 : 0]) + ".name");
    }

    @Override
    public InteractionResult use(Level world, Player player, InteractionHand hand)
    {
        ItemStack itemStack = player.getItemInHand(hand);
        boolean hot = GCItemData.variant(itemStack) > 0;

        if (world instanceof ServerLevel server)
        {
            EntityMeteorChunk meteor = new EntityMeteorChunk(world, player, 1.0F);
            if (hot)
            {
                meteor.igniteForSeconds(20);
                meteor.setHot(true);
            }
            meteor.canBePickedUp = player.isCreative() ? 2 : 1;
            if (!server.addFreshEntity(meteor))
            {
                return InteractionResult.FAIL;
            }
            if (!player.isCreative())
            {
                itemStack.shrink(1);
            }
            server.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT,
                SoundSource.NEUTRAL, 1F, 0.4F / (server.getRandom().nextFloat() * 0.4F + 0.8F));
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.GENERAL;
    }
}
