/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.core.util.ClientUtil;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.util.GCItemData;


import net.minecraft.world.level.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.ChatFormatting;


import micdoodle8.mods.galacticraft.core.GCBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import micdoodle8.mods.galacticraft.core.energy.EnergyDisplayHelper;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseElectricBlock;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class ItemBlockDesc extends ItemBlockGC
{

    public ItemBlockDesc(Block block, Properties properties)
    {
        super(block, properties);
    }

    @Override
    public void onCraftedBy(ItemStack stack, Player player)
    {
        if (!player.level().isClientSide())
        {
            return;
        }

        // The player could be a FakePlayer made by another mod e.g.
        // LogisticsPipes
        if (player instanceof LocalPlayer)
        {
            if (this.getBlock() == GCBlocks.fuelLoader)
            {
                ClientProxyCore.playerClientHandler.onBuild(4, (LocalPlayer) player);
            } else if (this.getBlock() == GCBlocks.nasaWorkbench)
            {
                ClientProxyCore.playerClientHandler.onBuild(6, (LocalPlayer) player);
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> info, TooltipFlag flagIn)
    {
        if (this.getBlock() instanceof IShiftDescription && ((IShiftDescription) this.getBlock()).showDescription(GCItemData.variant(stack)))
        {
            if (ClientUtil.isKeyPressed(Minecraft.getInstance().options.keyShift))
            {
                ClientUtil.appendWrappedTooltip(((IShiftDescription) this.getBlock()).getShiftDescription(GCItemData.variant(stack)), 150, info);
            } else
            {
                if (this.getBlock() instanceof EntityBlock entityBlock)
                {
                    BlockEntity tile = entityBlock.newBlockEntity(BlockPos.ZERO, LegacyBlockMetadata.stateFor(getBlock(), GCItemData.variant(stack) & 12));
                    if (tile instanceof TileBaseElectricBlock electric)
                    {
                        float powerDrawn = electric.storage.getMaxExtract();
                        if (powerDrawn > 0)
                        {
                            info.accept(Component.literal(ChatFormatting.GREEN + GCCoreUtil.translateWithFormat("item_desc.powerdraw.name", EnergyDisplayHelper.getEnergyDisplayS(powerDrawn * 20))));
                        }
                    }
                }
                info.accept(Component.literal(GCCoreUtil.translateWithFormat("item_desc.shift.name", Minecraft.getInstance().options.keyShift.getTranslatedKeyMessage().getString())));
            }
        }
    }
}
