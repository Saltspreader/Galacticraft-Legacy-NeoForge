/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.Level;


import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.blocks.BlockAdvanced;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseUniversalElectrical;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;

public class ItemUniversalWrench extends ItemGC implements ISortableItem, GCRarity
{

    public ItemUniversalWrench(String assetName)
    {
        super(GCItemData.properties(Constants.MOD_ID_CORE, assetName).durability(256));
    }

    public boolean canWrench(Player player, InteractionHand hand, ItemStack wrench, HitResult rayTrace)
    {
        return true;
    }

    public void wrenchUsed(Player player, InteractionHand hand, ItemStack wrench, HitResult rayTrace)
    {
        if (!player.level().isClientSide())
        {
            wrench.hurtAndBreak(1, player, hand);
        }
    }

    public void wrenchUsed(Player entityPlayer, BlockPos pos)
    {

    }

    @Override
    public void onCraftedBy(ItemStack stack, Player player)
    {
        if (player.level().isClientSide() && player instanceof LocalPlayer)
        {
            ClientProxyCore.playerClientHandler.onBuild(3, (LocalPlayer) player);
        }
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack heldStack, UseOnContext context)
    {
        Player player = context.getPlayer();
        if (player == null)
        {
            return InteractionResult.PASS;
        }

        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        InteractionHand hand = context.getHand();
        Direction side = context.getClickedFace();
        float hitX = (float) (context.getClickLocation().x - pos.getX());
        float hitY = (float) (context.getClickLocation().y - pos.getY());
        float hitZ = (float) (context.getClickLocation().z - pos.getZ());
        if (world.isClientSide() || player.isShiftKeyDown())
        {
            return InteractionResult.PASS;
        }

        BlockState state = world.getBlockState(pos);

        if (state.getBlock() instanceof BlockAdvanced)
        {
            if (((BlockAdvanced) state.getBlock()).onUseWrench(world, pos, player, hand, heldStack, side, hitX, hitY, hitZ))
            {
                return InteractionResult.SUCCESS;
            }
        }

        for (Property<?> iProperty : state.getProperties())
        {
            if (iProperty instanceof EnumProperty && iProperty.getName().equals("facing") && state.getValue(iProperty) instanceof Direction)
            {
                EnumProperty<Direction> property = (EnumProperty<Direction>) iProperty;
                Collection<Direction> values = property.getPossibleValues();
                if (values.size() > 0)
                {
                    boolean done = false;
                    Direction currentFacing = state.getValue(property);

                    // Special case: horizontal facings should be rotated around
                    // the Y axis - this includes most of GC's own blocks
                    if (values.size() == 4 && !values.contains(Direction.UP) && !values.contains(Direction.DOWN))
                    {
                        Direction newFacing = currentFacing.getClockWise();
                        if (values.contains(newFacing))
                        {
                            world.setBlockAndUpdate(pos, state.setValue(property, newFacing));
                            done = true;
                        }
                    }
                    if (!done)
                    {
                        // General case: rotation will follow the order in
                        // FACING (may be a bit jumpy)
                        List<Direction> list = Arrays.asList(values.toArray(new Direction[0]));
                        int i = list.indexOf(currentFacing) + 1;
                        Direction newFacing = list.get(i >= list.size() ? 0 : i);
                        world.setBlockAndUpdate(pos, state.setValue(property, newFacing));
                    }

                    heldStack.hurtAndBreak(1, player, hand);

                    BlockEntity tile = world.getBlockEntity(pos);
                    if (tile instanceof TileBaseUniversalElectrical)
                        ((TileBaseUniversalElectrical) tile).updateFacing();

                    return InteractionResult.SUCCESS;
                }
                return InteractionResult.PASS;
            }
        }

        return InteractionResult.PASS;
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.TOOLS;
    }
}
