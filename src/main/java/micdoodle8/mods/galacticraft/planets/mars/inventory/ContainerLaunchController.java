/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.inventory;

import micdoodle8.mods.galacticraft.api.item.IItemElectric;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import micdoodle8.mods.galacticraft.core.inventory.SlotSpecific;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityLaunchController;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ContainerLaunchController extends AbstractContainerMenu
{

    private final TileEntityLaunchController tileEntity;

    public ContainerLaunchController(Inventory inventory, TileEntityLaunchController tileEntity, Player player)
    {
        this(0, inventory, tileEntity);
    }

    public ContainerLaunchController(int containerId, Inventory par1InventoryPlayer, TileEntityLaunchController tileEntity)
    {
        this(GCMachineMenus.LAUNCH_CONTROLLER.get(), containerId, par1InventoryPlayer, tileEntity);
    }

    protected ContainerLaunchController(MenuType<?> type, int containerId, Inventory par1InventoryPlayer, TileEntityLaunchController tileEntity)
    {
        super(type, containerId);
        this.tileEntity = tileEntity;
        if (!par1InventoryPlayer.player.level().isClientSide())
        {
            tileEntity.checkDestFrequencyValid();
        }

        this.addSlot(new SlotSpecific(tileEntity, 0, 152, 105, IItemElectric.class));

        int var6;
        int var7;

        for (var6 = 0; var6 < 3; ++var6)
        {
            for (var7 = 0; var7 < 9; ++var7)
            {
                this.addSlot(new Slot(par1InventoryPlayer, var7 + var6 * 9 + 9, 8 + var7 * 18, 127 + var6 * 18));
            }
        }

        for (var6 = 0; var6 < 9; ++var6)
        {
            this.addSlot(new Slot(par1InventoryPlayer, var6, 8 + var6 * 18, 185));
        }

        tileEntity.startOpen(par1InventoryPlayer.player);
    }

    public TileEntityLaunchController getTile()
    {
        return this.tileEntity;
    }

    @Override
    public void removed(Player entityplayer)
    {
        super.removed(entityplayer);
        this.tileEntity.stopOpen(entityplayer);
    }

    @Override
    public boolean stillValid(Player entityPlayer)
    {
        return this.tileEntity.stillValid(entityPlayer);
    }

    @Override
    public ItemStack quickMoveStack(Player entityPlayer, int par1)
    {
        ItemStack var2 = ItemStack.EMPTY;
        final Slot slot = this.slots.get(par1);
        final int b = this.slots.size();

        if (slot != null && slot.hasItem())
        {
            final ItemStack stack = slot.getItem();
            var2 = stack.copy();

            if (par1 == 0)
            {
                if (!this.moveItemStackTo(stack, b - 36, b, true))
                {
                    return ItemStack.EMPTY;
                }
            } else
            {
                if (EnergyUtil.isElectricItem(stack))
                {
                    if (!this.moveItemStackTo(stack, 0, 1, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else
                {
                    if (par1 < b - 9)
                    {
                        if (!this.moveItemStackTo(stack, b - 9, b, false))
                        {
                            return ItemStack.EMPTY;
                        }
                    } else if (!this.moveItemStackTo(stack, b - 36, b - 9, false))
                    {
                        return ItemStack.EMPTY;
                    }
                }
            }

            if (stack.isEmpty())
            {
                slot.set(ItemStack.EMPTY);
            } else
            {
                slot.setChanged();
            }

            if (stack.getCount() == var2.getCount())
            {
                return ItemStack.EMPTY;
            }

            slot.onTake(entityPlayer, stack);
        }

        return var2;
    }
}
