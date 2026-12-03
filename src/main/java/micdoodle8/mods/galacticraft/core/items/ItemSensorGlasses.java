/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.component.DataComponents;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;


import micdoodle8.mods.galacticraft.api.item.ISensorGlassesArmor;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;

public class ItemSensorGlasses extends ItemGCArmor implements ISensorGlassesArmor
{

    public ItemSensorGlasses(String assetName)
    {
        super(GCItemData.properties(Constants.MOD_ID_CORE, assetName)
            .durability(ArmorType.HELMET.getDurability(200))
            .component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD)
                .setEquipSound(SoundEvents.ARMOR_EQUIP_IRON)
                .setAsset(equipmentAsset(Constants.MOD_ID_CORE, "sensor_glasses"))
                .build()));
    }

    @Override
    protected boolean isRepairIngredient(ItemStack ingredient)
    {
        return false;
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.GEAR;
    }
}
