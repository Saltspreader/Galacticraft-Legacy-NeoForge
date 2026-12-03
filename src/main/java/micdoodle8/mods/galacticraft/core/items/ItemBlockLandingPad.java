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
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;

public class ItemBlockLandingPad extends ItemBlockDesc implements GCRarity
{

    public ItemBlockLandingPad(Block block, Properties properties)
    {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack par1ItemStack)
    {
        String name = "";

        switch (GCItemData.variant(par1ItemStack))
        {
            case 0:
                name = "landing_pad";
                break;
            case 1:
                name = "buggy_fueler";
                break;
            case 2:
                name = "cargo_pad";
                break;
        }

        return Component.translatable((GCItemData.legacyBlockKey(this.getBlock()) + "." + name) + ".name");
    }

    @Override
    public void onCraftedBy(ItemStack stack, Player player)
    {
        if (player.level().isClientSide() && GCItemData.variant(stack) == 0 && player instanceof LocalPlayer)
        {
            ClientProxyCore.playerClientHandler.onBuild(5, (LocalPlayer) player);
        }
    }

}
