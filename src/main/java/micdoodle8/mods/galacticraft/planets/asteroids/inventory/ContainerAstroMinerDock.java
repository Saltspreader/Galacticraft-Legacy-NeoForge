/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.inventory;

import java.util.function.IntSupplier;
import micdoodle8.mods.galacticraft.api.item.IItemElectric;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntityAstroMiner;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.DataSlot;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import micdoodle8.mods.galacticraft.core.inventory.SlotSpecific;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityMinerBase;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ContainerAstroMinerDock extends AbstractContainerMenu
{

    private final TileEntityMinerBase tileEntity;
    private final DataSlot status;
    private final SyncedInt offsetX;
    private final SyncedInt offsetY;
    private final SyncedInt offsetZ;
    private final SyncedInt mined;
    private final SyncedInt energy;
    private final SyncedInt capacity;

    public ContainerAstroMinerDock(int id, Inventory par1InventoryPlayer, TileEntityMinerBase tile)
    {
        super(GCMachineMenus.ASTRO_MINER_DOCK.get(), id);
        this.tileEntity = tile;
        this.status = this.synchronizedSlot(() -> tile.linkedMinerDataAIState);
        this.offsetX = this.synchronizedInt(() -> tile.linkedMinerDataDX);
        this.offsetY = this.synchronizedInt(() -> tile.linkedMinerDataDY);
        this.offsetZ = this.synchronizedInt(() -> tile.linkedMinerDataDZ);
        this.mined = this.synchronizedInt(() -> tile.linkedMinerDataCount);
        this.energy = this.synchronizedInt(() -> (int) tile.getEnergyStoredGC());
        this.capacity = this.synchronizedInt(() -> (int) tile.getMaxEnergyStoredGC());
        if (tile.getLevel().isClientSide())
        {
            this.status.set(-3);
        }
        else
        {
            tile.updateGUIstate();
        }
        this.addSlot(new SlotSpecific(tile, 0, 230, 108, IItemElectric.class));

        int i;
        int j;

        for (i = 0; i < 6; ++i)
        {
            for (j = 0; j < 12; ++j)
            {
                this.addSlot(new Slot(tile, j + i * 12 + 1, 8 + j * 18, 18 + i * 18));
            }
        }

        // Player inv:

        for (i = 0; i < 3; ++i)
        {
            for (j = 0; j < 9; ++j)
            {
                this.addSlot(new Slot(par1InventoryPlayer, j + i * 9 + 9, 8 + j * 18, 139 + i * 18));
            }
        }

        for (i = 0; i < 9; ++i)
        {
            this.addSlot(new Slot(par1InventoryPlayer, i, 8 + i * 18, 58 + 139));
        }
    }

    private DataSlot synchronizedSlot(IntSupplier value)
    {
        if (this.tileEntity.getLevel().isClientSide())
        {
            return this.addDataSlot(DataSlot.standalone());
        }
        return this.addDataSlot(new DataSlot()
        {
            @Override
            public int get()
            {
                return value.getAsInt();
            }

            @Override
            public void set(int ignored)
            {
                // Server values come from the dock.
            }
        });
    }

    private SyncedInt synchronizedInt(IntSupplier value)
    {
        return new SyncedInt(this.synchronizedSlot(() -> value.getAsInt() & 0xffff),
            this.synchronizedSlot(() -> value.getAsInt() >> 16));
    }

    private record SyncedInt(DataSlot low, DataSlot high)
    {
        int value()
        {
            return (this.low.get() & 0xffff) | (this.high.get() << 16);
        }
    }

    public int getMinerStatus() { return this.status.get(); }
    public int getOffsetX() { return this.offsetX.value(); }
    public int getOffsetY() { return this.offsetY.value(); }
    public int getOffsetZ() { return this.offsetZ.value(); }
    public int getMinedCount() { return this.mined.value(); }
    public int getEnergy() { return this.energy.value(); }
    public int getCapacity() { return this.capacity.value(); }

    public boolean canRecall()
    {
        int state = this.getMinerStatus();
        return state == EntityAstroMiner.AISTATE_TRAVELLING || state == EntityAstroMiner.AISTATE_MINING;
    }

    @Override
    public boolean clickMenuButton(Player player, int button)
    {
        if (button != 0 || !(player instanceof ServerPlayer) || !this.stillValid(player))
        {
            return false;
        }
        this.tileEntity.updateGUIstate();
        if (!this.canRecall())
        {
            return false;
        }
        this.tileEntity.setDisabled(0, true);
        this.tileEntity.updateGUIstate();
        return true;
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
        int b = TileEntityMinerBase.HOLDSIZE + 1;

        if (slot != null && slot.hasItem())
        {
            final ItemStack var5 = slot.getItem();
            var3 = var5.copy();

            if (par2 < b)
            {
                if (!this.moveItemStackTo(var5, b, b + 36, true))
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
                } else if (par2 < b + 27)
                {
                    if (!this.moveItemStackTo(var5, 1, b, false) && !this.moveItemStackTo(var5, b + 27, b + 36, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(var5, 1, b, false) && !this.moveItemStackTo(var5, b, b + 27, false))
                {
                    return ItemStack.EMPTY;
                }
            }

            if (var5.isEmpty())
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
