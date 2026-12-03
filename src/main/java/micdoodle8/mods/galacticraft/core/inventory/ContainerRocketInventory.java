/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import micdoodle8.mods.galacticraft.api.prefab.entity.EntityAutoRocket;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntityTieredRocket;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityCargoRocket;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import micdoodle8.mods.galacticraft.api.entity.IRocketType.EnumRocketType;

public class ContainerRocketInventory extends AbstractContainerMenu
{

    private final Container lowerChestInventory;
    private final Container spaceshipInv;
    private final EnumRocketType rocketType;
    private final EntityAutoRocket rocket;

    public ContainerRocketInventory(Container par1IInventory, Container par2IInventory, EnumRocketType rocketType, Player player)
    {
        this(null, 0, par1IInventory, par2IInventory, rocketType, player, null);
    }

    public ContainerRocketInventory(int id, Inventory inventory, EntityCargoRocket rocket, EnumRocketType rocketType)
    {
        this(GCMachineMenus.CARGO_ROCKET.get(), id, inventory, rocket, rocketType);
    }

    public ContainerRocketInventory(int id, Inventory inventory, EntityTieredRocket rocket, EnumRocketType rocketType)
    {
        this(GCMachineMenus.CREW_ROCKET.get(), id, inventory, rocket, rocketType);
    }

    private ContainerRocketInventory(MenuType<?> type, int id, Inventory inventory,
        EntityAutoRocket rocket, EnumRocketType rocketType)
    {
        this(type, id, inventory, inventory.player.level().isClientSide()
            ? new SimpleContainer(rocketType.getInventorySpace()) : rocket, rocketType, inventory.player, rocket);
    }

    private ContainerRocketInventory(MenuType<?> type, int id, Container par1IInventory, Container par2IInventory,
        EnumRocketType rocketType, Player player, EntityAutoRocket rocket)
    {
        super(type, id);
        this.rocket = rocket;
        this.lowerChestInventory = par1IInventory;
        this.spaceshipInv = par2IInventory;
        this.rocketType = rocketType;
        par2IInventory.startOpen(player);

        switch (rocketType.getInventorySpace() - 2)
        {
            case 0:
                this.addSlotsNoInventory();
                break;
            case 18:
                this.addSlotsWithInventory(rocketType.getInventorySpace());
                break;
            case 36:
                this.addSlotsWithInventory(rocketType.getInventorySpace());
                break;
            case 54:
                this.addSlotsWithInventory(rocketType.getInventorySpace());
                break;
        }
    }

    private void addSlotsNoInventory()
    {
        int var4;
        int var5;

        for (var4 = 0; var4 < 3; ++var4)
        {
            for (var5 = 0; var5 < 9; ++var5)
            {
                this.addSlot(new Slot(this.lowerChestInventory, var5 + (var4 + 1) * 9, 8 + var5 * 18, 84 + var4 * 18 - 34));
            }
        }

        for (var4 = 0; var4 < 9; ++var4)
        {
            this.addSlot(new Slot(this.lowerChestInventory, var4, 8 + var4 * 18, 142 - 34));
        }
    }

    private void addSlotsWithInventory(int slotCount)
    {
        int var4;
        int var5;
        int lastRow = slotCount / 9;
        int ySize = this.getPanelHeight();

        for (var4 = 0; var4 < lastRow; ++var4)
        {
            for (var5 = 0; var5 < 9; ++var5)
            {
                this.addSlot(new Slot(this.spaceshipInv, var5 + var4 * 9, 8 + var5 * 18, 50 + var4 * 18));
            }
        }

        for (var4 = 0; var4 < 3; ++var4)
        {
            for (var5 = 0; var5 < 9; ++var5)
            {
                this.addSlot(new Slot(this.lowerChestInventory, var5 + var4 * 9 + 9, 8 + var5 * 18, ySize - 82 + var4 * 18));
            }
        }

        for (var4 = 0; var4 < 9; ++var4)
        {
            this.addSlot(new Slot(this.lowerChestInventory, var4, 8 + var4 * 18, ySize - 24));
        }
    }

    @Override
    public boolean stillValid(Player entityPlayer)
    {
        if (this.rocket instanceof EntityTieredRocket)
        {
            return this.rocket.isAlive() && entityPlayer.getVehicle() == this.rocket;
        }
        return this.rocket == null ? this.spaceshipInv.stillValid(entityPlayer) : this.rocket.stillValid(entityPlayer);
    }

    @Override
    public ItemStack quickMoveStack(Player entityPlayer, int par2)
    {
        ItemStack var3 = ItemStack.EMPTY;
        final Slot var4 = this.slots.get(par2);
        final int b = this.slots.size() - 36;

        if (var4 != null && var4.hasItem())
        {
            final ItemStack var5 = var4.getItem();
            var3 = var5.copy();

            if (par2 < b)
            {
                if (!this.moveItemStackTo(var5, b, b + 36, true))
                {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(var5, 0, b, false))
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

    /**
     * Callback for when the crafting gui is closed.
     */
    @Override
    public void removed(Player entityPlayer)
    {
        super.removed(entityPlayer);
        this.spaceshipInv.stopOpen(entityPlayer);
    }

    public EntityCargoRocket getCargoRocket()
    {
        return this.rocket instanceof EntityCargoRocket cargoRocket ? cargoRocket : null;
    }

    public EntityAutoRocket getRocket()
    {
        return this.rocket;
    }

    public int getPanelHeight()
    {
        int cargoSlots = this.rocketType.getInventorySpace() - 2;
        return cargoSlots == 0 ? 132 : 145 + cargoSlots * 2;
    }

    public EnumRocketType getRocketType()
    {
        return this.rocketType;
    }

    /**
     * Return this chest container's lower chest inventory.
     */
    public Container getLowerChestInventory()
    {
        return this.lowerChestInventory;
    }
}
