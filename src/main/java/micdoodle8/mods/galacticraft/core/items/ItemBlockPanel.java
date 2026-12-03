/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import net.minecraft.network.chat.Component;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.blocks.BlockPanelLighting;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;

public class ItemBlockPanel extends ItemBlockDesc implements GCRarity
{

    public ItemBlockPanel(Block block, Properties properties)
    {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack par1ItemStack)
    {
        String name = "";

        int meta = GCItemData.variant(par1ItemStack);
        if (meta >= BlockPanelLighting.PANELTYPES_LENGTH)
        {
            meta = 0;
        }

        return Component.translatable((GCItemData.legacyBlockKey(this.getBlock()) + "_" + meta) + ".name");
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
        if (!player.isShiftKeyDown())
        {
            return InteractionResult.PASS;
        }
        BlockState state = world.getBlockState(pos);
        if (state.isSolidRender() && !(state.getBlock() instanceof BlockPanelLighting))
        {
            ItemStack stack = heldStack;
            if (stack.getItem() != this)
            {
                return InteractionResult.FAIL;
            }
            if (world.isClientSide())
            {
                BlockPanelLighting.updateClient(GCItemData.variant(stack), state);
            } else
            {
                int meta = GCItemData.variant(stack);
                if (meta >= BlockPanelLighting.PANELTYPES_LENGTH)
                    meta = 0;
                GCPlayerStats stats = GCPlayerStats.get(player);
                BlockState[] panels = stats.getPanelLightingBases();
                panels[meta] = state;
            }
        }

        return InteractionResult.PASS;
    }
}
