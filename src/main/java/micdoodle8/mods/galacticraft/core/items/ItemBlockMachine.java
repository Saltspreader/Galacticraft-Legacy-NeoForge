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
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachine;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachine2;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachineBase;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;

public class ItemBlockMachine extends ItemBlockDesc implements GCRarity
{

    public ItemBlockMachine(Block block, Properties properties)
    {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack itemstack)
    {
        int index = 0;
        int typenum = GCItemData.variant(itemstack) & 12;

        if (this.getBlock() instanceof BlockMachineBase)
        {
            return Component.translatable((((BlockMachineBase) this.getBlock()).getTranslationKey(typenum)) + ".name");
        }
        return Component.translatable(("tile.machine.0") + ".name");
    }

    @Override
    public void onCraftedBy(ItemStack stack, Player player)
    {
        if (!player.level().isClientSide())
        {
            return;
        }

        int typenum = GCItemData.variant(stack) & 12;

        // The player could be a FakePlayer made by another mod e.g.
        // LogisticsPipes
        if (player instanceof LocalPlayer)
        {
            if (this.getBlock() == GCBlocks.machineBase && typenum == BlockMachine.EnumMachineType.COMPRESSOR.getMetadata())
            {
                ClientProxyCore.playerClientHandler.onBuild(1, (LocalPlayer) player);
            } else if (this.getBlock() == GCBlocks.machineBase2 && typenum == BlockMachine2.EnumMachineExtendedType.CIRCUIT_FABRICATOR.getMetadata())
            {
                ClientProxyCore.playerClientHandler.onBuild(2, (LocalPlayer) player);
            }
        }
    }

    public String getTranslationKey()
    {
        return GCItemData.legacyBlockKey(this.getBlock()) + ".0";
    }
}
