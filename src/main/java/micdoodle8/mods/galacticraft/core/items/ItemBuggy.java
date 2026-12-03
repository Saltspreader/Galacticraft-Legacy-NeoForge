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
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;


import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.NonNullList;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

import net.neoforged.neoforge.fluids.FluidStack;

import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.api.item.IHoldableItem;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.core.GCFluids;
import micdoodle8.mods.galacticraft.core.entities.EntityBuggy;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class ItemBuggy extends ItemGC implements IHoldableItem, ISortableItem, GCRarity, CreativeVariants
{

    public ItemBuggy(String assetName)
    {
        super(GCItemData.properties(Constants.MOD_ID_CORE, assetName).stacksTo(1));
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        for (int i = 0; i < 4; i++)
        {
            list.add(GCItemData.variantStack(this, 1, i));
        }
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand)
    {
        ItemStack stack = player.getItemInHand(hand);
        Vec3 eye = player.getEyePosition();
        Vec3 displacement = player.getViewVector(1.0F).scale(5);
        BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(displacement), ClipContext.Block.OUTLINE, ClipContext.Fluid.SOURCE_ONLY, player));
        if (hit.getType() != HitResult.Type.BLOCK)
        {
            return InteractionResult.PASS;
        }

        AABB search = player.getBoundingBox().expandTowards(displacement).inflate(1);
        for (Entity entity : level.getEntities(player, search, Entity::isPickable))
        {
            if (entity.getBoundingBox().inflate(entity.getPickRadius()).contains(eye))
            {
                return InteractionResult.PASS;
            }
        }

        BlockPos pos = hit.getBlockPos();
        if (level.getBlockState(pos).is(Blocks.SNOW))
        {
            pos = pos.below();
        }
        var buggy = new EntityBuggy(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, GCItemData.variant(stack));
        if (!level.noCollision(buggy, buggy.getBoundingBox().deflate(0.1)))
        {
            return InteractionResult.PASS;
        }

        var data = GCItemData.read(stack);
        if (data.contains("BuggyFuel"))
        {
            buggy.buggyFuelTank.setFluid(new FluidStack(GCFluids.FUEL.source.get(), data.getIntOr("BuggyFuel", 0)));
        }

        if (!level.isClientSide())
        {
            if (!level.addFreshEntity(buggy))
            {
                return InteractionResult.FAIL;
            }
            stack.consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack par1ItemStack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn)
    {
        if (GCItemData.variant(par1ItemStack) != 0)
        {
            tooltip.accept(Component.literal(GCCoreUtil.translate("gui.buggy.storage_space") + ": " + GCItemData.variant(par1ItemStack) * 18));
        }

        if (GCItemData.read(par1ItemStack).contains("BuggyFuel"))
        {
            tooltip.accept(Component.literal(GCCoreUtil.translate("gui.message.fuel.name") + ": " + GCItemData.read(par1ItemStack).getIntOr("BuggyFuel", 0) + " / " + EntityBuggy.tankCapacity));
        }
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
    public boolean shouldCrouch(Player player)
    {
        return true;
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.GENERAL;
    }
}
