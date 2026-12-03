/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.inventory;

import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import net.minecraft.world.phys.Vec3;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityCrashedProbe;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ContainerCrashedProbe extends AbstractContainerMenu
{

    private static final int PROBE_SLOTS = 6;
    private final TileEntityCrashedProbe tileEntity;

    public ContainerCrashedProbe(int id, Inventory par1InventoryPlayer, TileEntityCrashedProbe tileEntityCrashedProbe)
    {
        super(GCMachineMenus.CRASHED_PROBE.get(), id);
        this.tileEntity = tileEntityCrashedProbe;

        for (int i = 0; i < PROBE_SLOTS; ++i)
        {
            this.addSlot(new Slot(tileEntityCrashedProbe, i, 35 + i * 18, 18));
        }

        int var6;
        int var7;

        // Player inv:

        for (var6 = 0; var6 < 3; ++var6)
        {
            for (var7 = 0; var7 < 9; ++var7)
            {
                this.addSlot(new Slot(par1InventoryPlayer, var7 + var6 * 9 + 9, 8 + var7 * 18, 52 + var6 * 18));
            }
        }

        for (var6 = 0; var6 < 9; ++var6)
        {
            this.addSlot(new Slot(par1InventoryPlayer, var6, 8 + var6 * 18, 110));
        }
    }

    @Override
    public boolean stillValid(Player var1)
    {
        return var1.level() == this.tileEntity.getLevel()
            && var1.level().getBlockEntity(this.tileEntity.getBlockPos()) == this.tileEntity
            && var1.distanceToSqr(Vec3.atCenterOf(this.tileEntity.getBlockPos())) <= 64;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index)
    {
        if (index < 0 || index >= this.slots.size())
        {
            return ItemStack.EMPTY;
        }
        Slot slot = this.getSlot(index);
        ItemStack stack = slot.getItem();
        if (stack.isEmpty())
        {
            return ItemStack.EMPTY;
        }
        ItemStack original = stack.copy();
        boolean moved = index < PROBE_SLOTS
            ? this.moveItemStackTo(stack, PROBE_SLOTS, this.slots.size(), true)
            : this.moveItemStackTo(stack, 0, PROBE_SLOTS, false);
        if (!moved)
        {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty())
        {
            slot.set(ItemStack.EMPTY);
        }
        else
        {
            slot.setChanged();
        }
        slot.onTake(player, stack);
        return original;
    }
}
