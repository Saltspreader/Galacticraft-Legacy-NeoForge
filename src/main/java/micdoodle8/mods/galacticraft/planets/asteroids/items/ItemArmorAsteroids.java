/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.items;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.items.ItemGCArmor;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;

public class ItemArmorAsteroids extends ItemGCArmor
{
    private static final ArmorMaterial ARMOR = material(Constants.MOD_ID_PLANETS, "titanium", 26, 20, 1.0F, 5, 7, 10, 5);
    private static final ArmorMaterial HELMET = material(Constants.MOD_ID_PLANETS, "titanium_helmet", 26, 20, 1.0F, 5, 7, 10, 5);

    public ItemArmorAsteroids(ArmorType type, String assetSuffix)
    {
        super(GCItemData.properties(Constants.MOD_ID_PLANETS, "titanium_" + assetSuffix)
            .humanoidArmor(type == ArmorType.HELMET ? HELMET : ARMOR, type));
    }

    @Override
    protected boolean isRepairIngredient(ItemStack ingredient)
    {
        return ingredient.getItem() == AsteroidsItems.basicItem && GCItemData.variant(ingredient) == 6;
    }
}
