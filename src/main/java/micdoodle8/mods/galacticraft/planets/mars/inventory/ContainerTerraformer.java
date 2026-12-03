/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.inventory;

import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.VegetationBlock;
import micdoodle8.mods.galacticraft.api.item.IItemElectric;
import micdoodle8.mods.galacticraft.core.energy.EnergyUtil;
import micdoodle8.mods.galacticraft.core.inventory.SlotSpecific;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityTerraformer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ContainerTerraformer extends AbstractContainerMenu
{

    private final TileEntityTerraformer tileEntity;
    public ContainerTerraformer(int id, Inventory inventory, TileEntityTerraformer tileEntity)
    {
        super(GCMachineMenus.TERRAFORMER.get(), id);
        this.tileEntity = tileEntity;
        this.addSlot(new SlotSpecific(tileEntity, 0, 25, 19, new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.BUCKET)));
        this.addSlot(new SlotSpecific(tileEntity, 1, 25, 39, IItemElectric.class));

        for (int column = 0; column < 4; column++)
        {
            this.addSlot(new SlotSpecific(tileEntity, 2 + column, 25 + column * 18, 63, new ItemStack(Items.BONE_MEAL)));
        }
        for (int column = 0; column < 4; column++)
        {
            this.addSlot(new Slot(tileEntity, 6 + column, 25 + column * 18, 87)
            {
                @Override
                public boolean mayPlace(ItemStack stack)
                {
                    return isOnSaplingList(stack);
                }
            });
        }
        for (int column = 0; column < 4; column++)
        {
            this.addSlot(new SlotSpecific(tileEntity, 10 + column, 25 + column * 18, 111, new ItemStack(Items.WHEAT_SEEDS)));
        }
        this.addStandardInventorySlots(inventory, 8, 155);
        tileEntity.startOpen(inventory.player);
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
            final ItemStack var4 = slot.getItem();
            var2 = var4.copy();

            if (par1 < b - 36)
            {
                if (!this.moveItemStackTo(var4, b - 36, b, true))
                {
                    return ItemStack.EMPTY;
                }
            } else
            {
                if (EnergyUtil.isElectricItem(var4))
                {
                    if (!this.moveItemStackTo(var4, 1, 2, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if (var4.getItem() == Items.WATER_BUCKET)
                {
                    if (!this.moveItemStackTo(var4, 0, 1, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if (var4.is(Items.BONE_MEAL))
                {
                    if (!this.moveItemStackTo(var4, 2, 6, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if (this.getSlot(6).mayPlace(var4))
                {
                    if (!this.moveItemStackTo(var4, 6, 10, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if (var4.getItem() == Items.WHEAT_SEEDS)
                {
                    if (!this.moveItemStackTo(var4, 10, 14, false))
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

    public TileEntityTerraformer getTile()
    {
        return this.tileEntity;
    }

    @Override
    public boolean clickMenuButton(Player player, int button)
    {
        if (!this.stillValid(player))
        {
            return false;
        }
        switch (button)
        {
            case 0, 1 ->
            {
                if (this.tileEntity.disableCooldown > 0)
                {
                    return false;
                }
                this.tileEntity.setDisabled(button, !this.tileEntity.getDisabled(button));
            }
            case 2, 3 -> this.tileEntity.setBubbleVisible(button == 3);
            default ->
            {
                return false;
            }
        }
        this.tileEntity.setChanged();
        return true;
    }

    public static boolean isOnSaplingList(ItemStack stack)
    {
        return stack.is(ItemTags.SAPLINGS) || Block.byItem(stack.getItem()) instanceof VegetationBlock;
    }
}
