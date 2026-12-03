/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.items;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.items.ItemGCArmor;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;

public class ItemArmorMars extends ItemGCArmor
{
    private static final ArmorMaterial ARMOR = material(Constants.MOD_ID_PLANETS, "desh", 42, 12, 3.0F, 4, 7, 9, 4);
    private static final ArmorMaterial HELMET = material(Constants.MOD_ID_PLANETS, "desh_helmet", 42, 12, 3.0F, 4, 7, 9, 4);

    public ItemArmorMars(ArmorType type, String assetSuffix)
    {
        super(GCItemData.properties(Constants.MOD_ID_PLANETS, "desh_" + assetSuffix)
            .humanoidArmor(type == ArmorType.HELMET ? HELMET : ARMOR, type));
    }

    @Override
    protected boolean isRepairIngredient(ItemStack ingredient)
    {
        return ingredient.getItem() == MarsItems.marsItemBasic && GCItemData.variant(ingredient) == 2;
    }
}
