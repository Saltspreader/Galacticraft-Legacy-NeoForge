/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.items;

import net.minecraft.world.item.context.BlockPlaceContext;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.network.chat.Component;
import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachineBase;
import micdoodle8.mods.galacticraft.core.items.ItemBlockDesc;
import micdoodle8.mods.galacticraft.planets.mars.blocks.BlockMachineMars;
import micdoodle8.mods.galacticraft.planets.mars.blocks.MarsBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;
import net.minecraft.world.level.Level;

public class ItemBlockMachine extends ItemBlockDesc implements GCRarity
{

    public ItemBlockMachine(Block block, Properties properties)
    {
        super(block, properties);
    }

    @Override
    protected boolean placeBlock(BlockPlaceContext context, BlockState state)
    {
        Player player = context.getPlayer();
        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        int metaAt = GCItemData.variant(context.getItemInHand());

        // If it is a Cryogenic Chamber, check the space
        if (metaAt == BlockMachineMars.CRYOGENIC_CHAMBER_METADATA)
        {
            for (int y = 0; y < 3; y++)
            {
                BlockState stateAt = world.getBlockState(pos.offset(0, y, 0));

                if (this.getBlock() == MarsBlocks.machine)
                {
                    if (!stateAt.canBeReplaced())
                    {
                        if (world.isClientSide() && player != null)
                        {
                            player.sendOverlayMessage(Component.translatable("gui.warning.noroom").withStyle(ChatFormatting.RED));
                        }
                        return false;
                    }
                }
            }
        }
        return super.placeBlock(context, state);
    }

    @Override
    public Component getName(ItemStack itemstack)
    {
        int index = 0;
        int typenum = GCItemData.variant(itemstack) & 12;

        if (this.getBlock() == MarsBlocks.machine)
        {
            if (typenum == BlockMachineMars.LAUNCH_CONTROLLER_METADATA)
            {
                index = 2;
            } else if (typenum == BlockMachineMars.CRYOGENIC_CHAMBER_METADATA)
            {
                index = 1;
            }
        } else if (this.getBlock() == MarsBlocks.machineT2)
        {
            return Component.translatable((((BlockMachineBase) MarsBlocks.machineT2).getTranslationKey(typenum)) + ".name");
        }

        return Component.translatable((GCItemData.legacyBlockKey(this.getBlock()) + "." + index) + ".name");
    }

    public String getTranslationKey()
    {
        return GCItemData.legacyBlockKey(this.getBlock()) + ".0";
    }
}
