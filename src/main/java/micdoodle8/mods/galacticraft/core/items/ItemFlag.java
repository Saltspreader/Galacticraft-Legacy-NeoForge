/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.Level;

import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.api.item.IHoldableItemCustom;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.entities.EntityFlag;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;

public class ItemFlag extends Item implements IHoldableItemCustom, ISortableItem, GCRarity
{
    public static final int PLACEMENT_WINDUP_TICKS = 20;

    public int placeProgress;

    public ItemFlag(String assetName)
    {
        super(new Properties().stacksTo(1).setId(
            ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, assetName))));
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft)
    {
        if (!(entity instanceof Player player) || level.isClientSide() || this.getUseDuration(stack, entity) - timeLeft < PLACEMENT_WINDUP_TICKS)
        {
            return false;
        }

        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK)
        {
            return false;
        }

        BlockPos pos = hit.getBlockPos();
        AABB placementArea = new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 3, pos.getZ() + 1);
        if (!level.getEntitiesOfClass(EntityFlag.class, placementArea).isEmpty())
        {
            player.sendSystemMessage(Component.translatable("gui.flag.already_placed"));
            return false;
        }

        EntityFlag flag = new EntityFlag(level, pos.getX() + 0.5F, pos.getY() + 1.0F, pos.getZ() + 0.5F, (int) (entity.getYRot() - 90));
        flag.setFlagType(GCItemData.variant(stack));
        flag.setOwner(PlayerUtil.getName(player));
        if (!level.addFreshEntity(flag))
        {
            return false;
        }

        level.playSound(null, pos.getX(), pos.getY(), pos.getZ(), SoundType.METAL.getBreakSound(), SoundSource.BLOCKS,
            SoundType.METAL.getVolume(), SoundType.METAL.getPitch() + 2.0F);
        if (!player.isCreative())
        {
            stack.shrink(1);
        }
        return true;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity)
    {
        return 72000;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand)
    {
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public Component getName(ItemStack stack)
    {
        return Component.translatable("item.flag.name");
    }

    @Override
    public boolean shouldHoldLeftHandUp(Player player)
    {
        return true;
    }

    @Override
    public boolean shouldHoldRightHandUp(Player player)
    {
        return true;
    }

    @Override
    public Vector3 getLeftHandRotation(Player player)
    {
        return new Vector3((float) Math.PI + 1.3F, 0.5F, (float) Math.PI / 5.0F);
    }

    @Override
    public Vector3 getRightHandRotation(Player player)
    {
        return new Vector3((float) Math.PI + 1.3F, -0.5F, (float) Math.PI / 5.0F);
    }

    @Override
    public boolean shouldCrouch(Player player)
    {
        return false;
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.GENERAL;
    }
}
