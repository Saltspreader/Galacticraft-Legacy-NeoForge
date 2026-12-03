/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.items;

import micdoodle8.mods.galacticraft.core.items.GCToolMaterials;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.ClientUtil;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.items.ItemGCTool;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class ItemVolcanicPickaxe extends ItemGCTool implements IShiftDescription
{

    private final ThreadLocal<Boolean> miningNeighbors = new ThreadLocal<>();

    public ItemVolcanicPickaxe(String assetName)
    {
        super(GCItemData.properties(Constants.MOD_ID_PLANETS, assetName)
            .pickaxe(GCToolMaterials.VOLCANIC, 1.0F, -2.8F));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> info, TooltipFlag flagIn)
    {
        if (this.showDescription(GCItemData.variant(stack)))
        {
            if (ClientUtil.isKeyPressed(Minecraft.getInstance().options.keyShift))
            {
                ClientUtil.appendWrappedTooltip(this.getShiftDescription(GCItemData.variant(stack)), 150, info);
            } else
            {
                info.accept(Component.literal(GCCoreUtil.translateWithFormat("item_desc.shift.name", Minecraft.getInstance().options.keyShift.getTranslatedKeyMessage().getString())));
            }
        }
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity wielder)
    {
        if (!(wielder instanceof ServerPlayer player))
        {
            return super.mineBlock(stack, level, state, pos, wielder);
        }
        if (Boolean.TRUE.equals(this.miningNeighbors.get()))
        {
            return !state.canHarvestBlock(level, pos, player) || super.mineBlock(stack, level, state, pos, wielder);
        }

        boolean mined = super.mineBlock(stack, level, state, pos, wielder);
        Direction.Axis axis = Math.abs(player.getXRot()) > 45.0F
            ? Direction.Axis.Y : player.getDirection().getAxis();

        this.miningNeighbors.set(true);
        try
        {
            for (int row = -1; row <= 1 && !stack.isEmpty(); row++)
            {
                for (int column = -1; column <= 1 && !stack.isEmpty() && player.getMainHandItem() == stack; column++)
                {
                    if (row == 0 && column == 0)
                    {
                        continue;
                    }
                    BlockPos neighbor = switch (axis)
                    {
                        case X -> pos.offset(0, row, column);
                        case Y -> pos.offset(row, 0, column);
                        case Z -> pos.offset(row, column, 0);
                    };
                    if (!level.hasChunkAt(neighbor))
                    {
                        continue;
                    }
                    BlockState neighborState = level.getBlockState(neighbor);
                    if (!neighborState.isAir() && neighborState.getDestroySpeed(level, neighbor) >= 0.0F)
                    {
                        player.gameMode.destroyBlock(neighbor);
                    }
                }
            }
        }
        finally
        {
            this.miningNeighbors.remove();
        }
        return mined;
    }

    @Override
    public String getShiftDescription(int meta)
    {
        return GCCoreUtil.translate("item.volcanic_pickaxe.description");
    }

    @Override
    public boolean showDescription(int meta)
    {
        return true;
    }
}
