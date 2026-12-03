/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import micdoodle8.mods.galacticraft.core.util.EntityDrops;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

public class SlotRocketBenchResult extends Slot
{

    private final Container craftMatrix;
    private final Player thePlayer;

    public SlotRocketBenchResult(Player entityPlayer, Container par2IInventory, Container par3IInventory, int par4, int par5, int par6)
    {
        super(par3IInventory, par4, par5, par6);
        this.thePlayer = entityPlayer;
        this.craftMatrix = par2IInventory;
    }

    @Override
    public boolean mayPlace(ItemStack par1ItemStack)
    {
        return false;
    }

    @Override
    public void onTake(Player entityPlayer, ItemStack stack)
    {
        for (int var2 = 0; var2 < this.craftMatrix.getContainerSize(); ++var2)
        {
            final ItemStack var3 = this.craftMatrix.getItem(var2);

            if (!var3.isEmpty())
            {
                ItemStackTemplate remainder = var3.getCraftingRemainder();
                this.craftMatrix.removeItem(var2, 1);

                if (remainder != null)
                {
                    ItemStack var4 = remainder.create();

                    if (!this.thePlayer.getInventory().add(var4))
                    {
                        if (this.craftMatrix.getItem(var2).isEmpty())
                        {
                            this.craftMatrix.setItem(var2, var4);
                        } else
                        {
                            EntityDrops.spawn(this.thePlayer, var4, 0.0F);
                        }
                    }
                }
            }
        }

        super.onTake(entityPlayer, stack);
    }
}
