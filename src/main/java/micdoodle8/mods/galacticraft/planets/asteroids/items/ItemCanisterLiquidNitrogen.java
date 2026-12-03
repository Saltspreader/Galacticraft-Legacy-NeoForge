/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.items;

import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.core.items.ISortableItem;
import micdoodle8.mods.galacticraft.core.items.ItemCanisterGeneric;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.Level;

public class ItemCanisterLiquidNitrogen extends ItemCanisterGeneric implements ISortableItem
{

    public ItemCanisterLiquidNitrogen(String assetName)
    {
        super(Constants.MOD_ID_PLANETS, assetName);
        this.setAllowedFluid("liquidnitrogen");
    }

    @Override
    public Component getName(ItemStack itemStack)
    {
        if (itemStack.getMaxDamage() - GCItemData.variant(itemStack) == 0)
        {
            return Component.translatable(("item.empty_gas_canister") + ".name");
        }

        if (GCItemData.variant(itemStack) == 1)
        {
            return Component.translatable(("item.canister.liquid_nitrogen.full") + ".name");
        }

        return Component.translatable(("item.canister.liquid_nitrogen.partial") + ".name");
    }

    @Override
    public void appendHoverText(ItemStack par1ItemStack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn)
    {
        if (par1ItemStack.getMaxDamage() - GCItemData.variant(par1ItemStack) > 0)
        {
            tooltip.accept(Component.literal(GCCoreUtil.translate("item.canister.liquid_nitrogen.name") + ": " + (par1ItemStack.getMaxDamage() - GCItemData.variant(par1ItemStack))));
        }
    }

    private Block canFreeze(Block b)
    {
        if (b == Blocks.WATER)
        {
            return Blocks.ICE;
        }
        if (b == Blocks.LAVA)
        {
            return Blocks.OBSIDIAN;
        }
        return null;
    }

    @Override
    public InteractionResult use(Level worldIn, Player playerIn, InteractionHand hand)
    {
        ItemStack itemStack = playerIn.getItemInHand(hand);

        int damage = GCItemData.variant(itemStack) + 125;
        if (damage > itemStack.getMaxDamage())
        {
            return InteractionResult.PASS;
        }

        BlockHitResult movingobjectposition = getPlayerPOVHitResult(worldIn, playerIn, ClipContext.Fluid.SOURCE_ONLY);

        if (movingobjectposition.getType() == HitResult.Type.MISS)
        {
            return InteractionResult.PASS;
        } else
        {
            if (movingobjectposition.getType() == HitResult.Type.BLOCK)
            {
                BlockPos pos = movingobjectposition.getBlockPos();

                if (!worldIn.mayInteract(playerIn, pos))
                {
                    return InteractionResult.PASS;
                }

                if (!playerIn.mayUseItemAt(pos, movingobjectposition.getDirection(), itemStack))
                {
                    return InteractionResult.PASS;
                }

                BlockState state = worldIn.getBlockState(pos);
                Block b = state.getBlock();

                Block result = this.canFreeze(b);
                if (result != null)
                {
                    if (worldIn.isClientSide())
                    {
                        return InteractionResult.SUCCESS;
                    }
                    this.setNewDamage(itemStack, damage);
                    worldIn.playSound(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, SoundEvents.FLINTANDSTEEL_USE, SoundSource.NEUTRAL, 1.0F, worldIn.getRandom().nextFloat() * 0.4F + 0.8F);
                    worldIn.setBlock(pos, result.defaultBlockState(), 3);
                    return InteractionResult.SUCCESS;
                }
            }

            return InteractionResult.PASS;
        }
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.CANISTER;
    }
}
