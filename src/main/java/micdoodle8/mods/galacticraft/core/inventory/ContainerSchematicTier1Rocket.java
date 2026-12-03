/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import net.minecraft.world.inventory.ContainerLevelAccess;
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

import micdoodle8.mods.galacticraft.core.recipe.RecipeItemTags;

import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.util.RecipeUtil;

public class ContainerSchematicTier1Rocket extends AbstractContainerMenu
{

    public InventoryRocketBench craftMatrix = new InventoryRocketBench(this);
    public Container craftResult = new ResultContainer();
    private final Level world;
    private final BlockPos pos;

    public ContainerSchematicTier1Rocket(Inventory par1InventoryPlayer, BlockPos pos)
    {
        this(0, par1InventoryPlayer, pos);
    }

    public ContainerSchematicTier1Rocket(int id, Inventory par1InventoryPlayer, BlockPos pos)
    {
        super(GCMachineMenus.NASA_WORKBENCH.get(), id);
        this.pos = pos;
        final int change = 27;
        this.world = par1InventoryPlayer.player.level();
        this.addSlot(new SlotRocketBenchResult(par1InventoryPlayer.player, this.craftMatrix, this.craftResult, 0, 142, 69 + change));
        int var6;
        int var7;

        // Cone
        this.addSlot(new SlotRocketBench(this.craftMatrix, 1, 48, -8 + change, pos, par1InventoryPlayer.player));

        // Body
        for (var6 = 0; var6 < 4; ++var6)
        {
            this.addSlot(new SlotRocketBench(this.craftMatrix, 2 + var6, 39, -6 + var6 * 18 + 16 + change, pos, par1InventoryPlayer.player));
        }

        // Body Right
        for (var6 = 0; var6 < 4; ++var6)
        {
            this.addSlot(new SlotRocketBench(this.craftMatrix, 6 + var6, 57, -6 + var6 * 18 + 16 + change, pos, par1InventoryPlayer.player));
        }

        // Left fins
        this.addSlot(new SlotRocketBench(this.craftMatrix, 10, 21, 64 + change, pos, par1InventoryPlayer.player));
        this.addSlot(new SlotRocketBench(this.craftMatrix, 11, 21, 82 + change, pos, par1InventoryPlayer.player));

        // Engine
        this.addSlot(new SlotRocketBench(this.craftMatrix, 12, 48, 82 + change, pos, par1InventoryPlayer.player));

        // Right fins
        this.addSlot(new SlotRocketBench(this.craftMatrix, 13, 75, 64 + change, pos, par1InventoryPlayer.player));
        this.addSlot(new SlotRocketBench(this.craftMatrix, 14, 75, 82 + change, pos, par1InventoryPlayer.player));

        // Addons
        for (int var8 = 0; var8 < 3; var8++)
        {
            this.addSlot(new SlotRocketBench(this.craftMatrix, 15 + var8, 93 + var8 * 26, -15 + change, pos, par1InventoryPlayer.player));
        }

        // Player inv:

        for (var6 = 0; var6 < 3; ++var6)
        {
            for (var7 = 0; var7 < 9; ++var7)
            {
                this.addSlot(new Slot(par1InventoryPlayer, var7 + var6 * 9 + 9, 8 + var7 * 18, 111 + var6 * 18 + change));
            }
        }

        for (var6 = 0; var6 < 9; ++var6)
        {
            this.addSlot(new Slot(par1InventoryPlayer, var6, 8 + var6 * 18, 169 + change));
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
            for (int var2 = 1; var2 < 18; ++var2)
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
    public void slotsChanged(Container par1IInventory)
    {
        this.craftResult.setItem(0, RecipeUtil.findMatchingSpaceshipRecipe(this.craftMatrix));
    }

    @Override
    public boolean stillValid(Player entityPlayer)
    {
        ContainerLevelAccess access = ContainerLevelAccess.create(this.world, this.pos);
        return stillValid(access, entityPlayer, GCBlocks.NASA_WORKBENCH.get())
            || stillValid(access, entityPlayer, GCBlocks.COMPACT_NASA_WORKBENCH.get());
    }

    /**
     * Called to transfer a stack from one inventory to the other eg. when shift
     * clicking.
     */
    @Override
    public ItemStack quickMoveStack(Player entityPlayer, int par1)
    {
        ItemStack var2 = ItemStack.EMPTY;
        final Slot var3 = (Slot) this.slots.get(par1);

        if (var3 != null && var3.hasItem())
        {
            final ItemStack var4 = var3.getItem();
            var2 = var4.copy();

            if (par1 <= 17)
            {
                if (!this.moveItemStackTo(var4, 18, 54, false))
                {
                    return ItemStack.EMPTY;
                }

                if (par1 == 0)
                {
                    var3.onQuickCraft(var4, var2);
                }
            } else if (var2.getItem() == GCItems.partNoseCone)
            {
                if (!this.mergeOneItem(var4, 1, 2, false))
                {
                    return ItemStack.EMPTY;
                }
            } else if (var2.getItem() == GCItems.heavyPlatingTier1)
            {
                if (!this.mergeOneItem(var4, 2, 10, false))
                {
                    return ItemStack.EMPTY;
                }
            } else if (var2.getItem() == GCItems.partFins)
            {
                if (!this.mergeOneItem(var4, 10, 12, false) && !this.mergeOneItem(var4, 13, 15, false))
                {
                    return ItemStack.EMPTY;
                }
            } else if (var2.getItem() == GCItems.rocketEngine)
            {
                if (!this.mergeOneItem(var4, 12, 13, false))
                {
                    return ItemStack.EMPTY;
                }
            } else
            {
                boolean foundChest = false;
                for (ItemStack woodChest : RecipeItemTags.getOres("chestWood"))
                {
                    if (var2.getItem() == woodChest.getItem())
                    {
                        foundChest = true;
                        break;
                    }
                }
                if (foundChest)
                {
                    if (!this.mergeOneItem(var4, 15, 18, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if (par1 >= 18 && par1 < 45)
                {
                    if (!this.moveItemStackTo(var4, 45, 54, false))
                    {
                        return ItemStack.EMPTY;
                    }
                } else if (par1 >= 45 && par1 < 54)
                {
                    if (!this.moveItemStackTo(var4, 18, 45, false))
                    {
                        return ItemStack.EMPTY;
                    }
                }
            }

            if (var4.getCount() == 0)
            {
                if (par1 == 0)
                {
                    var3.onTake(entityPlayer, var4);
                }
                var3.set(ItemStack.EMPTY);
                return var2;
            }

            if (var4.getCount() == var2.getCount())
            {
                return ItemStack.EMPTY;
            }

            var3.onTake(entityPlayer, var4);
            if (par1 == 0)
            {
                var3.setChanged();
            }
        }

        return var2;
    }

    protected boolean mergeOneItem(ItemStack par1ItemStack, int par2, int par3, boolean par4)
    {
        boolean flag1 = false;
        if (par1ItemStack.getCount() > 0)
        {
            Slot slot;
            ItemStack slotStack;

            for (int k = par2; k < par3; k++)
            {
                slot = this.slots.get(k);
                slotStack = slot.getItem();

                if (slotStack.isEmpty())
                {
                    ItemStack stackOneItem = par1ItemStack.copy();
                    stackOneItem.setCount(1);
                    par1ItemStack.shrink(1);
                    slot.set(stackOneItem);
                    slot.setChanged();
                    flag1 = true;
                    break;
                }
            }
        }

        return flag1;
    }
}
