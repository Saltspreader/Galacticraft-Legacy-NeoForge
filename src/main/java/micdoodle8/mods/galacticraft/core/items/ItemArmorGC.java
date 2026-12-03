/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;

public class ItemArmorGC extends ItemGCArmor
{
    private static final ArmorMaterial ARMOR = material(Constants.MOD_ID_CORE, "steel", 30, 9, 1.0F, 3, 6, 8, 3);
    private static final ArmorMaterial HELMET = material(Constants.MOD_ID_CORE, "steel_helmet", 30, 9, 1.0F, 3, 6, 8, 3);

    public ItemArmorGC(ArmorType type, String assetSuffix)
    {
        super(GCItemData.properties(Constants.MOD_ID_CORE, "steel_" + assetSuffix)
            .humanoidArmor(type == ArmorType.HELMET ? HELMET : ARMOR, type));
    }

    @Override
    protected boolean isRepairIngredient(ItemStack ingredient)
    {
        return ingredient.getItem() == GCItems.basicItem && GCItemData.variant(ingredient) == 9;
    }
}
