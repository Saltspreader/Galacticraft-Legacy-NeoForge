/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;

import micdoodle8.mods.galacticraft.core.tile.TileEntityCrafting;

public class SlotCraftingMemory extends ResultSlot
{

    public TileEntityCrafting tileEntity;

    public SlotCraftingMemory(Player player, CraftingContainer craftingInventory, Container p_i45790_3_, int slotIndex, int xPosition, int yPosition, TileEntityCrafting tile)
    {
        super(player, craftingInventory, p_i45790_3_, slotIndex, xPosition, yPosition);
        this.tileEntity = tile;
    }

    @Override
    public void onTake(Player thePlayer, ItemStack stack)
    {
        this.tileEntity.rememberCurrentRecipe();
        super.onTake(thePlayer, stack);
    }
}
