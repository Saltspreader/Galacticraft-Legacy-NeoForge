/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.inventory;

import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import micdoodle8.mods.galacticraft.api.item.IItemElectric;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import micdoodle8.mods.galacticraft.core.inventory.SlotSpecific;
import micdoodle8.mods.galacticraft.core.util.FluidUtil;
import micdoodle8.mods.galacticraft.planets.asteroids.items.ItemAtmosphericValve;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityGasLiquefier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ContainerGasLiquefier extends AbstractContainerMenu
{

    private final TileEntityGasLiquefier tileEntity;

    public ContainerGasLiquefier(int id, Inventory par1InventoryPlayer, TileEntityGasLiquefier tileEntity)
    {
        super(GCMachineMenus.GAS_LIQUEFIER.get(), id);
        this.tileEntity = tileEntity;

        // Electric Input Slot
        this.addSlot(new SlotSpecific(tileEntity, 0, 34, 50, IItemElectric.class));

        // Input slot
        this.addSlot(new Slot(tileEntity, 1, 7, 7));

        // 1 output slot
        this.addSlot(new Slot(tileEntity, 2, 132, 7));

        int var3;

        for (var3 = 0; var3 < 3; ++var3)
        {
            for (int var4 = 0; var4 < 9; ++var4)
            {
                this.addSlot(new Slot(par1InventoryPlayer, var4 + var3 * 9 + 9, 8 + var4 * 18, 104 + var3 * 18 - 18));
            }
        }

        for (var3 = 0; var3 < 9; ++var3)
        {
            this.addSlot(new Slot(par1InventoryPlayer, var3, 8 + var3 * 18, 144));
        }

        tileEntity.startOpen(par1InventoryPlayer.player);
    }

    public TileEntityGasLiquefier getTile()
    {
        return this.tileEntity;
    }

    @Override
    public boolean clickMenuButton(Player player, int button)
    {
        if (button != 0 || !this.stillValid(player) || this.tileEntity.disableCooldown > 0)
        {
            return false;
        }
        this.tileEntity.setDisabled(0, !this.tileEntity.getDisabled(0));
        this.tileEntity.setChanged();
        return true;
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

    /**
     * Called to transfer a stack from one inventory to the other eg. when shift clicking.
     */
    @Override
    public ItemStack quickMoveStack(Player entityPlayer, int par1)
    {
        ItemStack itemStack1 = ItemStack.EMPTY;
        final Slot slot = this.slots.get(par1);

        if (slot != null && slot.hasItem())
        {
            final ItemStack var4 = slot.getItem();
            itemStack1 = var4.copy();

            if (par1 < this.tileEntity.getContainerSize())
            {

                if (!this.moveItemStackTo(var4, this.tileEntity.getContainerSize(), this.tileEntity.getContainerSize() + 36, true))
                {
                    return ItemStack.EMPTY;
                }

                if (par1 == 2)
                {
                    slot.onQuickCraft(var4, itemStack1);
                }
            } else
            {
                if (EnergyUtil.isElectricItem(var4))
                {
                    if (!this.moveItemStackTo(var4, 0, 1, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else
                {
                    boolean outputTankSlotsSuccess = false;

                    if (!outputTankSlotsSuccess && FluidUtil.isEmptyContainerFor(var4, this.tileEntity.liquidTank.getFluid()))
                    {
                        if (this.moveItemStackTo(var4, 2, 3, false))
                        {
                            outputTankSlotsSuccess = true;
                        }
                    }

                    if (!outputTankSlotsSuccess)
                    {
                        if (FluidUtil.isFilledContainer(var4) || var4.getItem() instanceof ItemAtmosphericValve)
                        {
                            if (!this.moveItemStackTo(var4, 1, 2, false))
                            {
                                return ItemStack.EMPTY;
                            }
                        } else if (par1 < 31)
                        {

                            if (!this.moveItemStackTo(var4, 31, 39, false))
                            {
                                return ItemStack.EMPTY;
                            }
                        } else if (!this.moveItemStackTo(var4, 4, 31, false))
                        {
                            return ItemStack.EMPTY;
                        }
                    }
                }
            }

            if (var4.isEmpty())
            {
                slot.set(ItemStack.EMPTY);
            } else
            {
                slot.setChanged();
            }

            if (var4.getCount() == itemStack1.getCount())
            {
                return ItemStack.EMPTY;
            }

            slot.onTake(entityPlayer, var4);
        }

        return itemStack1;
    }
}
