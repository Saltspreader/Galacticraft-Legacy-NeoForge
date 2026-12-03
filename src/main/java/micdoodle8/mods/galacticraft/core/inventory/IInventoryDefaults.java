/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;

/*
 * IInventory providing defaults for the eight methods
 * which we normally don't use in tiles and entities.
 * 
 * (It's not necessary to use the fields system where
 * we use a Container for the inventory.)
 * 
 * Override .hasCustomName() if true is required.
 */
public interface IInventoryDefaults extends WorldlyContainer
{

    // We don't use these because we use forge containers
    @Override
    public default void startOpen(ContainerUser player)
    {
    }

    // We don't use these because we use forge containers
    @Override
    public default void stopOpen(ContainerUser player)
    {
    }

    public default int getField(int id)
    {
        return 0;
    }

    public default void setField(int id, int value)
    {
    }

    public default int getFieldCount()
    {
        return 0;
    }

    @Override
    public default void clearContent()
    {
        for (int slot = 0; slot < this.getContainerSize(); slot++)
        {
            this.setItem(slot, ItemStack.EMPTY);
        }
    }

    String getName();

    /**
     * Override this and return true IF the inventory .getName() is ALREADY a
     * localized name e.g. by GCCoreUtil.translate()
     *
     **/
    public default boolean hasCustomName()
    {
        return false;
    }

    public default Component getDisplayName()
    {
        return this.hasCustomName() ? Component.literal(this.getName()) : Component.translatable(this.getName(), new Object[0]);
    }
}
