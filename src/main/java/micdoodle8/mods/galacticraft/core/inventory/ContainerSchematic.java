/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import micdoodle8.mods.galacticraft.core.util.EntityDrops;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import micdoodle8.mods.galacticraft.api.recipe.ISchematicItem;

public class ContainerSchematic extends AbstractContainerMenu
{

    public InventorySchematic craftMatrix = new InventorySchematic(this);
    public Container craftResult = new ResultContainer();
    private final Level world;
    private final BlockPos pos;

    public ContainerSchematic(Inventory inventory, BlockPos pos)
    {
        this(0, inventory, pos);
    }

    public ContainerSchematic(int id, Inventory par1InventoryPlayer, BlockPos pos)
    {
        super(GCMachineMenus.SCHEMATIC_INPUT.get(), id);
        this.pos = pos;
        this.world = par1InventoryPlayer.player.level();
        this.addSlot(new SlotSpecific(this.craftMatrix, 0, 80, 28, ISchematicItem.class));
        int var6;
        int var7;

        // Player inv:

        for (var6 = 0; var6 < 3; ++var6)
        {
            for (var7 = 0; var7 < 9; ++var7)
            {
                this.addSlot(new Slot(par1InventoryPlayer, var7 + var6 * 9 + 9, 8 + var7 * 18, 95 + var6 * 18));
            }
        }

        for (var6 = 0; var6 < 9; ++var6)
        {
            this.addSlot(new Slot(par1InventoryPlayer, var6, 8 + var6 * 18, 153));
        }

        this.slotsChanged(this.craftMatrix);
    }

    public BlockPos getWorkbenchPos()
    {
        return this.pos;
    }

    @Override
    public void removed(Player entityPlayer)
    {
        super.removed(entityPlayer);

        if (!this.world.isClientSide())
        {
            for (int var2 = 0; var2 < 1; ++var2)
            {
                final ItemStack var3 = this.craftMatrix.removeItemNoUpdate(var2);

                if (!var3.isEmpty())
                {
                    EntityDrops.spawn(entityPlayer, var3, 0.0F);
                }
            }
        }
    }

    @Override
    public boolean stillValid(Player entityplayer)
    {
        return GCMachineMenus.isWorkbenchUsable(entityplayer, this.pos);
    }

    @Override
    public ItemStack quickMoveStack(Player entityPlayer, int par2)
    {
        ItemStack var3 = ItemStack.EMPTY;
        final Slot var4 = (Slot) this.slots.get(par2);

        if (var4 != null && var4.hasItem())
        {
            final ItemStack var5 = var4.getItem();
            var3 = var5.copy();

            if (par2 < 1)
            {
                if (!this.moveItemStackTo(var5, 1, this.slots.size(), true))
                {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(var5, 0, 1, false))
            {
                return ItemStack.EMPTY;
            }

            if (var5.getCount() == 0)
            {
                var4.set(ItemStack.EMPTY);
            } else
            {
                var4.setChanged();
            }
        }

        return var3;
    }
}
