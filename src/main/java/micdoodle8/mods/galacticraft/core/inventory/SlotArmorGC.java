/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.inventory;

import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;


public class SlotArmorGC extends Slot
{

    private static final EquipmentSlot[] VALID_EQUIPMENT_SLOTS = new EquipmentSlot[]
    {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    final int armorType;
    final Player thePlayer;

    public SlotArmorGC(Player thePlayer, Container par2IInventory, int par3, int par4, int par5, int par6)
    {
        super(par2IInventory, par3, par4, par5);
        this.thePlayer = thePlayer;
        this.armorType = par6;
    }

    @Override
    public int getMaxStackSize()
    {
        return 1;
    }
	
    @Override
    public boolean mayPickup(Player player)
    {
        return !EnchantmentHelper.has(this.getItem(), EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)
                && super.mayPickup(player);
    }

    @Override
    public boolean mayPlace(ItemStack stack)
    {
        return !stack.isEmpty() && stack.canEquip(VALID_EQUIPMENT_SLOTS[this.armorType], this.thePlayer);
    }

    @Override
    public Identifier getNoItemIcon()
    {
        return switch (VALID_EQUIPMENT_SLOTS[this.armorType])
        {
            case HEAD -> InventoryMenu.EMPTY_ARMOR_SLOT_HELMET;
            case CHEST -> InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE;
            case LEGS -> InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS;
            case FEET -> InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS;
            default -> null;
        };
    }
}
