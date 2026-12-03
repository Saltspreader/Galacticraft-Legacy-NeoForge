/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import micdoodle8.mods.galacticraft.core.tile.TileEntityAirLockController;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class ContainerAirLockController extends AbstractContainerMenu
{
    private final TileEntityAirLockController controller;
    private final DataSlot active = DataSlot.standalone();

    public ContainerAirLockController(int id, TileEntityAirLockController controller)
    {
        super(GCMachineMenus.AIR_LOCK_CONTROLLER.get(), id);
        this.controller = controller;
        this.active.set(controller.active ? 1 : 0);
        this.addDataSlot(this.active);
    }

    public TileEntityAirLockController getController()
    {
        return this.controller;
    }

    public boolean isActive()
    {
        return this.active.get() != 0;
    }

    @Override
    public void broadcastChanges()
    {
        this.active.set(this.controller.active ? 1 : 0);
        super.broadcastChanges();
    }

    @Override
    public boolean stillValid(Player player)
    {
        return player.level() == this.controller.getLevel()
            && this.controller.stillValid(player)
            && player.level().getBlockEntity(this.controller.getBlockPos()) == this.controller
            && player.distanceToSqr(Vec3.atCenterOf(this.controller.getBlockPos())) <= 64;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index)
    {
        return ItemStack.EMPTY;
    }
}
