/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import micdoodle8.mods.galacticraft.api.item.IItemElectric;
import micdoodle8.mods.galacticraft.api.tile.ILockable;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseElectricBlock;

public class ContainerCargoLoader extends AbstractContainerMenu
{

    private final TileBaseElectricBlock tileEntity;

    public ContainerCargoLoader(int id, Inventory inventory, TileBaseElectricBlock tileEntity)
    {
        super(GCMachineMenus.CARGO_LOADER.get(), id);
        this.tileEntity = tileEntity;
        this.addSlot(new SlotSpecific(tileEntity, 0, 10, 27, IItemElectric.class));

        int var6;
        int var7;

        for (var6 = 0; var6 < 2; ++var6)
        {
            for (var7 = 0; var7 < 7; ++var7)
            {
                this.addSlot(new Slot(tileEntity, var7 + var6 * 7 + 1, 38 + var7 * 18, 27 + var6 * 18)
                {
                    @Override
                    public boolean mayPlace(ItemStack stack)
                    {
                        return !ContainerCargoLoader.this.isLocked();
                    }

                    @Override
                    public boolean mayPickup(Player player)
                    {
                        return !ContainerCargoLoader.this.isLocked();
                    }
                });
            }
        }

        this.addStandardInventorySlots(inventory, 8, 124);
    }

    public TileBaseElectricBlock getTile()
    {
        return this.tileEntity;
    }

    private boolean isLocked()
    {
        return this.tileEntity instanceof ILockable lockable && lockable.getLocked();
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
    public void clicked(int slotId, int dragType, ContainerInput input, Player player)
    {
        if (this.isLocked() && slotId > 0 && slotId < 15)
        {
            return;
        }
        super.clicked(slotId, dragType, input, player);
    }

    @Override
    public boolean stillValid(Player var1)
    {
        return this.tileEntity.stillValid(var1);
    }

    @Override
    public ItemStack quickMoveStack(Player entityPlayer, int par2)
    {
        ItemStack var3 = ItemStack.EMPTY;
        final Slot slot = this.slots.get(par2);

        if (slot != null && slot.hasItem())
        {
            final ItemStack var5 = slot.getItem();
            var3 = var5.copy();

            if (par2 < 15)
            {
                if ((this.isLocked() && par2 > 0) || !this.moveItemStackTo(var5, 15, 51, true))
                {
                    return ItemStack.EMPTY;
                }
            } else
            {
                if (EnergyUtil.isElectricItem(var5))
                {
                    if (!this.moveItemStackTo(var5, 0, 1, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if (par2 < 42)
                {
                    if ((this.isLocked() || !this.moveItemStackTo(var5, 1, 15, false)) && !this.moveItemStackTo(var5, 42, 51, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if ((this.isLocked() || !this.moveItemStackTo(var5, 1, 15, false)) && !this.moveItemStackTo(var5, 15, 42, false))
                {
                    return ItemStack.EMPTY;
                }
            }

            if (var5.getCount() == 0)
            {
                slot.set(ItemStack.EMPTY);
            } else
            {
                slot.setChanged();
            }

            if (var5.getCount() == var3.getCount())
            {
                return ItemStack.EMPTY;
            }

            slot.onTake(entityPlayer, var5);
        }

        return var3;
    }
}
