/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.inventory;

import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import micdoodle8.mods.galacticraft.core.inventory.SlotSpecific;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntitySlimeling;
import micdoodle8.mods.galacticraft.planets.mars.items.MarsItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ContainerSlimeling extends AbstractContainerMenu
{

    private final EntitySlimeling slimeling;
    private final InventorySlimeling slimelingInventory;

    public ContainerSlimeling(int id, Inventory playerInventory, EntitySlimeling slimeling)
    {
        super(GCMachineMenus.SLIMELING.get(), id);
        this.slimeling = slimeling;
        this.slimelingInventory = slimeling.slimelingInventory;

        this.addSlot(new SlotSpecific(this.slimelingInventory, 1, 9, 30,
            GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 4)));
        this.addStandardInventorySlots(playerInventory, 8, 129);
        for (int row = 0; row < 3; row++)
        {
            for (int column = 0; column < 9; column++)
            {
                this.addSlot(new Slot(this.slimelingInventory, 2 + row * 9 + column, 8 + column * 18, 54 + row * 18)
                {
                    @Override
                    public boolean isActive()
                    {
                        return ContainerSlimeling.this.hasBag();
                    }

                    @Override
                    public boolean mayPlace(ItemStack stack)
                    {
                        return this.isActive();
                    }

                    @Override
                    public boolean mayPickup(Player player)
                    {
                        return this.isActive();
                    }
                });
            }
        }
        this.slimelingInventory.startOpen(playerInventory.player);
    }

    public EntitySlimeling getSlimeling()
    {
        return this.slimeling;
    }

    public boolean hasBag()
    {
        ItemStack bag = this.slimelingInventory.getItem(1);
        return bag.is(MarsItems.marsItemBasic) && GCItemData.variant(bag) == 4;
    }

    @Override
    public void removed(Player entityplayer)
    {
        super.removed(entityplayer);
        this.slimelingInventory.stopOpen(entityplayer);
    }

    @Override
    public boolean stillValid(Player entityPlayer)
    {
        return this.slimeling.isOwnedBy(entityPlayer) && this.slimelingInventory.stillValid(entityPlayer);
    }

    @Override
    public ItemStack quickMoveStack(Player entityPlayer, int par1)
    {
        ItemStack var2 = ItemStack.EMPTY;
        final Slot slot = this.slots.get(par1);
        final int b = 37;

        if (slot.isActive() && slot.hasItem())
        {
            final ItemStack var4 = slot.getItem();
            var2 = var4.copy();

            if (!this.hasBag())
            {
                if (par1 < b - 36)
                {
                    if (!this.moveItemStackTo(var4, b - 36, b, true))
                    {
                        return ItemStack.EMPTY;
                    }
                } else
                {
                    if (var4.getItem() == MarsItems.marsItemBasic && GCItemData.variant(var4) == 4)
                    {
                        if (!this.moveItemStackTo(var4, 0, 1, false))
                        {
                            return ItemStack.EMPTY;
                        }
                    } else if (par1 < b - 9)
                    {
                        if (!this.moveItemStackTo(var4, b - 9, b, false))
                        {
                            return ItemStack.EMPTY;
                        }
                    } else if (!this.moveItemStackTo(var4, b - 36, b - 9, false))
                    {
                        return ItemStack.EMPTY;
                    }
                }
            } else
            {
                // With inventory bag, slot 0 is a bag slot
                // Slots 1-36 are regular inventory (27 inventory, 9 hotbar)
                // Slots 37-63 are the inventory bag slots
                if (par1 == 0)
                {
                    return ItemStack.EMPTY;
                }

                if (par1 > 36)
                {
                    if (!this.moveItemStackTo(var4, 1, 37, true))
                    {
                        return ItemStack.EMPTY;
                    }
                } else
                {
                    if (par1 < 28)
                    {
                        if (!this.moveItemStackTo(var4, 37, 64, false))
                        {
                            if (!this.moveItemStackTo(var4, 28, 37, false))
                            {
                                return ItemStack.EMPTY;
                            }
                        }
                    } else if (!this.moveItemStackTo(var4, 37, 64, false))
                    {
                        if (!this.moveItemStackTo(var4, 1, 28, false))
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

            if (var4.getCount() == var2.getCount())
            {
                return ItemStack.EMPTY;
            }

            slot.onTake(entityPlayer, var4);
        }

        return var2;
    }
}
