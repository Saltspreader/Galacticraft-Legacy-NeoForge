/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;
import net.minecraft.world.level.Level;



public class ItemBlockNasaWorkbench extends ItemBlockDesc
{

    public ItemBlockNasaWorkbench(Block block, Properties properties)
    {
        super(block, properties);
    }

    @Override
    protected boolean placeBlock(BlockPlaceContext context, BlockState state)
    {
        Player player = context.getPlayer();
        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (world.isOutsideBuildHeight(pos.above(3)))
        {
            if (world.isClientSide() && player != null)
            {
                player.sendOverlayMessage(Component.translatable("gui.warning.noroom").withStyle(ChatFormatting.RED));
            }
            return false;
        }
        for (int x = -1; x < 2; x++)
        {
            for (int y = 0; y < 4; y++)
            {
                for (int z = -1; z < 2; z++)
                {
                    if (!(x == 0 && y == 0 && z == 0))
                    {
                        if (Math.abs(x) != 1 || Math.abs(z) != 1)
                        {
                            BlockState stateAt = world.getBlockState(new BlockPos(pos.getX() + x, pos.getY() + y, pos.getZ() + z));

                            if ((y == 0 || y == 3) && x == 0 && z == 0)
                            {
                                if (!stateAt.canBeReplaced())
                                {
                                    if (world.isClientSide() && player != null)
                                    {
                                        player.sendOverlayMessage(Component.translatable("gui.warning.noroom").withStyle(ChatFormatting.RED));
                                    }
                                    return false;
                                }
                            } else if (y != 0 && y != 3)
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
                }
            }
        }
        return super.placeBlock(context, state);
    }
}
