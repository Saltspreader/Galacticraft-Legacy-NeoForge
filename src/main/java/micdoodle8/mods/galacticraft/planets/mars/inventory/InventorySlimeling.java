/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.inventory;

import micdoodle8.mods.galacticraft.core.util.EntityDrops;
import net.minecraft.network.chat.Component;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntitySlimeling;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.NonNullList;

public class InventorySlimeling implements Container
{

    private NonNullList<ItemStack> stacks = NonNullList.withSize(30, ItemStack.EMPTY);
    private EntitySlimeling slimeling;

    public InventorySlimeling(EntitySlimeling slimeling)
    {
        this.slimeling = slimeling;
    }

    @Override
    public int getContainerSize()
    {
        return this.stacks.size();
    }

    @Override
    public ItemStack getItem(int par1)
    {
        return par1 >= this.getContainerSize() ? ItemStack.EMPTY : this.stacks.get(par1);
    }

    public String getName()
    {
        return GCCoreUtil.translate("container.slimeling_inventory.name");
    }

    @Override
    public ItemStack removeItemNoUpdate(int par1)
    {
        if (!this.stacks.get(par1).isEmpty())
        {
            if (par1 == 1)
            {
                this.removeInventoryBagContents();
            }
            final ItemStack var2 = this.stacks.get(par1);
            this.stacks.set(par1, ItemStack.EMPTY);
            this.setChanged();
            return var2;
        } else
        {
            return ItemStack.EMPTY;
        }
    }

    private void removeInventoryBagContents()
    {
        for (int i = 2; i < this.stacks.size(); i++)
        {
            if (!this.stacks.get(i).isEmpty())
            {
                if (!this.slimeling.level().isClientSide())
                {
                    EntityDrops.spawn(this.slimeling, this.stacks.get(i), 0.5F);
                }

                this.stacks.set(i, ItemStack.EMPTY);
            }
        }
    }

    @Override
    public ItemStack removeItem(int par1, int par2)
    {
        if (!this.stacks.get(par1).isEmpty())
        {
            ItemStack var3;

            // It's a removal of the Slimeling Inventory Bag
            if (par1 == 1 && this.stacks.get(par1).getCount() <= par2)
            {
                this.removeInventoryBagContents();
                var3 = this.stacks.get(par1);
                this.stacks.set(par1, ItemStack.EMPTY);
                this.setChanged();
                return var3;
            } else
            // Normal case of decrStackSize for a slot
            {
                var3 = this.stacks.get(par1).split(par2);

                if (this.stacks.get(par1).isEmpty())
                {
                    // Not sure if this is necessary again, given the above?
                    if (par1 == 1)
                    {
                        this.removeInventoryBagContents();
                    }

                    this.stacks.set(par1, ItemStack.EMPTY);
                }

                this.setChanged();
                return var3;
            }
        } else
        {
            return ItemStack.EMPTY;
        }
    }

    @Override
    public void setItem(int par1, ItemStack par2ItemStack)
    {
        if (par1 == 1 && par2ItemStack.isEmpty() && !this.stacks.get(1).isEmpty())
        {
            this.removeInventoryBagContents();
        }

        this.stacks.set(par1, par2ItemStack);
        this.setChanged();
    }

    @Override
    public boolean isEmpty()
    {
        for (ItemStack itemstack : this.stacks)
        {
            if (!itemstack.isEmpty())
            {
                return false;
            }
        }

        return true;
    }

    public void load(ValueInput input, HolderLookup.Provider registries)
    {
        this.stacks.clear();
        ListTag items = input.read("SlimelingInventory", ExtraCodecs.NBT)
                .filter(ListTag.class::isInstance).map(ListTag.class::cast).orElseGet(ListTag::new);
        for (int index = 0; index < items.size(); index++)
        {
            CompoundTag entry = items.getCompoundOrEmpty(index);
            int slot = entry.getByteOr("Slot", (byte) -1) & 255;
            if (slot < this.stacks.size())
            {
                this.stacks.set(slot, GCItemData.readSavedStack(entry, registries, 1343).result().orElse(ItemStack.EMPTY));
            }
        }
    }

    public void save(ValueOutput output)
    {
        var items = output.childrenList("SlimelingInventory");
        for (int slot = 0; slot < this.stacks.size(); slot++)
        {
            ItemStack stack = this.stacks.get(slot);
            if (!stack.isEmpty())
            {
                ValueOutput entry = items.addChild();
                entry.putByte("Slot", (byte) slot);
                entry.store(ItemStack.MAP_CODEC, stack);
            }
        }
    }

    @Override
    public int getMaxStackSize()
    {
        return 64;
    }

    @Override
    public void setChanged()
    {
    }

    @Override
    public boolean stillValid(Player entityPlayer)
    {
        return !this.slimeling.isRemoved() && entityPlayer.distanceToSqr(this.slimeling) <= 64.0D;
    }

    @Override
    public boolean canPlaceItem(int i, ItemStack itemstack)
    {
        return false;
    }

    // We don't use these because we use forge containers
    @Override
    public void startOpen(ContainerUser player)
    {
    }

    // We don't use these because we use forge containers
    @Override
    public void stopOpen(ContainerUser player)
    {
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

    @Override
    public void clearContent()
    {
        this.stacks.clear();
        this.setChanged();
    }

    public boolean hasCustomName()
    {
        return false;
    }

    public Component getDisplayName()
    {
        return this.hasCustomName() ? Component.literal(this.getName()) : Component.translatable(this.getName(), new Object[0]);
    }
}
