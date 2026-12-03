/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.items;

import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.items.ItemGC;
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.api.item.IHoldableItem;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.util.SolarEnvironment;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.items.ISortableItem;
import micdoodle8.mods.galacticraft.core.tile.TileEntityMulti;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.asteroids.ConfigManagerAsteroids;
import micdoodle8.mods.galacticraft.planets.asteroids.blocks.AsteroidBlocks;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntityAstroMiner;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityMinerBase;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class ItemAstroMiner extends ItemGC implements IHoldableItem, ISortableItem, GCRarity
{

    public ItemAstroMiner(String assetName)
    {
        super(GCItemData.properties(Constants.MOD_ID_PLANETS, assetName).stacksTo(1));
        // this.setTextureName("arrow");
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack heldStack, UseOnContext context)
    {
        Player playerIn = context.getPlayer();
        if (playerIn == null)
        {
            return InteractionResult.PASS;
        }

        Level worldIn = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockEntity tile = null;

        if (playerIn == null)
        {
            return InteractionResult.PASS;
        } else
        {
            final Block id = worldIn.getBlockState(pos).getBlock();

            if (id == GCBlocks.fakeBlock)
            {
                tile = worldIn.getBlockEntity(pos);

                if (tile instanceof TileEntityMulti)
                {
                    tile = ((TileEntityMulti) tile).getMainBlockTile();
                }
            }

            if (id == AsteroidBlocks.MINER_BASE_FULL.get())
            {
                tile = worldIn.getBlockEntity(pos);
            }

            if (tile instanceof TileEntityMinerBase)
            {
                // Don't open GUI on client
                if (worldIn.isClientSide())
                {
                    return InteractionResult.FAIL;
                }

                if (SolarEnvironment.isOrbitLevel(worldIn))
                {
                    playerIn.sendSystemMessage(Component.literal(GCCoreUtil.translate("gui.message.astro_miner7.fail")));
                    return InteractionResult.FAIL;
                }

                if (((TileEntityMinerBase) tile).getLinkedMiner() != null)
                {
                    playerIn.sendSystemMessage(Component.literal(GCCoreUtil.translate("gui.message.astro_miner.fail")));
                    return InteractionResult.FAIL;
                }

                // Gives a chance for any loaded Astro Miner to link itself
                if (((TileEntityMinerBase) tile).ticks < 15)
                {
                    return InteractionResult.FAIL;
                }

                ServerPlayer playerMP = (ServerPlayer) playerIn;
                GCPlayerStats stats = GCPlayerStats.get(playerIn);

                int astroCount = stats.getAstroMinerCount();
                if (astroCount >= ConfigManagerAsteroids.astroMinerMax && (!playerIn.isCreative()))
                {
                    playerIn.sendSystemMessage(Component.literal(GCCoreUtil.translate("gui.message.astro_miner2.fail")));
                    return InteractionResult.FAIL;
                }

                if (!((TileEntityMinerBase) tile).spawnMiner(playerMP))
                {
                    playerIn.sendSystemMessage(Component.literal(GCCoreUtil.translate("gui.message.astro_miner1.fail") + " " + GCCoreUtil.translate(EntityAstroMiner.blockingBlock.toString())));
                    return InteractionResult.FAIL;
                }

                if (!playerIn.isCreative())
                {
                    stats.setAstroMinerCount(stats.getAstroMinerCount() + 1);
                    heldStack.shrink(1);
                }
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    public void appendHoverText(ItemStack par1ItemStack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn)
    {
        // TODO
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
