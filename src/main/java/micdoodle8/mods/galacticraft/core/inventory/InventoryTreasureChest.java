/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import net.minecraft.network.chat.Component;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

public class InventoryTreasureChest implements Container
{

    private String name;
    private Container upperChest;
    private Container lowerChest;

    public InventoryTreasureChest(String name, Container upper, Container lower)
    {
        this.name = name;

        if (upper == null)
        {
            upper = lower;
        }

        if (lower == null)
        {
            lower = upper;
        }

        this.upperChest = upper;
        this.lowerChest = lower;
    }

    @Override
    public int getContainerSize()
    {
        return this.upperChest.getContainerSize() + this.lowerChest.getContainerSize();
    }

    public String getName()
    {
        Component customName = getCustomName();
        return customName == null ? this.name : customName.getString();
    }

    public boolean hasCustomName()
    {
        return getCustomName() != null;
    }

    private Component getCustomName()
    {
        if (this.upperChest instanceof Nameable upper && upper.hasCustomName())
        {
            return upper.getCustomName();
        }
        return this.lowerChest instanceof Nameable lower ? lower.getCustomName() : null;
    }

    @Override
    public ItemStack getItem(int p_70301_1_)
    {
        return p_70301_1_ >= this.upperChest.getContainerSize() ? this.lowerChest.getItem(p_70301_1_ - this.upperChest.getContainerSize()) : this.upperChest.getItem(p_70301_1_);
    }

    @Override
    public ItemStack removeItem(int p_70298_1_, int p_70298_2_)
    {
        return p_70298_1_ >= this.upperChest.getContainerSize() ? this.lowerChest.removeItem(p_70298_1_ - this.upperChest.getContainerSize(), p_70298_2_)
            : this.upperChest.removeItem(p_70298_1_, p_70298_2_);
    }

    @Override
    public ItemStack removeItemNoUpdate(int p_70304_1_)
    {
        return p_70304_1_ >= this.upperChest.getContainerSize() ? this.lowerChest.removeItemNoUpdate(p_70304_1_ - this.upperChest.getContainerSize())
            : this.upperChest.removeItemNoUpdate(p_70304_1_);
    }

    @Override
    public void setItem(int p_70299_1_, ItemStack p_70299_2_)
    {
        if (p_70299_1_ >= this.upperChest.getContainerSize())
        {
            this.lowerChest.setItem(p_70299_1_ - this.upperChest.getContainerSize(), p_70299_2_);
        } else
        {
            this.upperChest.setItem(p_70299_1_, p_70299_2_);
        }
    }

    @Override
    public int getMaxStackSize()
    {
        return this.upperChest.getMaxStackSize();
    }

    @Override
    public void setChanged()
    {
        this.upperChest.setChanged();
        this.lowerChest.setChanged();
    }

    @Override
    public boolean stillValid(Player p_70300_1_)
    {
        return this.upperChest.stillValid(p_70300_1_) && this.lowerChest.stillValid(p_70300_1_);
    }

    @Override
    public void startOpen(ContainerUser player)
    {
        this.upperChest.startOpen(player);
        this.lowerChest.startOpen(player);
    }

    @Override
    public void stopOpen(ContainerUser player)
    {
        this.upperChest.stopOpen(player);
        this.lowerChest.stopOpen(player);
    }

    @Override
    public boolean canPlaceItem(int p_94041_1_, ItemStack p_94041_2_)
    {
        return true;
    }

    @Override
    public void clearContent()
    {
        this.upperChest.clearContent();
        this.lowerChest.clearContent();
    }

    @Override
    public boolean isEmpty()
    {
        return this.upperChest.isEmpty() && this.lowerChest.isEmpty();
    }

    public int getField(int id)
    {
        return 0;
    }

    public void setField(int id, int value)
    {
    }

    public int getFieldCount()
    {
        return 0;
    }

    public Component getDisplayName()
    {
        Component customName = getCustomName();
        return customName == null ? Component.translatable(this.name) : customName;
    }
}
